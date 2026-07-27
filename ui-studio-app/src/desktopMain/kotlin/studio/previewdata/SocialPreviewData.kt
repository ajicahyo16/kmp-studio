package studio.previewdata

import studio.registry.StudioState
import studio.registry.studioState
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.ChatMessage
import studio.shared.domain.model.User
import studio.shared.ui.chat.ChatRoomState
import studio.shared.ui.profile.ProfileState
import studio.shared.ui.profile.ProfileConnectionTab
import studio.shared.ui.profile.ProfileConnectionsState

object SocialPreviewData {
    val sampleUser = User(
        id = "user_anon_1",
        anonId = "user_anon_1",
        username = "CyberWanderer",
        avatarSpec = AvatarSpec(character = "vntenzjo", backgroundHex = "#6366F1"),
        points = 650,
        charm = 120,
        coins = 450,
        followersCount = 128,
        followingCount = 42
    )

    val connectionUsers = listOf(
        User("connection-1", "connection-1", username = "fresh_rookie", avatarSpec = AvatarSpec("rookie", backgroundHex = "#64748B"), points = 120),
        User("connection-2", "connection-2", username = "mystic_seer", avatarSpec = AvatarSpec("seer", backgroundHex = "#6366F1"), points = 850),
        User("connection-3", "connection-3", username = "neon_spectre", avatarSpec = AvatarSpec("spectre", backgroundHex = "#DB2777"), points = 4_200),
        User("connection-4", "connection-4", username = "cyber_wolf", avatarSpec = AvatarSpec("wolf", backgroundHex = "#334155"), points = 15_000),
        User("connection-5", "connection-5", username = "oracle_master", avatarSpec = AvatarSpec("oracle", backgroundHex = "#7C3AED"), points = 65_000),
        User("connection-6", "connection-6", username = "elder_one", avatarSpec = AvatarSpec("elder", backgroundHex = "#BE185D"), points = 250_000)
    )

    val connectionStates: List<StudioState<ProfileConnectionsState>> = listOf(
        studioState(
            id = "followers",
            name = "Followers",
            value = ProfileConnectionsState(
                profileUser = sampleUser,
                selectedTab = ProfileConnectionTab.Followers,
                followers = connectionUsers,
                following = connectionUsers.takeLast(4)
            ),
            description = "Followers list with interactive Remove actions"
        ),
        studioState(
            id = "following",
            name = "Following",
            value = ProfileConnectionsState(
                profileUser = sampleUser,
                selectedTab = ProfileConnectionTab.Following,
                followers = connectionUsers,
                following = connectionUsers.takeLast(4)
            ),
            description = "Following list with interactive Unfollow actions"
        )
    )

    val profileStates: List<StudioState<ProfileState>> = listOf(
        studioState(
            id = "author-profile",
            name = "Author Profile Screen",
            value = ProfileState(
                user = sampleUser,
                isFollowing = false,
                isSelf = false,
                posts = listOf(
                    studio.shared.domain.model.Post(
                        id = "author-post-1",
                        author = sampleUser,
                        content = "Selamat datang di ruang sosial anonim KMP Studio! Di sini semua percakapan aman & terenkripsi.",
                        likesCount = 24,
                        commentsCount = 5,
                        repostsCount = 2,
                        createdAtFormatted = "10m ago"
                    ),
                    studio.shared.domain.model.Post(
                        id = "author-post-2",
                        author = sampleUser,
                        content = "Tips KMP: Gunakan Compose Multiplatform untuk konsistensi UI 100% antar iOS & Android.",
                        likesCount = 18,
                        commentsCount = 3,
                        repostsCount = 1,
                        createdAtFormatted = "2h ago"
                    )
                )
            ),
            description = "Public author profile view with history posts and action buttons"
        ),
        studioState(
            id = "self-profile",
            name = "Self Profile Screen",
            value = ProfileState(user = sampleUser, isSelf = true, posts = emptyList()),
            description = "Self user profile view without history posts"
        )
    )

    val sampleMessages = listOf(
        ChatMessage(
            id = "msg-1",
            roomId = "room-1",
            sender = sampleUser,
            text = "Halo! Salam kenal dari user anonim.",
            timestampFormatted = "10:14 AM",
            isMine = false
        ),
        ChatMessage(
            id = "msg-2",
            roomId = "room-1",
            sender = sampleUser,
            text = "Halo juga! Senang bisa mengobrol di ruang terenkripsi ini.",
            timestampFormatted = "10:15 AM",
            isMine = true
        )
    )

