package studio.shared.ui.screens.chat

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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import studio.shared.environment.LocalAppInsets

data class ChatRoomUiState(
    val title: String,
    val isOnline: Boolean,
    val isLoading: Boolean = false,
    val messages: List<ChatMessage> = emptyList(),
    val draft: String = "",
)

data class ChatMessage(
    val id: String,
    val author: String,
    val text: String,
    val isOwn: Boolean,
)

sealed interface ChatRoomAction {
    data class DraftChanged(val value: String) : ChatRoomAction
    data object SendClicked : ChatRoomAction
    data class MessageClicked(val messageId: String) : ChatRoomAction
}

@Composable
fun ChatRoomScreen(
    state: ChatRoomUiState,
    onAction: (ChatRoomAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scenarioAction = studio.shared.environment.LocalScenarioAction.current
    androidx.compose.runtime.LaunchedEffect(scenarioAction) {
        if (scenarioAction != null) {
            when (scenarioAction.action) {
                "DRAFT_HELLO" -> onAction(ChatRoomAction.DraftChanged("Hello Antigravity!"))
                "SEND" -> onAction(ChatRoomAction.SendClicked)
            }
        }
    }

    val insets = LocalAppInsets.current
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(
                start = insets.start + 12.dp,
                top = insets.top + 12.dp,
                end = insets.end + 12.dp,
                bottom = insets.bottom + 12.dp,
            ),
    ) {
        Text(state.title, style = MaterialTheme.typography.headlineSmall)
        Text(if (state.isOnline) "Online" else "Offline", style = MaterialTheme.typography.labelMedium)

        if (state.isLoading) {
            Column(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
            ) {
                CircularProgressIndicator()
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                if (state.messages.isEmpty()) item { Text("Start the conversation") }
                items(state.messages, key = { it.id }) { message ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = if (message.isOwn) Arrangement.End else Arrangement.Start,
                    ) {
                        Surface(
                            onClick = { onAction(ChatRoomAction.MessageClicked(message.id)) },
                            color = if (message.isOwn) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            shape = MaterialTheme.shapes.medium,
                        ) {
                            Column(Modifier.padding(10.dp)) {
                                Text(message.author, style = MaterialTheme.typography.labelSmall)
                                Text(message.text)
                            }
                        }
                    }
                }
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.draft,
                onValueChange = { onAction(ChatRoomAction.DraftChanged(it)) },
                placeholder = { Text("Message") },
                modifier = Modifier.weight(1f),
                singleLine = true,
            )
            Button(
                onClick = { onAction(ChatRoomAction.SendClicked) },
                enabled = state.draft.isNotBlank(),
            ) {
                Text("Send")
            }
        }
    }
}
