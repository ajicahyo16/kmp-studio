package studio.registry


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import studio.shared.domain.model.AvatarSpec
import studio.shared.domain.model.Post
import studio.shared.domain.model.User
import studio.shared.environment.LocalAppInsets
import studio.shared.ui.components.AppButton
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.PostCard
import studio.shared.ui.components.PostCardAction
import studio.shared.ui.components.PostCardState
import studio.shared.ui.components.UserAvatar
import studio.shared.ui.components.UserProfileCardAction
import studio.shared.ui.components.UserProfileCardSpec

object StudioComponentRegistry {
    private val sampleUser = User(
        id = "user_anon_123",
        anonId = "user_anon_123",
        username = "CyberWanderer",
        avatarSpec = AvatarSpec(character = "vntenzjo", backgroundHex = "#6366F1"),
        points = 650,
        charm = 120
    )

    private val sampleAnonymousPost = Post(
        id = "post-1",
        author = sampleUser,
        content = "Halo dari Anonymous Chat! Aplikasi ini sepenuhnya anonim & aman. Foto profil berasal dari Dicebear avatar.",
        likesCount = 42,
        commentsCount = 8,
        repostsCount = 3,
        createdAtFormatted = "2 mins ago"
    )

    val components = listOf(
        studioComponent("component-user-profile-card") {
            name = "User Profile Card Spec"
            category = "Anonymous Social"
            state("default", "Default")
            state("liked", "Liked by Me")
            state("prophet-rank", "Prophet Rank Badge")
            render { stateId, onEvent ->
                val post = when (stateId) {
                    "liked" -> sampleAnonymousPost.copy(isLikedByMe = true, likesCount = 43)
                    "prophet-rank" -> sampleAnonymousPost.copy(
                        author = sampleUser.copy(points = 15000, username = "SeerMaster")
                    )
                    else -> sampleAnonymousPost
                }
                var state by remember(stateId) { mutableStateOf(post) }
                ComponentStage {
                    UserProfileCardSpec(
                        post = state,
                        onAction = { action ->
                            onEvent(action.toString())
                            if (action is UserProfileCardAction.LikeClicked) {
                                state = state.copy(
                                    isLikedByMe = !state.isLikedByMe,
                                    likesCount = state.likesCount + if (state.isLikedByMe) -1 else 1
                                )
                            }
                        }
                    )
                }
            }
        },
        studioComponent("component-post-card") {
            name = "Post Card"
            category = "Content"
            state("default", "Default")
            state("liked", "Liked")
            state("verified", "Verified Author")
            state("long-text", "Long Text")
            scenario("like-toggle", "Like Button Pulse", "Toggles post liked state to test button scaling and physics transition", "default", "default") {
                step(delayMs = 500, action = "LIKE", checkpointName = "liked-pulsing")
                step(delayMs = 1000, action = "LIKE", checkpointName = "unliked-pulsing")
            }
            render { stateId, onEvent ->
                val initial = when (stateId) {
                    "liked" -> samplePost.copy(isLiked = true, likes = 25)
                    "verified" -> samplePost.copy(isVerified = true)
                    "long-text" -> samplePost.copy(body = longBody)
                    else -> samplePost
                }
                var state by remember(stateId) { mutableStateOf(initial) }
                ComponentStage {
                    PostCard(
                        state = state,
                        onAction = { action ->
                            onEvent(action.toString())
                            if (action is PostCardAction.LikeClicked) {
                                state = state.copy(
                                    isLiked = !state.isLiked,
                                    likes = state.likes + if (state.isLiked) -1 else 1,
                                )
                            }
                        },
                    )
                }
            }
        },
        studioComponent("component-avatar") {
            name = "User Avatar"
            category = "Identity"
            state("default", "Default")
            state("single-name", "Single Name")
            state("empty", "Empty Name")
            state("large", "Large")
            render { stateId, onEvent ->
                val name = when (stateId) {
                    "single-name" -> "Darlin"
                    "empty" -> ""
                    else -> "Darlin Studio"
                }
                ComponentStage {
                    UserAvatar(
                        displayName = name,
                        size = if (stateId == "large") 120.dp else 64.dp,
                        modifier = Modifier.clickable { onEvent("AvatarClicked($name)") },
                    )
                }
            }
        },
        studioComponent("component-button") {
            name = "App Button"
            category = "Controls"
            state("default", "Default")
            state("disabled", "Disabled")
            state("long-label", "Long Label")
            render { stateId, onEvent ->
                var clicks by remember(stateId) { mutableIntStateOf(0) }
                ComponentStage {
                    AppButton(
                        text = if (stateId == "long-label") "Continue to the next experience" else "Continue · $clicks",
                        enabled = stateId != "disabled",
                        onClick = {
                            clicks++
                            onEvent("ButtonClicked(count=$clicks)")
                        },
                    )
                }
            }
        },
    )

    private val samplePost = PostCardState(
        id = "component-post",
        author = "Darlin Studio",
        body = "A production PostCard rendered directly from commonMain.",
        likes = 24,
    )
    private const val longBody =
        "This deterministic long post body verifies wrapping, vertical growth, actions, and spacing on compact and expanded viewport families."
}

@androidx.compose.runtime.Composable
private fun ComponentStage(content: @androidx.compose.runtime.Composable () -> Unit) {
    val insets = LocalAppInsets.current
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = insets.start + 20.dp,
                top = insets.top + 20.dp,
                end = insets.end + 20.dp,
                bottom = insets.bottom + 20.dp,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        content()
    }
}
