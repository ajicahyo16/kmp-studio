package studio.shared.ui.timeline

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.pulltorefresh.PullToRefreshDefaults
import androidx.compose.material3.pulltorefresh.rememberPullToRefreshState
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.Post
import studio.shared.ui.components.ButtonLoadingIndicator
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.ExpressiveSegmentedTabRow
import studio.shared.ui.components.MorphingLoadingIndicator
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.components.UserProfileCardAction
import studio.shared.ui.components.UserProfileCardSpec
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon

enum class TimelineTab(val displayName: String) {
    FOLLOWING("Following"),
    TRENDING("Trending"),
    PUBLIC("Public Feed")
}

data class TimelineState(
    val selectedTab: TimelineTab = TimelineTab.PUBLIC,
    val posts: List<Post> = emptyList(),
    val viewerUserId: String? = null,
    val isPostModalOpen: Boolean = false,
    val isThreadMode: Boolean = false,
    val threadDraftCards: List<String> = listOf(""),
    val draftPostContent: String = "",
    val isPublishing: Boolean = false,
    val isRefreshing: Boolean = false,
    val repostTarget: Post? = null,
    val repostDraftContent: String = "",
    val isPublishingRepost: Boolean = false
)

sealed interface TimelineAction {
    data class SelectTab(val tab: TimelineTab) : TimelineAction
    data class ToggleLike(val postId: String) : TimelineAction
    data class ToggleRepost(val postId: String) : TimelineAction
    data class OpenComment(val postId: String) : TimelineAction
    data class SendGift(val postId: String) : TimelineAction
    data class ReportPost(val postId: String) : TimelineAction
    data class ChatUser(val authorId: String) : TimelineAction
    data class DeletePost(val postId: String) : TimelineAction
    data class AuthorClicked(val authorId: String) : TimelineAction
    data object OpenPostModal : TimelineAction
    data object ClosePostModal : TimelineAction
    data class ToggleThreadMode(val isThread: Boolean) : TimelineAction
    data class UpdateThreadCard(val index: Int, val text: String) : TimelineAction
    data object AddThreadCard : TimelineAction
    data class RemoveThreadCard(val index: Int) : TimelineAction
    data class UpdateDraftContent(val text: String) : TimelineAction
    data object Refresh : TimelineAction
    data object PublishPost : TimelineAction
    data class UpdateRepostDraft(val text: String) : TimelineAction
    data object CloseRepostComposer : TimelineAction
    data object PublishRepost : TimelineAction
}

private val PullRefreshOrange = Color(0xFFFF9E20)
private val PullRefreshViolet = Color(0xFF5B21B6)

// ──────────────────────────────────────────────
// Sample leaderboard data (UI-only, no backend)
// ──────────────────────────────────────────────
private data class RankEntry(
    val rank: Int,
    val username: String,
    val avatarSpec: AvatarSpec,
    val scoreValue: Int,
    val charmValue: Int
)

private val sampleRankList = listOf(
    RankEntry(1, "CyberWanderer", AvatarSpec("CW", backgroundHex = "#6366F1"), 12500, 890),
    RankEntry(2, "OracleMaster",  AvatarSpec("OM", backgroundHex = "#EC4899"), 10200, 760),
    RankEntry(3, "StarDancer",    AvatarSpec("SD", backgroundHex = "#10B981"),  9800, 620),
    RankEntry(4, "NeonSage",      AvatarSpec("NS", backgroundHex = "#F59E0B"),  8400, 540),
    RankEntry(5, "VoidWalker",    AvatarSpec("VW", backgroundHex = "#3B82F6"),  7700, 480),
)

