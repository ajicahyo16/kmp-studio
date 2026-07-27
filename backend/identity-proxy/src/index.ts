import { LacifyClient } from "../../../generated/lacify/client"

interface Env {
  LACIFY_RUNTIME_URL: string
  LACIFY_RUNTIME_TOKEN: string
  APP_SESSION_SECRET: string
  GOOGLE_CLIENT_ID: string
}

interface SessionPayload {
  userId: string
  googleSubject: string
  sessionVersion: number
  expiresAt: number
}

interface GoogleTokenInfo {
  aud?: string
  sub?: string
  email_verified?: string
  exp?: string
}

const encoder = new TextEncoder()
const sessionLifetimeSeconds = 60 * 60 * 24 * 7
const defaultCommunityId = "global"
// Lacify runtime timestamps use epoch milliseconds. Use the largest exact
// JavaScript integer so the first page includes every currently stored row.
const firstPageCursorTime = Number.MAX_SAFE_INTEGER
const firstPageCursorId = "~"
const publicProfileCacheSeconds = 300

function json(data: unknown, status = 200): Response {
  return Response.json(data, {
    status,
    headers: {
      "cache-control": "no-store",
      "x-content-type-options": "nosniff"
    }
  })
}

function error(code: string, message: string, status: number): Response {
  return json({ success: false, error: { code, message } }, status)
}

