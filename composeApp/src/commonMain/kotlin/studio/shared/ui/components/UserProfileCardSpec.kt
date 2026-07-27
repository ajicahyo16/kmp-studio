package studio.shared.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import org.jetbrains.compose.resources.painterResource
import kmp_ui_studio.composeapp.generated.resources.Res
import kmp_ui_studio.composeapp.generated.resources.menu_dots_svgrepo_com
import studio.shared.domain.model.Post
import studio.shared.ui.icons.CommentIcon
import studio.shared.ui.icons.GiftIcon
import studio.shared.ui.icons.LikeIcon
import studio.shared.ui.icons.RepostIcon

sealed interface UserProfileCardAction {
    data class LikeClicked(val postId: String) : UserProfileCardAction
    data class CommentClicked(val postId: String) : UserProfileCardAction
    data class RepostClicked(val postId: String) : UserProfileCardAction
    data class GiftClicked(val postId: String) : UserProfileCardAction
    data class ReportClicked(val postId: String) : UserProfileCardAction
    data class ChatClicked(val authorId: String) : UserProfileCardAction
    data class DeleteClicked(val postId: String) : UserProfileCardAction
    data class AuthorProfileClicked(val authorId: String) : UserProfileCardAction
    data class CardClicked(val postId: String) : UserProfileCardAction
}

private val ReactionLikeColor = Color(0xFFE94F7C)
private val ReactionCommentColor = Color(0xFF3B82F6)
private val ReactionRepostColor = Color(0xFF10A981)

