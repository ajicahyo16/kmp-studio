package studio.shared

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionLayout
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.ChatMessage
import studio.shared.domain.model.Comment
import studio.shared.domain.model.DirectMessageRoom
import studio.shared.domain.model.NotificationItem
import studio.shared.domain.model.NotificationType
import studio.shared.domain.model.Post
import studio.shared.domain.model.User
import studio.shared.domain.identity.IdentityRepository
import studio.shared.domain.identity.IdentityRestoreResult
import studio.shared.domain.identity.IdentitySession
import studio.shared.domain.identity.InMemoryIdentityRepository
import studio.shared.domain.social.SocialPost
import studio.shared.domain.social.SocialComment
import studio.shared.domain.social.SocialPublicUser
import studio.shared.domain.social.SocialRepository
import studio.shared.environment.AppWindowInfo
import studio.shared.environment.DeviceOrientation
import studio.shared.environment.DevicePlatform
import studio.shared.environment.LocalAppInsets
import studio.shared.environment.LocalAppWindowInfo
import studio.shared.ui.chat.ChatListAction
import studio.shared.ui.chat.ChatListState
import studio.shared.ui.chat.ChatRoomAction
import studio.shared.ui.chat.ChatRoomScreen
import studio.shared.ui.chat.ChatRoomState
import studio.shared.ui.chat.MessageListScreen
import studio.shared.ui.auth.AuthLandingAction
import studio.shared.ui.auth.AuthLandingScreen
import studio.shared.ui.auth.AuthLandingState
import studio.shared.ui.auth.RegisterAction
import studio.shared.ui.auth.RegisterScreen
import studio.shared.ui.auth.RegisterState
import studio.shared.ui.auth.rerolledAvatarSeeds
import studio.shared.ui.auth.NewUserCoinSpinAction
import studio.shared.ui.auth.NewUserCoinSpinScreen
import studio.shared.ui.auth.NewUserCoinSpinState
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.gift.GiftScreen
import studio.shared.ui.gift.GiftScreenAction
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon
import studio.shared.ui.notification.NotificationScreen
import studio.shared.ui.notification.NotificationState
import studio.shared.ui.profile.ProfileAction
import studio.shared.ui.profile.ProfileConnectionTab
import studio.shared.ui.profile.ProfileConnectionsAction
import studio.shared.ui.profile.ProfileConnectionsScreen
import studio.shared.ui.profile.ProfileConnectionsState
import studio.shared.ui.profile.ProfileScreen
import studio.shared.ui.profile.ProfileState
import studio.shared.ui.shop.ShopScreen
import studio.shared.ui.shop.ShopScreenAction
import studio.shared.ui.theme.AppTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import studio.shared.ui.timeline.PostDetailAction
import studio.shared.ui.timeline.PostDetailScreen
import studio.shared.ui.timeline.PostDetailState
import studio.shared.ui.timeline.PostRepostersAction
import studio.shared.ui.timeline.PostRepostersScreen
import studio.shared.ui.timeline.PostRepostersState
import studio.shared.ui.timeline.TimelineAction
import studio.shared.ui.timeline.TimelineScreen
import studio.shared.ui.timeline.TimelineState
import studio.shared.ui.timeline.TimelineTab

val sampleAuthor = User(
    id = "u1",
    anonId = "anon_1",
    username = "arizona_dev",
    avatarSpec = AvatarSpec(character = "AK", backgroundHex = "#4F46E5"),
    points = 65000, // Oracle Tier!
    followersCount = 4,
    followingCount = 3
)

val samplePeerUser = User(
    id = "u2",
    anonId = "anon_2",
    username = "lacify_official",
    avatarSpec = AvatarSpec(character = "LT", backgroundHex = "#EC4899"),
    points = 250000 // Elder Tier!
)

val sampleWolfUser = User(
    id = "u3",
    anonId = "anon_3",
    username = "cyber_wolf",
    avatarSpec = AvatarSpec(character = "WF", backgroundHex = "#1E293B"),
    points = 15000 // Wolf Tier!
)

val sampleSeerUser = User(
    id = "u4",
    anonId = "anon_4",
    username = "mystic_seer",
    avatarSpec = AvatarSpec(character = "SR", backgroundHex = "#818CF8"),
    points = 850 // Seer Tier!
)

val sampleVillagerUser = User(
    id = "u5",
    anonId = "anon_5",
    username = "fresh_rookie",
    avatarSpec = AvatarSpec(character = "rookie", backgroundHex = "#64748B"),
    points = 120
)

val sampleSpectreUser = User(
    id = "u6",
    anonId = "anon_6",
    username = "neon_spectre",
    avatarSpec = AvatarSpec(character = "spectre", backgroundHex = "#DB2777"),
    points = 4200
)

val sampleArchitectUser = User(
    id = "u7",
    anonId = "anon_7",
    username = "system_architect",
    avatarSpec = AvatarSpec(character = "architect", backgroundHex = "#0284C7"),
    points = Int.MAX_VALUE
)

val samplePosts = listOf(
    Post(
        id = "rank-villager",
        author = sampleVillagerUser,
        content = "Hari pertama ikut komunitas. Mulai perjalanan rank dari sini.",
        likesCount = 12,
        commentsCount = 3,
        repostsCount = 1,
        createdAtFormatted = "1m ago"
    ),
    Post(
        id = "rank-seer",
        author = sampleSeerUser,
        content = "Sedikit demi sedikit mulai bisa membaca pola diskusi komunitas.",
        likesCount = 38,
        commentsCount = 7,
        repostsCount = 4,
        createdAtFormatted = "3m ago"
    ),
    Post(
        id = "rank-spectre",
        author = sampleSpectreUser,
        content = "Bergerak senyap, meninggalkan ide yang terus dibicarakan.",
        likesCount = 76,
        commentsCount = 12,
        repostsCount = 9,
        createdAtFormatted = "6m ago"
    ),
    Post(
        id = "rank-wolf",
        author = sampleWolfUser,
        content = "Sunmori bareng komunitas kalcer sore ini! Ada yang ngumpul di Senayan?",
        likesCount = 95,
        commentsCount = 14,
        repostsCount = 22,
        createdAtFormatted = "8m ago"
    ),
    Post(
        id = "rank-oracle",
        author = sampleAuthor,
        content = "Memperkenalkan Material 3 Expressive Multi-Shape Morphing Loading Indicator di KMP. #AndroidDev #ComposeMultiplatform",
        likesCount = 142,
        commentsCount = 18,
        repostsCount = 35,
        createdAtFormatted = "10m ago"
    ),
    Post(
        id = "rank-elder",
        author = samplePeerUser,
        content = "Lacify v2.4 real-time release telah aktif! Nikmati arsitektur event-driven yang super kencang di Android & iOS.",
        likesCount = 289,
        commentsCount = 42,
        repostsCount = 89,
        createdAtFormatted = "1h ago"
    ),
    Post(
        id = "rank-architect",
        author = sampleArchitectUser,
        content = "Rank tertinggi tercapai. Sekarang waktunya membangun sistem yang membuka jalan untuk pemain berikutnya.",
        likesCount = 999,
        commentsCount = 128,
        repostsCount = 256,
        createdAtFormatted = "3h ago"
    )
)

val sampleRooms = listOf(
    DirectMessageRoom(
        roomId = "r1",
        peerUser = samplePeerUser,
        lastMessageText = "Halo! Salam kenal di Lacify Social Feed.",
        lastMessageTimeFormatted = "12m",
        unreadCount = 2
    )
)

