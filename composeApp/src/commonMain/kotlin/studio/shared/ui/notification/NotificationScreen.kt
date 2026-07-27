package studio.shared.ui.notification

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import studio.shared.domain.model.NotificationItem
import studio.shared.domain.model.NotificationType
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniTierAuthorBadge
import studio.shared.ui.components.ExpressiveSegmentedTabRow
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon

enum class NotificationTab(val label: String) {
    ACTIVITY("Aktivitas"),
    GIFTS("Hadiah 🎁")
}

data class NotificationState(
    val selectedTab: NotificationTab = NotificationTab.ACTIVITY,
    val notifications: List<NotificationItem> = emptyList()
)

sealed interface NotificationAction {
    data class SelectTab(val tab: NotificationTab) : NotificationAction
    data class NotificationClicked(val notificationId: String) : NotificationAction
    data class UserClicked(val userId: String) : NotificationAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationScreen(
    state: NotificationState,
    onAction: (NotificationAction) -> Unit,
    selectedNavIndex: Int = 2,
    onNavSelected: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        PillNavItem(label = "Home", icon = NavHomeIcon),
        PillNavItem(label = "Messages", icon = NavMessagesIcon),
        PillNavItem(label = "Notif", icon = NavNotificationsIcon),
        PillNavItem(label = "Profile", icon = NavProfileIcon)
    )

    val coroutineScope = rememberCoroutineScope()
    val pagerState = rememberPagerState(initialPage = state.selectedTab.ordinal) { NotificationTab.entries.size }

    LaunchedEffect(state.selectedTab) {
        if (pagerState.currentPage != state.selectedTab.ordinal) {
            pagerState.animateScrollToPage(state.selectedTab.ordinal)
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        val targetTab = NotificationTab.entries[pagerState.currentPage]
        if (state.selectedTab != targetTab) {
            onAction(NotificationAction.SelectTab(targetTab))
        }
    }

    val filteredList = state.notifications.filter { item ->
        when (state.selectedTab) {
            NotificationTab.ACTIVITY -> item.type != NotificationType.GIFT
            NotificationTab.GIFTS -> item.type == NotificationType.GIFT
        }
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
                CenterAlignedTopAppBar(
                    title = {
                        Text(
                            text = "Notifikasi",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Medium
                        )
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )

                // Material 3 Expressive Segmented Tabs: Aktivitas / Hadiah 🎁
                val giftCount = state.notifications.count { it.type == NotificationType.GIFT }
                ExpressiveSegmentedTabRow(
                    items = NotificationTab.entries.map { it.label },
                    selectedIndex = state.selectedTab.ordinal,
                    selectedPositionFloat = pagerState.currentPage + pagerState.currentPageOffsetFraction,
                    onTabSelected = { index ->
                        coroutineScope.launch {
                            pagerState.animateScrollToPage(index)
                        }
                    },
                    badgeCounts = listOf(0, giftCount),
                    modifier = Modifier.padding(vertical = 6.dp)
                )
            }
        },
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
        HorizontalPager(
            state = pagerState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) { page ->
            val currentTab = NotificationTab.entries[page]
            val itemsForTab = state.notifications.filter { item ->
                when (currentTab) {
                    NotificationTab.ACTIVITY -> item.type != NotificationType.GIFT
                    NotificationTab.GIFTS -> item.type == NotificationType.GIFT
                }
            }

            if (itemsForTab.isEmpty()) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    Text(
                        text = if (currentTab == NotificationTab.GIFTS) "Belum ada hadiah yang diterima" else "Belum ada aktivitas baru",
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 14.sp
                    )
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(itemsForTab, key = { it.id }) { item ->
                        NotificationRow(
                            item = item,
                            onClick = { onAction(NotificationAction.NotificationClicked(item.id)) },
                            onAvatarClick = { onAction(NotificationAction.UserClicked(item.actor.id)) }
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
}

@Composable
private fun NotificationRow(
    item: NotificationItem,
    onClick: () -> Unit,
    onAvatarClick: () -> Unit
) {
    val isGift = item.type == NotificationType.GIFT

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .background(if (!item.isRead) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.1f) else Color.Transparent)
            .padding(horizontal = 16.dp, vertical = 14.dp)
    ) {
        // Row 1: Header (Avatar, Username, Action caption text, Time)
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            // Avatar with small emoji badge over top
            Box(contentAlignment = Alignment.BottomEnd) {
                Box(modifier = Modifier.clickable(onClick = onAvatarClick)) {
                    DicebearAvatarView(
                        avatarSpec = item.actor.avatarSpec,
                        size = 42.dp
                    )
                }
                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(18.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = when (item.type) {
                                NotificationType.LIKE -> "❤️"
                                NotificationType.COMMENT -> "💬"
                                NotificationType.REPOST -> "🔁"
                                NotificationType.FOLLOW -> "👤"
                                NotificationType.GIFT -> "🎁"
                            },
                            fontSize = 9.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "@${item.actor.username}",
                        fontWeight = FontWeight.Medium,
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.weight(1f))
                    KoniTierAuthorBadge(tier = item.actor.tier)
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = when (item.type) {
                        NotificationType.LIKE -> "menyukai postingan Anda"
                        NotificationType.COMMENT -> "mengomentari: \"${item.contentPreview.orEmpty()}\""
                        NotificationType.REPOST -> "merepost postingan Anda"
                        NotificationType.FOLLOW -> "mulai mengikuti Anda"
                        NotificationType.GIFT -> "mengirimkan Anda hadiah!"
                    },
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = item.createdAtFormatted,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.outline
            )
        }

        // Row 2: Prominent Gift Card (Displayed prominent when type is GIFT)
        if (isGift && item.gift != null) {
            Spacer(modifier = Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                tonalElevation = 1.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 54.dp) // Align under header text
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    // Prominent Large Emoji Display
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.6f),
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.gift.iconEmoji,
                                fontSize = 26.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = item.gift.name,
                            fontWeight = FontWeight.Medium,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "+${item.gift.pointValue} Pts (${item.gift.coinPrice} Coins)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}
