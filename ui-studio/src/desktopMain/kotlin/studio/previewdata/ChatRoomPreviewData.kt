package studio.previewdata

import studio.shared.ui.screens.chat.ChatMessage
import studio.shared.ui.screens.chat.ChatRoomUiState

object ChatRoomPreviewData {
    private val sampleMessages = List(24) { index ->
        ChatMessage(
            id = "message-${index + 1}",
            author = if (index % 2 == 0) "Alya" else "You",
            text = "Deterministic message ${index + 1}",
            isOwn = index % 2 != 0,
        )
    }
    private val states = mapOf(
        "default" to ChatRoomUiState("Alya", isOnline = true, messages = sampleMessages),
        "loading" to ChatRoomUiState("Alya", isOnline = true, isLoading = true),
        "empty" to ChatRoomUiState("Alya", isOnline = true),
        "offline" to ChatRoomUiState("Alya", isOnline = false, messages = sampleMessages),
        "long-conversation" to ChatRoomUiState(
            "Alya",
            isOnline = true,
            messages = List(250) { index ->
                ChatMessage("long-${index + 1}", if (index % 2 == 0) "Alya" else "You", "Long conversation message ${index + 1}", index % 2 != 0)
            },
        ),
    )

    fun forState(id: String): ChatRoomUiState = states[id] ?: states.getValue("default")
}
