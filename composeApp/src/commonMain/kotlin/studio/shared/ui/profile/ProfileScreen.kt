package studio.shared.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.User
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniTierAuthorBadge
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon
import studio.shared.ui.theme.VibrantHeaderGradient

import studio.shared.domain.model.Post
import studio.shared.ui.components.UserProfileCardAction
import studio.shared.ui.components.UserProfileCardSpec

// Vector path sourced from assets/logout-2-svgrepo-com.svg.
private val ProfileLogoutVector: ImageVector = ImageVector.Builder(
    name = "Logout2",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = addPathNodes("M15 12H2M2 12L5.5 9M2 12L5.5 15"),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round,
        strokeLineJoin = StrokeJoin.Round
    )
    addPath(
        pathData = addPathNodes(
            "M9.00195 7C9.01406 4.82497 9.11051 3.64706 9.87889 2.87868" +
                "C10.7576 2 12.1718 2 15.0002 2H16.0002" +
                "C18.8286 2 20.2429 2 21.1215 2.87868" +
                "C22.0002 3.75736 22.0002 5.17157 22.0002 8V16" +
                "C22.0002 18.8284 22.0002 20.2426 21.1215 21.1213" +
                "C20.3531 21.8897 19.1752 21.9862 17 21.9983" +
                "M9.00195 17C9.01406 19.175 9.11051 20.3529 9.87889 21.1213" +
                "C10.5202 21.7626 11.4467 21.9359 13 21.9827"
        ),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
}.build()

data class ProfileState(
    val user: User,
    val isFollowing: Boolean = false,
    val isSelf: Boolean = false,
    val posts: List<Post> = emptyList()
)

sealed interface ProfileAction {
    data object BackClicked : ProfileAction
    data object ToggleFollow : ProfileAction
    data object EditProfileClicked : ProfileAction
    data class PostClicked(val postId: String) : ProfileAction
    data class ToggleLikePost(val postId: String) : ProfileAction
    data object SettingsClicked : ProfileAction
    data object LogoutClicked : ProfileAction
    data object FollowersClicked : ProfileAction
    data object FollowingClicked : ProfileAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileState,
    onAction: (ProfileAction) -> Unit,
    selectedNavIndex: Int = 3,
    onNavSelected: ((Int) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val navItems = listOf(
        PillNavItem(label = "Home", icon = NavHomeIcon),
        PillNavItem(label = "Messages", icon = NavMessagesIcon),
        PillNavItem(label = "Notif", icon = NavNotificationsIcon),
        PillNavItem(label = "Profile", icon = NavProfileIcon)
    )
    val scrollState = rememberScrollState()

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("@${state.user.username}", fontWeight = FontWeight.Medium, fontSize = 18.sp) },
                navigationIcon = {
                    IconButton(onClick = { onAction(ProfileAction.BackClicked) }) {
                        Text("←", fontSize = 20.sp, fontWeight = FontWeight.Medium)
                    }
                },
                actions = {
                    if (state.isSelf) {
                        IconButton(onClick = { onAction(ProfileAction.LogoutClicked) }) {
                            Icon(
                                imageVector = ProfileLogoutVector,
                                contentDescription = "Logout",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                windowInsets = WindowInsets.statusBars
            )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(scrollState)
                .padding(horizontal = 20.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Profile Banner & Avatar Card
            Card(
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 6.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    // Header Background Banner
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(110.dp)
                            .background(VibrantHeaderGradient)
                    )

                    // Avatar overlapping banner
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(55.dp)
                    ) {
                        DicebearAvatarView(
                            avatarSpec = state.user.avatarSpec,
                            size = 90.dp,
                            modifier = Modifier.offset(y = (-45).dp)
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "@${state.user.username}",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        KoniTierAuthorBadge(tier = state.user.tier)
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Stats Grid Card (Grouped into 2 rows without emojis)
                    Column(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
                            .padding(vertical = 14.dp, horizontal = 8.dp)
                    ) {
                        // Row 1: Followers & Following (Only shown for self profile)
                        if (state.isSelf) {
                            Row(
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                StatItem(
                                    label = "Followers",
                                    value = "${state.user.followersCount}",
                                    onClick = { onAction(ProfileAction.FollowersClicked) }
                                )
                                StatItem(
                                    label = "Following",
                                    value = "${state.user.followingCount}",
                                    onClick = { onAction(ProfileAction.FollowingClicked) }
                                )
                            }

                            HorizontalDivider(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.15f),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // Row 2: Gamification Stats (Charm, Points, Coins without emojis)
                        Row(
                            horizontalArrangement = Arrangement.SpaceAround,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            StatItem("Charm", "${state.user.charm}")
                            StatItem("Points", "${state.user.points}")
                            StatItem("Coins", "${state.user.coins}")
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Profile actions
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp)
                            .padding(bottom = 20.dp)
                    ) {
                        if (state.isSelf) {
                            Button(
                                onClick = { onAction(ProfileAction.EditProfileClicked) },
                                shape = RoundedCornerShape(16.dp),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text("Edit Profile", fontWeight = FontWeight.Medium)
                            }
                        } else {
                            Button(
                                onClick = { onAction(ProfileAction.ToggleFollow) },
                                shape = RoundedCornerShape(16.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (state.isFollowing) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                    contentColor = if (state.isFollowing) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimary
                                ),
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Text(if (state.isFollowing) "Following" else "Follow", fontWeight = FontWeight.Medium)
                            }
                        }

                        FilledTonalButton(
                            onClick = { onAction(ProfileAction.SettingsClicked) },
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.weight(1f).height(48.dp)
                        ) {
                            Text("Settings ⚙️", fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }

            Column(
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (state.isSelf) {
                            "Riwayat Postingan Saya"
                        } else {
                            "Riwayat Postingan"
                        },
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp)
                    )

                    if (state.posts.isEmpty()) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 24.dp)
                        ) {
                            Text(
                                text = "Belum ada postingan yang dipublikasikan",
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        state.posts.forEach { post ->
                            UserProfileCardSpec(
                                post = post,
                                isOwnPost = state.isSelf,
                                showGift = !state.isSelf,
                                onAction = { cardAction ->
                                    when (cardAction) {
                                        is UserProfileCardAction.CardClicked -> onAction(ProfileAction.PostClicked(post.id))
                                        is UserProfileCardAction.CommentClicked -> onAction(ProfileAction.PostClicked(post.id))
                                        is UserProfileCardAction.LikeClicked -> onAction(ProfileAction.ToggleLikePost(post.id))
                                        else -> {}
                                    }
                                }
                            )
                        }
                    }
                }
        }
    }
}

@Composable
private fun StatItem(
    label: String,
    value: String,
    onClick: (() -> Unit)? = null
) {
    val interactionModifier = if (onClick != null) {
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 5.dp)
    } else {
        Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
    }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = interactionModifier
    ) {
        Text(text = value, fontWeight = FontWeight.Medium, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
        Text(text = label, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
