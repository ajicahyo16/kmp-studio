package studio.shared.domain.model

enum class CompetitiveTier(
    val title: String,
    val minScore: Int,
    val iconEmoji: String? = null
) {
    Architect("Architect", Int.MAX_VALUE, "⚡"),
    Villager("Villager", 0),
    Seer("Seer", 500),
    Spectre("Spectre", 2_000),
    Wolf("Wolf", 10_000, "🐺"),
    Oracle("Oracle", 50_000, "⚡"),
    Elder("Elder", 200_000, "👁️");

    companion object {
        fun fromScore(score: Int): CompetitiveTier {
            if (score == Int.MAX_VALUE) return Architect
            if (score >= 200_000) return Elder
            if (score >= 50_000) return Oracle
            if (score >= 10_000) return Wolf
            if (score >= 2_000) return Spectre
            if (score >= 500) return Seer
            return Villager
        }
    }
}

data class AvatarSpec(
    val character: String = "vntenzjo",
    val frame: String? = null,
    val border: String? = null,
    val backgroundHex: String = "#6366F1"
) {
    fun toDicebearUrl(): String {
        val cleanHex = backgroundHex.removePrefix("#")
        return "https://api.dicebear.com/10.x/notionists/svg?seed=$character&backgroundColor=$cleanHex"
    }
}

data class User(
    val id: String,
    val anonId: String,
    val googleId: String? = null,
    val username: String,
    val avatarSpec: AvatarSpec = AvatarSpec(),
    val points: Int = 0,
    val charm: Int = 0,
    val coins: Int = 0,
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val customBackgroundMediaUrl: String? = null
) {
    val tier: CompetitiveTier
        get() = CompetitiveTier.fromScore(points)
}