@Composable
fun UserProfileCardSpec(
    post: Post,
    onAction: (UserProfileCardAction) -> Unit,
    showGift: Boolean = true,
    isOwnPost: Boolean = false,
    modifier: Modifier = Modifier
) {
    // Determine the post author (user who published this card) vs original post (if plain repost)
    val cardAuthor = post.author
    val isPlainRepost = post.isPlainRepost
    val isQuoteRepost = post.isQuoteRepost
    val originalPost = post.originalPost

    Column(
        modifier = modifier.fillMaxWidth()
    ) {
        // ── 1. Author Header (User who created this card / reposter) ────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAction(UserProfileCardAction.AuthorProfileClicked(cardAuthor.id)) },
            verticalAlignment = Alignment.CenterVertically
        ) {
            DicebearAvatarView(
                avatarSpec = cardAuthor.avatarSpec,
                size = 44.dp
            )

            Spacer(Modifier.width(10.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "@${cardAuthor.username}",
                        fontWeight = FontWeight.Medium,
                        fontSize = 15.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (isPlainRepost || isQuoteRepost) {
                        Icon(
                            imageVector = RepostIcon,
                            contentDescription = "Repost",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = "reposted · ",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Text(
                        text = post.createdAtFormatted,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            KoniTierAuthorBadge(tier = cardAuthor.tier)
            Spacer(Modifier.width(4.dp))
            PostOptionsMenu(
                isOwnPost = isOwnPost,
                onReport = { onAction(UserProfileCardAction.ReportClicked(post.id)) },
                onChat = { onAction(UserProfileCardAction.ChatClicked(cardAuthor.id)) },
                onDelete = { onAction(UserProfileCardAction.DeleteClicked(post.id)) }
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // ── 2. Content Card Surface (Bubble Body) ────────
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onAction(UserProfileCardAction.CardClicked(post.id)) }
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp)
            ) {
                // Post Body Text or Thread Preview Text
                val bodyText = if (post.isThread) {
                    post.threadCards.firstOrNull() ?: post.content
                } else if (isQuoteRepost) {
                    post.quoteText ?: post.content
                } else if (!isPlainRepost) {
                    post.content
                } else ""

                if (bodyText.isNotBlank()) {
                    Text(
                        text = bodyText,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                }

                // Embedded Original Post Box (for BOTH Plain Repost and Quote Repost)
                if ((isPlainRepost || isQuoteRepost) && originalPost != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onAction(UserProfileCardAction.CardClicked(originalPost.id)) }
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                DicebearAvatarView(
                                    avatarSpec = originalPost.author.avatarSpec,
                                    size = 28.dp
                                )
                                Text(
                                    text = "@${originalPost.author.username}",
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.weight(1f)
                                )
                                KoniTierAuthorBadge(tier = originalPost.author.tier)
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = originalPost.content,
                                fontSize = 13.sp,
                                maxLines = 3,
                                overflow = TextOverflow.Ellipsis,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // ── 3. Option Row (Rule 1: Option row belongs to author of THIS card) ──
                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    // Left 3 Actions (Like, Comment, Repost)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Like Action
                        val inactiveReactionColor =
                            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        val likeColor = if (post.likesCount > 0 || post.isLikedByMe) {
                            ReactionLikeColor
                        } else {
                            inactiveReactionColor
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAction(UserProfileCardAction.LikeClicked(post.id)) }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = LikeIcon,
                                contentDescription = "Like",
                                tint = likeColor,
                                modifier = Modifier.size(18.dp)
                            )
                            if (post.likesCount > 0) {
                                Text(
                                    text = "${post.likesCount}",
                                    fontSize = 12.sp,
                                    fontWeight = if (post.isLikedByMe) FontWeight.Medium else FontWeight.Normal,
                                    color = likeColor
                                )
                            }
                        }

                        // Comment Action (clicking comment directs to comment page)
                        val commentColor = if (post.commentsCount > 0) {
                            ReactionCommentColor
                        } else {
                            inactiveReactionColor
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAction(UserProfileCardAction.CommentClicked(post.id)) }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = CommentIcon,
                                contentDescription = "Comment",
                                tint = commentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            if (post.commentsCount > 0) {
                                Text(
                                    text = "${post.commentsCount}",
                                    fontSize = 12.sp,
                                    color = commentColor
                                )
                            }
                        }

                        // Repost Action
                        val repostColor = if (post.repostsCount > 0 || post.isRepostedByMe) {
                            ReactionRepostColor
                        } else {
                            inactiveReactionColor
                        }
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable { onAction(UserProfileCardAction.RepostClicked(post.id)) }
                                .padding(vertical = 4.dp, horizontal = 4.dp)
                        ) {
                            Icon(
                                imageVector = RepostIcon,
                                contentDescription = "Repost",
                                tint = repostColor,
                                modifier = Modifier.size(18.dp)
                            )
                            if (post.repostsCount > 0) {
                                Text(
                                    text = "${post.repostsCount}",
                                    fontSize = 12.sp,
                                    fontWeight = if (post.isRepostedByMe) FontWeight.Medium else FontWeight.Normal,
                                    color = repostColor
                                )
                            }
                        }
                    }

                    // Far Right 1 Action (Gift)
                    if (showGift) {
                        IconButton(
                            onClick = { onAction(UserProfileCardAction.GiftClicked(post.id)) },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = GiftIcon,
                                contentDescription = "Send Gift",
                                tint = Color(0xFFF59E0B),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostOptionsMenu(
    isOwnPost: Boolean,
    onReport: () -> Unit,
    onChat: () -> Unit,
    onDelete: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val popupOffsetY = with(LocalDensity.current) { 42.dp.roundToPx() }

    Box(contentAlignment = Alignment.TopEnd) {
        IconButton(
            onClick = { expanded = !expanded },
            modifier = Modifier.size(34.dp)
        ) {
            Icon(
                painter = painterResource(Res.drawable.menu_dots_svgrepo_com),
                contentDescription = "Opsi postingan",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(21.dp)
            )
        }

        if (expanded) {
            Popup(
                alignment = Alignment.TopEnd,
                offset = IntOffset(x = 0, y = popupOffsetY),
                onDismissRequest = { expanded = false },
                properties = PopupProperties(focusable = true)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    shadowElevation = 12.dp,
                    border = BorderStroke(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
                    )
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(5.dp)
                    ) {
                        if (isOwnPost) {
                            CapsuleAction(
                                label = "Delete post",
                                color = MaterialTheme.colorScheme.error
                            ) {
                                expanded = false
                                onDelete()
                            }
                        } else {
                            CapsuleAction(label = "Report post") {
                                expanded = false
                                onReport()
                            }
                            CapsuleAction(
                                label = "Chat user",
                                color = Color(0xFFFF9E20)
                            ) {
                                expanded = false
                                onChat()
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CapsuleAction(
    label: String,
    color: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = if (color == MaterialTheme.colorScheme.onSurface) 0.08f else 0.14f)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .height(38.dp)
                .padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                color = color,
                fontSize = 13.sp,
                fontWeight = FontWeight.Normal
            )
        }
    }
}
