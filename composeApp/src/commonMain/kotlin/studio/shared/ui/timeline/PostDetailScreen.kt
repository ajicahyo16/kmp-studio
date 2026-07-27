package studio.shared.ui.timeline

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.Comment
import studio.shared.domain.model.Post
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniCommentComposer
import studio.shared.ui.components.KoniTierAuthorBadge
import studio.shared.ui.components.UserProfileCardAction
import studio.shared.ui.components.UserProfileCardSpec
import studio.shared.ui.icons.CommentIcon
import studio.shared.ui.icons.GiftIcon
import studio.shared.ui.icons.LikeIcon
import studio.shared.ui.icons.ReplyIcon
import studio.shared.ui.icons.RepostIcon

data class PostDetailState(
    val post: Post,
    val comments: List<Comment> = emptyList(),
    val commentInputText: String = "",
    val replyingToComment: Comment? = null,
    val isSubmittingComment: Boolean = false,
    val isInitialCommentsLoading: Boolean = false,
    val isLoadingMoreComments: Boolean = false,
    val hasMoreComments: Boolean = false
)

sealed interface PostDetailAction {
    data object BackClicked : PostDetailAction
    data class UpdateInput(val text: String) : PostDetailAction
    data class SetReplyTarget(val comment: Comment?) : PostDetailAction
    data object SubmitComment : PostDetailAction
    data class TogglePostLike(val postId: String) : PostDetailAction
    data class TogglePostRepost(val postId: String) : PostDetailAction
    data class ToggleCommentLike(val commentId: String) : PostDetailAction
    data class SendGift(val postId: String) : PostDetailAction
    data object LoadMoreComments : PostDetailAction
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun PostDetailScreen(
    state: PostDetailState,
    onAction: (PostDetailAction) -> Unit,
    showGift: Boolean = true,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val roots = remember(state.comments) {
        val loadedIds = state.comments.mapTo(mutableSetOf()) { it.id }
        state.comments.filter {
            it.parentCommentId == null || it.parentCommentId !in loadedIds
        }.reversed()
    }
    val repliesLookup = remember(state.comments) {
        state.comments.filter { it.parentCommentId != null }.groupBy { it.parentCommentId!! }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Text("Post & Comments", fontWeight = FontWeight.Medium, fontSize = 18.sp)
                },
                navigationIcon = {
                    TextButton(onClick = { onAction(PostDetailAction.BackClicked) }) {
                        Text("← Back", fontWeight = FontWeight.Medium)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets.statusBars
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
            ) {
                KoniCommentComposer(
                    text = state.commentInputText,
                    onTextChange = { onAction(PostDetailAction.UpdateInput(it)) },
                    onSubmit = { onAction(PostDetailAction.SubmitComment) },
                    replyingToUsername = state.replyingToComment?.author?.username,
                    onCancelReply = { onAction(PostDetailAction.SetReplyTarget(null)) },
                    placeholder = if (state.replyingToComment != null) "Balas komentar..." else "Tulis komentar anonim...",
                    isSubmitting = state.isSubmittingComment
                )
            }
        },
        modifier = modifier
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(bottom = 16.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Main Post Section
            item(key = "post_${state.post.id}") {
                val sharedCardModifier =
                    if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                        with(sharedTransitionScope) {
                            Modifier.sharedBounds(
                                sharedContentState = rememberSharedContentState(
                                    key = "post-card-${state.post.id}"
                                ),
                                animatedVisibilityScope = animatedVisibilityScope,
                                boundsTransform = { _, _ ->
                                    tween(
                                        durationMillis = 350,
                                        easing = FastOutSlowInEasing
                                    )
                                }
                            )
                        }
                    } else {
                        Modifier
                    }

                Box(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                ) {
                    if (state.post.isThread) {
                        val pagerState = androidx.compose.foundation.pager.rememberPagerState(pageCount = { state.post.threadCards.size })
                        Column(modifier = sharedCardModifier.fillMaxWidth()) {
                            // Header Author Outside Bubble Card
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 8.dp)
                            ) {
                                DicebearAvatarView(
                                    avatarSpec = state.post.author.avatarSpec,
                                    size = 40.dp
                                )

                                Spacer(Modifier.width(10.dp))

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                         Text(
                                             text = "@${state.post.author.username}",
                                             fontWeight = FontWeight.Medium,
                                             fontSize = 15.sp,
                                             color = MaterialTheme.colorScheme.onSurface
                                         )
                                     }

                                     Text(
                                         text = "${state.post.createdAtFormatted} · 🧵 Thread",
                                         fontSize = 12.sp,
                                         color = MaterialTheme.colorScheme.onSurfaceVariant
                                     )
                                 }

                                 KoniTierAuthorBadge(tier = state.post.author.tier)
                             }

                            // Swipeable Cards Pager
                            androidx.compose.foundation.pager.HorizontalPager(
                                state = pagerState,
                                modifier = Modifier.fillMaxWidth()
                            ) { page ->
                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = "Card ${page + 1}/${state.post.threadCards.size}",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(8.dp))
                                        Text(
                                            text = state.post.threadCards[page],
                                            fontSize = 15.sp,
                                            lineHeight = 22.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }

                            // Pager Indicator Dots
                            Row(
                                horizontalArrangement = Arrangement.Center,
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp)
                            ) {
                                repeat(state.post.threadCards.size) { index ->
                                    val isActive = index == pagerState.currentPage
                                    Box(
                                        modifier = Modifier
                                            .padding(horizontal = 3.dp)
                                            .size(width = if (isActive) 16.dp else 6.dp, height = 6.dp)
                                            .clip(CircleShape)
                                            .background(
                                                if (isActive) MaterialTheme.colorScheme.primary
                                                else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f)
                                            )
                                    )
                                }
                            }
                        }
                    } else {
                        UserProfileCardSpec(
                            post = state.post,
                            showGift = showGift,
                            onAction = { cardAction ->
                                when (cardAction) {
                                    is UserProfileCardAction.LikeClicked -> onAction(PostDetailAction.TogglePostLike(cardAction.postId))
                                    is UserProfileCardAction.RepostClicked -> onAction(PostDetailAction.TogglePostRepost(cardAction.postId))
                                    is UserProfileCardAction.GiftClicked -> onAction(PostDetailAction.SendGift(cardAction.postId))
                                    else -> {}
                                }
                            },
                            modifier = sharedCardModifier
                        )
                    }
                }

                HorizontalDivider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Text(
                    text = if (state.hasMoreComments) {
                        "Comments (${state.comments.size} loaded)"
                    } else {
                        "Comments (${state.comments.size})"
                    },
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)
                )
            }

            // Comments List Section
            if (state.isInitialCommentsLoading) {
                item(key = "loading_comments") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp)
                    ) {
                        CircularProgressIndicator(
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            } else if (roots.isEmpty()) {
                item(key = "empty_comments") {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 32.dp)
                    ) {
                        Text(
                            text = "Belum ada komentar. Jadi yang pertama berkomentar!",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                roots.forEach { root ->
                    item(key = "comment_${root.id}") {
                        CommentItemRow(
                            comment = root,
                            isReply = false,
                            replyToUsername = null,
                            onLike = { onAction(PostDetailAction.ToggleCommentLike(root.id)) },
                            onReply = { onAction(PostDetailAction.SetReplyTarget(root)) }
                        )
                    }

                    val replies = repliesLookup[root.id] ?: emptyList()
                    replies.forEach { reply ->
                        item(key = "reply_${reply.id}") {
                            CommentItemRow(
                                comment = reply,
                                isReply = true,
                                replyToUsername = root.author.username,
                                onLike = { onAction(PostDetailAction.ToggleCommentLike(reply.id)) },
                                onReply = { onAction(PostDetailAction.SetReplyTarget(root)) }
                            )
                        }
                    }
                }

                if (state.hasMoreComments) {
                    item(key = "load_more_comments") {
                        LaunchedEffect(
                            state.comments.size,
                            state.hasMoreComments,
                            state.isLoadingMoreComments
                        ) {
                            if (!state.isLoadingMoreComments) {
                                onAction(PostDetailAction.LoadMoreComments)
                            }
                        }
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 18.dp)
                        ) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CommentItemRow(
    comment: Comment,
    isReply: Boolean,
    replyToUsername: String?,
    onLike: () -> Unit,
    onReply: () -> Unit
) {
    val indentStart = if (isReply) 56.dp else 16.dp

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = indentStart, end = 16.dp, top = 8.dp, bottom = 8.dp)
    ) {
        DicebearAvatarView(
            avatarSpec = comment.author.avatarSpec,
            size = if (isReply) 32.dp else 38.dp
        )

        Spacer(Modifier.width(10.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                 Text(
                     text = "@${comment.author.username}",
                     fontWeight = FontWeight.Medium,
                     fontSize = 13.sp,
                     color = MaterialTheme.colorScheme.onSurface
                 )
                 Text(
                     text = " · ${comment.createdAtFormatted}",
                     fontSize = 11.sp,
                     color = MaterialTheme.colorScheme.onSurfaceVariant
                 )
                 Spacer(Modifier.weight(1f))
                 KoniTierAuthorBadge(tier = comment.author.tier)
             }

            Spacer(Modifier.height(4.dp))

            Text(
                text = replyToUsername
                    ?.let { username -> "@$username ${comment.content}" }
                    ?: comment.content,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(Modifier.height(6.dp))

            // Comment Action Row (Like & Reply)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                val likeColor = if (comment.likesCount > 0 || comment.isLikedByMe) {
                    Color(0xFFE94F7C)
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onLike() }
                ) {
                    Icon(
                        imageVector = LikeIcon,
                        contentDescription = "Like Comment",
                        tint = likeColor,
                        modifier = Modifier.size(15.dp)
                    )
                    if (comment.likesCount > 0) {
                        Text(
                            text = "${comment.likesCount}",
                            fontSize = 11.sp,
                            color = likeColor,
                            fontWeight = if (comment.isLikedByMe) FontWeight.Medium else FontWeight.Normal
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.clickable { onReply() }
                ) {
                    Icon(
                        imageVector = ReplyIcon,
                        contentDescription = "Reply Comment",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Reply",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
