package studio.shared.ui.timeline

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.Post
import studio.shared.domain.model.User
import studio.shared.ui.components.ButtonLoadingIndicator
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniTierAuthorBadge

data class PostRepostersState(
    val post: Post,
    val users: List<User> = emptyList(),
    val isLoading: Boolean = true,
    val errorMessage: String? = null
)

sealed interface PostRepostersAction {
    data object BackClicked : PostRepostersAction
    data class UserClicked(val userId: String) : PostRepostersAction
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostRepostersScreen(
    state: PostRepostersState,
    onAction: (PostRepostersAction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            CenterAlignedTopAppBar(
                navigationIcon = {
                    TextButton(onClick = { onAction(PostRepostersAction.BackClicked) }) {
                        Text("Kembali")
                    }
                },
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Daftar Repost", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${state.post.repostsCount} akun",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { padding ->
        when {
            state.isLoading -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                ButtonLoadingIndicator(
                    modifier = Modifier.size(28.dp),
                    color = Color(0xFFFF9E20)
                )
            }

            state.errorMessage != null -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(padding).padding(24.dp)
            ) {
                Text(
                    text = state.errorMessage,
                    color = MaterialTheme.colorScheme.error
                )
            }

            state.users.isEmpty() -> Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.fillMaxSize().padding(padding)
            ) {
                Text(
                    text = "Belum ada yang merepost.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            else -> LazyColumn(
                contentPadding = PaddingValues(
                    start = 16.dp,
                    top = padding.calculateTopPadding() + 8.dp,
                    end = 16.dp,
                    bottom = padding.calculateBottomPadding() + 16.dp
                ),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                items(state.users, key = { it.id }) { user ->
                    Surface(
                        onClick = {
                            onAction(PostRepostersAction.UserClicked(user.id))
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 11.dp)
                        ) {
                            DicebearAvatarView(user.avatarSpec, size = 42.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "@${user.username}",
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "${user.points} points",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            KoniTierAuthorBadge(user.tier)
                        }
                    }
                }
            }
        }
    }
}
