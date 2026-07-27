package studio.starter.android

import android.content.Context
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import studio.shared.domain.identity.IdentityRepository
import studio.shared.domain.identity.IdentityRestoreResult
import studio.shared.domain.identity.IdentitySession
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.User

private const val IDENTITY_PROXY_URL =
    "https://sebelah-v1-identity-proxy-dev.ajicayo16.workers.dev"

class AndroidIdentityRepository(
    context: Context,
    private val googleIdentityProvider: GoogleIdentityProvider
) : IdentityRepository {
    private val preferences = context.getSharedPreferences("sebelah_identity", Context.MODE_PRIVATE)

    override suspend fun restoreSession(): IdentityRestoreResult {
        if (sessionToken() == null) return IdentityRestoreResult.NoSession
        return try {
            val response = request("GET", "/v1/identity/bootstrap")
            if (response.optBoolean("needsSetup", false)) {
                IdentityRestoreResult.NeedsSetup
            } else {
                IdentityRestoreResult.Active(
                    sessionFromUser(response.getJSONObject("user"))
                )
            }
        } catch (error: IdentityHttpException) {
            if (error.status == 401) {
                preferences.edit().remove("session_token").commit()
                IdentityRestoreResult.NoSession
            } else {
                throw error
            }
        }
    }

    override suspend fun signInWithGoogle(idToken: String): IdentitySession? {
        val response = request(
            method = "POST",
            path = "/v1/auth/google",
            payload = JSONObject().put("idToken", idToken),
            authenticated = false
        )
        preferences.edit().putString("session_token", response.getString("token")).apply()
        return if (response.optBoolean("needsSetup", true)) {
            null
        } else {
            sessionFromUser(response.getJSONObject("user"))
        }
    }

    override suspend fun getCurrentUser(userId: String): IdentitySession? {
        return when (val restored = restoreSession()) {
            is IdentityRestoreResult.Active -> restored.session
            IdentityRestoreResult.NeedsSetup,
            IdentityRestoreResult.NoSession -> null
        }
    }

    override suspend fun createProfile(
        userId: String,
        anonId: String,
        username: String,
        avatarSpec: AvatarSpec
    ): IdentitySession {
        request(
            method = "POST",
            path = "/v1/identity/setup",
            payload = JSONObject()
                .put("username", username)
                .put("avatarCharacter", avatarSpec.character)
                .put("avatarBackgroundHex", avatarSpec.backgroundHex)
        )
        return requireNotNull(getCurrentUser(userId))
    }

    override suspend fun bindGoogleIdentity(
        userId: String,
        verifiedGoogleSubject: String
    ): IdentitySession = requireNotNull(getCurrentUser(userId))

    override suspend fun updateProfile(user: User): IdentitySession {
        request(
            method = "PUT",
            path = "/v1/identity/profile",
            payload = JSONObject()
                .put("username", user.username)
                .put("avatarCharacter", user.avatarSpec.character)
                .put("avatarFrame", user.avatarSpec.frame ?: "")
                .put("avatarBorder", user.avatarSpec.border ?: "")
                .put("avatarBackgroundHex", user.avatarSpec.backgroundHex)
        )
        return requireNotNull(getCurrentUser(user.id))
    }

    override suspend fun completeOnboarding(userId: String): IdentitySession {
        request("POST", "/v1/identity/onboarding/complete", JSONObject())
        return requireNotNull(getCurrentUser(userId))
    }

    override suspend fun claimNewUserSpin(userId: String): IdentitySession {
        return try {
            request("POST", "/v1/identity/spin", JSONObject())
            requireNotNull(getCurrentUser(userId))
        } catch (error: IdentityHttpException) {
            if (error.status != 409) throw error
            val current = requireNotNull(getCurrentUser(userId))
            check(current.spinClaimed) { error.message.orEmpty() }
            current
        }
    }

    override suspend fun revokeSessions(userId: String) {
        val token = sessionToken()
        preferences.edit().remove("session_token").commit()
        runCatching { googleIdentityProvider.clearState() }
        if (token != null) {
            runCatching {
                request(
                    method = "POST",
                    path = "/v1/identity/logout",
                    payload = JSONObject(),
                    authenticated = false,
                    authorizationToken = token
                )
            }
        }
    }

    private fun sessionFromUser(value: JSONObject): IdentitySession {
        val defaultAvatar = AvatarSpec()
        val user = User(
            id = value.getString("userId"),
            anonId = value.getString("anonId"),
            googleId = value.nullableString("googleSubject"),
            username = value.getString("username"),
            avatarSpec = AvatarSpec(
                character = value.nullableString("avatarCharacter")
                    ?: defaultAvatar.character,
                frame = value.nullableString("avatarFrame"),
                border = value.nullableString("avatarBorder"),
                backgroundHex = value.nullableString("avatarBackgroundHex")
                    ?.takeIf(::isValidHexColor)
                    ?: defaultAvatar.backgroundHex
            ),
            points = value.getInt("points"),
            charm = value.getInt("charm"),
            coins = value.getInt("coins")
        )
        return IdentitySession(
            user = user,
            onboardingCompleted = value.getBoolean("onboardingCompleted"),
            spinClaimed = value.getBoolean("spinClaimed"),
            lastSpinReward = if (value.isNull("lastSpinReward")) null else value.getInt("lastSpinReward"),
            sessionVersion = value.getInt("sessionVersion")
        )
    }

    private fun JSONObject.nullableString(key: String): String? =
        if (isNull(key)) {
            null
        } else {
            optString(key)
                .trim()
                .takeIf { it.isNotEmpty() && !it.equals("null", ignoreCase = true) }
        }

    private fun isValidHexColor(value: String): Boolean {
        val cleanHex = value.removePrefix("#")
        return cleanHex.length == 6 && cleanHex.all {
            it in '0'..'9' || it in 'a'..'f' || it in 'A'..'F'
        }
    }

    private suspend fun request(
        method: String,
        path: String,
        payload: JSONObject? = null,
        authenticated: Boolean = true,
        authorizationToken: String? = null
    ): JSONObject = withContext(Dispatchers.IO) {
        val connection = URL("$IDENTITY_PROXY_URL$path").openConnection() as HttpURLConnection
        try {
            connection.requestMethod = method
            connection.connectTimeout = 15_000
            connection.readTimeout = 15_000
            connection.setRequestProperty("accept", "application/json")
            if (authenticated || authorizationToken != null) {
                val token = authorizationToken
                    ?: sessionToken()
                    ?: error("Identity session is not available.")
                connection.setRequestProperty("authorization", "Bearer $token")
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
                val serverMessage = runCatching {
                    JSONObject(response)
                        .optJSONObject("error")
                        ?.optString("message")
                        ?.takeIf { it.isNotBlank() }
                }.getOrNull()
                throw IdentityHttpException(
                    status = status,
                    message = serverMessage ?: "Identity request failed with HTTP $status."
                )
            }
            JSONObject(response)
        } finally {
            connection.disconnect()
        }
    }

    private fun sessionToken(): String? = preferences.getString("session_token", null)
}

private class IdentityHttpException(
    val status: Int,
    message: String
) : IllegalStateException(message)
