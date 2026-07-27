package studio.starter.android

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import studio.shared.domain.social.SocialComment
import studio.shared.domain.social.SocialCommentPage
import studio.shared.domain.social.SocialPost
import studio.shared.domain.social.SocialPublicUser
import studio.shared.domain.social.SocialRepository

private const val SOCIAL_PROXY_URL =
    "https://sebelah-v1-identity-proxy-dev.ajicayo16.workers.dev"

class AndroidSocialRepository(context: Context) : SocialRepository {
    private val preferences =
        context.getSharedPreferences("sebelah_identity", Context.MODE_PRIVATE)

    override suspend fun getTimeline(): List<SocialPost> =
        request("GET", "/v1/social/timeline")
            .optJSONArray("posts")
            .orEmptyObjects()
            .map(::postFromJson)

    override suspend fun createPost(content: String): SocialPost {
        return createPostRequest(content = content)
    }

    override suspend fun createQuotePost(
        originalPostId: String,
        quoteText: String
    ): SocialPost = createPostRequest(
        content = quoteText,
        originalPostId = originalPostId,
        quoteText = quoteText
    )

    private suspend fun createPostRequest(
        content: String,
        originalPostId: String = "",
        quoteText: String = ""
    ): SocialPost {
        val response = request(
            method = "POST",
            path = "/v1/social/posts",
            payload = JSONObject()
                .put("content", content)
                .put("originalPostId", originalPostId)
                .put("quoteText", quoteText),
            idempotencyKey = "post:${System.currentTimeMillis()}"
        )
        val created = response.getJSONObject("post")
        return SocialPost(
            id = created.getString("postId"),
            authorUserId = created.getString("authorUserId"),
            content = created.getString("content"),
            likesCount = 0,
            commentsCount = 0,
            repostsCount = 0,
            createdAt = System.currentTimeMillis() / 1000,
            likedByMe = false,
            repostedByMe = false,
            originalPostId = originalPostId.ifBlank { null },
            quoteText = quoteText.ifBlank { null }
        )
    }

    override suspend fun setPostLike(postId: String, liked: Boolean) {
        request(
            method = "PUT",
            path = "/v1/social/posts/${encodePath(postId)}/like",
            payload = JSONObject().put("liked", liked),
            idempotencyKey = "post-like:$postId:$liked:${System.currentTimeMillis()}"
        )
    }

    override suspend fun setPostRepost(postId: String, reposted: Boolean) {
        request(
            method = "PUT",
            path = "/v1/social/posts/${encodePath(postId)}/repost",
            payload = JSONObject().put("reposted", reposted),
            idempotencyKey = "post-repost:$postId:$reposted:${System.currentTimeMillis()}"
        )
    }

    override suspend fun getPostReposters(postId: String): List<SocialPublicUser> =
        request("GET", "/v1/social/posts/${encodePath(postId)}/reposters")
            .optJSONArray("users")
            .orEmptyObjects()
            .mapNotNull { row ->
                row.optJSONObject("user")?.let(::publicUserFromJson)
            }

    override suspend fun getProfilePosts(userId: String): List<SocialPost> =
        request("GET", "/v1/social/users/${encodePath(userId)}/posts")
            .optJSONArray("posts")
            .orEmptyObjects()
            .map(::postFromJson)

    override suspend fun getFollowers(userId: String): List<SocialPublicUser> =
        getConnections(userId, "followers")

    override suspend fun getFollowing(userId: String): List<SocialPublicUser> =
        getConnections(userId, "following")

    private suspend fun getConnections(userId: String, type: String): List<SocialPublicUser> =
        request("GET", "/v1/social/users/${encodePath(userId)}/$type")
            .optJSONArray("users")
            .orEmptyObjects()
            .mapNotNull { it.optJSONObject("user")?.let(::publicUserFromJson) }

    override suspend fun setFollowing(userId: String, following: Boolean) {
        request(
            method = "PUT",
            path = "/v1/social/users/${encodePath(userId)}/follow",
            payload = JSONObject().put("following", following),
            idempotencyKey = "follow:$userId:$following:${System.currentTimeMillis()}"
        )
    }

    override suspend fun removeFollower(userId: String) {
        request(
            method = "DELETE",
            path = "/v1/social/followers/${encodePath(userId)}",
            idempotencyKey = "remove-follower:$userId:${System.currentTimeMillis()}"
        )
    }

    override suspend fun deletePost(postId: String) {
        request(
            method = "DELETE",
            path = "/v1/social/posts/${encodePath(postId)}",
            idempotencyKey = "post-delete:$postId:${System.currentTimeMillis()}"
        )
    }

    override suspend fun reportPost(postId: String, reason: String) {
        request(
            method = "POST",
            path = "/v1/social/posts/${encodePath(postId)}/report",
            payload = JSONObject().put("reason", reason),
            idempotencyKey = "post-report:$postId:${System.currentTimeMillis()}"
        )
    }

    private fun postFromJson(value: JSONObject): SocialPost = SocialPost(
        id = value.getString("postId"),
        authorUserId = value.getString("authorUserId"),
        content = value.getString("content"),
        likesCount = value.optInt("likesCount"),
        commentsCount = value.optInt("commentsCount"),
        repostsCount = value.optInt("repostsCount"),
        createdAt = value.optLong("createdAt"),
        likedByMe = value.optBoolean("likedByViewer"),
        repostedByMe = value.optBoolean("repostedByViewer"),
        originalPostId = value.nullableString("originalPostId"),
        quoteText = value.nullableString("quoteText"),
        author = value.optJSONObject("author")?.let(::publicUserFromJson)
    )

