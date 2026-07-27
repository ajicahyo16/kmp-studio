package studio.previewdata

import studio.registry.StudioState
import studio.registry.studioState
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.Post
import studio.shared.domain.model.User
import studio.shared.ui.timeline.TimelineState
import studio.shared.ui.timeline.TimelineTab

object TimelinePreviewData {
    private fun rankUser(id: Int, name: String, color: String, points: Int) = User(
        id = "rank_user_$id",
        anonId = "rank_anon_$id",
        username = name,
        avatarSpec = AvatarSpec(character = name, backgroundHex = color),
        points = points
    )

    private val rankUsers = listOf(
        rankUser(1, "fresh_rookie", "#64748B", 120),
        rankUser(2, "mystic_seer", "#6366F1", 850),
        rankUser(3, "neon_spectre", "#DB2777", 4_200),
        rankUser(4, "cyber_wolf", "#334155", 15_000),
        rankUser(5, "oracle_master", "#7C3AED", 65_000),
        rankUser(6, "elder_one", "#BE185D", 250_000),
        rankUser(7, "system_architect", "#0284C7", Int.MAX_VALUE)
    )

    val samplePosts = rankUsers.mapIndexed { index, user ->
        Post(
            id = "studio-rank-${index + 1}",
            author = user,
            content = listOf(
                "VILLAGER · Perjalanan kompetitif dimulai dari post pertama.",
                "SEER · Aura rank mulai aktif setelah konsisten berkontribusi.",
                "SPECTRE · Rank ini bergerak senyap dengan ghost glow.",
                "WOLF · Slash sweep terbuka untuk pemain yang makin aktif.",
                "ORACLE · Border emas menandai pengaruh besar di komunitas.",
                "ELDER · Holographic aura untuk veteran papan atas.",
                "ARCHITECT · Electric surge eksklusif untuk rank tertinggi."
            )[index],
            likesCount = (index + 1) * 35,
            commentsCount = (index + 1) * 4,
            repostsCount = (index + 1) * 2,
            createdAtFormatted = "${index + 1}m ago"
        )
    }

    val states: List<StudioState<TimelineState>> = listOf(
        studioState(
            id = "public-feed",
            name = "Public Feed",
            value = TimelineState(selectedTab = TimelineTab.PUBLIC, posts = samplePosts),
            description = "Public timeline with sample anonymous posts"
        ),
        studioState(
            id = "trending-feed",
            name = "Trending Feed",
            value = TimelineState(selectedTab = TimelineTab.TRENDING, posts = listOf(samplePosts.last())),
            description = "Trending tab filter"
        ),
        studioState(
            id = "create-post-modal",
            name = "Create Post Modal",
            value = TimelineState(selectedTab = TimelineTab.PUBLIC, posts = samplePosts, isPostModalOpen = true),
            description = "Timeline with open post creator bottom sheet"
        )
    )
}
