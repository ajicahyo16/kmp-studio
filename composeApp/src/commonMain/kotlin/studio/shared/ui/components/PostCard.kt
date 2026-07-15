package studio.shared.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.animation.core.tween
import androidx.compose.ui.graphics.graphicsLayer
import studio.shared.environment.labAnimateFloatAsState
import studio.shared.environment.LocalScenarioAction

data class PostCardState(
    val id: String,
    val author: String,
    val body: String,
    val likes: Int,
    val isLiked: Boolean = false,
    val isVerified: Boolean = false,
)

sealed interface PostCardAction {
    data class CardClicked(val postId: String) : PostCardAction
    data class LikeClicked(val postId: String) : PostCardAction
    data class AuthorClicked(val author: String) : PostCardAction
}

@Composable
fun PostCard(
    state: PostCardState,
    onAction: (PostCardAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scenarioAction = LocalScenarioAction.current
    LaunchedEffect(scenarioAction) {
        if (scenarioAction != null) {
            when (scenarioAction.action) {
                "LIKE" -> onAction(PostCardAction.LikeClicked(state.id))
            }
        }
    }

    val likeScale by labAnimateFloatAsState(
        targetValue = if (state.isLiked) 1.15f else 1.0f,
        animationSpec = tween(durationMillis = 300),
        initialValue = 1.0f
    )

    Card(
        onClick = { onAction(PostCardAction.CardClicked(state.id)) },
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                UserAvatar(state.author, size = 40.dp)
                Column(Modifier.weight(1f)) {
                    Text(
                        state.author + if (state.isVerified) " ✓" else "",
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Text("Production component", style = MaterialTheme.typography.labelSmall)
                }
                AppButton("Author", { onAction(PostCardAction.AuthorClicked(state.author)) })
            }
            Text(state.body)
            AppButton(
                text = if (state.isLiked) "Liked ${state.likes}" else "Like ${state.likes}",
                onClick = { onAction(PostCardAction.LikeClicked(state.id)) },
                modifier = Modifier.graphicsLayer {
                    scaleX = likeScale
                    scaleY = likeScale
                }
            )
        }
    }
}