private enum class AppDestination {
    Main, PostDetail, Reposters, Profile, Connections, ChatRoom, Gift, Shop
}

private fun relativeTime(epochMillis: Long): String {
    if (epochMillis <= 0L) return "baru saja"
    val elapsedSeconds = ((System.currentTimeMillis() - epochMillis) / 1_000L).coerceAtLeast(0L)
    return when {
        elapsedSeconds < 45L -> "baru saja"
        elapsedSeconds < 3_600L -> "${elapsedSeconds / 60L}m"
        elapsedSeconds < 86_400L -> "${elapsedSeconds / 3_600L}j"
        elapsedSeconds < 604_800L -> "${elapsedSeconds / 86_400L}h"
        elapsedSeconds < 2_592_000L -> "${elapsedSeconds / 604_800L}mg"
        elapsedSeconds < 31_536_000L -> "${elapsedSeconds / 2_592_000L}bln"
        else -> "${elapsedSeconds / 31_536_000L}th"
    }
}
private enum class AuthStage { Bootstrapping, Landing, Registration, CoinSpin, Content }

@OptIn(ExperimentalSharedTransitionApi::class)
@Composable
fun App(
    platform: DevicePlatform,
    modifier: Modifier = Modifier,
    darkTheme: Boolean = isSystemInDarkTheme(),
    identityRepository: IdentityRepository? = null,
    socialRepository: SocialRepository? = null,
    isAppInForeground: Boolean = true,
    googleIdTokenProvider: (suspend () -> String?)? = null
) {
    AppTheme(darkTheme = darkTheme) {
        Surface(
            modifier = modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val density = LocalDensity.current
                CompositionLocalProvider(
                    LocalAppWindowInfo provides AppWindowInfo(
                        widthDp = maxWidth,
                        heightDp = maxHeight,
                        orientation = if (maxWidth > maxHeight) DeviceOrientation.Landscape else DeviceOrientation.Portrait,
                        platform = platform,
                        fontScale = density.fontScale,
                        locale = "system",
                    ),
                ) {
                    var authStage by remember { mutableStateOf(AuthStage.Bootstrapping) }
                    val identity = remember(identityRepository) {
                        identityRepository ?: InMemoryIdentityRepository()
                    }
                    val identityScope = rememberCoroutineScope()
                    val localUserId = remember { "user-${System.currentTimeMillis()}" }
                    var runtimeUser by remember { mutableStateOf<User?>(null) }
                    var authLandingState by remember { mutableStateOf(AuthLandingState()) }
                    var registerState by remember { mutableStateOf(RegisterState()) }
                    var coinSpinState by remember { mutableStateOf(NewUserCoinSpinState()) }
                    var welcomeRewardCoins by remember { mutableStateOf(0) }

                    val routeAuthenticatedSession: (IdentitySession) -> Unit = { session ->
                        runtimeUser = session.user
                        when {
                            !session.spinClaimed -> {
                                coinSpinState = NewUserCoinSpinState()
                                authStage = AuthStage.CoinSpin
                            }
                            !session.onboardingCompleted -> {
                                coinSpinState = NewUserCoinSpinState(
                                    rewardCoins = session.lastSpinReward ?: 0
                                )
                                authStage = AuthStage.CoinSpin
                            }
                            else -> authStage = AuthStage.Content
                        }
                    }

                    LaunchedEffect(identity) {
                        runCatching { identity.restoreSession() }
                            .onSuccess { restored ->
                                when (restored) {
                                    IdentityRestoreResult.NoSession -> {
                                        runtimeUser = null
                                        authStage = AuthStage.Landing
                                    }
                                    IdentityRestoreResult.NeedsSetup -> {
                                        registerState = RegisterState()
                                        authStage = AuthStage.Registration
                                    }
                                    is IdentityRestoreResult.Active -> {
                                        routeAuthenticatedSession(restored.session)
                                    }
                                }
                            }
                            .onFailure { failure ->
                                runtimeUser = null
                                authLandingState = authLandingState.copy(
                                    errorMessage = failure.message
                                        ?.takeIf { it.isNotBlank() }
                                        ?: "Sesi belum dapat diperiksa. Coba lagi."
                                )
                                authStage = AuthStage.Landing
                            }
                    }

                    LaunchedEffect(authLandingState.isSigningIn) {
                        if (authLandingState.isSigningIn) {
                            val signInResult = runCatching {
                                val idToken = googleIdTokenProvider?.invoke()
                                if (idToken != null) {
                                    identity.signInWithGoogle(idToken)
                                } else {
                                    delay(850)
                                    identity.getCurrentUser(localUserId)
                                }
                            }
                            signInResult.onSuccess { existing ->
                                authLandingState = authLandingState.copy(
                                    isSigningIn = false,
                                    errorMessage = null
                                )
                                if (existing == null) {
                                    runtimeUser = null
                                    registerState = RegisterState()
                                    authStage = AuthStage.Registration
                                } else {
                                    routeAuthenticatedSession(existing)
                                }
                            }.onFailure {
                                authLandingState = authLandingState.copy(
                                    isSigningIn = false,
                                    errorMessage = it.message
                                        ?.takeIf { message -> message.isNotBlank() }
                                        ?: "Login Google gagal. Silakan coba lagi."
                                )
                                authStage = AuthStage.Landing
                            }
                        }
                    }
                    LaunchedEffect(registerState.isLoading) {
                        if (registerState.isLoading) {
                            val result = runCatching {
                                identity.createProfile(
                                    userId = localUserId,
                                    anonId = "anon-${localUserId.removePrefix("user-")}",
                                    username = registerState.nickname.trim(),
                                    avatarSpec = AvatarSpec(
                                        character = registerState.selectedSeed,
                                        backgroundHex = registerState.selectedBgColor
                                    )
                                )
                            }
                            result.onSuccess { session ->
                                registerState = registerState.copy(
                                    isLoading = false,
                                    completedUser = session.user,
                                    errorMessage = null
                                )
                                routeAuthenticatedSession(session)
                            }.onFailure {
                                registerState = registerState.copy(
                                    isLoading = false,
                                    errorMessage = it.message
                                        ?.takeIf { message -> message.isNotBlank() }
                                        ?: "Profil belum dapat dibuat. Coba lagi."
                                )
                            }
                        }
                    }

                    if (authStage != AuthStage.Content) {
                        when (authStage) {
                            AuthStage.Bootstrapping -> Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                studio.shared.ui.components.ButtonLoadingIndicator(
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            AuthStage.Landing -> AuthLandingScreen(
                                state = authLandingState,
                                onAction = { action ->
                                    when (action) {
                                        AuthLandingAction.StartRegistration -> {
                                            registerState = RegisterState()
                                            authLandingState = authLandingState.copy(
                                                isSigningIn = true,
                                                errorMessage = null
                                            )
                                        }
                                        AuthLandingAction.SignIn -> {
                                            authLandingState = authLandingState.copy(
                                                isSigningIn = true,
                                                errorMessage = null
                                            )
                                        }
                                        AuthLandingAction.PrivacyClicked,
                                        AuthLandingAction.TermsClicked -> Unit
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            AuthStage.Registration -> RegisterScreen(
                                state = registerState,
                                onAction = { action ->
                                    registerState = when (action) {
                                        is RegisterAction.SelectSeed -> registerState.copy(selectedSeed = action.seed)
                                        is RegisterAction.SelectBgColor -> registerState.copy(selectedBgColor = action.colorHex)
                                        is RegisterAction.ChangeNickname -> registerState.copy(nickname = action.nickname)
                                        RegisterAction.RerollAvatars -> {
                                            val nextRound = registerState.avatarRerollCount + 1
                                            val nextSeeds = rerolledAvatarSeeds(nextRound)
                                            registerState.copy(
                                                selectedSeed = nextSeeds.first(),
                                                avatarSeeds = nextSeeds,
                                                avatarRerollCount = nextRound,
                                                errorMessage = null
                                            )
                                        }
                                        RegisterAction.CompleteSetup -> registerState.copy(isLoading = true)
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            AuthStage.CoinSpin -> NewUserCoinSpinScreen(
                                state = coinSpinState,
                                onAction = { action ->
                                    when (action) {
                                        NewUserCoinSpinAction.SpinClicked -> {
                                            if (
                                                !coinSpinState.isSpinning &&
                                                coinSpinState.rewardCoins == null
                                            ) {
                                                coinSpinState = coinSpinState.copy(
                                                    isSpinning = true,
                                                    errorMessage = null
                                                )
                                                identityScope.launch {
                                                    runCatching {
                                                        identity.claimNewUserSpin(
                                                            runtimeUser?.id ?: localUserId
                                                        )
                                                    }.onSuccess { session ->
                                                        runtimeUser = session.user
                                                        coinSpinState = coinSpinState.copy(
                                                            isSpinning = true,
                                                            targetRewardCoins = session.lastSpinReward ?: 0,
                                                            errorMessage = null
                                                        )
                                                    }.onFailure { failure ->
                                                        coinSpinState = coinSpinState.copy(
                                                            isSpinning = false,
                                                            targetRewardCoins = null,
                                                            errorMessage = failure.message
                                                                ?.takeIf { it.isNotBlank() }
                                                                ?: "Spin belum dapat diproses. Coba lagi."
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        is NewUserCoinSpinAction.SpinCompleted -> {
                                            welcomeRewardCoins = action.rewardCoins
                                            coinSpinState = coinSpinState.copy(
                                                isSpinning = false,
                                                rewardCoins = action.rewardCoins,
                                                targetRewardCoins = null
                                            )
                                        }
                                        NewUserCoinSpinAction.ContinueClicked -> {
                                            if (!coinSpinState.isCompleting) {
                                                coinSpinState = coinSpinState.copy(
                                                    isCompleting = true,
                                                    errorMessage = null
                                                )
                                                identityScope.launch {
                                                    runCatching {
                                                        identity.completeOnboarding(
                                                            runtimeUser?.id ?: localUserId
                                                        )
                                                    }.onSuccess { session ->
                                                        runtimeUser = session.user
                                                        coinSpinState = coinSpinState.copy(
                                                            isCompleting = false
                                                        )
                                                        authStage = AuthStage.Content
                                                    }.onFailure { failure ->
                                                        coinSpinState = coinSpinState.copy(
                                                            isCompleting = false,
                                                            errorMessage = failure.message
                                                                ?.takeIf { it.isNotBlank() }
                                                                ?: "Onboarding belum dapat diselesaikan."
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxSize()
                            )
                            AuthStage.Content -> Unit
                        }
                        return@CompositionLocalProvider
                    }

                    var timelineState by remember(socialRepository) {
                        mutableStateOf(
                            TimelineState(
                                posts = if (socialRepository == null) samplePosts else emptyList(),
                                viewerUserId = runtimeUser?.id ?: sampleAuthor.id
                            )
                        )
                    }
                    val socialUserToUi: (SocialPublicUser?, String) -> User = { publicUser, userId ->
                        runtimeUser
                            ?.takeIf { it.id == userId }
                            ?: publicUser?.let { value ->
                                User(
                                    id = value.id,
                                    anonId = "public_${value.id.takeLast(12)}",
                                    username = value.username,
                                    avatarSpec = AvatarSpec(
                                        character = value.avatarCharacter,
                                        frame = value.avatarFrame,
                                        border = value.avatarBorder,
                                        backgroundHex = value.avatarBackgroundHex
                                    ),
                                    points = value.points,
                                    charm = value.charm
                                )
                            }
                            ?: User(
                                id = userId,
                                anonId = "public_${userId.takeLast(12)}",
                                username = "user_${userId.takeLast(6)}",
                                avatarSpec = AvatarSpec(
                                    character = userId.takeLast(12),
                                    backgroundHex = "#6366F1"
                                )
                            )
                    }
                    val socialPostToUi: (SocialPost) -> Post = { runtimePost ->
                        val author = socialUserToUi(runtimePost.author, runtimePost.authorUserId)
                        Post(
                            id = runtimePost.id,
                            author = author,
                            content = runtimePost.content,
                            likesCount = runtimePost.likesCount,
                            commentsCount = runtimePost.commentsCount,
                            repostsCount = runtimePost.repostsCount,
                            createdAtFormatted = relativeTime(runtimePost.createdAt),
                            isLikedByMe = runtimePost.likedByMe,
                            isRepostedByMe = runtimePost.repostedByMe,
                            quoteText = runtimePost.quoteText,
                            originalPost = runtimePost.originalPostId?.let { originalId ->
                                timelineState.posts.firstOrNull { it.id == originalId }
                            }
                        )
                    }
                    val socialCommentToUi: (SocialComment) -> Comment = { runtimeComment ->
                        Comment(
                            id = runtimeComment.id,
                            postId = runtimeComment.postId,
                            parentCommentId = runtimeComment.parentCommentId,
                            author = socialUserToUi(
                                runtimeComment.author,
                                runtimeComment.authorUserId
                            ),
                            content = runtimeComment.content,
                            createdAtFormatted = relativeTime(runtimeComment.createdAt),
                            likesCount = runtimeComment.likesCount,
                            isLikedByMe = runtimeComment.likedByMe
                        )
                    }
                    LaunchedEffect(socialRepository, runtimeUser?.id) {
                        if (socialRepository != null && runtimeUser != null) {
                            runCatching { socialRepository.getTimeline() }
                                .onSuccess { posts ->
                                    timelineState = timelineState.copy(
                                        posts = posts.map(socialPostToUi)
                                    )
                                }
                        }
                    }
                    val timelineListStates = remember {
                        TimelineTab.entries.associateWith { LazyListState() }
                    }
                    var selectedNavIndex by remember { mutableStateOf(0) }
                    var activePostForDetail by remember { mutableStateOf<Post?>(null) }
                    var postRepostersState by remember {
                        mutableStateOf<PostRepostersState?>(null)
                    }
                    var activeAuthorProfile by remember { mutableStateOf<User?>(null) }
                    var activeProfilePosts by remember { mutableStateOf(emptyList<Post>()) }
                    var ownProfilePosts by remember { mutableStateOf(emptyList<Post>()) }
                    var activeChatRoom by remember { mutableStateOf<DirectMessageRoom?>(null) }
                    var messageRooms by remember { mutableStateOf(sampleRooms) }
                    var activeGiftRecipient by remember { mutableStateOf<User?>(null) }
                    var isShopOpen by remember { mutableStateOf(false) }
                    var isSettingsOpen by remember { mutableStateOf(false) }
                    var profileConnectionsState by remember {
                        mutableStateOf<ProfileConnectionsState?>(null)
                    }
                    var profileFollowers by remember {
                        mutableStateOf(
                            if (socialRepository == null) {
                                listOf(sampleSeerUser, sampleSpectreUser, sampleWolfUser, samplePeerUser)
                            } else {
                                emptyList()
                            }
                        )
                    }
                    var profileFollowing by remember {
                        mutableStateOf(
                            if (socialRepository == null) {
                                listOf(sampleVillagerUser, sampleSeerUser, sampleArchitectUser)
                            } else {
                                emptyList()
                            }
                        )
                    }

                    LaunchedEffect(socialRepository, runtimeUser?.id) {
                        val repository = socialRepository ?: return@LaunchedEffect
                        val userId = runtimeUser?.id ?: return@LaunchedEffect
                        runCatching {
                            val posts = repository.getProfilePosts(userId)
                            val followers = repository.getFollowers(userId)
                            val following = repository.getFollowing(userId)
                            Triple(posts, followers, following)
                        }.onSuccess { (posts, followers, following) ->
                            ownProfilePosts = posts.map(socialPostToUi)
                            profileFollowers = followers.map {
                                socialUserToUi(it, it.id)
                            }
                            profileFollowing = following.map {
                                socialUserToUi(it, it.id)
                            }
                        }
                    }

                    // State Saldo Koin & Timer Claim 30 Menit
                    var coinBalance by remember { mutableStateOf(1250 + welcomeRewardCoins) }
                    var remainingClaimSeconds by remember { mutableStateOf(0) } // 0 = Ready!

                    LaunchedEffect(remainingClaimSeconds) {
                        if (remainingClaimSeconds > 0) {
                            delay(1000)
                            remainingClaimSeconds -= 1
                        }
                    }

                    val isClaimReady = remainingClaimSeconds == 0
                    val timerMinutes = remainingClaimSeconds / 60
                    val timerSecs = remainingClaimSeconds % 60
                    val cooldownTimerFormatted = "${timerMinutes.toString().padStart(2, '0')}:${timerSecs.toString().padStart(2, '0')}"

                    val topInset = LocalAppInsets.current.top
                    val effectiveTop = if (topInset > 0.dp) topInset else 0.dp

                    val hasDetailScreen = activeAuthorProfile != null ||
                        activePostForDetail != null || postRepostersState != null ||
                        profileConnectionsState != null || activeChatRoom != null ||
                        activeGiftRecipient != null || isShopOpen
                    val currentDestination = when {
                        isShopOpen -> AppDestination.Shop
                        activeGiftRecipient != null -> AppDestination.Gift
                        profileConnectionsState != null -> AppDestination.Connections
                        activeAuthorProfile != null -> AppDestination.Profile
                        postRepostersState != null -> AppDestination.Reposters
                        activePostForDetail != null -> AppDestination.PostDetail
                        activeChatRoom != null -> AppDestination.ChatRoom
                        else -> AppDestination.Main
                    }

                    // Intercept Android hardware system back button & gesture to route to previous screen
                    studio.shared.environment.SystemBackHandler(enabled = hasDetailScreen) {
                        when {
                            isShopOpen -> isShopOpen = false
                            activeGiftRecipient != null -> activeGiftRecipient = null
                            profileConnectionsState != null -> profileConnectionsState = null
                            activeAuthorProfile != null -> activeAuthorProfile = null
                            postRepostersState != null -> postRepostersState = null
                            activePostForDetail != null -> activePostForDetail = null
                            activeChatRoom != null -> activeChatRoom = null
                        }
                    }

                    SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = currentDestination,
                            transitionSpec = {
                                when {
                                    initialState == AppDestination.Main &&
                                        targetState == AppDestination.PostDetail -> {
                                        (slideInVertically(tween(350)) { it / 4 } +
                                            fadeIn(tween(350))) togetherWith fadeOut(tween(350))
                                    }

                                    initialState == AppDestination.PostDetail &&
                                        targetState == AppDestination.Main -> {
                                        fadeIn(tween(350)) togetherWith
                                            (slideOutVertically(tween(350)) { it / 4 } +
                                                fadeOut(tween(350)))
                                    }

                                    initialState == AppDestination.Main &&
                                        targetState == AppDestination.ChatRoom -> {
                                        fadeIn(tween(160, delayMillis = 70)) togetherWith
                                            fadeOut(tween(90))
                                    }

                                    initialState == AppDestination.ChatRoom &&
                                        targetState == AppDestination.Main -> {
                                        fadeIn(tween(150, delayMillis = 45)) togetherWith
                                            fadeOut(tween(100))
                                    }

                                    else -> {
                                        fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                                            fadeOut(tween(160))
                                    }
                                }
                            },
                            label = "ExpressiveScreenTransition"
                        ) outerTransition@ { destination ->
                        when (destination) {
                            AppDestination.Reposters -> {
                                val repostersState =
                                    postRepostersState ?: return@outerTransition
                                PostRepostersScreen(
                                    state = repostersState,
                                    onAction = { action ->
                                        when (action) {
                                            PostRepostersAction.BackClicked -> {
                                                postRepostersState = null
                                            }
                                            is PostRepostersAction.UserClicked -> {
                                                activeAuthorProfile =
                                                    repostersState.users.firstOrNull {
                                                        it.id == action.userId
                                                    }
                                                postRepostersState = null
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            AppDestination.Connections -> {
                                val connectionsState = profileConnectionsState ?: return@outerTransition
                                ProfileConnectionsScreen(
                                    state = connectionsState,
                                    onAction = { action ->
                                        when (action) {
                                            ProfileConnectionsAction.BackClicked -> {
                                                profileConnectionsState = null
                                            }
                                            is ProfileConnectionsAction.SelectTab -> {
                                                profileConnectionsState = connectionsState.copy(
                                                    selectedTab = action.tab
                                                )
                                            }
                                            is ProfileConnectionsAction.RemoveFollower -> {
                                                val removedUserId = action.userId
                                                profileFollowers = profileFollowers.filterNot {
                                                    it.id == removedUserId
                                                }
                                                profileConnectionsState = connectionsState.copy(
                                                    followers = profileFollowers
                                                )
                                                socialRepository?.let { repository ->
                                                    identityScope.launch {
                                                        runCatching {
                                                            repository.removeFollower(removedUserId)
                                                        }.onFailure {
                                                            runCatching {
                                                                repository.getFollowers(
                                                                    runtimeUser?.id ?: return@launch
                                                                )
                                                            }.onSuccess { users ->
                                                                profileFollowers = users.map {
                                                                    socialUserToUi(it, it.id)
                                                                }
                                                                profileConnectionsState =
                                                                    profileConnectionsState?.copy(
                                                                        followers = profileFollowers
                                                                    )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            is ProfileConnectionsAction.Unfollow -> {
                                                val unfollowedUserId = action.userId
                                                profileFollowing = profileFollowing.filterNot {
                                                    it.id == unfollowedUserId
                                                }
                                                profileConnectionsState = connectionsState.copy(
                                                    following = profileFollowing
                                                )
                                                socialRepository?.let { repository ->
                                                    identityScope.launch {
                                                        runCatching {
                                                            repository.setFollowing(
                                                                unfollowedUserId,
                                                                false
                                                            )
                                                        }.onFailure {
                                                            runCatching {
                                                                repository.getFollowing(
                                                                    runtimeUser?.id ?: return@launch
                                                                )
                                                            }.onSuccess { users ->
                                                                profileFollowing = users.map {
                                                                    socialUserToUi(it, it.id)
                                                                }
                                                                profileConnectionsState =
                                                                    profileConnectionsState?.copy(
                                                                        following = profileFollowing
                                                                    )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            is ProfileConnectionsAction.UserClicked -> {
                                                val selectedUser = (
                                                    connectionsState.followers +
                                                        connectionsState.following
                                                    ).firstOrNull { it.id == action.userId }
                                                if (selectedUser != null) {
                                                    profileConnectionsState = null
                                                    activeAuthorProfile = selectedUser
                                                }
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            AppDestination.Shop -> {
                                Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                    ShopScreen(
                                        currentCoins = coinBalance,
                                        onAction = { action ->
                                            when (action) {
                                                ShopScreenAction.BackClicked -> isShopOpen = false
                                                is ShopScreenAction.BuyPackage -> {
                                                    coinBalance += 500
                                                    isShopOpen = false
                                                }
                                                is ShopScreenAction.SubscribeVerified -> {
                                                    isShopOpen = false
                                                }
                                            }
                                        }
                                    )
                                }
                            }
                            AppDestination.Gift -> {
                                val recipient = activeGiftRecipient ?: samplePeerUser
                                Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                    GiftScreen(
                                        recipientUser = recipient,
                                        onAction = { action ->
                                            when (action) {
                                                GiftScreenAction.BackClicked -> activeGiftRecipient = null
                                                else -> {}
                                            }
                                        }
                                    )
                                }
                            }
                            AppDestination.PostDetail -> {
                                val post = activePostForDetail ?: samplePosts.first()
                                var detailState by remember(post.id) {
                                    mutableStateOf(
                                        PostDetailState(
                                            post = post,
                                            comments = if (socialRepository == null) {
                                                listOf(
                                                    Comment(
                                                        id = "c1",
                                                        postId = post.id,
                                                        author = samplePeerUser,
                                                        content = "Keren sekali indikator morphing Material 3-nya!",
                                                        createdAtFormatted = "5m ago"
                                                    )
                                                )
                                            } else {
                                                emptyList()
                                            },
                                            isInitialCommentsLoading =
                                                socialRepository != null
                                        )
                                    )
                                }
                                var commentSnapshotAt by remember(post.id) {
                                    mutableStateOf(0L)
                                }
                                var nextCommentCursorAt by remember(post.id) {
                                    mutableStateOf<Long?>(null)
                                }
                                var nextCommentCursorId by remember(post.id) {
                                    mutableStateOf<String?>(null)
                                }
                                var liveCommentCursorAt by remember(post.id) {
                                    mutableStateOf(0L)
                                }
                                var liveCommentCursorId by remember(post.id) {
                                    mutableStateOf("")
                                }
                                LaunchedEffect(socialRepository, post.id) {
                                    if (socialRepository != null) {
                                        runCatching {
                                            socialRepository.getCommentsPage(post.id)
                                        }.onSuccess { page ->
                                            commentSnapshotAt = page.snapshotAt
                                            liveCommentCursorAt = page.snapshotAt
                                            liveCommentCursorId = ""
                                            nextCommentCursorAt =
                                                page.nextCursorCreatedAt
                                            nextCommentCursorId =
                                                page.nextCursorCommentId
                                            val comments = page.comments
                                            detailState = detailState.copy(
                                                comments = comments
                                                    .asReversed()
                                                    .map(socialCommentToUi),
                                                isInitialCommentsLoading = false,
                                                hasMoreComments = page.hasMore
                                            )
                                        }.onFailure {
                                            detailState = detailState.copy(
                                                isInitialCommentsLoading = false
                                            )
                                        }
                                    }
                                }
                                LaunchedEffect(
                                    socialRepository,
                                    post.id,
                                    commentSnapshotAt,
                                    isAppInForeground
                                ) {
                                    val repository =
                                        socialRepository ?: return@LaunchedEffect
                                    if (
                                        commentSnapshotAt <= 0L ||
                                        !isAppInForeground
                                    ) {
                                        return@LaunchedEffect
                                    }
                                    while (true) {
                                        delay(4_000)
                                        runCatching {
                                            repository.getNewComments(
                                                postId = post.id,
                                                cursorCreatedAt =
                                                    liveCommentCursorAt,
                                                cursorCommentId =
                                                    liveCommentCursorId
                                            )
                                        }.onSuccess { comments ->
                                            if (comments.isNotEmpty()) {
                                                val newest = comments.last()
                                                liveCommentCursorAt =
                                                    newest.createdAt
                                                liveCommentCursorId = newest.id
                                                detailState = detailState.copy(
                                                    comments = (
                                                        detailState.comments +
                                                            comments.map(
                                                                socialCommentToUi
                                                            )
                                                        ).distinctBy { it.id }
                                                )
                                            }
                                        }
                                    }
                                }
                                Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                    PostDetailScreen(
                                        state = detailState,
                                        showGift = post.author.id != (runtimeUser?.id ?: sampleAuthor.id),
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@outerTransition,
                                        onAction = { action ->
                                            when (action) {
                                                PostDetailAction.BackClicked -> activePostForDetail = null
                                                is PostDetailAction.UpdateInput -> detailState = detailState.copy(commentInputText = action.text)
                                                is PostDetailAction.SetReplyTarget -> detailState = detailState.copy(replyingToComment = action.comment)
                                                PostDetailAction.SubmitComment -> {
                                                    if (detailState.commentInputText.isNotBlank()) {
                                                        val parentId = detailState.replyingToComment?.id
                                                        val content = detailState.commentInputText
                                                        if (socialRepository == null) {
                                                            val newComment = Comment(
                                                                id = "c_${System.currentTimeMillis()}",
                                                                postId = post.id,
                                                                parentCommentId = parentId,
                                                                author = sampleAuthor,
                                                                content = content,
                                                                createdAtFormatted = "Just now"
                                                            )
                                                            detailState = detailState.copy(
                                                                comments = detailState.comments + newComment,
                                                                commentInputText = "",
                                                                replyingToComment = null
                                                            )
                                                        } else {
                                                            identityScope.launch {
                                                                runCatching {
                                                                    socialRepository.createComment(
                                                                        postId = post.id,
                                                                        parentCommentId = parentId,
                                                                        content = content
                                                                    )
                                                                }.onSuccess { created ->
                                                                    detailState = detailState.copy(
                                                                        comments = (
                                                                            detailState.comments +
                                                                                socialCommentToUi(created)
                                                                            ).distinctBy { it.id },
                                                                        commentInputText = "",
                                                                        replyingToComment = null
                                                                    )
                                                                }
                                                            }
                                                        }
                                                    }
                                                }
                                                PostDetailAction.LoadMoreComments -> {
                                                    val cursorAt =
                                                        nextCommentCursorAt
                                                    val cursorId =
                                                        nextCommentCursorId
                                                    if (
                                                        socialRepository != null &&
                                                        cursorAt != null &&
                                                        cursorId != null &&
                                                        !detailState
                                                            .isLoadingMoreComments
                                                    ) {
                                                        detailState =
                                                            detailState.copy(
                                                                isLoadingMoreComments =
                                                                    true
                                                            )
                                                        identityScope.launch {
                                                            runCatching {
                                                                socialRepository
                                                                    .getCommentsPage(
                                                                        postId = post.id,
                                                                        snapshotAt =
                                                                            commentSnapshotAt,
                                                                        cursorCreatedAt =
                                                                            cursorAt,
                                                                        cursorCommentId =
                                                                            cursorId
                                                                    )
                                                            }.onSuccess { page ->
                                                                nextCommentCursorAt =
                                                                    page.nextCursorCreatedAt
                                                                nextCommentCursorId =
                                                                    page.nextCursorCommentId
                                                                detailState =
                                                                    detailState.copy(
                                                                        comments = (
                                                                            page.comments
                                                                                .asReversed()
                                                                                .map(
                                                                                    socialCommentToUi
                                                                                ) +
                                                                                detailState.comments
                                                                            ).distinctBy {
                                                                                it.id
                                                                            },
                                                                        hasMoreComments =
                                                                            page.hasMore,
                                                                        isLoadingMoreComments =
                                                                            false
                                                                    )
                                                            }.onFailure {
                                                                detailState =
                                                                    detailState.copy(
                                                                        isLoadingMoreComments =
                                                                            false
                                                                    )
                                                            }
                                                        }
                                                    }
                                                }
                                                is PostDetailAction.ToggleCommentLike -> {
                                                    detailState = detailState.copy(
                                                        comments = detailState.comments.map { c ->
                                                            if (c.id == action.commentId) {
                                                                val newLiked = !c.isLikedByMe
                                                                c.copy(
                                                                    isLikedByMe = newLiked,
                                                                    likesCount = if (newLiked) c.likesCount + 1 else c.likesCount - 1
                                                                )
                                                            } else c
                                                        }
                                                    )
                                                    if (socialRepository != null) {
                                                        val liked = detailState.comments
                                                            .firstOrNull { it.id == action.commentId }
                                                            ?.isLikedByMe
                                                            ?: false
                                                        identityScope.launch {
                                                            runCatching {
                                                                socialRepository.setCommentLike(
                                                                    action.commentId,
                                                                    liked
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                else -> {}
                                            }
                                        }
                                    )
                                }
                            }
                            AppDestination.ChatRoom -> {
                                val currentRoom = activeChatRoom ?: sampleRooms.first()
                                var roomState by remember(currentRoom.roomId) {
                                    mutableStateOf(
                                        ChatRoomState(
                                            roomId = currentRoom.roomId,
                                            peerUser = currentRoom.peerUser,
                                            messages = listOf(
                                                ChatMessage(
                                                    id = "m1",
                                                    roomId = currentRoom.roomId,
                                                    sender = currentRoom.peerUser,
                                                    text = currentRoom.lastMessageText,
                                                    timestampFormatted = currentRoom.lastMessageTimeFormatted,
                                                    isMine = false
                                                )
                                            )
                                        )
                                    )
                                }
                                Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                    ChatRoomScreen(
                                        state = roomState,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@outerTransition,
                                        onAction = { action ->
                                            when (action) {
                                                ChatRoomAction.BackClicked -> activeChatRoom = null
                                                is ChatRoomAction.UpdateInput -> roomState = roomState.copy(inputText = action.text)
                                                ChatRoomAction.PickMedia -> {
                                                    roomState = roomState.copy(selectedMediaLabel = "image-preview.jpg")
                                                }
                                                ChatRoomAction.StartVoiceNote -> {
                                                    roomState = roomState.copy(isRecording = true)
                                                }
                                                ChatRoomAction.CancelVoiceNote -> {
                                                    roomState = roomState.copy(isRecording = false)
                                                }
                                                ChatRoomAction.StopVoiceNote -> {
                                                    val voiceMessage = ChatMessage(
                                                        id = "voice_${System.currentTimeMillis()}",
                                                        roomId = currentRoom.roomId,
                                                        sender = sampleAuthor,
                                                        text = "🎙 Voice note",
                                                        timestampFormatted = "Just now",
                                                        isMine = true
                                                    )
                                                    roomState = roomState.copy(
                                                        messages = roomState.messages + voiceMessage,
                                                        isRecording = false
                                                    )
                                                }
                                                ChatRoomAction.SendMessage -> {
                                                    if (roomState.inputText.isNotBlank() || roomState.selectedMediaLabel != null) {
                                                        val newMsg = ChatMessage(
                                                            id = "m_${System.currentTimeMillis()}",
                                                            roomId = currentRoom.roomId,
                                                            sender = sampleAuthor,
                                                            text = roomState.inputText.ifBlank {
                                                                "🖼 ${roomState.selectedMediaLabel}"
                                                            },
                                                            timestampFormatted = "Just now",
                                                            isMine = true
                                                        )
                                                        roomState = roomState.copy(
                                                            messages = roomState.messages + newMsg,
                                                            inputText = "",
                                                            selectedMediaLabel = null
                                                        )
                                                    }
                                                }
                                                else -> {}
                                            }
                                        }
                                    )
                                }
                            }
                            AppDestination.Profile -> {
                                val targetUser = activeAuthorProfile ?: sampleAuthor
                                val profileState = ProfileState(
                                    user = targetUser,
                                    isFollowing = profileFollowing.any { it.id == targetUser.id },
                                    isSelf = targetUser.id == runtimeUser?.id,
                                    posts = activeProfilePosts
                                )
                                Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                    ProfileScreen(
                                        state = profileState,
                                        onAction = { action ->
                                            when (action) {
                                                ProfileAction.BackClicked -> activeAuthorProfile = null
                                                ProfileAction.ToggleFollow -> {
                                                    val following = !profileState.isFollowing
                                                    profileFollowing =
                                                        if (following) {
                                                            (profileFollowing + targetUser)
                                                                .distinctBy { it.id }
                                                        } else {
                                                            profileFollowing.filterNot {
                                                                it.id == targetUser.id
                                                            }
                                                        }
                                                    socialRepository?.let { repository ->
                                                        identityScope.launch {
                                                            runCatching {
                                                                repository.setFollowing(
                                                                    targetUser.id,
                                                                    following
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                                else -> {}
                                            }
                                        }
                                    )
                                }
                            }
                            AppDestination.Main -> {
                                Box(modifier = Modifier.fillMaxSize()) {
                                AnimatedContent(
                                    targetState = selectedNavIndex,
                                    transitionSpec = {
                                        fadeIn(tween(220, easing = FastOutSlowInEasing)) togetherWith
                                            fadeOut(tween(180, easing = FastOutSlowInEasing))
                                    },
                                    label = "TabTransition",
                                    modifier = Modifier.fillMaxSize()
                                ) tabTransition@ { tabIndex ->
                                        when (tabIndex) {
                                            0 -> TimelineScreen(
                                                state = timelineState,
                                                persistentListStates = timelineListStates,
                                                sharedTransitionScope = this@SharedTransitionLayout,
                                                animatedVisibilityScope = this@outerTransition,
                                                onAction = { action ->
                                                    when (action) {
                                                        is TimelineAction.OpenComment -> {
                                                            activePostForDetail = timelineState.posts.find { it.id == action.postId } ?: samplePosts.first()
                                                        }
                                                        is TimelineAction.SendGift -> {
                                                            val post = timelineState.posts.find { it.id == action.postId }
                                                            activeGiftRecipient = post?.author ?: samplePeerUser
                                                        }
                                                        is TimelineAction.ReportPost -> {
                                                            timelineState = timelineState.copy(
                                                                posts = timelineState.posts.filterNot {
                                                                    it.id == action.postId
                                                                }
                                                            )
                                                            if (socialRepository != null) {
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.reportPost(action.postId)
                                                                    }.onFailure {
                                                                        runCatching { socialRepository.getTimeline() }
                                                                            .onSuccess { posts ->
                                                                                timelineState = timelineState.copy(
                                                                                    posts = posts.map(socialPostToUi)
                                                                                )
                                                                            }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.ChatUser -> {
                                                            val peer = timelineState.posts
                                                                .firstOrNull {
                                                                    it.author.id == action.authorId
                                                                }
                                                                ?.author ?: return@TimelineScreen
                                                            val room = messageRooms.firstOrNull {
                                                                it.peerUser.id == peer.id
                                                            } ?: DirectMessageRoom(
                                                                roomId = "room-${peer.id}",
                                                                peerUser = peer,
                                                                lastMessageText = "",
                                                                lastMessageTimeFormatted = ""
                                                            ).also {
                                                                messageRooms = listOf(it) + messageRooms
                                                            }
                                                            activeChatRoom = room
                                                        }
                                                        is TimelineAction.DeletePost -> {
                                                            timelineState = timelineState.copy(
                                                                posts = timelineState.posts.filterNot {
                                                                    it.id == action.postId
                                                                }
                                                            )
                                                            ownProfilePosts = ownProfilePosts.filterNot {
                                                                it.id == action.postId
                                                            }
                                                            if (socialRepository != null) {
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.deletePost(action.postId)
                                                                    }.onFailure {
                                                                        runCatching { socialRepository.getTimeline() }
                                                                            .onSuccess { posts ->
                                                                                timelineState = timelineState.copy(
                                                                                    posts = posts.map(socialPostToUi)
                                                                                )
                                                                            }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.AuthorClicked -> {
                                                            val selectedUser = timelineState.posts
                                                                .firstOrNull {
                                                                    it.author.id == action.authorId
                                                                }
                                                                ?.author ?: return@TimelineScreen
                                                            activeAuthorProfile = selectedUser
                                                            activeProfilePosts = timelineState.posts.filter {
                                                                it.author.id == selectedUser.id
                                                            }
                                                            socialRepository?.let { repository ->
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        repository.getProfilePosts(
                                                                            selectedUser.id
                                                                        )
                                                                    }.onSuccess { posts ->
                                                                        activeProfilePosts =
                                                                            posts.map(socialPostToUi)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.ToggleLike -> {
                                                            val currentPost = timelineState.posts
                                                                .firstOrNull { it.id == action.postId }
                                                                ?: return@TimelineScreen
                                                            val liked = !currentPost.isLikedByMe
                                                            timelineState = timelineState.copy(
                                                                posts = timelineState.posts.map { p ->
                                                                    if (p.id == action.postId) p.copy(isLikedByMe = !p.isLikedByMe, likesCount = if (p.isLikedByMe) p.likesCount - 1 else p.likesCount + 1)
                                                                    else p
                                                                }
                                                            )
                                                            if (socialRepository != null) {
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.setPostLike(action.postId, liked)
                                                                    }.onFailure {
                                                                        runCatching { socialRepository.getTimeline() }
                                                                            .onSuccess { posts ->
                                                                                timelineState = timelineState.copy(
                                                                                    posts = posts.map(socialPostToUi)
                                                                                )
                                                                            }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.ToggleRepost -> {
                                                            val currentPost = timelineState.posts
                                                                .firstOrNull { it.id == action.postId }
                                                                ?: return@TimelineScreen
                                                            if (
                                                                currentPost.author.id ==
                                                                timelineState.viewerUserId
                                                            ) {
                                                                postRepostersState =
                                                                    PostRepostersState(
                                                                        post = currentPost,
                                                                        isLoading =
                                                                            socialRepository != null
                                                                    )
                                                                if (socialRepository != null) {
                                                                    identityScope.launch {
                                                                        runCatching {
                                                                            socialRepository
                                                                                .getPostReposters(
                                                                                    currentPost.id
                                                                                )
                                                                        }.onSuccess { users ->
                                                                            postRepostersState =
                                                                                PostRepostersState(
                                                                                    post = currentPost,
                                                                                    users = users.map {
                                                                                        socialUserToUi(
                                                                                            it,
                                                                                            it.id
                                                                                        )
                                                                                    },
                                                                                    isLoading = false
                                                                                )
                                                                        }.onFailure { failure ->
                                                                            postRepostersState =
                                                                                PostRepostersState(
                                                                                    post = currentPost,
                                                                                    isLoading = false,
                                                                                    errorMessage =
                                                                                        failure.message
                                                                                            ?: "Daftar repost belum dapat dimuat."
                                                                                )
                                                                        }
                                                                    }
                                                                }
                                                                return@TimelineScreen
                                                            }
                                                            if (!currentPost.isRepostedByMe) {
                                                                timelineState = timelineState.copy(
                                                                    repostTarget = currentPost,
                                                                    repostDraftContent = ""
                                                                )
                                                                return@TimelineScreen
                                                            }
                                                            val reposted = !currentPost.isRepostedByMe
                                                            timelineState = timelineState.copy(
                                                                posts = timelineState.posts.map { post ->
                                                                    if (post.id == action.postId) {
                                                                        post.copy(
                                                                            isRepostedByMe = reposted,
                                                                            repostsCount = (
                                                                                post.repostsCount +
                                                                                    if (reposted) 1 else -1
                                                                                ).coerceAtLeast(0)
                                                                        )
                                                                    } else post
                                                                }
                                                            )
                                                            if (socialRepository != null) {
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.setPostRepost(action.postId, reposted)
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.UpdateRepostDraft -> {
                                                            timelineState = timelineState.copy(
                                                                repostDraftContent = action.text
                                                            )
                                                        }
                                                        TimelineAction.CloseRepostComposer -> {
                                                            timelineState = timelineState.copy(
                                                                repostTarget = null,
                                                                repostDraftContent = ""
                                                            )
                                                        }
                                                        TimelineAction.PublishRepost -> {
                                                            val target = timelineState.repostTarget
                                                            val quote = timelineState.repostDraftContent.trim()
                                                            if (
                                                                target != null &&
                                                                quote.isNotBlank() &&
                                                                socialRepository != null &&
                                                                !timelineState.isPublishingRepost
                                                            ) {
                                                                timelineState = timelineState.copy(
                                                                    isPublishingRepost = true
                                                                )
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.createQuotePost(
                                                                            originalPostId = target.id,
                                                                            quoteText = quote
                                                                        ).also {
                                                                            socialRepository.setPostRepost(
                                                                                target.id,
                                                                                true
                                                                            )
                                                                        }
                                                                    }.onSuccess { created ->
                                                                        timelineState = timelineState.copy(
                                                                            posts = listOf(
                                                                                socialPostToUi(created).copy(
                                                                                    originalPost = target
                                                                                )
                                                                            ) + timelineState.posts.map { post ->
                                                                                if (post.id == target.id) {
                                                                                    post.copy(
                                                                                        isRepostedByMe = true,
                                                                                        repostsCount =
                                                                                            post.repostsCount + 1
                                                                                    )
                                                                                } else {
                                                                                    post
                                                                                }
                                                                            },
                                                                            repostTarget = null,
                                                                            repostDraftContent = "",
                                                                            isPublishingRepost = false
                                                                        )
                                                                    }.onFailure {
                                                                        timelineState = timelineState.copy(
                                                                            isPublishingRepost = false
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        TimelineAction.Refresh -> {
                                                            if (
                                                                socialRepository != null &&
                                                                !timelineState.isRefreshing
                                                            ) {
                                                                timelineState = timelineState.copy(
                                                                    isRefreshing = true
                                                                )
                                                                identityScope.launch {
                                                                    runCatching {
                                                                        socialRepository.getTimeline()
                                                                    }.onSuccess { posts ->
                                                                        timelineState = timelineState.copy(
                                                                            posts = posts.map(socialPostToUi),
                                                                            isRefreshing = false
                                                                        )
                                                                    }.onFailure {
                                                                        timelineState = timelineState.copy(
                                                                            isRefreshing = false
                                                                        )
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        is TimelineAction.UpdateDraftContent -> timelineState = timelineState.copy(draftPostContent = action.text)
                                                        TimelineAction.PublishPost -> {
                                                            if (timelineState.draftPostContent.isNotBlank()) {
                                                                val content = timelineState.draftPostContent
                                                                if (socialRepository == null) {
                                                                    val newPost = Post(
                                                                        id = "p_${System.currentTimeMillis()}",
                                                                        author = sampleAuthor,
                                                                        content = content,
                                                                        createdAtFormatted = "Just now"
                                                                    )
                                                                    timelineState = timelineState.copy(
                                                                        posts = listOf(newPost) + timelineState.posts,
                                                                        draftPostContent = "",
                                                                        isPostModalOpen = false
                                                                    )
                                                                } else {
                                                                    timelineState = timelineState.copy(isPublishing = true)
                                                                    identityScope.launch {
                                                                        runCatching {
                                                                            socialRepository.createPost(content)
                                                                    }.onSuccess { created ->
                                                                        val createdUi =
                                                                            socialPostToUi(created)
                                                                        ownProfilePosts =
                                                                            listOf(createdUi) +
                                                                                ownProfilePosts.filterNot {
                                                                                    it.id == createdUi.id
                                                                                }
                                                                        val refreshedPosts = runCatching {
                                                                            socialRepository.getTimeline()
                                                                            }.getOrNull()
                                                                            timelineState = timelineState.copy(
                                                                                posts = refreshedPosts
                                                                                    ?.map(socialPostToUi)
                                                                                    ?: (
                                                                                        listOf(createdUi) +
                                                                                            timelineState.posts
                                                                                        ).distinctBy { it.id },
                                                                                draftPostContent = "",
                                                                                isPostModalOpen = false,
                                                                                isPublishing = false
                                                                            )
                                                                        }.onFailure {
                                                                            timelineState = timelineState.copy(
                                                                                isPublishing = false
                                                                            )
                                                                        }
                                                                    }
                                                                }
                                                            }
                                                        }
                                                        TimelineAction.ClosePostModal -> timelineState = timelineState.copy(isPostModalOpen = false)
                                                        else -> {}
                                                    }
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            1 -> MessageListScreen(
                                                state = ChatListState(rooms = messageRooms),
                                                sharedTransitionScope = this@SharedTransitionLayout,
                                                animatedVisibilityScope = this@outerTransition,
                                                onAction = { action ->
                                                    when (action) {
                                                        is ChatListAction.RoomClicked -> {
                                                            activeChatRoom =
                                                                messageRooms.find {
                                                                    it.roomId == action.roomId
                                                                }
                                                        }
                                                        is ChatListAction.ArchiveRoom -> {
                                                            messageRooms = messageRooms.map { room ->
                                                                if (room.roomId == action.roomId) {
                                                                    room.copy(isArchived = true)
                                                                } else {
                                                                    room
                                                                }
                                                            }
                                                        }
                                                        is ChatListAction.EndRoom -> {
                                                            messageRooms = messageRooms.filterNot {
                                                                it.roomId == action.roomId
                                                            }
                                                        }
                                                        else -> {}
                                                    }
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            2 -> NotificationScreen(
                                                state = NotificationState(
                                                    notifications = listOf(
                                                        NotificationItem(
                                                            id = "n1",
                                                            actor = samplePeerUser,
                                                            type = NotificationType.LIKE,
                                                            contentPreview = "menyukai postingan Anda tentang M3 Loading Indicator.",
                                                            createdAtFormatted = "5m ago"
                                                        )
                                                    )
                                                ),
                                                onAction = {},
                                                modifier = Modifier.fillMaxSize()
                                            )
                                            3 -> ProfileScreen(
                                                state = ProfileState(
                                                    user = (runtimeUser ?: sampleAuthor).copy(
                                                        followersCount = profileFollowers.size,
                                                        followingCount = profileFollowing.size
                                                    ),
                                                    isSelf = true,
                                                    posts = timelineState.posts.filter { post ->
                                                        post.author.id == (runtimeUser?.id ?: sampleAuthor.id)
                                                    }.let {
                                                        if (socialRepository == null) it else ownProfilePosts
                                                    }
                                                ),
                                                onAction = { action ->
                                                    when (action) {
                                                        ProfileAction.SettingsClicked -> isSettingsOpen = true
                                                        ProfileAction.LogoutClicked -> {
                                                            val userId = runtimeUser?.id ?: localUserId
                                                            runtimeUser = null
                                                            authLandingState = AuthLandingState()
                                                            registerState = RegisterState()
                                                            coinSpinState = NewUserCoinSpinState()
                                                            authStage = AuthStage.Landing
                                                            selectedNavIndex = 0
                                                            identityScope.launch {
                                                                runCatching {
                                                                    identity.revokeSessions(userId)
                                                                }
                                                            }
                                                        }
                                                        ProfileAction.FollowersClicked -> {
                                                            profileConnectionsState = ProfileConnectionsState(
                                                                profileUser = runtimeUser ?: sampleAuthor,
                                                                selectedTab = ProfileConnectionTab.Followers,
                                                                followers = profileFollowers,
                                                                following = profileFollowing
                                                            )
                                                        }
                                                        ProfileAction.FollowingClicked -> {
                                                            profileConnectionsState = ProfileConnectionsState(
                                                                profileUser = runtimeUser ?: sampleAuthor,
                                                                selectedTab = ProfileConnectionTab.Following,
                                                                followers = profileFollowers,
                                                                following = profileFollowing
                                                            )
                                                        }
                                                        else -> {}
                                                    }
                                                },
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        }
                                    }

                                    if (!hasDetailScreen) {
                                        val bgColor = MaterialTheme.colorScheme.background
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                                .align(Alignment.BottomCenter)
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(
                                                            Color.Transparent,
                                                            bgColor
                                                        )
                                                    )
                                                )
                                        )

                                        // Floating navbar
                                        Box(
                                            contentAlignment = Alignment.BottomCenter,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .align(Alignment.BottomCenter)
                                        ) {
                                            CustomPillNavBar(
                                                items = listOf(
                                                    PillNavItem("Feed", NavHomeIcon),
                                                    PillNavItem("Pesan", NavMessagesIcon, badgeCount = 3),
                                                    PillNavItem("Notif", NavNotificationsIcon, showBadgeDot = true),
                                                    PillNavItem("Profil", NavProfileIcon)
                                                ),
                                                selectedIndex = selectedNavIndex,
                                                onItemSelected = { navIdx ->
                                                    if (navIdx != selectedNavIndex) selectedNavIndex = navIdx
                                                },
                                                onFabClick = {
                                                    timelineState = timelineState.copy(isPostModalOpen = true)
                                                },
                                                onHybridFabClick = {
                                                    if (isClaimReady) {
                                                        // Claim +50 Coins & Start 30 min cooldown (1800s)
                                                        coinBalance += 50
                                                        remainingClaimSeconds = 1800
                                                    } else {
                                                        // Open Shop Store
                                                        isShopOpen = true
                                                    }
                                                },
                                                isClaimReady = isClaimReady,
                                                cooldownTimerFormatted = cooldownTimerFormatted
                                            )
                                        }
                                    }
                                }
                            }
                        }
                        }
                    }
                }
            }
        }
    }
}
