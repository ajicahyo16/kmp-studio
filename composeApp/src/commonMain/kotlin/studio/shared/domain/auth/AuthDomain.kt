package studio.shared.domain.auth

data class AuthUser(
    val googleIdToken: String,
    val email: String? = null,
    val displayName: String? = null
)

interface GoogleAuthManager {
    suspend fun signInWithGoogle(): Result<AuthUser>
    suspend fun signOut()
}

object LacifyAnonymizer {
    /**
     * Maps a Google Identity to an anonymous internal User ID.
     * Prevents real identity leakage to other users or room sockets.
     */
    fun createAnonUserId(googleId: String): String {
        val hash = googleId.hashCode().toUInt().toString(16)
        return "user_anon_$hash"
    }

    /**
     * Default avatar seeds for initial registration selection.
     */
    val DEFAULT_AVATAR_SEEDS = listOf(
        "vntenzjo",
        "alexander",
        "felix"
    )

    /**
     * Default color options for avatar background.
     */
    val DEFAULT_AVATAR_COLORS = listOf(
        "#6366F1", // Indigo
        "#EC4899", // Pink
        "#8B5CF6", // Purple
        "#10B981", // Emerald
        "#F59E0B", // Amber
        "#3B82F6"  // Blue
    )
}
