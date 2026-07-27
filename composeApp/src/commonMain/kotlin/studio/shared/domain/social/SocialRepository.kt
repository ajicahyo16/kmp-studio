package studio.shared.domain.social

data class SocialPublicUser(
    val id: String,
    val username: String,
    val avatarCharacter: String,
    val avatarBackgroundHex: String,
    val avatarFrame: String? = null,
    val avatarBorder: String? = null,
    val points: Int = 0,
    val charm: Int = 0
)

data class SocialPost(
    val id: String,
    val authorUserId: String,
    val content: String,
    val likesCount: Int,
    val commentsCount: Int,
    val repostsCount: Int,
    val createdAt: Long,
    val likedByMe: Boolean,
    val repostedByMe: Boolean,
    val originalPostId: String? = null,
    val quoteText: String? = null,
    val author: SocialPublicUser? = null
)

data class SocialComment(
    val id: String,
    val postId: String,
    val parentCommentId: String?,
    val authorUserId: String,
    val content: String,
    val createdAt: Long,
    val likesCount: Int,
    val likedByMe: Boolean,
    val author: SocialPublicUser? = null
)

data class SocialCommentPage(
    val comments: List<SocialComment>,
    val snapshotAt: Long,
    val hasMore: Boolean,
    val nextCursorCreatedAt: Long?,
    val nextCursorCommentId: String?
)

interface SocialRepository {
    suspend fun getTimeline(): List<SocialPost>
    suspend fun createPost(content: String): SocialPost
    suspend fun createQuotePost(originalPostId: String, quoteText: String): SocialPost
    suspend fun setPostLike(postId: String, liked: Boolean)
    suspend fun setPostRepost(postId: String, reposted: Boolean)
    suspend fun getPostReposters(postId: String): List<SocialPublicUser>
    suspend fun getProfilePosts(userId: String): List<SocialPost>
    suspend fun getFollowers(userId: String): List<SocialPublicUser>
    suspend fun getFollowing(userId: String): List<SocialPublicUser>
    suspend fun setFollowing(userId: String, following: Boolean)
    suspend fun removeFollower(userId: String)
    suspend fun deletePost(postId: String)
    suspend fun reportPost(postId: String, reason: String = "inappropriate")
    suspend fun getComments(postId: String): List<SocialComment>
    suspend fun getCommentsPage(
        postId: String,
        snapshotAt: Long? = null,
        cursorCreatedAt: Long? = null,
        cursorCommentId: String? = null
    ): SocialCommentPage
    suspend fun getNewComments(
        postId: String,
        cursorCreatedAt: Long,
        cursorCommentId: String
    ): List<SocialComment>
    suspend fun createComment(postId: String, parentCommentId: String?, content: String): SocialComment
    suspend fun setCommentLike(commentId: String, liked: Boolean)
}

class InMemorySocialRepository : SocialRepository {
    private val posts = mutableListOf<SocialPost>()

    override suspend fun getTimeline(): List<SocialPost> = posts.toList()

    override suspend fun createPost(content: String): SocialPost {
        val post = SocialPost(
            id = "post-${posts.size + 1}",
            authorUserId = "local-user",
            content = content,
            likesCount = 0,
            commentsCount = 0,
            repostsCount = 0,
            createdAt = 0,
            likedByMe = false,
            repostedByMe = false
        )
        posts.add(0, post)
        return post
    }

    override suspend fun createQuotePost(
        originalPostId: String,
        quoteText: String
    ): SocialPost = createPost(quoteText).copy(
        originalPostId = originalPostId,
        quoteText = quoteText
    )

    override suspend fun setPostLike(postId: String, liked: Boolean) = Unit
    override suspend fun setPostRepost(postId: String, reposted: Boolean) = Unit
    override suspend fun getPostReposters(postId: String): List<SocialPublicUser> = emptyList()
    override suspend fun getProfilePosts(userId: String): List<SocialPost> =
        posts.filter { it.authorUserId == userId }
    override suspend fun getFollowers(userId: String): List<SocialPublicUser> = emptyList()
    override suspend fun getFollowing(userId: String): List<SocialPublicUser> = emptyList()
    override suspend fun setFollowing(userId: String, following: Boolean) = Unit
    override suspend fun removeFollower(userId: String) = Unit
    override suspend fun deletePost(postId: String) {
        posts.removeAll { it.id == postId }
    }
    override suspend fun reportPost(postId: String, reason: String) = Unit
    override suspend fun getComments(postId: String): List<SocialComment> = emptyList()
    override suspend fun getCommentsPage(
        postId: String,
        snapshotAt: Long?,
        cursorCreatedAt: Long?,
        cursorCommentId: String?
    ): SocialCommentPage = SocialCommentPage(
        comments = emptyList(),
        snapshotAt = snapshotAt ?: 0L,
        hasMore = false,
        nextCursorCreatedAt = null,
        nextCursorCommentId = null
    )
    override suspend fun getNewComments(
        postId: String,
        cursorCreatedAt: Long,
        cursorCommentId: String
    ): List<SocialComment> = emptyList()
    override suspend fun createComment(
        postId: String,
        parentCommentId: String?,
        content: String
    ): SocialComment = SocialComment(
        id = "comment-1",
        postId = postId,
        parentCommentId = parentCommentId,
        authorUserId = "local-user",
        content = content,
        createdAt = 0,
        likesCount = 0,
        likedByMe = false
    )
    override suspend fun setCommentLike(commentId: String, liked: Boolean) = Unit
}
