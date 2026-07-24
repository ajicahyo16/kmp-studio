package studio.canvas



import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset

import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer

import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isCtrlPressed
import androidx.compose.ui.input.pointer.isMetaPressed
import androidx.compose.ui.input.pointer.onPointerEvent
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import androidx.compose.ui.ExperimentalComposeUiApi
import studio.devices.DeviceFrame
import studio.devices.DeviceModel
import studio.devices.DeviceRegistry
import studio.devices.calculateDeviceScale
import studio.registry.StudioScreenDefinition
import studio.registry.StudioRegistry
import studio.core.environment.DeviceOrientation
import studio.core.environment.RuntimeEnvironment
import studio.state.KeyboardBehavior
import studio.screenshot.ScreenshotController
import studio.screenshot.ScreenshotMetadata
import studio.screenshot.ScreenshotResolution
import studio.error.StudioErrorChannel
import studio.accessibility.AccessibilityFilter
import studio.core.api.StudioPreviewHost
import studio.core.theme.MaterialYouStyle

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun StudioCanvas(
    registry: StudioRegistry,
    previewHost: StudioPreviewHost,
    selectedScreenId: String,
    selectedPreviewStateId: String,
    selectedDeviceId: String,
    selectedDeviceIds: Set<String>,
    multiDeviceMode: Boolean,
    orientation: DeviceOrientation,
    scale: Float,
    fitToCanvas: Boolean,
    canvasOffsetX: Float,
    canvasOffsetY: Float,
    showDeviceFrame: Boolean,
    showSafeArea: Boolean,
    showSystemBars: Boolean,
    showGrid: Boolean,
    keyboardVisible: Boolean,
    keyboardHeightDp: Int,
    keyboardBehavior: KeyboardBehavior,
    fontScale: Float,
    locale: String,
    darkTheme: Boolean,
    materialYouEnabled: Boolean,
    materialYouSeedArgb: Long,
    materialYouStyle: MaterialYouStyle,
    materialYouContrast: Float,
    accessibilityFilter: AccessibilityFilter,
    showTouchTargets: Boolean,
    showTextDiagnostics: Boolean,
    reduceMotion: Boolean,
    animationPlaying: Boolean,
    animationDurationMultiplier: Float,
    animationRefreshRateHz: Int,
    animationRestartKey: Int,
    runtimeEnvironment: RuntimeEnvironment,
    previewInstanceKey: Int,
    scenarioRunning: Boolean = false,
    selectedScenarioId: String? = null,
    scenarioStepIndex: Int = -1,
    onEvent: (String, String) -> Unit,
    screenshotController: ScreenshotController,
    snapshotController: studio.semantic.SnapshotController,
    errorChannel: StudioErrorChannel,
    onCanvasZoomChanged: (Float) -> Unit,
    onCanvasPan: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val screen = registry.findById(selectedScreenId) ?: registry.defaultPreview
    val previewState = screen.resolvePreviewState(selectedPreviewStateId)
    val primaryDevice = DeviceRegistry.findById(selectedDeviceId) ?: DeviceRegistry.devices.first()
    val selectedDevices = DeviceRegistry.devices.filter { it.id in selectedDeviceIds }
        .ifEmpty { listOf(primaryDevice) }
    val captureLayer = rememberGraphicsLayer()
    val captureModifier = Modifier.drawWithContent {
        captureLayer.record { this@drawWithContent.drawContent() }
        drawLayer(captureLayer)
    }
    val portrait = orientation == DeviceOrientation.Portrait
    val framePadding = if (screenshotController.mode == studio.screenshot.ScreenshotMode.DeviceFrame) 16 else 0
    val logicalWidth = primaryDevice.configuration(orientation).widthDp.toInt() + framePadding
    val logicalHeight = primaryDevice.configuration(orientation).heightDp.toInt() + framePadding
    val physicalWidth = (if (portrait) primaryDevice.primaryVariant.physicalWidthPx else primaryDevice.primaryVariant.physicalHeightPx) +
        (framePadding * primaryDevice.primaryVariant.devicePixelRatio).toInt()
    val physicalHeight = (if (portrait) primaryDevice.primaryVariant.physicalHeightPx else primaryDevice.primaryVariant.physicalWidthPx) +
        (framePadding * primaryDevice.primaryVariant.devicePixelRatio).toInt()
    val screenshotMetadata = ScreenshotMetadata(
        previewId = screen.id,
        deviceId = primaryDevice.id,
        theme = buildString {
            append(if (darkTheme) "dark" else "light")
            if (materialYouEnabled) {
                append("-material-you-")
                append(materialYouStyle.name.lowercase())
                append("-")
                append(materialYouSeedArgb.toString(16))
                append("-contrast-")
                append((materialYouContrast * 100).toInt())
            }
        },
        stateId = if (scenarioRunning && selectedScenarioId != null) {
            "${selectedScenarioId}-step${scenarioStepIndex}"
        } else {
            previewState.id
        },
        mode = screenshotController.mode,
        resolution = screenshotController.resolution,
        outputWidthPx = if (screenshotController.resolution == ScreenshotResolution.Physical) physicalWidth else logicalWidth,
        outputHeightPx = if (screenshotController.resolution == ScreenshotResolution.Physical) physicalHeight else logicalHeight,
    )
    screenshotController.metadata = screenshotMetadata
    LaunchedEffect(screenshotController.captureRequest) {
        if (screenshotController.captureRequest > 0) {
            runCatching { screenshotController.save(captureLayer.toImageBitmap(), screenshotMetadata) }
                .onSuccess(screenshotController::captureSucceeded)
                .onFailure(screenshotController::captureFailed)
        }
    }
    
    // Snapshot capture integration
    // Note: Full integration requires access to SemanticsOwner from the preview composition.
    // For Phase 1, we have the infrastructure in place. The capture can be triggered via
    // snapshotController.requestCapture() and will be fully connected in testing phase.
    LaunchedEffect(snapshotController.captureRequest) {
        if (snapshotController.captureRequest > 0) {
            snapshotController.captureCurrent(
                screenId = selectedScreenId,
                stateId = selectedPreviewStateId,
                deviceId = selectedDeviceId,
                theme = if (darkTheme) "dark" else "light",
            )
        }
    }

    val canvasBackground = MaterialTheme.colorScheme.surfaceVariant
    val dotColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.18f)

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .clipToBounds()
            .drawBehind {
                // Draw dot grid background
                drawRect(canvasBackground)
                val gridSpacing = 20f * scale
                val dotRadius = 1.5f * scale.coerceIn(0.5f, 1.5f)
                val offsetX = canvasOffsetX % gridSpacing
                val offsetY = canvasOffsetY % gridSpacing
                var x = offsetX
                while (x < size.width) {
                    var y = offsetY
                    while (y < size.height) {
                        drawCircle(
                            color = dotColor,
                            radius = dotRadius,
                            center = Offset(x, y),
                        )
                        y += gridSpacing
                    }
                    x += gridSpacing
                }
            }
            .onPointerEvent(PointerEventType.Scroll) { event ->
                if (event.keyboardModifiers.isCtrlPressed || event.keyboardModifiers.isMetaPressed) {
                    val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                    if (delta != 0f) {
                        val factor = if (delta < 0f) 1.1f else 0.9f
                        onCanvasZoomChanged((scale * factor).coerceIn(0.2f, 2f))
                        event.changes.forEach { it.consume() }
                    }
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onCanvasPan(dragAmount.x, dragAmount.y)
                }
            },
    ) {
        val density = LocalDensity.current
        val canvasWidth = maxWidth
        val canvasHeight = maxHeight
        val centerOffsetX = with(density) { (canvasWidth / 2).toPx() } + canvasOffsetX
        val centerOffsetY = with(density) { (canvasHeight / 2).toPx() } + canvasOffsetY

        // Content layer — all devices are placed here, transformed by pan+zoom
        Box(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    translationX = centerOffsetX
                    translationY = centerOffsetY
                    scaleX = 1f  // zoom is applied per-device
                    scaleY = 1f
                    transformOrigin = TransformOrigin(0f, 0f)
                },
        ) {
            if (multiDeviceMode) {
                Row(
                    modifier = Modifier,
                    horizontalArrangement = Arrangement.spacedBy(36.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    selectedDevices.forEach { device ->
                        key(device.id) {
                            val configuration = device.configuration(orientation)
                            val resolvedScale = if (fitToCanvas) {
                                calculateDeviceScale(
                                    viewportWidthDp = configuration.widthDp + if (showDeviceFrame) 16f else 0f,
                                    viewportHeightDp = configuration.heightDp + if (showDeviceFrame) 16f else 0f,
                                    availableWidthPx = with(density) { 360.dp.toPx() },
                                    availableHeightPx = with(density) { (canvasHeight - 88.dp).toPx() },
                                    density = density,
                                    paddingPx = 0f,
                                )
                            } else scale

                            DevicePreview(
                                previewHost = previewHost,
                                device = device,
                                screen = screen,
                                previewStateId = previewState.id,
                                orientation = orientation,
                                scale = resolvedScale,
                                showDeviceFrame = showDeviceFrame,
                                showSafeArea = showSafeArea,
                                showSystemBars = showSystemBars,
                                showGrid = showGrid,
                                keyboardVisible = keyboardVisible,
                                keyboardHeightDp = keyboardHeightDp,
                                keyboardBehavior = keyboardBehavior,
                                fontScale = fontScale,
                                locale = locale,
                                accessibilityFilter = accessibilityFilter,
                                showTouchTargets = showTouchTargets,
                                showTextDiagnostics = showTextDiagnostics,
                                reduceMotion = reduceMotion,
                                darkTheme = darkTheme,
                                materialYouEnabled = materialYouEnabled,
                                materialYouSeedArgb = materialYouSeedArgb,
                                materialYouStyle = materialYouStyle,
                                materialYouContrast = materialYouContrast,
                                animationPlaying = animationPlaying,
                                animationDurationMultiplier = animationDurationMultiplier,
                                animationRefreshRateHz = animationRefreshRateHz,
                                animationRestartKey = animationRestartKey,
                                runtimeEnvironment = runtimeEnvironment,
                                snapshotController = snapshotController,
                                errorChannel = errorChannel,
                                previewInstanceKey = previewInstanceKey,
                                onEvent = onEvent,
                                captureMode = if (device.id == primaryDevice.id) screenshotController.mode else null,
                                captureModifier = if (device.id == primaryDevice.id) captureModifier else Modifier,
                                inspectionActive = device.id == primaryDevice.id,
                            )
                        }
                    }
                }
            } else {
                val configuration = primaryDevice.configuration(orientation)
                val resolvedScale = if (fitToCanvas) {
                    calculateDeviceScale(
                        viewportWidthDp = configuration.widthDp + if (showDeviceFrame) 16f else 0f,
                        viewportHeightDp = configuration.heightDp + if (showDeviceFrame) 16f else 0f,
                        availableWidthPx = with(density) { canvasWidth.toPx() },
                        availableHeightPx = with(density) { canvasHeight.toPx() },
                        density = density,
                        paddingPx = with(density) { 56.dp.toPx() },
                    )
                } else scale

                // Offset to center the device within the transformed space
                val frameExtra = if (showDeviceFrame) 16.dp else 0.dp
                val deviceWidthPx = with(density) { (configuration.widthDp.dp + frameExtra).toPx() } * resolvedScale
                val deviceHeightPx = with(density) { (configuration.heightDp.dp + frameExtra).toPx() } * resolvedScale

                Box(
                    modifier = Modifier.graphicsLayer {
                        translationX = -deviceWidthPx / 2f
                        translationY = -deviceHeightPx / 2f
                    },
                ) {
                    DevicePreview(
                        previewHost = previewHost,
                        device = primaryDevice,
                        screen = screen,
                        previewStateId = previewState.id,
                        orientation = orientation,
                        scale = resolvedScale,
                        showDeviceFrame = showDeviceFrame,
                        showSafeArea = showSafeArea,
                        showSystemBars = showSystemBars,
                        showGrid = showGrid,
                        keyboardVisible = keyboardVisible,
                        keyboardHeightDp = keyboardHeightDp,
                        keyboardBehavior = keyboardBehavior,
                        fontScale = fontScale,
                        locale = locale,
                        accessibilityFilter = accessibilityFilter,
                        showTouchTargets = showTouchTargets,
                        showTextDiagnostics = showTextDiagnostics,
                        reduceMotion = reduceMotion,
                        darkTheme = darkTheme,
                        materialYouEnabled = materialYouEnabled,
                        materialYouSeedArgb = materialYouSeedArgb,
                        materialYouStyle = materialYouStyle,
                        materialYouContrast = materialYouContrast,
                        animationPlaying = animationPlaying,
                        animationDurationMultiplier = animationDurationMultiplier,
                        animationRefreshRateHz = animationRefreshRateHz,
                        animationRestartKey = animationRestartKey,
                        runtimeEnvironment = runtimeEnvironment,
                        snapshotController = snapshotController,
                        errorChannel = errorChannel,
                        previewInstanceKey = previewInstanceKey,
                        onEvent = onEvent,
                        captureMode = screenshotController.mode,
                        captureModifier = captureModifier,
                        inspectionActive = true,
                    )
                }
            }
        }

        studio.performance.PerformanceMonitorPanel(
            onLogEvent = onEvent,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun DevicePreview(
    previewHost: StudioPreviewHost,
    device: DeviceModel,
    screen: StudioScreenDefinition,
    previewStateId: String,
    orientation: DeviceOrientation,
    scale: Float,
    showDeviceFrame: Boolean,
    showSafeArea: Boolean,
    showSystemBars: Boolean,
    showGrid: Boolean,
    keyboardVisible: Boolean,
    keyboardHeightDp: Int,
    keyboardBehavior: KeyboardBehavior,
    fontScale: Float,
    locale: String,
    accessibilityFilter: AccessibilityFilter,
    showTouchTargets: Boolean,
    showTextDiagnostics: Boolean,
    reduceMotion: Boolean,
    darkTheme: Boolean,
    materialYouEnabled: Boolean,
    materialYouSeedArgb: Long,
    materialYouStyle: MaterialYouStyle,
    materialYouContrast: Float,
    animationPlaying: Boolean,
    animationDurationMultiplier: Float,
    animationRefreshRateHz: Int,
    animationRestartKey: Int,
    runtimeEnvironment: RuntimeEnvironment,
    snapshotController: studio.semantic.SnapshotController,
    errorChannel: StudioErrorChannel,
    previewInstanceKey: Int,
    onEvent: (String, String) -> Unit,
    captureMode: studio.screenshot.ScreenshotMode?,
    captureModifier: Modifier,
    inspectionActive: Boolean,
) {
    val configuration = device.configuration(orientation)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${device.name} · ${configuration.widthDp.toInt()} × ${configuration.heightDp.toInt()} dp · ${(scale * 100).toInt()}%",
            modifier = Modifier.padding(bottom = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        val frameExtra = if (showDeviceFrame) 16.dp else 0.dp
        val surfaceWidth = configuration.widthDp.dp + frameExtra
        val surfaceHeight = configuration.heightDp.dp + frameExtra
        Box(
            modifier = Modifier.width(surfaceWidth * scale).height(surfaceHeight * scale),
        ) {
          DeviceFrame(
            previewHost = previewHost,
            device = device,
            orientation = orientation,
            showFrame = showDeviceFrame,
            showSystemBars = showSystemBars,
            showSafeArea = showSafeArea,
            showGrid = showGrid,
            keyboardVisible = keyboardVisible,
            keyboardHeightDp = keyboardHeightDp,
            keyboardBehavior = keyboardBehavior,
            fontScale = fontScale,
            locale = locale,
            accessibilityFilter = accessibilityFilter,
            showTouchTargets = showTouchTargets,
            showTextDiagnostics = showTextDiagnostics,
            reduceMotion = reduceMotion,
            darkTheme = darkTheme,
            materialYouEnabled = materialYouEnabled,
            materialYouSeedArgb = materialYouSeedArgb,
            materialYouStyle = materialYouStyle,
            materialYouContrast = materialYouContrast,
            animationPlaying = animationPlaying,
            animationDurationMultiplier = animationDurationMultiplier,
            animationRefreshRateHz = animationRefreshRateHz,
            animationRestartKey = animationRestartKey,
            runtimeEnvironment = runtimeEnvironment,
            snapshotController = snapshotController,
            captureMode = captureMode,
            captureModifier = captureModifier,
            inspectionActive = inspectionActive,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                transformOrigin = TransformOrigin(0f, 0f)
            },
        ) {
            // Error boundary untuk isolasi crash
            val errorState = rememberPreviewErrorState()
            
            PreviewErrorBoundary(
                screenName = screen.name,
                stateId = previewStateId,
                errorState = errorState,
                onError = { error ->
                    errorChannel.publish(error)
                    // Log error untuk debugging
                    println("Preview crashed: ${error.screenName} / ${error.stateId}")
                    println(error.message)
                },
                errorContent = { error, onRetry, onDismiss ->
                    PreviewErrorUI(
                        error = error,
                        onRetry = onRetry,
                        onDismiss = onDismiss,
                    )
                }
            ) {
                key(previewInstanceKey) {
                    screen.content(previewStateId) { action -> onEvent(screen.name, action) }
                }
            }
          }
        }
    }
}
