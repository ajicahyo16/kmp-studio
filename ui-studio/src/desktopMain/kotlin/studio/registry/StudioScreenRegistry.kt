package studio.registry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import studio.previewdata.ChatRoomPreviewData
import studio.previewdata.ProfilePreviewData
import studio.previewdata.TimelinePreviewData
import studio.shared.ui.screens.chat.ChatMessage
import studio.shared.ui.screens.chat.ChatRoomAction
import studio.shared.ui.screens.chat.ChatRoomScreen
import studio.shared.ui.screens.profile.ProfileAction
import studio.shared.ui.screens.profile.ProfileScreen
import studio.shared.ui.screens.timeline.TimelineAction
import studio.shared.ui.screens.timeline.TimelineScreen
import studio.shared.environment.AnimationScenario
import studio.shared.environment.AnimationStep

object StudioScreenRegistry {
    val screens: List<StudioScreenDefinition> = listOf(
        StudioScreenDefinition(
            id = "timeline",
            name = "Timeline",
            category = "Feed",
            previewStates = listOf(
                state("default", "Default"),
                state("loading", "Loading"),
                state("empty", "Empty"),
                state("error", "Error"),
                state("many-posts", "Many Posts", "100 deterministic posts"),
            ),
            content = { stateId, onEvent ->
                var state by remember(stateId) { mutableStateOf(TimelinePreviewData.forState(stateId)) }
                TimelineScreen(
                    state = state,
                    onAction = { action ->
                        onEvent(action.toString())
                        when (action) {
                            is TimelineAction.LikeClicked -> state = state.copy(
                                posts = state.posts.map { post ->
                                    if (post.id == action.postId) {
                                        post.copy(
                                            isLiked = !post.isLiked,
                                            likes = post.likes + if (post.isLiked) -1 else 1,
                                        )
                                    } else post
                                },
                            )
                            TimelineAction.RetryClicked -> state = TimelinePreviewData.forState("default")
                            is TimelineAction.PostClicked,
                            is TimelineAction.ProfileClicked,
                            -> Unit
                        }
                    },
                )
            },
        ),
        StudioScreenDefinition(
            id = "profile",
            name = "Profile",
            category = "Account",
            previewStates = listOf(
                state("default", "Default"),
                state("loading", "Loading"),
                state("empty", "Empty"),
                state("verified", "Verified User"),
                state("long-bio", "Long Bio"),
            ),
            content = { stateId, onEvent ->
                var state by remember(stateId) { mutableStateOf(ProfilePreviewData.forState(stateId)) }
                ProfileScreen(
                    state = state,
                    onAction = { action ->
                        onEvent(action.toString())
                        when (action) {
                            ProfileAction.FollowClicked -> state = state.copy(isFollowing = !state.isFollowing)
                            ProfileAction.MessageClicked,
                            is ProfileAction.PostClicked,
                            -> Unit
                        }
                    },
                )
            },
        ),
        StudioScreenDefinition(
            id = "chat-room",
            name = "Chat Room",
            category = "Chat",
            previewStates = listOf(
                state("default", "Default"),
                state("loading", "Loading"),
                state("empty", "Empty"),
                state("offline", "User Offline"),
                state("long-conversation", "Long Conversation"),
            ),
            animationScenarios = listOf(
                AnimationScenario(
                    id = "chat-send-message",
                    name = "Send Message Timeline",
                    description = "Simulates draft typing and message transmission workflow",
                    initialStateId = "empty",
                    steps = listOf(
                        AnimationStep(delayMs = 500, action = "DRAFT_HELLO", checkpointName = "message-drafted"),
                        AnimationStep(delayMs = 1200, action = "SEND", checkpointName = "message-transmitted")
                    ),
                    expectedFinalStateId = "default"
                )
            ),
            content = { stateId, onEvent ->
                var state by remember(stateId) { mutableStateOf(ChatRoomPreviewData.forState(stateId)) }
                ChatRoomScreen(
                    state = state,
                    onAction = { action ->
                        onEvent(action.toString())
                        when (action) {
                            is ChatRoomAction.DraftChanged -> state = state.copy(draft = action.value)
                            ChatRoomAction.SendClicked -> if (state.draft.isNotBlank()) {
                                state = state.copy(
                                    messages = state.messages + ChatMessage(
                                        id = "local-${state.messages.size + 1}",
                                        author = "You",
                                        text = state.draft,
                                        isOwn = true,
                                    ),
                                    draft = "",
                                )
                            }
                            is ChatRoomAction.MessageClicked -> Unit
                        }
                    },
                )
            },
        ),
        StudioScreenDefinition(
            id = "navigation-sandbox",
            name = "Navigation & Back Sandbox",
            category = "Sandbox",
            previewStates = listOf(
                state("default", "Default", "Interactive navigation stack and predictive back simulator")
            ),
            animationScenarios = listOf(
                AnimationScenario(
                    id = "sandbox-push-pop",
                    name = "Push & Pop Stack Flow",
                    description = "Navigates forward and pops back to verify stack transitions",
                    initialStateId = "default",
                    steps = listOf(
                        AnimationStep(delayMs = 500, action = "PUSH_DETAILS", checkpointName = "details-pushed"),
                        AnimationStep(delayMs = 1000, action = "POP", checkpointName = "popped-to-root")
                    ),
                    expectedFinalStateId = "default"
                )
            ),
            content = { _, _ ->
                studio.shared.ui.screens.navigation.NavigationSandboxScreen()
            }
        ),
        StudioScreenDefinition(
            id = "runtime-sandbox",
            name = "Runtime Simulation Sandbox",
            category = "Sandbox",
            previewStates = listOf(
                state("default", "Default", "Dashboard reflecting live permissions, lifecycle, network and sensor parameters")
            ),
            content = { _, _ ->
                studio.shared.ui.screens.runtime.RuntimeSandboxScreen()
            }
        ),
    )

    init {
        require(screens.isNotEmpty()) { "Screen registry must not be empty" }
        require(screens.map { it.id }.distinct().size == screens.size) { "Screen ids must be unique" }
        require(screens.all { it.previewStates.isNotEmpty() }) { "Every screen requires a preview state" }
        require(screens.all { screen -> screen.previewStates.map { it.id }.distinct().size == screen.previewStates.size }) {
            "Preview state ids must be unique per screen"
        }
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

    fun grouped(query: String = ""): Map<String, List<StudioScreenDefinition>> =
        search(query).groupBy { it.category }

    private fun state(id: String, name: String, description: String? = null) =
        StudioPreviewState(id, name, description)
}
