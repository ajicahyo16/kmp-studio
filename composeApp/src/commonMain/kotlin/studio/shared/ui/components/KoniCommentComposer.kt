package studio.shared.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

import androidx.compose.animation.core.*
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import kotlinx.coroutines.delay
import studio.shared.environment.LocalAppInsets

// Vector path sourced from assets/plain-2-svgrepo-com.svg.
private val CommentSendVector: ImageVector = ImageVector.Builder(
    name = "PlainSend",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = addPathNodes(
            "M20.6281 9.09373C21.8764 5.34874 22.5006 3.47624 21.5122 2.48782" +
                "C20.5237 1.49939 18.6511 2.12356 14.906 3.37189L10.2404 4.92704" +
                "M5.57477 6.48218C3.49295 7.1761 2.45203 7.52305 2.13608 8.28637" +
                "C2.06182 8.46577 2.01692 8.65596 2.00311 8.84963" +
                "C1.94433 9.67365 2.72018 10.4495 4.27188 12.0011L4.55451 12.2837" +
                "C4.80921 12.5384 4.93655 12.6658 5.03282 12.8075" +
                "C5.22269 13.0871 5.33046 13.4143 5.34393 13.7519" +
                "C5.35076 13.9232 5.32403 14.1013 5.27057 14.4574" +
                "C5.07488 15.7612 4.97703 16.4131 5.0923 16.9147" +
                "C5.32205 17.9146 6.09599 18.6995 7.09257 18.9433" +
                "C7.59255 19.0656 8.24576 18.977 9.5522 18.7997L9.62363 18.79" +
                "C9.99191 18.74 10.1761 18.715 10.3529 18.7257" +
                "C10.6738 18.745 10.9838 18.8496 11.251 19.0285" +
                "C11.3981 19.1271 11.5295 19.2585 11.7923 19.5213L12.0436 19.7725" +
                "C13.5539 21.2828 14.309 22.0379 15.1101 21.9985" +
                "C15.3309 21.9877 15.5479 21.9365 15.7503 21.8474" +
                "C16.4844 21.5244 16.8221 20.5113 17.4975 18.4851L19.0628 13.7894"
        ),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
    addPath(
        pathData = addPathNodes("M6 18L9.75 14.25M21 3L12.5 11.5"),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
}.build()

private val ComposerMediaVector: ImageVector = ImageVector.Builder(
    name = "Camera",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = addPathNodes("M12 16A3 3 0 1 0 12 10A3 3 0 0 0 12 16Z"),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f
    )
    addPath(
        pathData = addPathNodes(
            "M2 13.3636C2 10.2994 2 8.76721 2.74902 7.6666" +
                "C3.07328 7.19014 3.48995 6.78104 3.97524 6.46268" +
                "C4.69555 5.99013 5.59733 5.82123 6.978 5.76086" +
                "C7.63685 5.76086 8.20412 5.27068 8.33333 4.63636" +
                "C8.52715 3.68489 9.37805 3 10.3663 3H13.6337" +
                "C14.6219 3 15.4728 3.68489 15.6667 4.63636" +
                "C15.7959 5.27068 16.3631 5.76086 17.022 5.76086" +
                "C18.4027 5.82123 19.3044 5.99013 20.0248 6.46268" +
                "C20.51 6.78104 20.9267 7.19014 21.251 7.6666" +
                "C22 8.76721 22 10.2994 22 13.3636" +
                "C22 16.4279 22 17.9601 21.251 19.0607" +
                "C20.9267 19.5371 20.51 19.9462 20.0248 20.2646" +
                "C18.9038 21 17.3433 21 14.2222 21H9.77778" +
                "C6.65675 21 5.09624 21 3.97524 20.2646" +
                "C3.48995 19.9462 3.07328 19.5371 2.74902 19.0607" +
                "C2.53746 18.7498 2.38566 18.4045 2.27673 18"
        ),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
    addPath(
        pathData = addPathNodes("M19 10H18"),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
}.build()

private val ComposerMicVector: ImageVector = ImageVector.Builder(
    name = "Microphone2",
    defaultWidth = 24.dp,
    defaultHeight = 24.dp,
    viewportWidth = 24f,
    viewportHeight = 24f
).apply {
    addPath(
        pathData = addPathNodes(
            "M7 8C7 5.23858 9.23858 3 12 3C14.7614 3 17 5.23858 17 8V11" +
                "C17 13.7614 14.7614 16 12 16C9.23858 16 7 13.7614 7 11V8Z"
        ),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f
    )
    addPath(
        pathData = addPathNodes("M13.5 8H17M13.5 11H17M7 8H9M7 11H9M12 19V22"),
        fill = null,
        stroke = SolidColor(Color.Black),
        strokeLineWidth = 1.5f,
        strokeLineCap = StrokeCap.Round
    )
    addPath(
        pathData = addPathNodes(
            "M20.75 10C20.75 9.58579 20.4142 9.25 20 9.25C19.5858 9.25 19.25 9.58579 19.25 10H20.75Z" +
                "M4.75 10C4.75 9.58579 4.41421 9.25 4 9.25C3.58579 9.25 3.25 9.58579 3.25 10H4.75Z" +
                "M15.5121 17.3442C15.1499 17.5452 15.0192 18.0017 15.2202 18.3639" +
                "C15.4212 18.7261 15.8777 18.8568 16.2399 18.6558L15.5121 17.3442Z" +
                "M19.25 10V11H20.75V10H19.25ZM4.75 11V10H3.25V11H4.75Z" +
                "M12 18.25C7.99594 18.25 4.75 15.0041 4.75 11H3.25" +
                "C3.25 15.8325 7.16751 19.75 12 19.75V18.25Z" +
                "M19.25 11C19.25 13.7287 17.7429 16.1063 15.5121 17.3442" +
                "L16.2399 18.6558C18.928 17.1642 20.75 14.2954 20.75 11H19.25Z"
        ),
        fill = SolidColor(Color.Black)
    )
}.build()

private enum class ComposerHybridAction { Send, Voice, StopVoice }

/**
 * KoniCommentComposer — Styled after /Users/darlin/Documents/obsidian/koni/v2-koni
 *
 * Features:
 * - Rounded Pill Surface Container (24dp radius).
 * - BasicTextField with smooth multi-line input & placeholder.
 * - Horizontal quick emoji reaction strip (❤️, 😂, 🥰, 🔥, 👏, 😭, 😍, ✨, 🙏, 💯, 😌, 👀).
 * - Send pill button with SVG icon from koni v2.
 * - Reply-to target bar with animated collapse.
 */
@Composable
fun KoniCommentComposer(
    text: String,
    onTextChange: (String) -> Unit,
    onSubmit: () -> Unit,
    modifier: Modifier = Modifier,
    replyingToUsername: String? = null,
    onCancelReply: (() -> Unit)? = null,
    placeholder: String = "Tulis komentar...",
    enabled: Boolean = true,
    isSubmitting: Boolean = false,
    onPickMedia: (() -> Unit)? = null,
    onStartVoiceNote: (() -> Unit)? = null,
    onStopVoiceNote: (() -> Unit)? = null,
    onCancelVoiceNote: (() -> Unit)? = null,
    isRecording: Boolean = false,
    selectedMediaLabel: String? = null
) {
    val quickReactions = listOf("❤️", "😂", "🥰", "🔥", "👏", "😭", "😍", "✨", "🙏", "💯", "😌", "👀")
    val inputScrollState = rememberScrollState()
    var recordingSeconds by remember { mutableStateOf(0) }
    val previewBottomInset = LocalAppInsets.current.bottom
    val safeAreaModifier = if (previewBottomInset > 0.dp) {
        Modifier.padding(bottom = previewBottomInset)
    } else {
        Modifier.navigationBarsPadding()
    }

    LaunchedEffect(text) {
        inputScrollState.animateScrollTo(inputScrollState.maxValue)
    }
    LaunchedEffect(isRecording) {
        if (!isRecording) {
            recordingSeconds = 0
            return@LaunchedEffect
        }
        while (true) {
            delay(1_000)
            recordingSeconds += 1
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .then(safeAreaModifier)
            .imePadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // 1. Reply Target Indicator — Animated Expand/Collapse
        AnimatedVisibility(
            visible = replyingToUsername != null,
            enter = expandVertically(),
            exit = shrinkVertically()
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp)
                    .padding(bottom = 6.dp)
            ) {
                Text(
                    text = "Balas @${replyingToUsername.orEmpty()}",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.weight(1f))
                TextButton(
                    onClick = { onCancelReply?.invoke() },
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text("Batal", fontSize = 12.sp, color = MaterialTheme.colorScheme.error)
                }
            }
        }

        // 2. Koni Pill Surface Input Bar (Matching koni v2-koni design)
        val textColor = MaterialTheme.colorScheme.onSurface
        val placeholderColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
        val canSubmit = enabled && (text.isNotBlank() || selectedMediaLabel != null) && !isSubmitting

        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.72f),
            border = BorderStroke(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
            )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
            ) {
                if (selectedMediaLabel != null && !isRecording) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier.padding(bottom = 8.dp)
                    ) {
                        Text(
                            text = "Media · $selectedMediaLabel",
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }

                // Top: Multi-line Input Field / live voice waveform
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 36.dp, max = 120.dp)
                        .padding(bottom = 8.dp)
                ) {
                    if (isRecording) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            val dotTransition = rememberInfiniteTransition(label = "recording_dot")
                            val dotAlpha by dotTransition.animateFloat(
                                initialValue = 0.35f,
                                targetValue = 1f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(600),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "recording_dot_alpha"
                            )
                            Box(
                                Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = dotAlpha))
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = "${(recordingSeconds / 60).toString().padStart(2, '0')}:" +
                                    (recordingSeconds % 60).toString().padStart(2, '0'),
                                color = MaterialTheme.colorScheme.error,
                                fontSize = 12.sp
                            )
                            Spacer(Modifier.width(12.dp))
                            RecordingWaveform(
                                modifier = Modifier.weight(1f),
                                color = Color(0xFF7C3AED)
                            )
                            if (onCancelVoiceNote != null) {
                                TextButton(onClick = onCancelVoiceNote) {
                                    Text("Batal", fontSize = 11.sp)
                                }
                            }
                        }
                    } else BasicTextField(
                        value = text,
                        onValueChange = onTextChange,
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(inputScrollState),
                        enabled = enabled && !isSubmitting,
                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                            color = textColor,
                            fontSize = 14.sp
                        ),
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Default),
                        decorationBox = { innerTextField ->
                            Box(contentAlignment = Alignment.CenterStart) {
                                if (text.isEmpty()) {
                                    Text(
                                        text = placeholder,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = placeholderColor,
                                        fontSize = 14.sp
                                    )
                                }
                                innerTextField()
                            }
                        }
                    )
                }

                // Bottom Row: Quick Emoji Strip + Padding Spacer + Animated Send Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (onPickMedia != null) {
                        IconButton(
                            onClick = onPickMedia,
                            enabled = enabled && !isSubmitting && !isRecording,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(
                                imageVector = ComposerMediaVector,
                                contentDescription = "Pilih media",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }

                    // Left: Quick Reaction Emojis
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        quickReactions.forEach { reaction ->
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .clickable(enabled = enabled && !isSubmitting) {
                                        onTextChange(text + reaction)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = reaction, fontSize = 15.sp)
                            }
                        }
                    }

                    // ── Safe Padding Separation between Emoticon Strip & Send Button ──
                    Spacer(modifier = Modifier.width(14.dp))

                    // Right: Animated Send Button (Pill Shape with Spring Scale & Rotation Pop)
                    val hybridAction = when {
                        canSubmit -> ComposerHybridAction.Send
                        isRecording -> ComposerHybridAction.StopVoice
                        else -> ComposerHybridAction.Voice
                    }
                    val voiceEnabled = enabled && onStartVoiceNote != null && onStopVoiceNote != null
                    val actionEnabled = when (hybridAction) {
                        ComposerHybridAction.Send -> canSubmit
                        ComposerHybridAction.Voice -> voiceEnabled
                        ComposerHybridAction.StopVoice -> onStopVoiceNote != null
                    }
                    val sendButtonScale by animateFloatAsState(
                        targetValue = if (isRecording) 1.12f else 1.0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "send_button_scale"
                    )

                    val sendButtonRotation by animateFloatAsState(
                        targetValue = if (canSubmit) -12f else 0f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow
                        ),
                        label = "send_button_rotation"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(40.dp)
                            .graphicsLayer {
                                scaleX = sendButtonScale
                                scaleY = sendButtonScale
                                rotationZ = sendButtonRotation
                            }
                            .clip(CircleShape)
                            .background(
                                when (hybridAction) {
                                    ComposerHybridAction.Send -> MaterialTheme.colorScheme.primary
                                    ComposerHybridAction.Voice -> Color(0xFF7C3AED)
                                    ComposerHybridAction.StopVoice -> MaterialTheme.colorScheme.error
                                }
                            )
                            .clickable(enabled = actionEnabled) {
                                when (hybridAction) {
                                    ComposerHybridAction.Send -> onSubmit()
                                    ComposerHybridAction.Voice -> onStartVoiceNote?.invoke()
                                    ComposerHybridAction.StopVoice -> onStopVoiceNote?.invoke()
                                }
                            }
                    ) {
                        if (isSubmitting) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                color = MaterialTheme.colorScheme.onPrimary,
                                strokeWidth = 2.dp
                            )
                        } else {
                            AnimatedContent(
                                targetState = hybridAction,
                                transitionSpec = {
                                    fadeIn(tween(160)) togetherWith fadeOut(tween(120))
                                },
                                label = "composer_hybrid_action"
                            ) { action ->
                                when (action) {
                                    ComposerHybridAction.Send -> Icon(
                                        imageVector = CommentSendVector,
                                        contentDescription = "Kirim",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(25.dp)
                                    )
                                    ComposerHybridAction.Voice -> Icon(
                                        imageVector = ComposerMicVector,
                                        contentDescription = "Rekam voice note",
                                        tint = Color.White,
                                        modifier = Modifier.size(23.dp)
                                    )
                                    ComposerHybridAction.StopVoice -> Box(
                                        Modifier
                                            .size(13.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(MaterialTheme.colorScheme.onError)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun RecordingWaveform(
    modifier: Modifier = Modifier,
    color: Color
) {
    val transition = rememberInfiniteTransition(label = "recording_waveform")
    Row(
        modifier = modifier.height(28.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(12) { index ->
            val heightScale by transition.animateFloat(
                initialValue = 0.2f + (index % 4) * 0.12f,
                targetValue = 0.95f - (index % 3) * 0.14f,
                animationSpec = infiniteRepeatable(
                    animation = tween(360 + index * 24, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "waveform_bar_$index"
            )
            Box(
                Modifier
                    .width(3.dp)
                    .fillMaxHeight(heightScale)
                    .clip(CircleShape)
                    .background(color)
            )
        }
    }
}
