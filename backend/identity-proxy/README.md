# Sebelah Identity Proxy

Trusted Cloudflare Worker between the mobile application and Lacify Identity.
The mobile application must never receive `LACIFY_RUNTIME_TOKEN`.

## Required secrets

- `LACIFY_RUNTIME_TOKEN`
- `APP_SESSION_SECRET` (at least 32 random bytes)
- `GOOGLE_CLIENT_ID`

The public `LACIFY_RUNTIME_URL` is configured in `wrangler.jsonc`.

Google OAuth configuration:

- Web client ID is installed as the Worker's `GOOGLE_CLIENT_ID` secret and is
  used as the ID-token audience.
- Android client ID
  `569654843049-9hgpgsmi0hp11ppnffmiqlrcfctb2mkl.apps.googleusercontent.com`
  remains associated with the Android package/signing certificate in Google
  Cloud; Credential Manager requests the Web client ID as its server audience.

## Endpoints

- `GET /health`
- `POST /v1/auth/google`
- `POST /v1/identity/setup`
- `GET /v1/identity/bootstrap`
- `GET /v1/identity/me`
- `PUT /v1/identity/profile`
- `POST /v1/identity/spin`
- `POST /v1/identity/onboarding/complete`
- `POST /v1/identity/logout`
- `GET /v1/social/timeline`
- `POST /v1/social/posts`
- `GET /v1/social/posts/:postId`
- `POST /v1/social/posts/:postId/comments`
- `GET /v1/social/posts/:postId/comments`
- `GET /v1/social/posts/:postId/comments/new`
- `PUT /v1/social/posts/:postId/like`
- `PUT /v1/social/comments/:commentId/like`
- `PUT /v1/social/posts/:postId/repost`
- `GET /v1/social/posts/:postId/reposters`
- `DELETE /v1/social/posts/:postId`
- `POST /v1/social/posts/:postId/report`
- `PUT /v1/social/users/:userId/follow`
- `DELETE /v1/social/followers/:userId`
- `GET /v1/social/users/:userId/posts`
- `GET /v1/social/users/:userId/followers`
- `GET /v1/social/users/:userId/following`
- `GET /v1/social/ranks`

All Identity endpoints except setup and every Social endpoint require a valid
application session and an existing runtime profile. Social mutations derive
the acting user from that session; caller-provided actor IDs are never trusted.
Setup accepts the short-lived session returned after Google verification.
