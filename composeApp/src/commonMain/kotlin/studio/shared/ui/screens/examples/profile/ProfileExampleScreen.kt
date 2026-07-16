package studio.shared.ui.screens.examples.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import studio.shared.environment.LocalAppInsets

data class ProfileExampleUiState(
    val username: String,
    val displayName: String,
    val bio: String,
    val isVerified: Boolean = false,
    val isFollowing: Boolean = false,
    val isLoading: Boolean = false,
    val posts: List<String> = emptyList(),
)

sealed interface ProfileExampleAction {
    data object FollowClicked : ProfileExampleAction
    data object MessageClicked : ProfileExampleAction
    data class PostClicked(val postId: String) : ProfileExampleAction
}

@Composable
fun ProfileExampleScreen(
    state: ProfileExampleUiState,
    onAction: (ProfileExampleAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val insets = LocalAppInsets.current
    if (state.isLoading) {
        Column(
            modifier = modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            CircularProgressIndicator()
            Text("Loading profile…", modifier = Modifier.padding(12.dp))
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            start = insets.start + 16.dp,
            top = insets.top + 16.dp,
            end = insets.end + 16.dp,
            bottom = insets.bottom + 16.dp,
        ),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Text(
                text = state.displayName + if (state.isVerified) " ✓" else "",
                style = MaterialTheme.typography.headlineMedium,
            )
            Text("@${state.username}", style = MaterialTheme.typography.bodyMedium)
            Text(state.bio, modifier = Modifier.padding(top = 8.dp))
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { onAction(ProfileExampleAction.FollowClicked) }) {
                    Text(if (state.isFollowing) "Following" else "Follow")
                }
                Button(onClick = { onAction(ProfileExampleAction.MessageClicked) }) { Text("Message") }
            }
        }
        item {
            Text("Posts · ${state.posts.size}", style = MaterialTheme.typography.titleMedium)
        }
        if (state.posts.isEmpty()) {
            item { Text("No posts yet", style = MaterialTheme.typography.bodyMedium) }
        } else {
            items(state.posts) { postId ->
                Button(
                    onClick = { onAction(ProfileExampleAction.PostClicked(postId)) },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text("Post $postId")
                }
            }
        }
    }
}
