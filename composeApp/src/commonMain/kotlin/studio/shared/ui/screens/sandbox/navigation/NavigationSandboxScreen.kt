package studio.shared.ui.screens.sandbox.navigation

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.*
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import kotlin.math.max

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NavigationSandboxScreen(
    modifier: Modifier = Modifier,
) {
    var stack by remember { mutableStateOf(listOf("Home")) }
    var dialogOpen by remember { mutableStateOf(false) }
    var bottomSheetOpen by remember { mutableStateOf(false) }
    var predictiveBackProgress by remember { mutableStateOf(0f) }
    var isPredictiveBackActive by remember { mutableStateOf(false) }
    var logs by remember { mutableStateOf(listOf("Sandbox initialized at Home")) }

    val coroutineScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }

    fun log(msg: String) {
        logs = (listOf(msg) + logs).take(50)
    }

    fun push(screen: String) {
        stack = stack + screen
        log("Pushed screen: $screen, stack: $stack")
    }

    fun pop() {
        if (bottomSheetOpen) {
            bottomSheetOpen = false
            log("Closed Bottom Sheet via back")
        } else if (dialogOpen) {
            dialogOpen = false
            log("Closed Dialog via back")
        } else if (stack.size > 1) {
            val removed = stack.last()
            stack = stack.dropLast(1)
            log("Popped screen: $removed, stack: $stack")
        } else {
            log("Already at the root of the stack")
        }
        predictiveBackProgress = 0f
    }

    val scenarioAction = studio.shared.environment.LocalScenarioAction.current
    LaunchedEffect(scenarioAction) {
        if (scenarioAction != null) {
            when (scenarioAction.action) {
                "PUSH_DETAILS" -> push("Details (${stack.size})")
                "POP" -> pop()
                else -> if (scenarioAction.action.startsWith("BACK_PROGRESS:")) {
                    predictiveBackProgress = scenarioAction.action.substringAfter(':').toFloatOrNull()?.coerceIn(0f, 1f) ?: 0f
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .focusRequester(focusRequester)
            .focusable()
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type == KeyEventType.KeyDown) {
                    when (keyEvent.key) {
                        Key.Escape, Key.Back -> {
                            log("Keyboard action (Escape/Back): Pop requested")
                            pop()
                            true
                        }
                        else -> false
                    }
                } else false
            }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val widthPx = with(androidx.compose.ui.platform.LocalDensity.current) { maxWidth.toPx() }
            var dragStartX by remember { mutableStateOf(0f) }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(stack, dialogOpen, bottomSheetOpen) {
                        detectDragGestures(
                            onDragStart = { offset ->
                                val x = offset.x
                                // Detect drag from left edge (first 40dp)
                                if (x < 120f && (stack.size > 1 || dialogOpen || bottomSheetOpen)) {
                                    isPredictiveBackActive = true
                                    dragStartX = x
                                    log("Edge gesture started: Predictive Back Active")
                                }
                            },
                            onDrag = { change, _ ->
                                if (isPredictiveBackActive) {
                                    val currentX = change.position.x
                                    val progress = ((currentX - dragStartX) / (widthPx * 0.7f)).coerceIn(0f, 1f)
                                    predictiveBackProgress = progress
                                }
                            },
                            onDragEnd = {
                                if (isPredictiveBackActive) {
                                    isPredictiveBackActive = false
                                    if (predictiveBackProgress > 0.4f) {
                                        log("Gesture committed (progress ${(predictiveBackProgress * 100).toInt()}%): Pop")
                                        pop()
                                    } else {
                                        log("Gesture cancelled (progress ${(predictiveBackProgress * 100).toInt()}%): Cancel")
                                        coroutineScope.launch {
                                            val anim = Animatable(predictiveBackProgress)
                                            anim.animateTo(0f, tween(150)) {
                                                predictiveBackProgress = value
                                            }
                                            predictiveBackProgress = 0f
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                if (isPredictiveBackActive) {
                                    isPredictiveBackActive = false
                                    predictiveBackProgress = 0f
                                    log("Gesture cancelled by system")
                                }
                            }
                        )
                    }
            ) {
                // RENDER STACK SCREENS (Revelative background scaling)
                val currentScreen = stack.last()
                val previousScreen = if (stack.size > 1) stack[stack.size - 2] else null

                // Renders the previous screen under the top screen during predictive back progress
                if (previousScreen != null && isPredictiveBackActive) {
                    val prevScale = 0.9f + (predictiveBackProgress * 0.1f)
                    val prevAlpha = 0.5f + (predictiveBackProgress * 0.5f)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = prevScale
                                scaleY = prevScale
                                alpha = prevAlpha
                            }
                    ) {
                        RenderScreen(previousScreen, {}, {}, {}, {})
                    }
                }

                // Render current top screen
                val topScale = if (isPredictiveBackActive) 1.0f - (predictiveBackProgress * 0.08f) else 1.0f
                val topTranslationX = if (isPredictiveBackActive) predictiveBackProgress * (widthPx * 0.5f) else 0f
                val topAlpha = if (isPredictiveBackActive) 1.0f - (predictiveBackProgress * 0.3f) else 1.0f

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = topScale
                            scaleY = topScale
                            translationX = topTranslationX
                            alpha = topAlpha
                        }
                ) {
                    RenderScreen(
                        name = currentScreen,
                        onPushDetails = { push("Details (${stack.size})") },
                        onPushSettings = { push("Settings") },
                        onOpenDialog = { dialogOpen = true; log("Opened Dialog") },
                        onOpenBottomSheet = { bottomSheetOpen = true; log("Opened Bottom Sheet") }
                    )
                }

                // DIALOG OVERLAY
                if (dialogOpen) {
                    val dialogScale = if (isPredictiveBackActive) 1.0f - (predictiveBackProgress * 0.15f) else 1.0f
                    val dialogAlpha = if (isPredictiveBackActive) 1.0f - predictiveBackProgress else 1.0f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = max(0f, 0.5f - predictiveBackProgress * 0.5f)))
                            .graphicsLayer {
                                scaleX = dialogScale
                                scaleY = dialogScale
                                alpha = dialogAlpha
                            }
                            .clickable(enabled = !isPredictiveBackActive) {
                                dialogOpen = false
                                log("Closed Dialog via backdrop")
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Card(
                            modifier = Modifier
                                .width(280.dp)
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(8.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text("Simulated Dialog", style = MaterialTheme.typography.titleMedium)
                                Text("This is a modal dialog overlay. Drag from left to pop and close it.", style = MaterialTheme.typography.bodyMedium)
                                Button(
                                    onClick = { dialogOpen = false; log("Closed Dialog") },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Close") }
                            }
                        }
                    }
                }

                // BOTTOM SHEET OVERLAY
                if (bottomSheetOpen) {
                    val sheetTranslationY = if (isPredictiveBackActive) predictiveBackProgress * 400f else 0f
                    val sheetAlpha = if (isPredictiveBackActive) 1.0f - predictiveBackProgress else 1.0f
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = max(0f, 0.4f - predictiveBackProgress * 0.4f)))
                            .clickable(enabled = !isPredictiveBackActive) {
                                bottomSheetOpen = false
                                log("Closed Bottom Sheet via backdrop")
                            }
                    ) {
                        Card(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(260.dp)
                                .graphicsLayer {
                                    translationY = sheetTranslationY
                                    alpha = sheetAlpha
                                },
                            shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(36.dp)
                                        .height(4.dp)
                                        .background(Color.Gray.copy(alpha = 0.5f), RoundedCornerShape(2.dp))
                                )
                                Text("Simulated Bottom Sheet", style = MaterialTheme.typography.titleMedium)
                                Text("Useful for modal selection scenarios. Swipe left/pop to dismiss.", style = MaterialTheme.typography.bodyMedium)
                                Spacer(Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = { bottomSheetOpen = false; log("Closed Bottom Sheet") },
                                    modifier = Modifier.fillMaxWidth()
                                ) { Text("Dismiss") }
                            }
                        }
                    }
                }
            }
        }

        // FLOATING DEBUG PANEL AT THE BOTTOM
        Card(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(8.dp)
                .height(180.dp),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.95f)),
            elevation = CardDefaults.cardElevation(6.dp)
        ) {
            Column(
                modifier = Modifier
                    .padding(8.dp)
                    .fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // Info row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Stack: ${stack.joinToString(" → ")}",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        "Back Active: ${if (isPredictiveBackActive) "Yes" else "No"} (${(predictiveBackProgress * 100).toInt()}%)",
                        style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp),
                        modifier = Modifier.padding(start = 6.dp)
                    )
                }

                // Controls row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Button(
                        onClick = { push("Details (${stack.size})") },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("Push", style = MaterialTheme.typography.bodySmall) }

                    OutlinedButton(
                        onClick = { pop() },
                        enabled = stack.size > 1 || dialogOpen || bottomSheetOpen,
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("Pop", style = MaterialTheme.typography.bodySmall) }

                    OutlinedButton(
                        onClick = {
                            isPredictiveBackActive = false
                            predictiveBackProgress = 0f
                            stack = listOf("Home")
                            dialogOpen = false
                            bottomSheetOpen = false
                            log("Stack reset deterministically")
                        },
                        modifier = Modifier.weight(1.2f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("Reset", style = MaterialTheme.typography.bodySmall) }
                }

                // Back progress preview slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("Back Progress", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp))
                    Slider(
                        value = predictiveBackProgress,
                        onValueChange = {
                            isPredictiveBackActive = true
                            predictiveBackProgress = it
                        },
                        onValueChangeFinished = {
                            isPredictiveBackActive = false
                            if (predictiveBackProgress > 0.5f) {
                                log("Slider back committed: Pop")
                                pop()
                            } else {
                                log("Slider back cancelled")
                                predictiveBackProgress = 0f
                            }
                        },
                        valueRange = 0f..1f,
                        modifier = Modifier.weight(1f)
                    )
                }

                // History logs
                Text("Sandbox Events", style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .background(Color.DarkGray.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(4.dp)
                ) {
                    items(logs) { entry ->
                        Text(
                            text = "• $entry",
                            style = MaterialTheme.typography.bodySmall.copy(fontSize = 10.sp, color = MaterialTheme.colorScheme.secondary)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RenderScreen(
    name: String,
    onPushDetails: () -> Unit,
    onPushSettings: () -> Unit,
    onOpenDialog: () -> Unit,
    onOpenBottomSheet: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .padding(bottom = 190.dp), // Avoid overlaying bottom panel
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // App header bar mock
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "MySandboxedApp",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }

        Text(
            text = "Current Screen: $name",
            style = MaterialTheme.typography.titleLarge
        )

        when {
            name.startsWith("Home") -> {
                Text("This is the entry point (Home) of our navigation stack. Try pushing components.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onPushDetails, modifier = Modifier.fillMaxWidth()) {
                    Text("Push Details Screen")
                }
            }
            name.startsWith("Details") -> {
                Text("Welcome to the Details Screen. Here you can inspect back swipe capabilities and push settings.", style = MaterialTheme.typography.bodyMedium)
                Button(onClick = onPushSettings, modifier = Modifier.fillMaxWidth()) {
                    Text("Push Settings Screen")
                }
            }
            name.startsWith("Settings") -> {
                Text("Simulated Settings screen. Try triggers below for Dialogs and Sheets.", style = MaterialTheme.typography.bodyMedium)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(onClick = onOpenDialog, modifier = Modifier.weight(1f)) {
                        Text("Show Dialog")
                    }
                    Button(onClick = onOpenBottomSheet, modifier = Modifier.weight(1f)) {
                        Text("Show Sheet")
                    }
                }
            }
        }
        
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "← Swipe left edge / click pop / press esc",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.outline
        )
    }
}