// ──────────────────────────────────────────────────────────────────────────────
// RankStrip — horizontal leaderboard pill cards with Score/Charm toggle
// ──────────────────────────────────────────────────────────────────────────────
@Composable
private fun RankStrip(modifier: Modifier = Modifier) {
    var rankMode by remember { mutableStateOf(0) } // 0=Score, 1=Charm

    Column(modifier = modifier.fillMaxWidth()) {
        // Row: label + toggle pills
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .padding(top = 4.dp, bottom = 6.dp)
        ) {
            Text(
                "Top Rank",
                style = MaterialTheme.typography.labelSmall,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 11.sp
            )
            Spacer(Modifier.weight(1f))
            listOf("Score", "Charm").forEachIndexed { idx, label ->
                val selected = rankMode == idx
                Surface(
                    onClick = { rankMode = idx },
                    shape = RoundedCornerShape(50),
                    color = if (selected)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.height(24.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 12.dp)
                    ) {
                        Text(
                            label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (selected)
                                MaterialTheme.colorScheme.onPrimary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Cards retain a readable width and scroll horizontally on compact screens.
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 10.dp)
        ) {
            val sorted = if (rankMode == 0)
                sampleRankList.sortedByDescending { it.scoreValue }
            else
                sampleRankList.sortedByDescending { it.charmValue }

            itemsIndexed(
                items = sorted,
                key = { _, entry -> entry.username }
            ) { displayIdx, entry ->
                RankCard(
                    entry = entry,
                    displayRank = displayIdx + 1,
                    valueLabel = if (rankMode == 0) "${entry.scoreValue}" else "${entry.charmValue}",
                    valueUnit = if (rankMode == 0) "pts" else "chr",
                    modifier = Modifier.width(108.dp)
                )
            }
        }
    }
}

@Composable
private fun RankCard(
    entry: RankEntry,
    displayRank: Int,
    valueLabel: String,
    valueUnit: String,
    modifier: Modifier = Modifier
) {
    val rankColors = mapOf(
        1 to Color(0xFFFFD700), // Gold
        2 to Color(0xFFC0C0C0), // Silver
        3 to Color(0xFFCD7F32)  // Bronze
    )
    val medalColor = rankColors[displayRank]

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = modifier
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 8.dp)
        ) {
            // Avatar + optional medal overlay (Size 40.dp konsisten dengan Feed)
            Box(contentAlignment = Alignment.TopCenter) {
                DicebearAvatarView(
                    avatarSpec = entry.avatarSpec,
                    size = 44.dp
                )
                if (medalColor != null) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .offset(x = 2.dp, y = 2.dp)
                            .size(15.dp)
                            .clip(CircleShape)
                            .background(medalColor)
                    ) {
                        Text(
                            "$displayRank",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color(0xFF1A1A1A)
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))

            Text(
                entry.username,
                fontSize = 10.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    valueLabel,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (displayRank == 1) Color(0xFFFFD700) else MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(2.dp))
                Text(
                    valueUnit,
                    fontSize = 8.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ──────────────────────────────────────────────────────────────────────────────
// TimelineScreen
// ──────────────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun TimelineScreen(
    state: TimelineState,
    onAction: (TimelineAction) -> Unit,
    selectedNavIndex: Int = 0,
    onNavSelected: ((Int) -> Unit)? = null,
    persistentListStates: Map<TimelineTab, androidx.compose.foundation.lazy.LazyListState>? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        PillNavItem(label = "Home", icon = NavHomeIcon),
        PillNavItem(label = "Messages", icon = NavMessagesIcon),
        PillNavItem(label = "Notif", icon = NavNotificationsIcon),
        PillNavItem(label = "Profile", icon = NavProfileIcon)
    )

    // Track scroll to collapse/expand the rank strip
    val pullToRefreshState = rememberPullToRefreshState()
    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = state.selectedTab.ordinal) { TimelineTab.entries.size }

    LaunchedEffect(state.selectedTab) {
        if (pagerState.currentPage != state.selectedTab.ordinal) {
            pagerState.animateScrollToPage(state.selectedTab.ordinal)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        val targetTab = TimelineTab.entries[pagerState.currentPage]
        if (state.selectedTab != targetTab) {
            onAction(TimelineAction.SelectTab(targetTab))
        }
    }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        bottomBar = {
            if (onNavSelected != null) {
                Box(
                    contentAlignment = Alignment.BottomCenter,
                    modifier = Modifier
                        .fillMaxWidth()
                ) {
                    CustomPillNavBar(
                        items = navItems,
                        selectedIndex = selectedNavIndex,
                        onItemSelected = onNavSelected
                    )
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = {
                if (!state.isRefreshing) {
                    onAction(TimelineAction.Refresh)
                }
            },
            state = pullToRefreshState,
            indicator = {
                val pullProgress = if (state.isRefreshing) 1f else pullToRefreshState.distanceFraction.coerceIn(0f, 1f)
                if (pullProgress > 0.12f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .graphicsLayer {
                                translationY = (pullProgress * 50.dp.toPx()) - 20.dp.toPx()
                                scaleX = pullProgress
                                scaleY = pullProgress
                                alpha = (pullProgress * 2f).coerceIn(0f, 1f)
                            },
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                            shadowElevation = 6.dp
                        ) {
                            Box(
                                modifier = Modifier.padding(10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                MorphingLoadingIndicator(
                                    size = 34.dp,
                                    color = Color(0xFFFF9E20) // Navbar Orange
                                )
                            }
                        }
                    }
                }
            },
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { page ->
                val currentTab = TimelineTab.entries[page]
                val filteredPosts = when (currentTab) {
                    TimelineTab.FOLLOWING -> state.posts.filter { it.author.id == "u2" }
                    TimelineTab.TRENDING -> state.posts.sortedByDescending { it.likesCount }
                    TimelineTab.PUBLIC -> state.posts
                }

                val fallbackListState = rememberLazyListState()
                val tabLazyState = persistentListStates?.get(currentTab) ?: fallbackListState

                if (filteredPosts.isEmpty()) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Text(
                            "Belum ada postingan di tab ${currentTab.displayName}.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 14.sp
                        )
                    }
                } else {
                    LazyColumn(
                        state = tabLazyState,
                        contentPadding = PaddingValues(
                            start = 16.dp,
                            top = 68.dp,
                            end = 16.dp,
                            bottom = 12.dp
                        ),
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        // Rank Strip diposisikan di paling atas feed secara alami tanpa konflik state tab
                        item(key = "rank_strip_header") {
                            RankStrip()
                        }

                        itemsIndexed(
                            items = filteredPosts,
                            key = { _, post -> post.id }
                        ) { index, post ->
                            val sharedCardModifier =
                                if (sharedTransitionScope != null && animatedVisibilityScope != null) {
                                    with(sharedTransitionScope) {
                                        Modifier.sharedBounds(
                                            sharedContentState = rememberSharedContentState(
                                                key = "post-card-${post.id}"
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

                            Column {
                                UserProfileCardSpec(
                                    post = post,
                                    showGift = post.author.id != state.viewerUserId,
                                    isOwnPost = post.author.id == state.viewerUserId,
                                    onAction = { cardAction ->
                                        when (cardAction) {
                                            is UserProfileCardAction.LikeClicked -> onAction(TimelineAction.ToggleLike(cardAction.postId))
                                            is UserProfileCardAction.CommentClicked -> onAction(TimelineAction.OpenComment(cardAction.postId))
                                            is UserProfileCardAction.RepostClicked -> onAction(TimelineAction.ToggleRepost(cardAction.postId))
                                            is UserProfileCardAction.GiftClicked -> onAction(TimelineAction.SendGift(cardAction.postId))
                                            is UserProfileCardAction.ReportClicked -> onAction(TimelineAction.ReportPost(cardAction.postId))
                                            is UserProfileCardAction.ChatClicked -> onAction(TimelineAction.ChatUser(cardAction.authorId))
                                            is UserProfileCardAction.DeleteClicked -> onAction(TimelineAction.DeletePost(cardAction.postId))
                                            is UserProfileCardAction.AuthorProfileClicked -> onAction(TimelineAction.AuthorClicked(cardAction.authorId))
                                            is UserProfileCardAction.CardClicked -> onAction(TimelineAction.OpenComment(cardAction.postId))
                                        }
                                    },
                                    modifier = sharedCardModifier
                                )
                                if (index < filteredPosts.lastIndex) {
                                    TimelinePostDivider()
                                }
                            }
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background.copy(alpha = 0.72f),
                                MaterialTheme.colorScheme.background.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                ExpressiveSegmentedTabRow(
                    items = TimelineTab.entries.map { it.displayName },
                    selectedIndex = state.selectedTab.ordinal,
                    selectedPositionFloat =
                        pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    containerColor = Color(0xFF131313),
                    inactiveContentColor = Color(0xFF9A9A9A),
                    onTabSelected = { index ->
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Post Creator Modal
        if (state.isPostModalOpen) {
            ModalBottomSheet(
                onDismissRequest = { onAction(TimelineAction.ClosePostModal) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                dragHandle = null,
                containerColor = Color.Transparent
            ) {
                val canPublish =
                    state.draftPostContent.isNotBlank() && !state.isPublishing
                Surface(
                    shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .padding(top = 16.dp, bottom = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Buat post",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Dibagikan secara anonim",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            Surface(
                                onClick = { onAction(TimelineAction.ClosePostModal) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "×",
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(10.dp))

                        TextField(
                            value = state.draftPostContent,
                            onValueChange = {
                                if (it.length <= 5_000) {
                                    onAction(TimelineAction.UpdateDraftContent(it))
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Apa yang ingin kamu bagikan?",
                                    fontSize = 20.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = 0.58f
                                    )
                                )
                            },
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 18.sp,
                                lineHeight = 25.sp
                            ),
                            minLines = 5,
                            maxLines = 9,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color(0xFFFF9E20)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 166.dp)
                        )

                        Spacer(Modifier.height(8.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.height(40.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp)
                                ) {
                                    Text(
                                        text = "${state.draftPostContent.length} / 5000",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            Spacer(Modifier.weight(1f))

                            Button(
                                onClick = { onAction(TimelineAction.PublishPost) },
                                enabled = canPublish,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF9E20),
                                    contentColor = Color.Black,
                                    disabledContainerColor =
                                        MaterialTheme.colorScheme.surfaceVariant,
                                    disabledContentColor =
                                        MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                            alpha = 0.45f
                                        )
                                ),
                                contentPadding = PaddingValues(horizontal = 20.dp),
                                modifier = Modifier.height(46.dp)
                            ) {
                                if (state.isPublishing) {
                                    ButtonLoadingIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.Black
                                    )
                                } else {
                                    Text("Post", fontSize = 14.sp)
                                }
                            }
                        }
                    }
                }
            }
        }

        state.repostTarget?.let { originalPost ->
            ModalBottomSheet(
                onDismissRequest = { onAction(TimelineAction.CloseRepostComposer) },
                sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
                dragHandle = null,
                containerColor = Color.Transparent
            ) {
                val canPublish =
                    state.repostDraftContent.isNotBlank() && !state.isPublishingRepost
                Surface(
                    shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    tonalElevation = 6.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .imePadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp)
                            .padding(top = 16.dp, bottom = 14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Repost dengan komentar",
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "Tambahkan pendapatmu sebelum dibagikan",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Surface(
                                onClick = { onAction(TimelineAction.CloseRepostComposer) },
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "×",
                                        fontSize = 24.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }

                        Spacer(Modifier.height(8.dp))

                        TextField(
                            value = state.repostDraftContent,
                            onValueChange = {
                                if (it.length <= 1_000) {
                                    onAction(TimelineAction.UpdateRepostDraft(it))
                                }
                            },
                            placeholder = {
                                Text(
                                    text = "Tambahkan komentar...",
                                    fontSize = 18.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                        alpha = 0.58f
                                    )
                                )
                            },
                            textStyle = LocalTextStyle.current.copy(
                                fontSize = 17.sp,
                                lineHeight = 24.sp
                            ),
                            minLines = 3,
                            maxLines = 6,
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                cursorColor = Color(0xFFFF9E20)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Surface(
                            shape = RoundedCornerShape(22.dp),
                            color = Color(0xFFFF9E20).copy(alpha = 0.09f),
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                Color(0xFFFF9E20).copy(alpha = 0.42f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    DicebearAvatarView(
                                        avatarSpec = originalPost.author.avatarSpec,
                                        size = 32.dp
                                    )
                                    Spacer(Modifier.width(9.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "@${originalPost.author.username}",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = originalPost.createdAtFormatted,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Text(
                                        text = "POST ASLI",
                                        fontSize = 9.sp,
                                        letterSpacing = 0.7.sp,
                                        color = Color(0xFFFF9E20)
                                    )
                                }
                                Spacer(Modifier.height(10.dp))
                                Text(
                                    text = originalPost.content,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    maxLines = 5,
                                    overflow = TextOverflow.Ellipsis,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }

                        Spacer(Modifier.height(12.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "${state.repostDraftContent.length} / 1000",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.weight(1f))
                            Button(
                                onClick = { onAction(TimelineAction.PublishRepost) },
                                enabled = canPublish,
                                shape = CircleShape,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFFF9E20),
                                    contentColor = Color.Black
                                ),
                                modifier = Modifier.height(46.dp)
                            ) {
                                if (state.isPublishingRepost) {
                                    ButtonLoadingIndicator(
                                        modifier = Modifier.size(18.dp),
                                        color = Color.Black
                                    )
                                } else {
                                    Text("Repost")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimelinePostDivider(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 15.dp, start = 26.dp, end = 26.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                        )
                    )
                )
        )
        Box(
            modifier = Modifier
                .padding(horizontal = 8.dp)
                .size(width = 14.dp, height = 4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFFFF9E20).copy(alpha = 0.72f))
        )
        Box(
            modifier = Modifier
                .weight(1f)
                .height(1.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
