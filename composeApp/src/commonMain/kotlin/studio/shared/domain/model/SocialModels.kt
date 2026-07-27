package studio.shared.domain.model

data class Post(
    val id: String,
    val author: User,
    val content: String,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val repostsCount: Int = 0,
    val createdAtFormatted: String = "Just now",
    val isLikedByMe: Boolean = false,
    val isRepostedByMe: Boolean = false,
    val originalPost: Post? = null,
    val quoteText: String? = null,
    val repostedBy: User? = null,
    val threadCards: List<String> = emptyList()
) {
    val isPlainRepost: Boolean
        get() = originalPost != null && quoteText == null

    val isQuoteRepost: Boolean
        get() = originalPost != null && quoteText != null

    val isThread: Boolean
        get() = threadCards.size > 1
}

data class Comment(
    val id: String,
    val postId: String,
    val author: User,
    val content: String,
    val createdAtFormatted: String = "Just now",
    val likesCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val parentCommentId: String? = null
)

data class Gift(
    val id: String,
    val name: String,
    val coinPrice: Int,
    val pointValue: Int,
    val iconEmoji: String = "🎁",
    val animationPath: String? = null
)

enum class ShopCategory {
    AVATAR, FRAME, BORDER, CARD, BACKGROUND
}

data class ShopItem(
    val id: String,
    val name: String,
    val category: ShopCategory,
    val coinPrice: Int,
    val previewAssetUrl: String,
    val isPurchased: Boolean = false
)

data class ChatMessage(
    val id: String,
    val roomId: String,
    val sender: User,
    val text: String,
    val timestampFormatted: String,
    val isMine: Boolean
)

data class DirectMessageRoom(
    val roomId: String,
    val peerUser: User,
    val lastMessageText: String,
    val lastMessageTimeFormatted: String,
    val unreadCount: Int = 0,
    val isArchived: Boolean = false
)

enum class NotificationType {
    LIKE, COMMENT, REPOST, FOLLOW, GIFT
}

data class NotificationItem(
    val id: String,
    val actor: User,
    val type: NotificationType,
    val contentPreview: String? = null,
    val gift: Gift? = null,
    val createdAtFormatted: String = "Just now",
    val isRead: Boolean = false
)