    val sampleRooms = listOf(
        studio.shared.domain.model.DirectMessageRoom(
            roomId = "room-1",
            peerUser = sampleUser,
            lastMessageText = "Halo juga! Senang bisa mengobrol di ruang terenkripsi ini.",
            lastMessageTimeFormatted = "10:15 AM",
            unreadCount = 2
        ),
        studio.shared.domain.model.DirectMessageRoom(
            roomId = "room-2",
            peerUser = User(
                id = "user_anon_2",
                anonId = "user_anon_2",
                username = "OracleMaster",
                avatarSpec = AvatarSpec(character = "oracle", backgroundHex = "#EC4899")
            ),
            lastMessageText = "Kapan event roulette spin anonim selanjutnya dimulai?",
            lastMessageTimeFormatted = "Yesterday",
            unreadCount = 0
        ),
        studio.shared.domain.model.DirectMessageRoom(
            roomId = "room-3",
            peerUser = User(
                id = "user_anon_3",
                anonId = "user_anon_3",
                username = "ShadowCoder",
                avatarSpec = AvatarSpec(character = "shadow", backgroundHex = "#10B981")
            ),
            lastMessageText = "Thanks gift-nya bro!",
            lastMessageTimeFormatted = "2 days ago",
            unreadCount = 0,
            isArchived = true
        )
    )

    val chatListStates: List<StudioState<studio.shared.ui.chat.ChatListState>> = listOf(
        studioState(
            id = "chat-list-all",
            name = "All Messages",
            value = studio.shared.ui.chat.ChatListState(
                selectedTab = studio.shared.ui.chat.ChatListTab.ALL,
                rooms = sampleRooms
            ),
            description = "Direct messages conversation list"
        )
    )

    val sampleNotifications = listOf(
        studio.shared.domain.model.NotificationItem(
            id = "notif-1",
            actor = sampleUser,
            type = studio.shared.domain.model.NotificationType.GIFT,
            gift = studio.shared.domain.model.Gift(id = "g1", name = "Cyber Crown", coinPrice = 100, pointValue = 500, iconEmoji = "👑"),
            createdAtFormatted = "2m ago",
            isRead = false
        ),
        studio.shared.domain.model.NotificationItem(
            id = "notif-2",
            actor = User(id = "u2", anonId = "u2", username = "OracleMaster", avatarSpec = AvatarSpec("oracle", "#EC4899")),
            type = studio.shared.domain.model.NotificationType.LIKE,
            createdAtFormatted = "15m ago",
            isRead = false
        ),
        studio.shared.domain.model.NotificationItem(
            id = "notif-3",
            actor = User(id = "u3", anonId = "u3", username = "ShadowCoder", avatarSpec = AvatarSpec("shadow", "#10B981")),
            type = studio.shared.domain.model.NotificationType.COMMENT,
            contentPreview = "Komponen KMP ini keren banget mas!",
            createdAtFormatted = "1h ago",
            isRead = true
        ),
        studio.shared.domain.model.NotificationItem(
            id = "notif-4",
            actor = sampleUser,
            type = studio.shared.domain.model.NotificationType.GIFT,
            gift = studio.shared.domain.model.Gift(id = "g2", name = "Neon Heart", coinPrice = 50, pointValue = 250, iconEmoji = "💖"),
            createdAtFormatted = "3h ago",
            isRead = true
        )
    )

    val notificationStates: List<StudioState<studio.shared.ui.notification.NotificationState>> = listOf(
        studioState(
            id = "notif-activity",
            name = "Activity Notifications",
            value = studio.shared.ui.notification.NotificationState(
                selectedTab = studio.shared.ui.notification.NotificationTab.ACTIVITY,
                notifications = sampleNotifications
            ),
            description = "Notification list under Activity tab"
        ),
        studioState(
            id = "notif-gifts",
            name = "Gift Notifications",
            value = studio.shared.ui.notification.NotificationState(
                selectedTab = studio.shared.ui.notification.NotificationTab.GIFTS,
                notifications = sampleNotifications
            ),
            description = "Notification list under Gift tab"
        )
    )

    val chatStates: List<StudioState<ChatRoomState>> = listOf(
        studioState(
            id = "chat-room",
            name = "Chat Room Screen",
            value = ChatRoomState(peerUser = sampleUser, messages = sampleMessages),
            description = "Anonymous direct chat room"
        )
    )
}
