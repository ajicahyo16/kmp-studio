package studio.shared.ui.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.User
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.ExpressiveSegmentedTabRow
import studio.shared.ui.components.KoniTierAuthorBadge

enum class ProfileConnectionTab(val label: String) {
    Followers("Followers"),
    Following("Following")
}

data class ProfileConnectionsState(
    val profileUser: User,
    val selectedTab: ProfileConnectionTab = ProfileConnectionTab.Followers,
    val followers: List<User> = emptyList(),
    val following: List<User> = emptyList()
)

sealed interface ProfileConnectionsAction {
    data object BackClicked : ProfileConnectionsAction
    data class SelectTab(val tab: ProfileConnectionTab) : ProfileConnectionsAction
    data class RemoveFollower(val userId: String) : ProfileConnectionsAction
    data class Unfollow(val userId: String) : ProfileConnectionsAction
    data class UserClicked(val userId: String) : ProfileConnectionsAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileConnectionsScreen(
    state: ProfileConnectionsState,
    onAction: (ProfileConnectionsAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val visibleUsers = when (state.selectedTab) {
        ProfileConnectionTab.Followers -> state.followers
        ProfileConnectionTab.Following -> state.following
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Column {
                CenterAlignedTopAppBar(
                    title = {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = state.selectedTab.label,
                                fontSize = 17.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "@${state.profileUser.username}",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    navigationIcon = {
                        IconButton(onClick = { onAction(ProfileConnectionsAction.BackClicked) }) {
                            Text("←", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    ),
                    windowInsets = WindowInsets.statusBars
                )
                ExpressiveSegmentedTabRow(
                    items = ProfileConnectionTab.entries.map { tab ->
                        val count = if (tab == ProfileConnectionTab.Followers) {
                            state.followers.size
                        } else {
                            state.following.size
                        }
                        "${tab.label} $count"
                    },
                    selectedIndex = state.selectedTab.ordinal,
                    onTabSelected = { index ->
                        onAction(ProfileConnectionsAction.SelectTab(ProfileConnectionTab.entries[index]))
                    },
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f))
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        if (visibleUsers.isEmpty()) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp)
            ) {
                Text(
                    text = if (state.selectedTab == ProfileConnectionTab.Followers) {
                        "Belum ada followers."
                    } else {
                        "Belum mengikuti pengguna lain."
                    },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 14.sp
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                items(visibleUsers, key = { it.id }) { user ->
                    ProfileConnectionRow(
                        user = user,
                        tab = state.selectedTab,
                        onUserClick = {
                            onAction(ProfileConnectionsAction.UserClicked(user.id))
                        },
                        onActionClick = {
                            if (state.selectedTab == ProfileConnectionTab.Followers) {
                                onAction(ProfileConnectionsAction.RemoveFollower(user.id))
                            } else {
                                onAction(ProfileConnectionsAction.Unfollow(user.id))
                            }
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileConnectionRow(
    user: User,
    tab: ProfileConnectionTab,
    onUserClick: () -> Unit,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onUserClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.58f),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            DicebearAvatarView(avatarSpec = user.avatarSpec, size = 44.dp)
            Column(
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "@${user.username}",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1
                )
                KoniTierAuthorBadge(tier = user.tier)
            }
            FilledTonalButton(
                onClick = onActionClick,
                shape = RoundedCornerShape(14.dp),
                contentPadding = PaddingValues(horizontal = 14.dp),
                modifier = Modifier.height(38.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = if (tab == ProfileConnectionTab.Followers) {
                        MaterialTheme.colorScheme.errorContainer
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    contentColor = if (tab == ProfileConnectionTab.Followers) {
                        MaterialTheme.colorScheme.onErrorContainer
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    }
                )
            ) {
                Text(
                    text = if (tab == ProfileConnectionTab.Followers) "Remove" else "Unfollow",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}
