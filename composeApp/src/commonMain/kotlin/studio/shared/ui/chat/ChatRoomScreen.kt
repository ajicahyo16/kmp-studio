package studio.shared.ui.chat

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.ExperimentalSharedTransitionApi
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.ChatMessage
import studio.shared.domain.model.User
import studio.shared.ui.components.DicebearAvatarView
import studio.shared.ui.components.KoniCommentComposer

data class ChatRoomState(
    val roomId: String = "room-general",
    val peerUser: User,
    val messages: List<ChatMessage> = emptyList(),
    val inputText: String = "",
    val isSending: Boolean = false,
    val isRecording: Boolean = false,
    val selectedMediaLabel: String? = null
)

sealed interface ChatRoomAction {
    data class UpdateInput(val text: String) : ChatRoomAction
    data object SendMessage : ChatRoomAction
    data object PickMedia : ChatRoomAction
    data object StartVoiceNote : ChatRoomAction
    data object StopVoiceNote : ChatRoomAction
    data object CancelVoiceNote : ChatRoomAction
    data object BackClicked : ChatRoomAction
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalSharedTransitionApi::class)
@Composable
fun ChatRoomScreen(
    state: ChatRoomState,
    onAction: (ChatRoomAction) -> Unit,
    sharedTransitionScope: SharedTransitionScope? = null,
    animatedVisibilityScope: AnimatedVisibilityScope? = null,
    modifier: Modifier = Modifier
) {
    val sharedHeaderModifier =
        if (sharedTransitionScope != null && animatedVisibilityScope != null) {
            with(sharedTransitionScope) {
                Modifier.sharedBounds(
                    sharedContentState = rememberSharedContentState(
                        key = "message-room-${state.roomId}"
                    ),
                    animatedVisibilityScope = animatedVisibilityScope,
                    boundsTransform = { _, _ ->
                        tween(420, easing = FastOutSlowInEasing)
                    }
                )
            }
        } else {
            Modifier
        }
    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            TopAppBar(
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = sharedHeaderModifier
                            .clip(RoundedCornerShape(18.dp))
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 8.dp, vertical = 5.dp)
                    ) {
                        DicebearAvatarView(avatarSpec = state.peerUser.avatarSpec, size = 36.dp)
                        Text("@${state.peerUser.username}", fontWeight = FontWeight.Medium, fontSize = 16.sp)
                    }
                },
                navigationIcon = {
                    TextButton(onClick = { onAction(ChatRoomAction.BackClicked) }) {
                        Text("← Back")
                    }
                },
                windowInsets = WindowInsets.statusBars
            )
        },
        bottomBar = {
            Surface(
                color = MaterialTheme.colorScheme.background,
                tonalElevation = 6.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                KoniCommentComposer(
                    text = state.inputText,
                    onTextChange = { onAction(ChatRoomAction.UpdateInput(it)) },
                    onSubmit = { onAction(ChatRoomAction.SendMessage) },
                    placeholder = "Ketik pesan anonim...",
                    enabled = !state.isSending,
                    isSubmitting = state.isSending,
                    onPickMedia = { onAction(ChatRoomAction.PickMedia) },
                    onStartVoiceNote = { onAction(ChatRoomAction.StartVoiceNote) },
                    onStopVoiceNote = { onAction(ChatRoomAction.StopVoiceNote) },
                    onCancelVoiceNote = { onAction(ChatRoomAction.CancelVoiceNote) },
                    isRecording = state.isRecording,
                    selectedMediaLabel = state.selectedMediaLabel
                )
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { padding ->
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            items(state.messages, key = { it.id }) { msg ->
                ChatMessageBubble(message = msg)
            }
        }
    }
}

@Composable
private fun ChatMessageBubble(
    message: ChatMessage,
    modifier: Modifier = Modifier
) {
    val scheme = MaterialTheme.colorScheme
    val orangeAccent = Color(0xFFFF9E20)
    val outgoingColors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6))
    val incomingColors = listOf(scheme.surfaceVariant, scheme.surface)
    val shape = RoundedCornerShape(
        topStart = 22.dp,
        topEnd = 22.dp,
        bottomStart = if (message.isMine) 22.dp else 6.dp,
        bottomEnd = if (message.isMine) 6.dp else 22.dp
    )
    val textColor = if (message.isMine) Color.White else scheme.onSurface
    val alignment = if (message.isMine) Alignment.CenterEnd else Alignment.CenterStart

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = alignment
    ) {
        Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            if (!message.isMine) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 12.dp)
                        .size(width = 3.dp, height = 32.dp)
                        .clip(CircleShape)
                        .background(orangeAccent)
                )
            }

            Column(
                modifier = Modifier
                    .widthIn(max = 300.dp)
                    .shadow(
                        elevation = 5.dp,
                        shape = shape,
                        ambientColor = if (message.isMine) outgoingColors.first().copy(alpha = 0.18f)
                        else Color.Black.copy(alpha = 0.08f),
                        spotColor = if (message.isMine) outgoingColors.last().copy(alpha = 0.22f)
                        else Color.Black.copy(alpha = 0.10f)
                    )
                    .clip(shape)
                    .background(
                        Brush.linearGradient(
                            if (message.isMine) outgoingColors else incomingColors
                        )
                    )
                    .then(
                        if (message.isMine) Modifier
                        else Modifier.border(
                            width = 1.dp,
                            color = scheme.outlineVariant.copy(alpha = 0.55f),
                            shape = shape
                        )
                    )
                    .padding(horizontal = 15.dp, vertical = 11.dp)
            ) {
                if (!message.isMine) {
                    Text(
                        text = "@${message.sender.username}",
                        color = orangeAccent,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                }

                if (message.text.startsWith("🎙")) {
                    VoiceNoteMessage(
                        label = message.text.removePrefix("🎙").trim().ifEmpty { "Voice note" },
                        color = textColor
                    )
                } else {
                    Text(
                        text = message.text,
                        color = textColor,
                        fontSize = 14.sp,
                        lineHeight = 20.sp
                    )
                }

                Spacer(modifier = Modifier.height(7.dp))
                Surface(
                    color = textColor.copy(alpha = if (message.isMine) 0.13f else 0.07f),
                    shape = CircleShape,
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text(
                        text = message.timestampFormatted,
                        color = textColor.copy(alpha = 0.72f),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun VoiceNoteMessage(
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    val bars = listOf(8, 15, 11, 22, 17, 10, 19, 13, 7, 16, 11, 6)

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            color = color.copy(alpha = 0.14f),
            shape = CircleShape
        ) {
            Text(
                text = "▶",
                color = color,
                fontSize = 11.sp,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.width(82.dp)
        ) {
            bars.forEach { height ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .height(height.dp)
                        .clip(CircleShape)
                        .background(color.copy(alpha = 0.78f))
                )
            }
        }
        Text(text = label, color = color.copy(alpha = 0.82f), fontSize = 11.sp)
    }
}
