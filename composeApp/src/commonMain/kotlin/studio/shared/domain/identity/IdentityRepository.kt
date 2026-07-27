package studio.shared.domain.identity

import kotlin.random.Random
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.User

data class IdentitySession(
    val user: User,
    val onboardingCompleted: Boolean,
    val spinClaimed: Boolean,
    val lastSpinReward: Int?,
    val sessionVersion: Int
)

sealed interface IdentityRestoreResult {
    data object NoSession : IdentityRestoreResult
    data object NeedsSetup : IdentityRestoreResult
    data class Active(val session: IdentitySession) : IdentityRestoreResult
}

interface IdentityRepository {
    suspend fun restoreSession(): IdentityRestoreResult

    suspend fun signInWithGoogle(idToken: String): IdentitySession?

    suspend fun getCurrentUser(userId: String): IdentitySession?

    suspend fun createProfile(
        userId: String,
        anonId: String,
        username: String,
        avatarSpec: AvatarSpec
    ): IdentitySession

    suspend fun bindGoogleIdentity(userId: String, verifiedGoogleSubject: String): IdentitySession

    suspend fun updateProfile(user: User): IdentitySession

    suspend fun completeOnboarding(userId: String): IdentitySession

    suspend fun claimNewUserSpin(userId: String): IdentitySession

    suspend fun revokeSessions(userId: String)
}

/**
 * Preview/debug implementation. Production builds should inject a repository
 * backed by the application's trusted server, never a Lacify runtime token.
 */
class InMemoryIdentityRepository : IdentityRepository {
    private val sessions = mutableMapOf<String, IdentitySession>()
    private var sessionAvailable = false

    override suspend fun restoreSession(): IdentityRestoreResult =
        sessions.values.firstOrNull().takeIf { sessionAvailable }
            ?.let(IdentityRestoreResult::Active)
            ?: IdentityRestoreResult.NoSession

    override suspend fun signInWithGoogle(idToken: String): IdentitySession? =
        sessions.values.firstOrNull()?.also { sessionAvailable = true }

    override suspend fun getCurrentUser(userId: String): IdentitySession? =
        sessions[userId].takeIf { sessionAvailable }

    override suspend fun createProfile(
        userId: String,
        anonId: String,
        username: String,
        avatarSpec: AvatarSpec
    ): IdentitySession {
        sessions[userId]?.let { return it }
        return IdentitySession(
            user = User(
                id = userId,
                anonId = anonId,
                username = username,
                avatarSpec = avatarSpec
            ),
            onboardingCompleted = false,
            spinClaimed = false,
            lastSpinReward = null,
            sessionVersion = 1
        ).also {
            sessions[userId] = it
            sessionAvailable = true
        }
    }

    override suspend fun bindGoogleIdentity(
        userId: String,
        verifiedGoogleSubject: String
    ): IdentitySession = requireSession(userId).let { current ->
        current.copy(
            user = current.user.copy(googleId = verifiedGoogleSubject)
        ).also { sessions[userId] = it }
    }

    override suspend fun updateProfile(user: User): IdentitySession =
        requireSession(user.id).copy(user = user).also { sessions[user.id] = it }

    override suspend fun completeOnboarding(userId: String): IdentitySession =
        requireSession(userId).copy(onboardingCompleted = true).also { sessions[userId] = it }

    override suspend fun claimNewUserSpin(userId: String): IdentitySession {
        val current = requireSession(userId)
        if (current.spinClaimed) return current
        val reward = listOf(0, 0, 0, 0, 2, 2, 2, 3, 3, 5).random(Random.Default)
        return current.copy(
            user = current.user.copy(coins = current.user.coins + reward),
            spinClaimed = true,
            lastSpinReward = reward
        ).also { sessions[userId] = it }
    }

    override suspend fun revokeSessions(userId: String) {
        val current = sessions[userId] ?: return
        sessions[userId] = current.copy(sessionVersion = current.sessionVersion + 1)
        sessionAvailable = false
    }

    private fun requireSession(userId: String): IdentitySession =
        checkNotNull(sessions[userId]) { "Identity profile does not exist." }
}

/**
 * Transport implemented by a trusted application backend. Its server-side
 * implementation may use generated/lacify/server.ts with scoped credentials.
 */
interface IdentityRuntimeTransport : IdentityRepository

class LacifyIdentityRepository(
    private val transport: IdentityRuntimeTransport
) : IdentityRepository by transport