function base64Url(bytes: Uint8Array): string {
  let binary = ""
  for (const byte of bytes) binary += String.fromCharCode(byte)
  return btoa(binary).replace(/\+/g, "-").replace(/\//g, "_").replace(/=+$/g, "")
}

function decodeBase64Url(value: string): Uint8Array {
  const padded = value.replace(/-/g, "+").replace(/_/g, "/").padEnd(Math.ceil(value.length / 4) * 4, "=")
  const binary = atob(padded)
  return Uint8Array.from(binary, (character) => character.charCodeAt(0))
}

async function signingKey(secret: string): Promise<CryptoKey> {
  if (encoder.encode(secret).byteLength < 32) throw new Error("APP_SESSION_SECRET must contain at least 32 bytes.")
  return crypto.subtle.importKey("raw", encoder.encode(secret), { name: "HMAC", hash: "SHA-256" }, false, ["sign", "verify"])
}

async function issueSession(payload: SessionPayload, secret: string): Promise<string> {
  const encoded = base64Url(encoder.encode(JSON.stringify(payload)))
  const signature = await crypto.subtle.sign("HMAC", await signingKey(secret), encoder.encode(encoded))
  return `${encoded}.${base64Url(new Uint8Array(signature))}`
}

async function readSession(request: Request, secret: string): Promise<SessionPayload | null> {
  const authorization = request.headers.get("authorization") || ""
  if (!authorization.startsWith("Bearer ")) return null
  const token = authorization.slice(7)
  const [encoded, signature, extra] = token.split(".")
  if (!encoded || !signature || extra) return null
  const valid = await crypto.subtle.verify(
    "HMAC",
    await signingKey(secret),
    new Uint8Array(decodeBase64Url(signature)).buffer as ArrayBuffer,
    encoder.encode(encoded)
  )
  if (!valid) return null
  const payload = JSON.parse(new TextDecoder().decode(decodeBase64Url(encoded))) as SessionPayload
  if (
    typeof payload.userId !== "string" ||
    typeof payload.googleSubject !== "string" ||
    !Number.isSafeInteger(payload.sessionVersion) ||
    !Number.isSafeInteger(payload.expiresAt) ||
    payload.expiresAt <= Math.floor(Date.now() / 1000)
  ) return null
  return payload
}

async function stableUserId(googleSubject: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", encoder.encode(`google:${googleSubject}`))
  return `user_${Array.from(new Uint8Array(digest)).slice(0, 16).map((byte) => byte.toString(16).padStart(2, "0")).join("")}`
}

async function stableEntityId(prefix: string, ownerId: string, idempotencyKey: string): Promise<string> {
  const digest = await crypto.subtle.digest("SHA-256", encoder.encode(`${prefix}:${ownerId}:${idempotencyKey}`))
  const suffix = Array.from(new Uint8Array(digest))
    .slice(0, 16)
    .map((byte) => byte.toString(16).padStart(2, "0"))
    .join("")
  return `${prefix}_${suffix}`
}

function idempotencyKey(request: Request): string {
  return nonEmptyString(request.headers.get("idempotency-key"), 128) || crypto.randomUUID()
}

function cursorTime(value: string | null): number {
  if (!value) return firstPageCursorTime
  const parsed = Number(value)
  return Number.isSafeInteger(parsed) && parsed >= 0 ? parsed : firstPageCursorTime
}

async function verifyGoogleIdToken(idToken: string, clientId: string): Promise<GoogleTokenInfo | null> {
  if (!clientId) throw new Error("GOOGLE_CLIENT_ID is not configured.")
  const response = await fetch(`https://oauth2.googleapis.com/tokeninfo?id_token=${encodeURIComponent(idToken)}`, {
    headers: { accept: "application/json" }
  })
  if (!response.ok) return null
  const token = await response.json<GoogleTokenInfo>()
  const expiresAt = Number(token.exp)
  if (
    token.aud !== clientId ||
    !token.sub ||
    token.email_verified !== "true" ||
    !Number.isSafeInteger(expiresAt) ||
    expiresAt <= Math.floor(Date.now() / 1000)
  ) return null
  return token
}

async function body(request: Request): Promise<Record<string, unknown> | null> {
  if (!request.headers.get("content-type")?.toLowerCase().includes("application/json")) return null
  const value = await request.json().catch(() => null)
  return value && typeof value === "object" && !Array.isArray(value) ? value as Record<string, unknown> : null
}

function nonEmptyString(value: unknown, maxLength: number): string | null {
  if (typeof value !== "string") return null
  const normalized = value.trim()
  return normalized && normalized.length <= maxLength ? normalized : null
}

async function authenticatedIdentity(
  request: Request,
  env: Env,
  client: LacifyClient
): Promise<{ session: SessionPayload; current: NonNullable<Awaited<ReturnType<ReturnType<LacifyClient["identity"]>["getCurrentUser"]>>["data"]> } | Response> {
  const session = await readSession(request, env.APP_SESSION_SECRET)
  if (!session) return error("invalid_session", "Authentication is required.", 401)
  const current = (await client.identity(session.userId).getCurrentUser({})).data
  if (!current || current.sessionVersion !== session.sessionVersion) {
    return error("expired_session", "The session is no longer active.", 401)
  }
  return { session, current }
}

async function currentUserOrNull(
  client: LacifyClient,
  userId: string
): Promise<Awaited<ReturnType<ReturnType<LacifyClient["identity"]>["getCurrentUser"]>>["data"]> {
  try {
    return (await client.identity(userId).getCurrentUser({})).data
  } catch (cause) {
    // A new Google user has no Identity partition yet. Lacify represents that
    // expected state as 404 until CreateIdentityProfile creates the actor.
    if (cause instanceof Error && cause.message === "Lacify query failed with HTTP 404.") {
      return null
    }
    throw cause
  }
}

async function publicUser(client: LacifyClient, userId: string) {
  const profileCache = await caches.open("sebelah-public-profiles-v1")
  const cacheKey = new Request(
    `https://sebelah-public-profile-cache.invalid/v1/users/${encodeURIComponent(userId)}`
  )
  const cached = await profileCache.match(cacheKey)
  if (cached) return cached.json<{
    id: string
    username: string
    avatarCharacter: string
    avatarBackgroundHex: string
    avatarFrame: string | null
    avatarBorder: string | null
    points: number
    charm: number
  }>()

  const value = await currentUserOrNull(client, userId)
  const result = !value
    ? {
      id: userId,
      username: `user_${userId.slice(-6)}`,
      avatarCharacter: userId.slice(-12),
      avatarBackgroundHex: "#6366F1",
      avatarFrame: null,
      avatarBorder: null,
      points: 0,
      charm: 0
    }
    : {
      id: value.userId,
      username: value.username,
      avatarCharacter: value.avatarCharacter,
      avatarBackgroundHex: value.avatarBackgroundHex,
      avatarFrame: value.avatarFrame,
      avatarBorder: value.avatarBorder,
      points: value.points,
      charm: value.charm
    }

  await profileCache.put(
    cacheKey,
    Response.json(result, {
      headers: { "cache-control": `public, max-age=${publicProfileCacheSeconds}` }
    })
  )
  return result
}

async function enrichAuthors<T extends { authorUserId: string }>(
  client: LacifyClient,
  rows: T[]
): Promise<Array<T & { author: Awaited<ReturnType<typeof publicUser>> }>> {
  const ids = [...new Set(rows.map((row) => row.authorUserId))]
  const users = await Promise.all(ids.map(async (id) => [id, await publicUser(client, id)] as const))
  const byId = new Map(users)
  return rows.map((row) => ({ ...row, author: byId.get(row.authorUserId)! }))
}

async function lacifyFetch(input: RequestInfo | URL, init?: RequestInit): Promise<Response> {
  const response = await fetch(input, init)
  if (!response.ok) {
    const url = typeof input === "string"
      ? input
      : input instanceof URL
        ? input.toString()
        : input.url
    console.error("lacify_upstream_failed", {
      method: init?.method || (input instanceof Request ? input.method : "GET"),
      pathname: new URL(url).pathname,
      status: response.status,
      body: await response.clone().text().catch(() => "")
    })
  }
  return response
}

async function handle(request: Request, env: Env): Promise<Response> {
  const url = new URL(request.url)
  if (request.method === "GET" && url.pathname === "/health") {
    return json({ ok: true, service: "sebelah-v1-identity-proxy" })
  }

  // Cloudflare's native fetch must not be invoked as an instance method.
  // Wrapping it keeps the generated client's `this.fetchImpl(...)` call safe.
  const client = new LacifyClient(
    env.LACIFY_RUNTIME_URL,
    env.LACIFY_RUNTIME_TOKEN,
    lacifyFetch
  )

  if (request.method === "POST" && url.pathname === "/v1/auth/google") {
    const input = await body(request)
    const idToken = nonEmptyString(input?.idToken, 8192)
    if (!idToken) return error("invalid_request", "A Google ID token is required.", 400)
    const google = await verifyGoogleIdToken(idToken, env.GOOGLE_CLIENT_ID)
    if (!google?.sub) return error("invalid_google_token", "Google authentication could not be verified.", 401)
    const userId = await stableUserId(google.sub)
    const current = await currentUserOrNull(client, userId)
    const sessionVersion = current?.sessionVersion ?? 1
    const token = await issueSession({
      userId,
      googleSubject: google.sub,
      sessionVersion,
      expiresAt: Math.floor(Date.now() / 1000) + sessionLifetimeSeconds
    }, env.APP_SESSION_SECRET)
    return json({ success: true, token, needsSetup: current === null, user: current })
  }

  if (request.method === "POST" && url.pathname === "/v1/identity/setup") {
    const session = await readSession(request, env.APP_SESSION_SECRET)
    if (!session) return error("invalid_session", "Authentication is required.", 401)
    const input = await body(request)
    const username = nonEmptyString(input?.username, 32)
    const avatarCharacter = nonEmptyString(input?.avatarCharacter, 64)
    const avatarBackgroundHex = nonEmptyString(input?.avatarBackgroundHex, 16)
    if (!username || !avatarCharacter || !avatarBackgroundHex || !/^#[0-9A-Fa-f]{6}$/.test(avatarBackgroundHex)) {
      return error("invalid_profile", "Profile fields are invalid.", 400)
    }
    const identity = client.identity(session.userId)
    const created = await identity.createIdentityProfile({
      anonId: `anon_${session.userId.slice(5)}`,
      username,
      avatarCharacter,
      avatarBackgroundHex
    }, { idempotencyKey: `setup:${session.userId}` })
    await identity.bindGoogleIdentity(
      { googleSubject: session.googleSubject },
      { idempotencyKey: `google:${session.userId}` }
    )
    return json({ success: true, user: created.data })
  }

  if (request.method === "GET" && url.pathname === "/v1/identity/bootstrap") {
    const session = await readSession(request, env.APP_SESSION_SECRET)
    if (!session) return error("invalid_session", "Authentication is required.", 401)
    const current = await currentUserOrNull(client, session.userId)
    if (!current) {
      return json({ success: true, needsSetup: true, user: null })
    }
    if (current.sessionVersion !== session.sessionVersion) {
      return error("expired_session", "The session is no longer active.", 401)
    }
    return json({ success: true, needsSetup: false, user: current })
  }

  const authenticated = await authenticatedIdentity(request, env, client)
  if (authenticated instanceof Response) return authenticated
  const identity = client.identity(authenticated.session.userId)
  const social = client.social(defaultCommunityId)

  if (request.method === "GET" && url.pathname === "/v1/social/timeline") {
    const result = await social.getTimeline({
      viewerUserId: authenticated.session.userId,
      cursorCreatedAt: cursorTime(url.searchParams.get("cursorCreatedAt")),
      cursorPostId: nonEmptyString(url.searchParams.get("cursorPostId"), 128) || firstPageCursorId
    })
    return json({ success: true, posts: await enrichAuthors(client, result.data) })
  }

  if (request.method === "POST" && url.pathname === "/v1/social/posts") {
    const input = await body(request)
    const content = nonEmptyString(input?.content, 5000)
    const originalPostId = typeof input?.originalPostId === "string" ? input.originalPostId.slice(0, 128) : ""
    const quoteText = typeof input?.quoteText === "string" ? input.quoteText.slice(0, 5000) : ""
    if (!content) return error("invalid_post", "Post content is required.", 400)
    const key = idempotencyKey(request)
    const result = await social.createPost({
      postId: await stableEntityId("post", authenticated.session.userId, key),
      authorUserId: authenticated.session.userId,
      content,
      originalPostId,
      quoteText
    }, { idempotencyKey: key })
    return json({ success: true, post: result.data }, 201)
  }

  const postDetailMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)$/)
  if (request.method === "GET" && postDetailMatch) {
    const postId = decodeURIComponent(postDetailMatch[1])
    const result = await social.getPostDetail({
      postId,
      viewerUserId: authenticated.session.userId
    })
    return json({ success: true, items: await enrichAuthors(client, result.data) })
  }
  if (request.method === "DELETE" && postDetailMatch) {
    const postId = decodeURIComponent(postDetailMatch[1])
    const result = await social.deletePost({
      postId,
      authorUserId: authenticated.session.userId
    }, { idempotencyKey: idempotencyKey(request) })
    if (!result.data) {
      return error("delete_forbidden", "Post was not found or is not owned by this user.", 404)
    }
    return json({ success: true, post: result.data })
  }

  const postReportMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)\/report$/)
  if (request.method === "POST" && postReportMatch) {
    const input = await body(request)
    const reason = nonEmptyString(input?.reason, 500) || "inappropriate"
    const key = idempotencyKey(request)
    const result = await social.reportPost({
      reportId: await stableEntityId("report", authenticated.session.userId, key),
      postId: decodeURIComponent(postReportMatch[1]),
      reporterUserId: authenticated.session.userId,
      reason
    }, { idempotencyKey: key })
    if (!result.data) {
      return error("report_forbidden", "A post cannot be reported by its owner or does not exist.", 400)
    }
    return json({ success: true, report: result.data }, 201)
  }

  const postCommentMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)\/comments$/)
  if (request.method === "GET" && postCommentMatch) {
    const postId = decodeURIComponent(postCommentMatch[1])
    const snapshotParam = Number(url.searchParams.get("snapshotAt"))
    const snapshotAt = Number.isSafeInteger(snapshotParam) && snapshotParam > 0
      ? snapshotParam
      : Date.now()
    const cursorCreatedAt = cursorTime(url.searchParams.get("cursorCreatedAt"))
    const cursorCommentId =
      nonEmptyString(url.searchParams.get("cursorCommentId"), 128) ||
      firstPageCursorId
    let rows: Array<{
      commentId: string
      parentCommentId: string | null
      authorUserId: string
      content: string
      createdAt: number
      likesCount: number
      likedByViewer: boolean
    }>
    try {
      rows = (await social.listComments({
        postId,
        viewerUserId: authenticated.session.userId,
        snapshotAt,
        cursorCreatedAt,
        cursorCommentId
      })).data
    } catch (failure) {
      // Compatibility bridge while an already-approved runtime revision is
      // still rolling out. GetPostDetail exists on older runtimes.
      console.warn("list_comments_fallback", { postId })
      rows = (await social.getPostDetail({
        postId,
        viewerUserId: authenticated.session.userId
      })).data
        .filter((item) =>
          item.itemType === "comment" &&
          item.createdAt <= snapshotAt &&
          (
            item.createdAt < cursorCreatedAt ||
            (item.createdAt === cursorCreatedAt && item.itemId < cursorCommentId)
          )
        )
        .sort((left, right) =>
          right.createdAt - left.createdAt ||
          right.itemId.localeCompare(left.itemId)
        )
        .map((item) => ({
          commentId: item.itemId,
          parentCommentId: item.parentCommentId,
          authorUserId: item.authorUserId,
          content: item.content,
          createdAt: item.createdAt,
          likesCount: item.likesCount,
          likedByViewer: item.likedByViewer
        }))
    }
    const page = rows.slice(0, 20)
    const comments = await enrichAuthors(client, page)
    const last = page.at(-1)
    return json({
      success: true,
      comments,
      snapshotAt,
      hasMore: rows.length > 20,
      nextCursorCreatedAt: last?.createdAt ?? null,
      nextCursorCommentId: last?.commentId ?? null
    })
  }
  if (request.method === "POST" && postCommentMatch) {
    const input = await body(request)
    const content = nonEmptyString(input?.content, 3000)
    const parentCommentId = typeof input?.parentCommentId === "string" ? input.parentCommentId.slice(0, 128) : ""
    if (!content) return error("invalid_comment", "Comment content is required.", 400)
    const key = idempotencyKey(request)
    const result = await social.createComment({
      commentId: await stableEntityId("comment", authenticated.session.userId, key),
      postId: decodeURIComponent(postCommentMatch[1]),
      parentCommentId,
      authorUserId: authenticated.session.userId,
      content
    }, { idempotencyKey: key })
    return json({ success: true, comment: result.data }, 201)
  }

  const newCommentsMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)\/comments\/new$/)
  if (request.method === "GET" && newCommentsMatch) {
    const postId = decodeURIComponent(newCommentsMatch[1])
    const createdAt = Number(url.searchParams.get("cursorCreatedAt"))
    const cursorCreatedAt =
      Number.isSafeInteger(createdAt) && createdAt >= 0 ? createdAt : Date.now()
    const cursorCommentId =
      nonEmptyString(url.searchParams.get("cursorCommentId"), 128) || ""
    let comments
    try {
      comments = (await social.listNewComments({
        postId,
        viewerUserId: authenticated.session.userId,
        cursorCreatedAt,
        cursorCommentId
      })).data
    } catch (failure) {
      console.warn("list_new_comments_fallback", { postId })
      comments = (await social.getPostDetail({
        postId,
        viewerUserId: authenticated.session.userId
      })).data
        .filter((item) =>
          item.itemType === "comment" &&
          (
            item.createdAt > cursorCreatedAt ||
            (item.createdAt === cursorCreatedAt && item.itemId > cursorCommentId)
          )
        )
        .sort((left, right) =>
          left.createdAt - right.createdAt ||
          left.itemId.localeCompare(right.itemId)
        )
        .slice(0, 50)
        .map((item) => ({
          commentId: item.itemId,
          parentCommentId: item.parentCommentId,
          authorUserId: item.authorUserId,
          content: item.content,
          createdAt: item.createdAt,
          likesCount: item.likesCount,
          likedByViewer: item.likedByViewer
        }))
    }
    return json({
      success: true,
      comments: await enrichAuthors(client, comments)
    })
  }

  const postLikeMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)\/like$/)
  if (request.method === "PUT" && postLikeMatch) {
    const input = await body(request)
    if (typeof input?.liked !== "boolean") return error("invalid_like", "liked must be a boolean.", 400)
    const result = await social.setPostLike({
      postId: decodeURIComponent(postLikeMatch[1]),
      userId: authenticated.session.userId,
      liked: input.liked ? 1 : 0
    }, { idempotencyKey: idempotencyKey(request) })
    return json({ success: true, like: result.data })
  }

  const commentLikeMatch = url.pathname.match(/^\/v1\/social\/comments\/([^/]+)\/like$/)
  if (request.method === "PUT" && commentLikeMatch) {
    const input = await body(request)
    if (typeof input?.liked !== "boolean") return error("invalid_like", "liked must be a boolean.", 400)
    const result = await social.setCommentLike({
      commentId: decodeURIComponent(commentLikeMatch[1]),
      userId: authenticated.session.userId,
      liked: input.liked ? 1 : 0
    }, { idempotencyKey: idempotencyKey(request) })
    return json({ success: true, like: result.data })
  }

  const repostMatch = url.pathname.match(/^\/v1\/social\/posts\/([^/]+)\/repost$/)
  if (request.method === "PUT" && repostMatch) {
    const input = await body(request)
    if (typeof input?.reposted !== "boolean") return error("invalid_repost", "reposted must be a boolean.", 400)
    const result = await social.repost({
      postId: decodeURIComponent(repostMatch[1]),
      userId: authenticated.session.userId,
      reposted: input.reposted ? 1 : 0
    }, { idempotencyKey: idempotencyKey(request) })
    return json({ success: true, repost: result.data })
  }

  const repostersMatch = url.pathname.match(
    /^\/v1\/social\/posts\/([^/]+)\/reposters$/
  )
  if (request.method === "GET" && repostersMatch) {
    const postId = decodeURIComponent(repostersMatch[1])
    const detail = await social.getPostDetail({
      postId,
      viewerUserId: authenticated.session.userId
    })
    const post = detail.data.find((item) => item.itemType === "post")
    if (!post) return error("post_not_found", "Post was not found.", 404)
    if (post.authorUserId !== authenticated.session.userId) {
      return error(
        "reposters_forbidden",
        "Only the post author can view its reposters.",
        403
      )
    }
    const result = await social.getPostReposters({
      postId,
      cursorUpdatedAt: cursorTime(url.searchParams.get("cursorUpdatedAt")),
      cursorUserId:
        nonEmptyString(url.searchParams.get("cursorUserId"), 128) ||
        firstPageCursorId
    })
    const users = await Promise.all(
      result.data.map(async (row) => ({
        ...row,
        user: await publicUser(client, row.userId)
      }))
    )
    return json({ success: true, users })
  }

  const followMatch = url.pathname.match(/^\/v1\/social\/users\/([^/]+)\/follow$/)
  if (request.method === "PUT" && followMatch) {
    const followingUserId = decodeURIComponent(followMatch[1])
    if (followingUserId === authenticated.session.userId) {
      return error("invalid_follow", "A user cannot follow themselves.", 400)
    }
    const input = await body(request)
    if (typeof input?.following !== "boolean") return error("invalid_follow", "following must be a boolean.", 400)
    const key = idempotencyKey(request)
    const result = input.following
      ? await social.followUser({
          followerUserId: authenticated.session.userId,
          followingUserId
        }, { idempotencyKey: key })
      : await social.unfollowUser({
          followerUserId: authenticated.session.userId,
          followingUserId
        }, { idempotencyKey: key })
    return json({ success: true, follow: result.data })
  }

  const removeFollowerMatch = url.pathname.match(/^\/v1\/social\/followers\/([^/]+)$/)
  if (request.method === "DELETE" && removeFollowerMatch) {
    const result = await social.removeFollower({
      ownerUserId: authenticated.session.userId,
      followerUserId: decodeURIComponent(removeFollowerMatch[1])
    }, { idempotencyKey: idempotencyKey(request) })
    return json({ success: true, follow: result.data })
  }

  const profilePostsMatch = url.pathname.match(/^\/v1\/social\/users\/([^/]+)\/posts$/)
  if (request.method === "GET" && profilePostsMatch) {
    const result = await social.getProfilePosts({
      profileUserId: decodeURIComponent(profilePostsMatch[1]),
      viewerUserId: authenticated.session.userId,
      cursorCreatedAt: cursorTime(url.searchParams.get("cursorCreatedAt")),
      cursorPostId: nonEmptyString(url.searchParams.get("cursorPostId"), 128) || firstPageCursorId
    })
    return json({ success: true, posts: await enrichAuthors(client, result.data) })
  }

  const connectionsMatch = url.pathname.match(/^\/v1\/social\/users\/([^/]+)\/(followers|following)$/)
  if (request.method === "GET" && connectionsMatch) {
    const input = {
      userId: decodeURIComponent(connectionsMatch[1]),
      cursorUpdatedAt: cursorTime(url.searchParams.get("cursorUpdatedAt")),
      cursorUserId: nonEmptyString(url.searchParams.get("cursorUserId"), 128) || firstPageCursorId
    }
    const result = connectionsMatch[2] === "followers"
      ? await social.getFollowers(input)
      : await social.getFollowing(input)
    const users = await Promise.all(
      result.data.map(async (row) => ({
        ...row,
        user: await publicUser(client, row.userId)
      }))
    )
    return json({ success: true, users })
  }

  if (request.method === "GET" && url.pathname === "/v1/social/ranks") {
    const result = await social.getTopRanks({})
    return json({ success: true, ranks: result.data })
  }

  if (request.method === "GET" && url.pathname === "/v1/identity/me") {
    return json({ success: true, user: authenticated.current })
  }

  if (request.method === "PUT" && url.pathname === "/v1/identity/profile") {
    const input = await body(request)
    const username = nonEmptyString(input?.username, 32)
    const avatarCharacter = nonEmptyString(input?.avatarCharacter, 64)
    const avatarFrame = typeof input?.avatarFrame === "string" ? input.avatarFrame.slice(0, 64) : ""
    const avatarBorder = typeof input?.avatarBorder === "string" ? input.avatarBorder.slice(0, 64) : ""
    const avatarBackgroundHex = nonEmptyString(input?.avatarBackgroundHex, 16)
    if (!username || !avatarCharacter || !avatarBackgroundHex || !/^#[0-9A-Fa-f]{6}$/.test(avatarBackgroundHex)) {
      return error("invalid_profile", "Profile fields are invalid.", 400)
    }
    const updated = await identity.updateIdentityProfile({
      username,
      avatarCharacter,
      avatarFrame,
      avatarBorder,
      avatarBackgroundHex
    }, { idempotencyKey: request.headers.get("idempotency-key") || crypto.randomUUID() })
    return json({ success: true, user: updated.data })
  }

  if (request.method === "POST" && url.pathname === "/v1/identity/spin") {
    const result = await identity.claimNewUserSpin({}, {
      idempotencyKey: request.headers.get("idempotency-key") || `spin:${authenticated.session.userId}`
    })
    if (!result.data) return error("spin_already_claimed", "The onboarding spin was already claimed.", 409)
    return json({ success: true, reward: result.data })
  }

  if (request.method === "POST" && url.pathname === "/v1/identity/onboarding/complete") {
    const result = await identity.completeOnboarding({}, {
      idempotencyKey: `onboarding:${authenticated.session.userId}`
    })
    return json({ success: true, user: result.data })
  }

  if (request.method === "POST" && url.pathname === "/v1/identity/logout") {
    await identity.revokeSessions({}, {
      idempotencyKey: request.headers.get("idempotency-key") || crypto.randomUUID()
    })
    return json({ success: true })
  }

  return error("not_found", "Route not found.", 404)
}

export default {
  async fetch(request: Request, env: Env): Promise<Response> {
    try {
      return await handle(request, env)
    } catch (cause) {
      const failure = cause instanceof Error
        ? { name: cause.name, message: cause.message, stack: cause.stack }
        : { name: "UnknownError", message: String(cause) }
      console.error("identity_proxy_request_failed", {
        method: request.method,
        pathname: new URL(request.url).pathname,
        failure
      })
      return error("internal_error", "The request could not be completed.", 500)
    }
  }
} satisfies ExportedHandler<Env>
