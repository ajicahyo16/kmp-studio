package studio.canvas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import studio.devices.DeviceFrame
import studio.devices.DeviceModel
import studio.devices.DeviceRegistry
import studio.devices.calculateDeviceScale
import studio.registry.StudioScreenDefinition
import studio.registry.StudioPreviewRegistry
import studio.shared.environment.DeviceOrientation
import studio.shared.environment.RuntimeEnvironment
import studio.state.KeyboardBehavior
import studio.screenshot.ScreenshotController
import studio.screenshot.ScreenshotMetadata
import studio.screenshot.ScreenshotResolution
import studio.accessibility.AccessibilityFilter

@Composable
fun StudioCanvas(
    selectedScreenId: String,
    selectedPreviewStateId: String,
    selectedDeviceId: String,
    selectedDeviceIds: Set<String>,
    multiDeviceMode: Boolean,
    orientation: DeviceOrientation,
    scale: Float,
    fitToCanvas: Boolean,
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
    modifier: Modifier = Modifier,
) {
    val screen = StudioPreviewRegistry.findById(selectedScreenId) ?: StudioPreviewRegistry.previews.first()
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
        theme = if (darkTheme) "dark" else "light",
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

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant),
        contentAlignment = Alignment.Center,
    ) {
        val density = LocalDensity.current
        if (multiDeviceMode) {
            LazyRow(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(32.dp),
                horizontalArrangement = Arrangement.spacedBy(36.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(selectedDevices, key = { it.id }) { device ->
                    val configuration = device.configuration(orientation)
                    val resolvedScale = if (fitToCanvas) {
                        calculateDeviceScale(
                            viewportWidthDp = configuration.widthDp + if (showDeviceFrame) 16f else 0f,
                            viewportHeightDp = configuration.heightDp + if (showDeviceFrame) 16f else 0f,
                            availableWidthPx = with(density) { 360.dp.toPx() },
                            availableHeightPx = with(density) { (maxHeight - 88.dp).toPx() },
                            density = density,
                            paddingPx = 0f,
                        )
                    } else scale

                    DevicePreview(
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
                        animationPlaying = animationPlaying,
                        animationDurationMultiplier = animationDurationMultiplier,
                        animationRefreshRateHz = animationRefreshRateHz,
                        animationRestartKey = animationRestartKey,
                        runtimeEnvironment = runtimeEnvironment,
                        previewInstanceKey = previewInstanceKey,
                        onEvent = onEvent,
                        captureMode = if (device.id == primaryDevice.id) screenshotController.mode else null,
                        captureModifier = if (device.id == primaryDevice.id) captureModifier else Modifier,
                    )
                }
            }
        } else {
            val configuration = primaryDevice.configuration(orientation)
            val resolvedScale = if (fitToCanvas) {
                calculateDeviceScale(
                    viewportWidthDp = configuration.widthDp + if (showDeviceFrame) 16f else 0f,
                    viewportHeightDp = configuration.heightDp + if (showDeviceFrame) 16f else 0f,
                    availableWidthPx = with(density) { maxWidth.toPx() },
                    availableHeightPx = with(density) { maxHeight.toPx() },
                    density = density,
                    paddingPx = with(density) { 56.dp.toPx() },
                )
            } else scale

            DevicePreview(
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
                animationPlaying = animationPlaying,
                animationDurationMultiplier = animationDurationMultiplier,
                animationRefreshRateHz = animationRefreshRateHz,
                animationRestartKey = animationRestartKey,
                runtimeEnvironment = runtimeEnvironment,
                previewInstanceKey = previewInstanceKey,
                onEvent = onEvent,
                captureMode = screenshotController.mode,
                captureModifier = captureModifier,
            )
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
    animationPlaying: Boolean,
    animationDurationMultiplier: Float,
    animationRefreshRateHz: Int,
    animationRestartKey: Int,
    runtimeEnvironment: RuntimeEnvironment,
    previewInstanceKey: Int,
    onEvent: (String, String) -> Unit,
    captureMode: studio.screenshot.ScreenshotMode?,
    captureModifier: Modifier,
) {
    val configuration = device.configuration(orientation)
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = "${device.name} · ${configuration.widthDp.toInt()} × ${configuration.heightDp.toInt()} dp · ${(scale * 100).toInt()}%",
            modifier = Modifier.padding(bottom = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        DeviceFrame(
            device = device,
            orientation = orientation,
            scale = scale,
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
            animationPlaying = animationPlaying,
            animationDurationMultiplier = animationDurationMultiplier,
            animationRefreshRateHz = animationRefreshRateHz,
            animationRestartKey = animationRestartKey,
            runtimeEnvironment = runtimeEnvironment,
            captureMode = captureMode,
            captureModifier = captureModifier,
        ) {
            key(previewInstanceKey) {
                screen.content(previewStateId) { action -> onEvent(screen.name, action) }
            }
        }
    }
}
