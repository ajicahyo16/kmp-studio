package studio.registry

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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import studio.core.environment.AnimationScenario
import studio.core.environment.AnimationStep
import studio.registry.StudioPreviewState
import studio.previewdata.AuthPreviewData
import studio.previewdata.ProfileExamplePreviewData
import studio.previewdata.SocialPreviewData
import studio.previewdata.TimelinePreviewData
import studio.shared.domain.model.DirectMessageRoom
import studio.shared.domain.model.Post
import studio.shared.domain.model.User
import studio.shared.environment.LocalAppInsets
import studio.shared.ui.auth.RegisterAction
import studio.shared.ui.auth.RegisterScreen
import studio.shared.ui.auth.AuthLandingAction
import studio.shared.ui.auth.AuthLandingScreen
import studio.shared.ui.auth.NewUserCoinSpinAction
import studio.shared.ui.auth.NewUserCoinSpinScreen
import studio.shared.ui.chat.ChatListAction
import studio.shared.ui.chat.MessageListScreen
import studio.shared.ui.chat.ChatRoomAction
import studio.shared.ui.chat.ChatRoomScreen
import studio.shared.ui.components.CustomPillNavBar
import studio.shared.ui.components.PillNavItem
import studio.shared.ui.icons.NavHomeIcon
import studio.shared.ui.icons.NavMessagesIcon
import studio.shared.ui.icons.NavNotificationsIcon
import studio.shared.ui.icons.NavProfileIcon
import studio.shared.ui.notification.NotificationScreen
import studio.shared.ui.profile.ProfileAction
import studio.shared.ui.profile.ProfileConnectionTab
import studio.shared.ui.profile.ProfileConnectionsAction
import studio.shared.ui.profile.ProfileConnectionsScreen
import studio.shared.ui.profile.ProfileConnectionsState
import studio.shared.ui.profile.ProfileScreen
import studio.shared.ui.screens.examples.profile.ProfileExampleAction
import studio.shared.ui.screens.examples.profile.ProfileExampleScreen
import studio.shared.ui.screens.sandbox.navigation.NavigationSandboxScreen
import studio.shared.ui.screens.sandbox.runtime.RuntimeSandboxScreen
import studio.shared.ui.timeline.PostDetailAction
import studio.shared.ui.timeline.PostDetailScreen
import studio.shared.ui.timeline.TimelineAction
import studio.shared.ui.timeline.TimelineScreen
import studio.shared.ui.timeline.TimelineTab

/**
 * Template previews. `profile-example` is intentionally safe to delete after
 * replacing it with the consuming project's first real screen.
 */