    override suspend fun getComments(postId: String): List<SocialComment> =
        request("GET", "/v1/social/posts/${encodePath(postId)}")
            .optJSONArray("items")
            .orEmptyObjects()
            .filter { it.optString("itemType") == "comment" }
            .map { commentFromJson(it, postId, "itemId") }

    override suspend fun getCommentsPage(
        postId: String,
        snapshotAt: Long?,
        cursorCreatedAt: Long?,
        cursorCommentId: String?
    ): SocialCommentPage {
        val query = buildList {
            snapshotAt?.let { add("snapshotAt=$it") }
            cursorCreatedAt?.let { add("cursorCreatedAt=$it") }
            cursorCommentId?.let { add("cursorCommentId=${encodePath(it)}") }
        }.joinToString("&")
        val response = request(
            "GET",
            "/v1/social/posts/${encodePath(postId)}/comments" +
                if (query.isBlank()) "" else "?$query"
        )
        return SocialCommentPage(
            comments = response.optJSONArray("comments")
                .orEmptyObjects()
                .map { commentFromJson(it, postId, "commentId") },
            snapshotAt = response.getLong("snapshotAt"),
            hasMore = response.optBoolean("hasMore"),
            nextCursorCreatedAt =
                if (response.isNull("nextCursorCreatedAt")) null
                else response.getLong("nextCursorCreatedAt"),
            nextCursorCommentId = response.nullableString("nextCursorCommentId")
        )
    }

    override suspend fun getNewComments(
        postId: String,
        cursorCreatedAt: Long,
        cursorCommentId: String
    ): List<SocialComment> =
        request(
            "GET",
            "/v1/social/posts/${encodePath(postId)}/comments/new" +
                "?cursorCreatedAt=$cursorCreatedAt&cursorCommentId=${encodePath(cursorCommentId)}"
        )
            .optJSONArray("comments")
            .orEmptyObjects()
            .map { commentFromJson(it, postId, "commentId") }

    private fun commentFromJson(
        value: JSONObject,
        postId: String,
        idKey: String
    ): SocialComment = SocialComment(
        id = value.getString(idKey),
        postId = postId,
        parentCommentId = value.nullableString("parentCommentId"),
        authorUserId = value.getString("authorUserId"),
        content = value.getString("content"),
        createdAt = value.optLong("createdAt"),
        likesCount = value.optInt("likesCount"),
        likedByMe = value.optBoolean("likedByViewer"),
        author = value.optJSONObject("author")?.let(::publicUserFromJson)
    )

    override suspend fun createComment(
        postId: String,
        parentCommentId: String?,
        content: String
    ): SocialComment {
        val response = request(
            method = "POST",
            path = "/v1/social/posts/${encodePath(postId)}/comments",
            payload = JSONObject()
                .put("content", content)
                .put("parentCommentId", parentCommentId ?: ""),
            idempotencyKey = "comment:$postId:${System.currentTimeMillis()}"
        )
        val created = response.getJSONObject("comment")
        return SocialComment(
            id = created.getString("commentId"),
            postId = created.getString("postId"),
            parentCommentId = created.nullableString("parentCommentId"),
            authorUserId = created.getString("authorUserId"),
            content = created.getString("content"),
            createdAt = System.currentTimeMillis(),
            likesCount = 0,
            likedByMe = false
        )
    }

    override suspend fun setCommentLike(commentId: String, liked: Boolean) {
        request(
            method = "PUT",
            path = "/v1/social/comments/${encodePath(commentId)}/like",
            payload = JSONObject().put("liked", liked),
            idempotencyKey = "comment-like:$commentId:$liked:${System.currentTimeMillis()}"
        )
    }

    private fun publicUserFromJson(value: JSONObject): SocialPublicUser = SocialPublicUser(
        id = value.getString("id"),
        username = value.getString("username"),
        avatarCharacter = value.getString("avatarCharacter"),
        avatarBackgroundHex = value.optString("avatarBackgroundHex", "#6366F1"),
        avatarFrame = value.nullableString("avatarFrame"),
        avatarBorder = value.nullableString("avatarBorder"),
        points = value.optInt("points"),
        charm = value.optInt("charm")
    )

    private suspend fun request(
        method: String,
        path: String,
        payload: JSONObject? = null,
        idempotencyKey: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {
        val token = preferences.getString("session_token", null)
            ?: error("Social session is not available.")
        val connection = URL("$SOCIAL_PROXY_URL$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("accept", "application/json")
            connection.setRequestProperty("authorization", "Bearer $token")
            if (idempotencyKey != null) {
                connection.setRequestProperty("idempotency-key", idempotencyKey)
            }
            if (payload != null) {
                connection.doOutput = true
                connection.setRequestProperty("content-type", "application/json")
                connection.outputStream.bufferedWriter().use { it.write(payload.toString()) }
            }
            val status = connection.responseCode
            val stream = if (status in 200..299) connection.inputStream else connection.errorStream
            val response = stream?.bufferedReader()?.use { it.readText() }.orEmpty()
            if (status !in 200..299) {
                val message = runCatching {
                    JSONObject(response).optJSONObject("error")?.optString("message")
                }.getOrNull().takeIf { !it.isNullOrBlank() }
                throw IllegalStateException(message ?: "Social request failed with HTTP $status.")
            }
            JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun encodePath(value: String): String =
        java.net.URLEncoder.encode(value, Charsets.UTF_8.name())

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) null else optString(key).takeIf { it.isNotBlank() && it != "null" }

    private fun JSONArray?.orEmptyObjects(): List<JSONObject> =
        if (this == null) emptyList() else List(length()) { getJSONObject(it) }
}
