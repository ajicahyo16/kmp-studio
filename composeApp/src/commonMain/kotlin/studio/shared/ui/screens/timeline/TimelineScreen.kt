package studio.shared.ui.screens.timeline

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import studio.shared.environment.LocalAppInsets

data class TimelineUiState(
    val isLoading: Boolean = false,
    val posts: List<TimelinePost> = emptyList(),
    val error: String? = null,
)

data class TimelinePost(
    val id: String,
    val author: String,
    val body: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val isVerified: Boolean = false,
)

sealed interface TimelineAction {
    data class PostClicked(val postId: String) : TimelineAction
    data class LikeClicked(val postId: String) : TimelineAction
    data class ProfileClicked(val author: String) : TimelineAction
    data object RetryClicked : TimelineAction
}

@Composable
fun TimelineScreen(
    state: TimelineUiState,
    onAction: (TimelineAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val insets = LocalAppInsets.current

    when {
        state.isLoading -> ScreenMessage("Loading timeline…", modifier, showProgress = true)
        state.error != null -> ScreenMessage(
            message = state.error,
            modifier = modifier,
            actionLabel = "Retry",
            onAction = { onAction(TimelineAction.RetryClicked) },
        )
        state.posts.isEmpty() -> ScreenMessage("No posts yet", modifier)
        else -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = insets.start + 12.dp,
                top = insets.top + 12.dp,
                end = insets.end + 12.dp,
                bottom = insets.bottom + 12.dp,
            ),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            item {
                Text("Timeline", style = MaterialTheme.typography.headlineMedium)
            }
            items(state.posts, key = { it.id }) { post ->
                Card(
                    onClick = { onAction(TimelineAction.PostClicked(post.id)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = post.author + if (post.isVerified) " ✓" else "",
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Text(post.body, style = MaterialTheme.typography.bodyMedium)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Button(onClick = { onAction(TimelineAction.ProfileClicked(post.author)) }) {
                                Text("Profile")
                            }
                            Button(onClick = { onAction(TimelineAction.LikeClicked(post.id)) }) {
                                Text(if (post.isLiked) "Liked ${post.likes}" else "Like ${post.likes}")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScreenMessage(
    message: String,
    modifier: Modifier,
    showProgress: Boolean = false,
    actionLabel: String? = null,
    onAction: () -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        if (showProgress) CircularProgressIndicator()
        Text(message, modifier = Modifier.padding(12.dp))
        actionLabel?.let { Button(onClick = onAction) { Text(it) } }
    }
}