object StudioScreenRegistry {
    val screens: List<StudioScreenDefinition> = listOf(
        studioScreen(
            id = "author-profile",
            name = "Author & User Profile",
            category = "Social Core",
            states = SocialPreviewData.profileStates,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            var connections by remember(initialState) {
                mutableStateOf<ProfileConnectionsState?>(null)
            }
            val topInset = LocalAppInsets.current.top
            val effectiveTop = if (topInset > 0.dp) topInset else 48.dp
            val activeConnections = connections
            if (activeConnections == null) {
                ProfileScreen(
                    state = state,
                    onAction = { action ->
                        emitEvent(action)
                        when (action) {
                            ProfileAction.ToggleFollow -> state = state.copy(isFollowing = !state.isFollowing)
                            ProfileAction.FollowersClicked -> {
                                connections = ProfileConnectionsState(
                                    profileUser = state.user,
                                    selectedTab = ProfileConnectionTab.Followers,
                                    followers = SocialPreviewData.connectionUsers,
                                    following = SocialPreviewData.connectionUsers.takeLast(4)
                                )
                            }
                            ProfileAction.FollowingClicked -> {
                                connections = ProfileConnectionsState(
                                    profileUser = state.user,
                                    selectedTab = ProfileConnectionTab.Following,
                                    followers = SocialPreviewData.connectionUsers,
                                    following = SocialPreviewData.connectionUsers.takeLast(4)
                                )
                            }
                            else -> {}
                        }
                    },
                    modifier = Modifier.padding(top = effectiveTop)
                )
            } else {
                ProfileConnectionsScreen(
                    state = activeConnections,
                    onAction = { action ->
                        emitEvent(action)
                        connections = when (action) {
                            ProfileConnectionsAction.BackClicked -> null
                            is ProfileConnectionsAction.SelectTab -> activeConnections.copy(selectedTab = action.tab)
                            is ProfileConnectionsAction.RemoveFollower -> activeConnections.copy(
                                followers = activeConnections.followers.filterNot { it.id == action.userId }
                            )
                            is ProfileConnectionsAction.Unfollow -> activeConnections.copy(
                                following = activeConnections.following.filterNot { it.id == action.userId }
                            )
                            is ProfileConnectionsAction.UserClicked -> activeConnections
                        }
                    },
                    modifier = Modifier.padding(top = effectiveTop)
                )
            }
        },
        studioScreen(
            id = "profile-connections",
            name = "Followers & Following",
            category = "Social Core",
            states = SocialPreviewData.connectionStates,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            val topInset = LocalAppInsets.current.top
            val effectiveTop = if (topInset > 0.dp) topInset else 48.dp
            ProfileConnectionsScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    state = when (action) {
                        ProfileConnectionsAction.BackClicked -> state
                        is ProfileConnectionsAction.SelectTab -> state.copy(selectedTab = action.tab)
                        is ProfileConnectionsAction.RemoveFollower -> state.copy(
                            followers = state.followers.filterNot { it.id == action.userId }
                        )
                        is ProfileConnectionsAction.Unfollow -> state.copy(
                            following = state.following.filterNot { it.id == action.userId }
                        )
                        is ProfileConnectionsAction.UserClicked -> state
                    }
                },
                modifier = Modifier.padding(top = effectiveTop)
            )
        },
        studioScreen(
            id = "chat-room",
            name = "Anonymous Chat Room",
            category = "Social Core",
            states = SocialPreviewData.chatStates,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            val topInset = LocalAppInsets.current.top
            val effectiveTop = if (topInset > 0.dp) topInset else 48.dp
            ChatRoomScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    when (action) {
                        is ChatRoomAction.UpdateInput -> state = state.copy(inputText = action.text)
                        ChatRoomAction.PickMedia -> state = state.copy(selectedMediaLabel = "image-preview.jpg")
                        ChatRoomAction.StartVoiceNote -> state = state.copy(isRecording = true)
                        ChatRoomAction.CancelVoiceNote -> state = state.copy(isRecording = false)
                        ChatRoomAction.StopVoiceNote -> {
                            val voiceMessage = studio.shared.domain.model.ChatMessage(
                                id = "voice-${System.currentTimeMillis()}",
                                roomId = state.roomId,
                                sender = state.peerUser,
                                text = "🎙 Voice note",
                                timestampFormatted = "Just now",
                                isMine = true
                            )
                            state = state.copy(
                                messages = state.messages + voiceMessage,
                                isRecording = false
                            )
                        }
                        ChatRoomAction.SendMessage -> {
                            val newMsg = studio.shared.domain.model.ChatMessage(
                                id = "msg-${System.currentTimeMillis()}",
                                roomId = state.roomId,
                                sender = state.peerUser,
                                text = state.inputText.ifBlank { "🖼 ${state.selectedMediaLabel}" },
                                timestampFormatted = "Just now",
                                isMine = true
                            )
                            state = state.copy(
                                messages = state.messages + newMsg,
                                inputText = "",
                                selectedMediaLabel = null
                            )
                        }
                        else -> {}
                    }
                },
                modifier = Modifier.padding(top = effectiveTop)
            )
        },
        studioScreen<studio.shared.ui.timeline.TimelineState>(
            id = "timeline-feed",
            name = "Timeline Social Feed",
            category = "Social Core",
            states = TimelinePreviewData.states,
        ) { initialTimelineState ->
            var state by remember(initialTimelineState) { mutableStateOf(initialTimelineState) }
            var selectedNavIndex by remember { mutableStateOf(0) }
            var activePostForDetail by remember { mutableStateOf<Post?>(null) }
            var activeAuthorProfile by remember { mutableStateOf<User?>(null) }
            var activeChatRoom by remember { mutableStateOf<DirectMessageRoom?>(null) }
            var lastNonNullChatRoom by remember { mutableStateOf<DirectMessageRoom?>(null) }
            val timelineListStates = remember {
                TimelineTab.entries.associateWith { LazyListState() }
            }

            val topInset = LocalAppInsets.current.top
            val effectiveTop = if (topInset > 0.dp) topInset else 48.dp

            val hasDetailScreen = activeAuthorProfile != null || activePostForDetail != null || activeChatRoom != null
            val currentDestination = when {
                activeAuthorProfile != null -> "profile"
                activePostForDetail != null -> "post_detail"
                activeChatRoom != null -> "chat_room"
                else -> "main"
            }

            @OptIn(ExperimentalSharedTransitionApi::class)
            SharedTransitionLayout(modifier = Modifier.fillMaxSize()) {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        when {
                            initialState == "main" && targetState == "post_detail" -> {
                                (slideInVertically(tween(350)) { it / 4 } +
                                    fadeIn(tween(350))) togetherWith fadeOut(tween(350))
                            }

                            initialState == "post_detail" && targetState == "main" -> {
                                fadeIn(tween(350)) togetherWith
                                    (slideOutVertically(tween(350)) { it / 4 } +
                                        fadeOut(tween(350)))
                            }

                            initialState == "main" && targetState == "chat_room" -> {
                                fadeIn(tween(160, delayMillis = 70)) togetherWith
                                    fadeOut(tween(90))
                            }

                            initialState == "chat_room" && targetState == "main" -> {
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
                                "chat_room" -> {
                                    val currentRoom = activeChatRoom ?: lastNonNullChatRoom
                                    if (currentRoom != null) {
                                        var roomState by remember(currentRoom) {
                                            mutableStateOf(
                                                studio.shared.ui.chat.ChatRoomState(
                                                    roomId = currentRoom.roomId,
                                                    peerUser = currentRoom.peerUser,
                                                    messages = listOf(
                                                        studio.shared.domain.model.ChatMessage(
                                                            id = "m1",
                                                            roomId = currentRoom.roomId,
                                                            sender = currentRoom.peerUser,
                                                            text = currentRoom.lastMessageText,
                                                            timestampFormatted = currentRoom.lastMessageTimeFormatted,
                                                            isMine = false
                                                        ),
                                                        studio.shared.domain.model.ChatMessage(
                                                            id = "m2",
                                                            roomId = currentRoom.roomId,
                                                            sender = SocialPreviewData.sampleUser,
                                                            text = "Halo @${currentRoom.peerUser.username}! Salam kenal di KMP Studio.",
                                                            timestampFormatted = "Just now",
                                                            isMine = true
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
                                                    emitEvent(action)
                                                    when (action) {
                                                        ChatRoomAction.BackClicked -> activeChatRoom = null
                                                        is ChatRoomAction.UpdateInput -> roomState = roomState.copy(inputText = action.text)
                                                        ChatRoomAction.PickMedia -> roomState = roomState.copy(selectedMediaLabel = "image-preview.jpg")
                                                        ChatRoomAction.StartVoiceNote -> roomState = roomState.copy(isRecording = true)
                                                        ChatRoomAction.CancelVoiceNote -> roomState = roomState.copy(isRecording = false)
                                                        ChatRoomAction.StopVoiceNote -> {
                                                            val voiceMessage = studio.shared.domain.model.ChatMessage(
                                                                id = "voice_${System.currentTimeMillis()}",
                                                                roomId = currentRoom.roomId,
                                                                sender = SocialPreviewData.sampleUser,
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
                                                                val newMsg = studio.shared.domain.model.ChatMessage(
                                                                    id = "m_${System.currentTimeMillis()}",
                                                                    roomId = currentRoom.roomId,
                                                                    sender = SocialPreviewData.sampleUser,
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
                                }
                                "profile" -> {
                                    val targetUser = activeAuthorProfile ?: SocialPreviewData.sampleUser
                                    val profileState = studio.shared.ui.profile.ProfileState(
                                        user = targetUser,
                                        isFollowing = false
                                    )
                                    Box(modifier = Modifier.fillMaxSize().padding(top = effectiveTop)) {
                                        ProfileScreen(
                                            state = profileState,
                                            onAction = { action ->
                                                emitEvent(action)
                                                when (action) {
                                                    ProfileAction.BackClicked -> activeAuthorProfile = null
                                                    ProfileAction.ToggleFollow -> {}
                                                    else -> {}
                                                }
                                            }
                                        )
                                    }
                                }
                                "post_detail" -> {
                                    val targetPost = activePostForDetail ?: state.posts.first()
                                    val postDetailState = studio.shared.ui.timeline.PostDetailState(
                                        post = targetPost,
                                        comments = listOf(
                                            studio.shared.domain.model.Comment(
                                                id = "c1",
                                                postId = targetPost.id,
                                                author = studio.shared.domain.model.User(
                                                    id = "user-2",
                                                    anonId = "anon-2",
                                                    username = "OracleMaster",
                                                    avatarSpec = studio.shared.domain.model.AvatarSpec("oracle", backgroundHex = "#EC4899"),
                                                    points = 2500
                                                ),
                                                content = "Setuju banget! Komponen sosial KMP ini bekerja dengan sangat cepat.",
                                                createdAtFormatted = "5m ago",
                                                likesCount = 3,
                                                isLikedByMe = true
                                            )
                                        )
                                    )
                                    PostDetailScreen(
                                        state = postDetailState,
                                        sharedTransitionScope = this@SharedTransitionLayout,
                                        animatedVisibilityScope = this@outerTransition,
                                        onAction = { action ->
                                            emitEvent(action)
                                            when (action) {
                                                PostDetailAction.BackClicked -> activePostForDetail = null
                                                is PostDetailAction.TogglePostLike -> {
                                                    val updated = state.posts.map { p ->
                                                        if (p.id == action.postId) {
                                                            val liked = !p.isLikedByMe
                                                            p.copy(isLikedByMe = liked, likesCount = p.likesCount + if (liked) 1 else -1)
                                                        } else p
                                                    }
                                                    state = state.copy(posts = updated)
                                                    activePostForDetail = updated.find { it.id == action.postId }
                                                }
                                                else -> {}
                                            }
                                        },
                                        modifier = Modifier.padding(top = effectiveTop)
                                    )
                                }
                                else -> {
                                    val bgColor = MaterialTheme.colorScheme.background

                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(top = effectiveTop)
                                            .background(bgColor)
                                    ) {
                                        AnimatedContent(
                                            targetState = selectedNavIndex,
                                            transitionSpec = {
                                                // M3 Expressive: crossfade + gentle scale
                                                (fadeIn(tween(250, easing = FastOutSlowInEasing)) +
                                                    scaleIn(tween(300, easing = FastOutSlowInEasing), initialScale = 0.95f)) togetherWith
                                                    (fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                                                        scaleOut(tween(250, easing = FastOutSlowInEasing), targetScale = 1.03f))
                                            },
                                            label = "ExpressiveTabTransition",
                                            modifier = Modifier.fillMaxSize()
                                        ) tabTransition@ { currentTabIdx ->
                                            when (currentTabIdx) {
                                                1 -> {
                                                    var msgState by remember {
                                                        mutableStateOf(
                                                            studio.shared.ui.chat.ChatListState(
                                                                selectedTab = studio.shared.ui.chat.ChatListTab.ALL,
                                                                rooms = SocialPreviewData.sampleRooms
                                                            )
                                                        )
                                                    }
                                                    MessageListScreen(
                                                        state = msgState,
                                                        sharedTransitionScope = this@SharedTransitionLayout,
                                                        animatedVisibilityScope = this@outerTransition,
                                                        onAction = { action: ChatListAction ->
                                                            emitEvent(action)
                                                            when (action) {
                                                                is ChatListAction.SelectTab -> msgState = msgState.copy(selectedTab = action.tab)
                                                                is ChatListAction.RoomClicked -> {
                                                                    val selectedRoom = msgState.rooms.find { it.roomId == action.roomId }
                                                                    if (selectedRoom != null) {
                                                                        activeChatRoom = selectedRoom
                                                                        lastNonNullChatRoom = selectedRoom
                                                                    }
                                                                }
                                                                else -> {}
                                                            }
                                                        }
                                                    )
                                                }
                                                2 -> {
                                                    var notifState by remember {
                                                        mutableStateOf(
                                                            studio.shared.ui.notification.NotificationState(
                                                                selectedTab = studio.shared.ui.notification.NotificationTab.ACTIVITY,
                                                                notifications = SocialPreviewData.sampleNotifications
                                                            )
                                                        )
                                                    }
                                                    NotificationScreen(
                                                        state = notifState,
                                                        onAction = { action ->
                                                            emitEvent(action)
                                                            when (action) {
                                                                is studio.shared.ui.notification.NotificationAction.SelectTab -> notifState = notifState.copy(selectedTab = action.tab)
                                                                else -> {}
                                                            }
                                                        }
                                                    )
                                                }
                                                3 -> {
                                                    var selfProfileState by remember {
                                                        mutableStateOf(
                                                            studio.shared.ui.profile.ProfileState(
                                                                user = SocialPreviewData.sampleUser,
                                                                isSelf = true,
                                                                posts = state.posts.filter { it.author.id == SocialPreviewData.sampleUser.id || it.author.username == "MyAnonUser" || it.author.id == "user_anon_me" }
                                                            )
                                                        )
                                                    }
                                                    ProfileScreen(
                                                        state = selfProfileState,
                                                        onAction = { action ->
                                                            emitEvent(action)
                                                            when (action) {
                                                                ProfileAction.ToggleFollow -> selfProfileState = selfProfileState.copy(isFollowing = !selfProfileState.isFollowing)
                                                                else -> {}
                                                            }
                                                        }
                                                    )
                                                }
                                                else -> {
                                                    TimelineScreen(
                                                        state = state,
                                                        persistentListStates = timelineListStates,
                                                        sharedTransitionScope = this@SharedTransitionLayout,
                                                        animatedVisibilityScope = this@outerTransition,
                                                        onAction = { action ->
                                                            emitEvent(action)
                                                            when (action) {
                                                                is TimelineAction.SelectTab -> state = state.copy(selectedTab = action.tab)
                                                                is TimelineAction.OpenComment -> {
                                                                    val targetPost = state.posts.find { it.id == action.postId }
                                                                    if (targetPost != null) {
                                                                        activePostForDetail = targetPost
                                                                    }
                                                                }
                                                                is TimelineAction.AuthorClicked -> {
                                                                    val targetUser = state.posts.find { it.author.id == action.authorId }?.author
                                                                    if (targetUser != null) {
                                                                        activeAuthorProfile = targetUser
                                                                    }
                                                                }
                                                                is TimelineAction.ToggleLike -> {
                                                                    val updatedPosts = state.posts.map { post ->
                                                                        if (post.id == action.postId) {
                                                                            val newLiked = !post.isLikedByMe
                                                                            post.copy(
                                                                                isLikedByMe = newLiked,
                                                                                likesCount = post.likesCount + if (newLiked) 1 else -1
                                                                            )
                                                                        } else post
                                                                    }
                                                                    state = state.copy(posts = updatedPosts)
                                                                }
                                                                is TimelineAction.ToggleRepost -> {
                                                                    val updatedPosts = state.posts.map { post ->
                                                                        if (post.id == action.postId) {
                                                                            val newReposted = !post.isRepostedByMe
                                                                            post.copy(
                                                                                isRepostedByMe = newReposted,
                                                                                repostsCount = post.repostsCount + if (newReposted) 1 else -1
                                                                            )
                                                                        } else post
                                                                    }
                                                                    state = state.copy(posts = updatedPosts)
                                                                }
                                                                TimelineAction.OpenPostModal -> state = state.copy(isPostModalOpen = true)
                                                                TimelineAction.ClosePostModal -> state = state.copy(isPostModalOpen = false)
                                                                is TimelineAction.ToggleThreadMode -> state = state.copy(isThreadMode = action.isThread)
                                                                is TimelineAction.UpdateThreadCard -> {
                                                                    val updatedCards = state.threadDraftCards.toMutableList().apply {
                                                                        if (action.index in indices) this[action.index] = action.text
                                                                    }
                                                                    state = state.copy(threadDraftCards = updatedCards)
                                                                }
                                                                TimelineAction.AddThreadCard -> {
                                                                    state = state.copy(threadDraftCards = state.threadDraftCards + "")
                                                                }
                                                                is TimelineAction.RemoveThreadCard -> {
                                                                    if (state.threadDraftCards.size > 1) {
                                                                        val updatedCards = state.threadDraftCards.toMutableList().apply {
                                                                            if (action.index in indices) removeAt(action.index)
                                                                        }
                                                                        state = state.copy(threadDraftCards = updatedCards)
                                                                    }
                                                                }
                                                                is TimelineAction.UpdateDraftContent -> state = state.copy(draftPostContent = action.text)
                                                                TimelineAction.PublishPost -> {
                                                                    state = state.copy(isPublishing = true)
                                                                    val sampleAuthor = studio.shared.domain.model.User(
                                                                        id = "user_anon_me",
                                                                        anonId = "user_anon_me",
                                                                        username = "MyAnonUser",
                                                                        avatarSpec = studio.shared.domain.model.AvatarSpec(character = "cyber", backgroundHex = "#6366F1")
                                                                    )

                                                                    val newPost = if (state.isThreadMode) {
                                                                        val validCards = state.threadDraftCards.filter { it.isNotBlank() }
                                                                        Post(
                                                                            id = "post-${System.currentTimeMillis()}",
                                                                            author = state.posts.firstOrNull()?.author ?: sampleAuthor,
                                                                            content = validCards.firstOrNull() ?: "",
                                                                            threadCards = validCards,
                                                                            createdAtFormatted = "Just now"
                                                                        )
                                                                    } else {
                                                                        Post(
                                                                            id = "post-${System.currentTimeMillis()}",
                                                                            author = state.posts.firstOrNull()?.author ?: sampleAuthor,
                                                                            content = state.draftPostContent,
                                                                            createdAtFormatted = "Just now"
                                                                        )
                                                                    }

                                                                    state = state.copy(
                                                                        posts = listOf(newPost) + state.posts,
                                                                        draftPostContent = "",
                                                                        isThreadMode = false,
                                                                        threadDraftCards = listOf(""),
                                                                        isPublishing = false,
                                                                        isPostModalOpen = false
                                                                    )
                                                                }
                                                                else -> {}
                                                            }
                                                        }
                                                    )
                                                }
                                            }
                                        }

                                        // Scrim gradient — content fades behind navbar
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                                .align(Alignment.BottomCenter)
                                                .background(
                                                    Brush.verticalGradient(
                                                        colors = listOf(Color.Transparent, bgColor)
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
                                                    emitEvent(navIdx)
                                                    selectedNavIndex = navIdx
                                                },
                                                onFabClick = {
                                                    state = state.copy(isPostModalOpen = true)
                                                }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
        },
        studioScreen(
            id = "auth-landing",
            name = "Lacify Auth Landing",
            category = "Auth & Onboarding",
            states = AuthPreviewData.landingStates,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            AuthLandingScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    when (action) {
                        AuthLandingAction.SignIn -> state = state.copy(isSigningIn = true)
                        AuthLandingAction.StartRegistration,
                        AuthLandingAction.PrivacyClicked,
                        AuthLandingAction.TermsClicked -> Unit
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        },
        studioScreen<studio.shared.ui.auth.RegisterState>(
            id = "register-flow",
            name = "Anonymous Register Flow",
            category = "Auth & Onboarding",
            states = AuthPreviewData.states,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            val topInset = LocalAppInsets.current.top
            val effectiveTop = if (topInset > 0.dp) topInset else 48.dp
            RegisterScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    when (action) {
                        is RegisterAction.SelectSeed -> state = state.copy(selectedSeed = action.seed)
                        is RegisterAction.SelectBgColor -> state = state.copy(selectedBgColor = action.colorHex)
                        is RegisterAction.ChangeNickname -> state = state.copy(nickname = action.nickname)
                        RegisterAction.RerollAvatars -> {
                            val nextRound = state.avatarRerollCount + 1
                            val nextSeeds = studio.shared.ui.auth.rerolledAvatarSeeds(nextRound)
                            state = state.copy(
                                selectedSeed = nextSeeds.first(),
                                avatarSeeds = nextSeeds,
                                avatarRerollCount = nextRound,
                                errorMessage = null
                            )
                        }
                        RegisterAction.CompleteSetup -> state = state.copy(isLoading = true)
                    }
                },
                modifier = Modifier.padding(top = effectiveTop)
            )
        },
        studioScreen(
            id = "new-user-coin-spin",
            name = "New User Coin Spin",
            category = "Auth & Onboarding",
            states = AuthPreviewData.coinSpinStates,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            NewUserCoinSpinScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    state = when (action) {
                        NewUserCoinSpinAction.SpinClicked -> state.copy(isSpinning = true)
                        is NewUserCoinSpinAction.SpinCompleted -> state.copy(
                            isSpinning = false,
                            rewardCoins = action.rewardCoins
                        )
                        NewUserCoinSpinAction.ContinueClicked -> state
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        },
        studioScreen(
            id = "profile-example",
            name = "Profile Example",
            category = "Example · Safe to delete",
            states = ProfileExamplePreviewData.states,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            ProfileExampleScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    when (action) {
                        ProfileExampleAction.FollowClicked -> state = state.copy(isFollowing = !state.isFollowing)
                        ProfileExampleAction.MessageClicked,
                        is ProfileExampleAction.PostClicked,
                        -> Unit
                    }
                },
            )
        },
        StudioScreenDefinition(
            id = "navigation-sandbox",
            name = "Navigation & Back Sandbox",
            category = "Sandbox · Optional",
            previewStates = listOf(
                StudioPreviewState("default", "Default", "Interactive navigation stack and predictive back simulator"),
            ),
            animationScenarios = listOf(
                AnimationScenario(
                    id = "sandbox-push-pop",
                    name = "Push & Pop Stack Flow",
                    description = "Navigates forward and pops back to verify stack transitions",
                    initialStateId = "default",
                    steps = listOf(
                        AnimationStep(delayMs = 500, action = "PUSH_DETAILS", checkpointName = "details-pushed"),
                        AnimationStep(delayMs = 1000, action = "POP", checkpointName = "popped-to-root"),
                    ),
                    expectedFinalStateId = "default",
                ),
            ),
            content = { _, _ -> NavigationSandboxScreen() },
        ),
        StudioScreenDefinition(
            id = "runtime-sandbox",
            name = "Runtime Simulation Sandbox",
            category = "Sandbox · Optional",
            previewStates = listOf(
                StudioPreviewState("default", "Default", "Live permissions, lifecycle, network, and sensor parameters"),
            ),
            content = { _, _ -> RuntimeSandboxScreen() },
        ),
    )

    init {
        require(screens.map { it.id }.distinct().size == screens.size) { "Screen ids must be unique" }
        require(screens.all { it.previewStates.isNotEmpty() }) { "Every screen requires a preview state" }
    }

    fun findById(id: String): StudioScreenDefinition? = screens.firstOrNull { it.id == id }

    fun search(query: String): List<StudioScreenDefinition> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return screens
        return screens.filter {
            it.name.contains(normalized, ignoreCase = true) ||
                it.category.contains(normalized, ignoreCase = true)
        }
    }
}
