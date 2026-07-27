package studio.shared.ui.chat

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import studio.shared.domain.model.DirectMessageRoom
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniTierAuthorBadge
import studio.shared.ui.components.ExpressiveSegmentedTabRow
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon
import studio.shared.environment.SystemBackHandler

enum class ChatListTab(val label: String) {
    ALL("Semua"),
    UNREAD("Belum Dibaca"),
    ARCHIVED("Arsip")
}

data class ChatListState(
    val selectedTab: ChatListTab = ChatListTab.ALL,
    val rooms: List<DirectMessageRoom> = emptyList(),
    val searchQuery: String = ""
)

sealed interface ChatListAction {
    data class SelectTab(val tab: ChatListTab) : ChatListAction
    data class UpdateSearch(val query: String) : ChatListAction
    data class RoomClicked(val roomId: String) : ChatListAction
    data class UserProfileClicked(val userId: String) : ChatListAction
    data class ArchiveRoom(val roomId: String) : ChatListAction
    data class EndRoom(val roomId: String) : ChatListAction
}

@OptIn(
    ExperimentalFoundationApi::class,
    ExperimentalMaterial3Api::class,
    ExperimentalSharedTransitionApi::class
)
@Composable
fun MessageListScreen(
    state: ChatListState,
    onAction: (ChatListAction) -> Unit,
    selectedNavIndex: Int = 1,
    onNavSelected: ((Int) -> Unit)? = null,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        PillNavItem(label = "Home", icon = NavHomeIcon),
        PillNavItem(label = "Messages", icon = NavMessagesIcon, badgeCount = state.rooms.sumOf { if (it.unreadCount > 0 && !it.isArchived) it.unreadCount else 0 }),
        PillNavItem(label = "Notif", icon = NavNotificationsIcon),
        PillNavItem(label = "Profile", icon = NavProfileIcon)
    )

    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = state.selectedTab.ordinal) { ChatListTab.entries.size }
    var selectedRoomId by remember { mutableStateOf<String?>(null) }
    var roomPendingEnd by remember { mutableStateOf<DirectMessageRoom?>(null) }
    val haptics = LocalHapticFeedback.current

    SystemBackHandler(enabled = selectedRoomId != null) {
        selectedRoomId = null
    }

    LaunchedEffect(state.selectedTab) {
        if (pagerState.currentPage != state.selectedTab.ordinal) {
            pagerState.animateScrollToPage(state.selectedTab.ordinal)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        val targetTab = ChatListTab.entries[pagerState.currentPage]
        if (state.selectedTab != targetTab) {
            onAction(ChatListAction.SelectTab(targetTab))
        }
    }
    val filteredRooms = state.rooms.filter { room ->
        val matchesTab = when (state.selectedTab) {
            ChatListTab.ALL -> !room.isArchived
            ChatListTab.UNREAD -> !room.isArchived && room.unreadCount > 0
            ChatListTab.ARCHIVED -> room.isArchived
        }
        val matchesQuery = state.searchQuery.isBlank() ||
                room.peerUser.username.contains(state.searchQuery, ignoreCase = true) ||
                room.lastMessageText.contains(state.searchQuery, ignoreCase = true)

        matchesTab && matchesQuery
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.background)
                    .statusBarsPadding()
            ) {
                AnimatedContent(
                    targetState = selectedRoomId,
                    transitionSpec = {
                        fadeIn(tween(180)) togetherWith fadeOut(tween(120))
                    },
                    label = "message_context_toolbar"
                ) { selectedId ->
                    if (selectedId == null) {
                        CenterAlignedTopAppBar(
                            title = {
                                Text(
                                    text = "Pesan Anonim",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            },
                            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                                containerColor = MaterialTheme.colorScheme.background
                            )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(64.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFF131313),
                                shadowElevation = 12.dp,
                                border = androidx.compose.foundation.BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(horizontal = 6.dp)
                                ) {
                                    Surface(
                                        onClick = { selectedRoomId = null },
                                        shape = CircleShape,
                                        color = Color.White.copy(alpha = 0.1f),
                                        modifier = Modifier.size(40.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = "×",
                                                color = Color.White,
                                                fontSize = 24.sp
                                            )
                                        }
                                    }

                                    Text(
                                        text = "1 dipilih",
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        modifier = Modifier.padding(start = 10.dp)
                                    )

                                    Spacer(Modifier.weight(1f))

                                    Surface(
                                        onClick = {
                                            onAction(ChatListAction.ArchiveRoom(selectedId))
                                            selectedRoomId = null
                                        },
                                        shape = CircleShape,
                                        color = Color(0xFFFF9E20),
                                        modifier = Modifier.height(38.dp)
                                    ) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier.padding(horizontal = 14.dp)
                                        ) {
                                            Text(
                                                text = "Arsip",
                                                color = Color.Black,
                                                fontSize = 13.sp
                                            )
                                        }
                                    }

                                    Spacer(Modifier.width(4.dp))

                                    TextButton(
                                        onClick = {
                                            roomPendingEnd =
                                                state.rooms.firstOrNull {
                                                    it.roomId == selectedId
                                                }
                                        },
                                        colors = ButtonDefaults.textButtonColors(
                                            contentColor = Color(0xFFFF8A8A)
                                        )
                                    ) {
                                        Text("Akhiri")
                                    }
                                }
                            }
                        }
                    }
                }

                if (selectedRoomId == null) {
                    val unreadCountTotal =
                        state.rooms.count { it.unreadCount > 0 && !it.isArchived }
                    ExpressiveSegmentedTabRow(
                        items = ChatListTab.entries.map { it.label },
                        selectedIndex = state.selectedTab.ordinal,
                        selectedPositionFloat =
                            pagerState.currentPage + pagerState.currentPageOffsetFraction,
                        onTabSelected = { index ->
                            coroutineScope.launch {
                                pagerState.animateScrollToPage(index)
                            }
                        },
                        badgeCounts = listOf(0, unreadCountTotal, 0),
                        modifier = Modifier.padding(vertical = 6.dp)
                    )
                } else {
                    Spacer(Modifier.height(48.dp))
                }
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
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
        modifier = modifier
    ) { padding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            val currentTab = ChatListTab.entries[page]
            val roomsForTab = state.rooms.filter { room ->
                val matchesTab = when (currentTab) {
                    ChatListTab.ALL -> !room.isArchived
                    ChatListTab.UNREAD -> !room.isArchived && room.unreadCount > 0
                    ChatListTab.ARCHIVED -> room.isArchived
                }
                val matchesQuery = state.searchQuery.isBlank() ||
                        room.peerUser.username.contains(state.searchQuery, ignoreCase = true) ||
                        room.lastMessageText.contains(state.searchQuery, ignoreCase = true)

                matchesTab && matchesQuery
            }

            if (roomsForTab.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = if (state.searchQuery.isNotBlank()) "Tidak ada percakapan ditemukan" else "Belum ada pesan di ${currentTab.label}",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(roomsForTab, key = { it.roomId }) { room ->
                        val sharedRoomModifier =
                            if (
                                selectedRoomId == null &&
                                sharedTransitionScope != null &&
                                animatedVisibilityScope != null
                            ) {
                                with(sharedTransitionScope) {
                                    Modifier.sharedBounds(
                                        sharedContentState = rememberSharedContentState(
                                            key = "message-room-${room.roomId}"
                                        ),
                                        animatedVisibilityScope = animatedVisibilityScope,
                                        boundsTransform = { _, _ ->
                                            tween(420, easing = FastOutSlowInEasing)
                                        }
                                    )
                                }
                            } else {
                                Modifier
                            }
                        ChatRoomRow(
                            room = room,
                            isSelected = selectedRoomId == room.roomId,
                            onClick = {
                                if (selectedRoomId == null) {
                                    onAction(ChatListAction.RoomClicked(room.roomId))
                                } else {
                                    selectedRoomId =
                                        room.roomId.takeUnless { it == selectedRoomId }
                                }
                            },
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                selectedRoomId = room.roomId
                            },
                            onAvatarClick = {
                                if (selectedRoomId == null) {
                                    onAction(
                                        ChatListAction.UserProfileClicked(room.peerUser.id)
                                    )
                                } else {
                                    selectedRoomId =
                                        room.roomId.takeUnless { it == selectedRoomId }
                                }
                            },
                            modifier = sharedRoomModifier
                        )
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                            thickness = 0.8.dp,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }
            }
        }
    }

    roomPendingEnd?.let { room ->
        AlertDialog(
            onDismissRequest = { roomPendingEnd = null },
            title = { Text("Akhiri percakapan?") },
            text = {
                Text(
                    "Percakapan dengan @${room.peerUser.username} akan ditutup dan " +
                        "dihapus dari daftar pesan Anda."
                )
            },
            dismissButton = {
                TextButton(onClick = { roomPendingEnd = null }) {
                    Text("Batalkan")
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onAction(ChatListAction.EndRoom(room.roomId))
                        roomPendingEnd = null
                        selectedRoomId = null
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text("Akhiri chat")
                }
            },
            shape = RoundedCornerShape(28.dp)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ChatRoomRow(
    room: DirectMessageRoom,
    isSelected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    Color(0xFFFF9E20).copy(alpha = 0.14f)
                } else {
                    Color.Transparent
                }
            )
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .padding(horizontal = 16.dp, vertical = 12.dp)
    ) {
        // Peer Avatar
        Box(modifier = Modifier.clickable(onClick = onAvatarClick)) {
            DicebearAvatarView(
                avatarSpec = room.peerUser.avatarSpec,
                size = 48.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Username, Last Message Preview
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "@${room.peerUser.username}",
                    fontWeight = FontWeight.Medium,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                KoniTierAuthorBadge(tier = room.peerUser.tier)
            }

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = room.lastMessageText,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                color = if (room.unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (room.unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Timestamp & Unread Badge Indicator
        Column(
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = room.lastMessageTimeFormatted,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            if (room.unreadCount > 0) {
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = if (room.unreadCount > 99) "99+" else room.unreadCount.toString(),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    }
                }
            }
        }
    }
}
