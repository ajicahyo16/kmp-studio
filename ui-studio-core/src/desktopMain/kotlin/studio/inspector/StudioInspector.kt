package studio.inspector


import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Image
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.devices.DeviceRegistry
import studio.devices.DeviceSetRegistry
import studio.registry.StudioRegistry
import studio.core.environment.DeviceOrientation
import studio.core.environment.LifecycleState
import studio.core.environment.PermissionState
import studio.core.environment.NetworkStatus
import studio.core.environment.AnimationScenario
import studio.state.StudioState
import studio.state.KeyboardBehavior
import studio.state.StudioLoggedEvent
import studio.state.InspectorDock
import studio.screenshot.ComparisonView
import studio.screenshot.ScreenshotController
import studio.screenshot.ScreenshotMode
import studio.screenshot.ScreenshotResult
import studio.screenshot.ScreenshotResolution
import java.nio.file.Files
import java.nio.file.Path
import studio.devices.CalibratedProfileController
import studio.accessibility.AccessibilityFilter
import studio.accessibility.AccessibilityFontScalePresets
import studio.core.theme.MaterialYouStyle
import studio.core.theme.colorFromArgb
import studio.error.StudioErrorChannel
import studio.context.ContextFormat
import studio.matrix.MatrixCellDefinition
import studio.matrix.MatrixCellStatus
import studio.matrix.StateMatrixController

@Composable
fun StudioInspector(
    registry: StudioRegistry,
    state: StudioState,
    onCollapse: () -> Unit,
    onDockChanged: (InspectorDock) -> Unit,
    onPreviewStateSelected: (String) -> Unit,
    onDeviceSelected: (String) -> Unit,
    onDeviceToggled: (String) -> Unit,
    onDeviceSetSelected: (String) -> Unit,
    onSelectAllDevices: () -> Unit,
    onClearDeviceSelection: () -> Unit,
    onFavoriteDeviceToggled: (String) -> Unit,
    onMultiDeviceModeChanged: (Boolean) -> Unit,
    onOrientationChanged: (DeviceOrientation) -> Unit,
    onScaleChanged: (Float) -> Unit,
    onFitToCanvasChanged: (Boolean) -> Unit,
    onShowDeviceFrameChanged: (Boolean) -> Unit,
    onShowSafeAreaChanged: (Boolean) -> Unit,
    onShowSystemBarsChanged: (Boolean) -> Unit,
    onShowGridChanged: (Boolean) -> Unit,
    onKeyboardVisibleChanged: (Boolean) -> Unit,
    onKeyboardHeightChanged: (Int) -> Unit,
    onKeyboardBehaviorChanged: (KeyboardBehavior) -> Unit,
    onFontScaleChanged: (Float) -> Unit,
    onLocaleChanged: (String) -> Unit,
    onDarkThemeChanged: (Boolean) -> Unit,
    onMaterialYouEnabledChanged: (Boolean) -> Unit,
    onMaterialYouSeedChanged: (Long) -> Unit,
    onMaterialYouStyleChanged: (MaterialYouStyle) -> Unit,
    onMaterialYouContrastChanged: (Float) -> Unit,
    onAccessibilityFilterChanged: (AccessibilityFilter) -> Unit,
    onShowTouchTargetsChanged: (Boolean) -> Unit,
    onShowTextDiagnosticsChanged: (Boolean) -> Unit,
    onReduceMotionChanged: (Boolean) -> Unit,
    onAnimationPlayingChanged: (Boolean) -> Unit,
    onAnimationDurationMultiplierChanged: (Float) -> Unit,
    onAnimationRefreshRateHzChanged: (Int) -> Unit,
    onAnimationRestart: () -> Unit,
    onSimulatedLifecycleChanged: (LifecycleState) -> Unit,
    onSimulatedCameraPermissionChanged: (PermissionState) -> Unit,
    onSimulatedLocationPermissionChanged: (PermissionState) -> Unit,
    onSimulatedCameraAvailableChanged: (Boolean) -> Unit,
    onSimulatedLocationAvailableChanged: (Boolean) -> Unit,
    onSimulatedCoordinatesChanged: (Double, Double) -> Unit,
    onSimulatedSensorsChanged: (roll: Float, pitch: Float, yaw: Float, accelX: Float, accelY: Float, accelZ: Float, proximity: Boolean) -> Unit,
    onSimulatedNetworkChanged: (NetworkStatus) -> Unit,
    onPlayScenario: (AnimationScenario) -> Unit,
    onResetScenario: () -> Unit,
    onSelectScenario: (String?) -> Unit,
    events: List<StudioLoggedEvent>,
    onClearEvents: () -> Unit,
    errorChannel: StudioErrorChannel,
    snapshotController: studio.semantic.SnapshotController,
    onInspectionEnabledChanged: (Boolean) -> Unit,
    contextContent: (ContextFormat, String?) -> String,
    onCopyAiContext: (ContextFormat, String?) -> Unit,
    onExportAiContext: (ContextFormat, String?) -> Unit,
    matrixController: StateMatrixController,
    onStartMatrix: () -> Unit,
    onApplyMatrixCell: (MatrixCellDefinition) -> Unit,
    onExportMatrix: () -> Unit,
    screenshotController: ScreenshotController,
    profileController: CalibratedProfileController,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxHeight()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        val selectedDevice = DeviceRegistry.findById(state.selectedDeviceId) ?: DeviceRegistry.devices.first()
        val configuration = selectedDevice.configuration(state.orientation)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column {
                Text("Inspector", style = MaterialTheme.typography.titleMedium)
                Text("Preview controls", style = MaterialTheme.typography.bodySmall)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(
                    onClick = {
                        onDockChanged(
                            if (state.inspectorDock == InspectorDock.Right) InspectorDock.Left else InspectorDock.Right,
                        )
                    },
                ) { Text(if (state.inspectorDock == InspectorDock.Right) "Dock L" else "Dock R") }
                OutlinedButton(onClick = onCollapse) { Text("›") }
            }
        }
        Text("Device", style = MaterialTheme.typography.labelLarge)
        DeviceSelector(state.selectedDeviceId, onDeviceSelected)
        SettingSwitch("Multi-device mode", state.multiDeviceMode, onMultiDeviceModeChanged)
        if (state.multiDeviceMode) {
            DevicePicker(
                selectedDeviceId = state.selectedDeviceId,
                selectedDeviceIds = state.selectedDeviceIds,
                favoriteDeviceIds = state.favoriteDeviceIds,
                onDeviceSelected = onDeviceSelected,
                onDeviceToggled = onDeviceToggled,
                onFavoriteToggled = onFavoriteDeviceToggled,
                onDeviceSetSelected = onDeviceSetSelected,
                onSelectAll = onSelectAllDevices,
                onClear = onClearDeviceSelection,
            )
        }
        Text(
            text = "${selectedDevice.calibration.accuracy} · ${selectedDevice.calibration.operatingSystem}",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = selectedDevice.variants.joinToString { it.modelName },
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = selectedDevice.primaryVariant.let {
                "${it.physicalWidthPx} × ${it.physicalHeightPx} px · DPR ${it.devicePixelRatio} · ${it.releaseYear}"
            },
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            text = "Safe drawing: ${configuration.safeDrawingInsets.toShortText()}",
            style = MaterialTheme.typography.bodySmall,
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OrientationButton(
                label = "Portrait",
                selected = state.orientation == DeviceOrientation.Portrait,
                onClick = { onOrientationChanged(DeviceOrientation.Portrait) },
            )
            OrientationButton(
                label = "Landscape",
                selected = state.orientation == DeviceOrientation.Landscape,
                onClick = { onOrientationChanged(DeviceOrientation.Landscape) },
            )
        }

        SettingSwitch("Fit device to canvas", state.fitToCanvas, onFitToCanvasChanged)
        Text(if (state.fitToCanvas) "Canvas zoom · Auto fit" else "Canvas zoom ${(state.scale * 100).toInt()}%")
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(0.25f, 0.5f, 0.75f, 1f).forEach { zoom ->
                OutlinedButton(
                    onClick = { onScaleChanged(zoom) },
                    enabled = state.fitToCanvas || state.scale != zoom,
                    modifier = Modifier.weight(1f),
                ) { Text("${(zoom * 100).toInt()}%") }
            }
        }
        Slider(
            value = state.scale,
            onValueChange = onScaleChanged,
            valueRange = 0.2f..2f,
            enabled = !state.fitToCanvas,
        )
        Text(
            "Cmd/Ctrl + scroll to zoom · layout stays at ${configuration.widthDp.toInt()} × ${configuration.heightDp.toInt()} dp",
            style = MaterialTheme.typography.bodySmall,
        )
        if (!state.fitToCanvas && state.scale < 0.35f) {
            Text(
                "Preview is heavily downscaled. Inspect typography at 50% or higher.",
                color = MaterialTheme.colorScheme.tertiary,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        SettingSwitch("Device frame", state.showDeviceFrame, onShowDeviceFrameChanged)
        SettingSwitch("System bars", state.showSystemBars, onShowSystemBarsChanged)
        SettingSwitch("Safe area", state.showSafeArea, onShowSafeAreaChanged)
        SettingSwitch("Grid", state.showGrid, onShowGridChanged)
        SettingSwitch("Keyboard", state.keyboardVisible, onKeyboardVisibleChanged)
        if (state.keyboardVisible) {
            Text("Keyboard height ${state.keyboardHeightDp} dp")
            Slider(
                value = state.keyboardHeightDp.toFloat(),
                onValueChange = { onKeyboardHeightChanged(it.toInt()) },
                valueRange = 160f..420f,
            )
            KeyboardBehaviorSelector(state.keyboardBehavior, onKeyboardBehaviorChanged)
        }

        Text(
            "Appearance",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        SettingSwitch("Dark theme", state.darkTheme, onDarkThemeChanged)
        SettingSwitch("Material You preview", state.materialYouEnabled, onMaterialYouEnabledChanged)
        if (state.materialYouEnabled) {
            Text("Seed color", style = MaterialTheme.typography.labelMedium)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                MaterialYouSeedPresets.forEach { preset ->
                    OutlinedButton(
                        onClick = { onMaterialYouSeedChanged(preset.argb) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    ) {
                        Box(Modifier.width(16.dp).height(16.dp).background(colorFromArgb(preset.argb), RoundedCornerShape(8.dp)))
                        Text(preset.name, modifier = Modifier.padding(start = 4.dp), fontSize = 10.sp)
                    }
                }
            }
            var materialStyleMenuExpanded by remember { mutableStateOf(false) }
            OutlinedButton(onClick = { materialStyleMenuExpanded = true }, modifier = Modifier.fillMaxWidth()) {
                Text("Palette · ${state.materialYouStyle.name}")
            }
            DropdownMenu(
                expanded = materialStyleMenuExpanded,
                onDismissRequest = { materialStyleMenuExpanded = false },
            ) {
                MaterialYouStyle.entries.forEach { style ->
                    DropdownMenuItem(
                        text = { Text(style.name) },
                        onClick = {
                            onMaterialYouStyleChanged(style)
                            materialStyleMenuExpanded = false
                        },
                    )
                }
            }
            Text("Contrast ${"%.2f".format(state.materialYouContrast)}", style = MaterialTheme.typography.labelMedium)
            Slider(
                value = state.materialYouContrast,
                onValueChange = onMaterialYouContrastChanged,
                valueRange = -1f..1f,
            )
        }
        Text("Font scale ${state.fontScale}")
        Slider(
            value = state.fontScale,
            onValueChange = onFontScaleChanged,
            valueRange = 0.75f..2f,
        )
        OutlinedTextField(
            value = state.locale,
            onValueChange = onLocaleChanged,
            label = { Text("Locale") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )

        Text(
            "AI inspection",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        SettingSwitch("Inspect element", snapshotController.inspection.inspectionEnabled, onInspectionEnabledChanged)
        snapshotController.inspection.selected?.let { element ->
            Text("Selected · ${element.studioTag ?: element.id}", style = MaterialTheme.typography.labelMedium)
            Text("${element.role} · ${element.bounds.width.toInt()} × ${element.bounds.height.toInt()} px", style = MaterialTheme.typography.bodySmall)
            Text("Label · ${element.label ?: "Unavailable"}", style = MaterialTheme.typography.bodySmall)
            Text("Source · ${element.source?.file ?: "Unavailable"}", style = MaterialTheme.typography.bodySmall)
            OutlinedButton(onClick = snapshotController::clearElementSelection) { Text("Clear selection") }
        } ?: Text("Select through HTTP/MCP or inspection overlay.", style = MaterialTheme.typography.bodySmall)
        snapshotController.latestDesignChecks?.let { checks ->
            Text("Design checks · ${checks.violations.size} finding(s)", style = MaterialTheme.typography.labelMedium)
            checks.violations.take(5).forEach { violation ->
                Text("${violation.severity} · ${violation.message}", style = MaterialTheme.typography.bodySmall)
            }
        }
        var contextFormat by remember { mutableStateOf(ContextFormat.Markdown) }
        var contextPreviewVisible by remember { mutableStateOf(false) }
        var contextTemplate by remember { mutableStateOf("") }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            ContextFormat.entries.forEach { format ->
                OutlinedButton(
                    onClick = { contextFormat = format },
                    enabled = contextFormat != format,
                ) { Text(format.name) }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = { onCopyAiContext(contextFormat, contextTemplate.takeIf(String::isNotBlank)) }) { Text("Copy context") }
            OutlinedButton(onClick = { contextPreviewVisible = !contextPreviewVisible }) { Text("Preview") }
            OutlinedButton(onClick = { onExportAiContext(contextFormat, contextTemplate.takeIf(String::isNotBlank)) }) { Text("Export") }
        }
        OutlinedTextField(
            value = contextTemplate,
            onValueChange = { contextTemplate = it },
            label = { Text("Optional template") },
            placeholder = { Text("{screen} {selected} {diagnostics}") },
            modifier = Modifier.fillMaxWidth(),
        )
        if (contextPreviewVisible) {
            Surface(tonalElevation = 2.dp, shape = RoundedCornerShape(8.dp)) {
                Text(
                    contextContent(contextFormat, contextTemplate.takeIf(String::isNotBlank)).take(2_000),
                    modifier = Modifier.padding(8.dp),
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }

        Text("State matrix", modifier = Modifier.padding(top = 12.dp), style = MaterialTheme.typography.labelLarge)
        Text(
            if (matrixController.running) "Running ${matrixController.completedCells}/${matrixController.totalCells}"
            else "${matrixController.completedCells}/${matrixController.totalCells} cells",
            style = MaterialTheme.typography.bodySmall,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onStartMatrix, enabled = !matrixController.running) { Text("Run matrix") }
            OutlinedButton(onClick = matrixController::cancel, enabled = matrixController.running) { Text("Cancel") }
            OutlinedButton(onClick = onExportMatrix, enabled = matrixController.result != null) { Text("Export") }
        }
        matrixController.failure?.let { Text("Matrix error: $it", color = MaterialTheme.colorScheme.error) }
        matrixController.result?.cells?.take(32)?.forEach { cell ->
            val marker = when (cell.status) {
                MatrixCellStatus.Ok -> "✓"
                MatrixCellStatus.Warning -> "⚠"
                else -> "✕"
            }
            OutlinedButton(
                onClick = { onApplyMatrixCell(cell.definition) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("$marker ${cell.definition.state} · ${cell.definition.device} · ${cell.definition.theme} · ${cell.definition.fontScale}×")
            }
        }

        Text(
            "Accessibility",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        SettingSwitch("48 dp touch-target grid", state.showTouchTargets, onShowTouchTargetsChanged)
        SettingSwitch("Text overflow diagnostics", state.showTextDiagnostics, onShowTextDiagnosticsChanged)
        SettingSwitch("Reduce motion", state.reduceMotion, onReduceMotionChanged)
        Text("Font scale presets", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            AccessibilityFontScalePresets.forEach { preset ->
                OutlinedButton(
                    onClick = { onFontScaleChanged(preset) },
                    enabled = state.fontScale != preset,
                    modifier = Modifier.weight(1f),
                ) { Text("${preset}×") }
            }
        }
        Text("Vision simulation", style = MaterialTheme.typography.labelMedium)
        AccessibilityFilter.entries.forEach { filter ->
            OutlinedButton(
                onClick = { onAccessibilityFilterChanged(filter) },
                enabled = state.accessibilityFilter != filter,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(filter.label) }
        }
        val canonicalChecks = snapshotController.latestDesignChecks
        Text("Canonical audit · ${canonicalChecks?.violations?.size ?: 0} findings", style = MaterialTheme.typography.labelMedium)
        canonicalChecks?.rules?.filterNot { it.evaluated }?.forEach { rule ->
            Text("NOT EVALUATED · ${rule.ruleId}: ${rule.reason}", style = MaterialTheme.typography.bodySmall)
        }

        Text(
            "Animation Lab",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        SettingSwitch("Play animations", state.animationPlaying, onAnimationPlayingChanged)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onAnimationRestart,
                modifier = Modifier.weight(1f)
            ) { Text("Restart") }
            OutlinedButton(
                onClick = onAnimationRestart,
                modifier = Modifier.weight(1f)
            ) { Text("Replay") }
        }
        Text("Duration multiplier", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(0.25f, 0.5f, 1f, 2f).forEach { multiplier ->
                val label = when (multiplier) {
                    0.25f -> "0.25×"
                    0.5f -> "0.5×"
                    1f -> "1×"
                    2f -> "2×"
                    else -> "${multiplier}×"
                }
                if (state.animationDurationMultiplier == multiplier) {
                    Button(
                        onClick = { onAnimationDurationMultiplierChanged(multiplier) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onAnimationDurationMultiplierChanged(multiplier) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Text("Simulated refresh rate", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(60, 90, 120).forEach { hz ->
                if (state.animationRefreshRateHz == hz) {
                    Button(
                        onClick = { onAnimationRefreshRateHzChanged(hz) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("$hz Hz", style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onAnimationRefreshRateHzChanged(hz) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text("$hz Hz", style = MaterialTheme.typography.bodySmall) }
                }
            }
        }

        Text(
            "Runtime Simulation",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        Text("App Lifecycle", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            LifecycleState.entries.forEach { lifecycle ->
                if (state.simulatedLifecycle == lifecycle) {
                    Button(
                        onClick = { onSimulatedLifecycleChanged(lifecycle) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(lifecycle.name, style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onSimulatedLifecycleChanged(lifecycle) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(lifecycle.name, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Text("Network Status", style = MaterialTheme.typography.labelMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            NetworkStatus.entries.forEach { network ->
                if (state.simulatedNetwork == network) {
                    Button(
                        onClick = { onSimulatedNetworkChanged(network) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(network.name, style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onSimulatedNetworkChanged(network) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(network.name, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Text("Camera API Simulation", style = MaterialTheme.typography.labelMedium)
        SettingSwitch("Camera Available", state.simulatedCameraAvailable, onSimulatedCameraAvailableChanged)
        Text("Camera Permission", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(PermissionState.Unknown, PermissionState.Granted, PermissionState.Denied).forEach { perm ->
                val label = when (perm) {
                    PermissionState.Unknown -> "Ask"
                    PermissionState.Granted -> "Allow"
                    PermissionState.Denied -> "Deny"
                    else -> perm.name
                }
                if (state.simulatedCameraPermission == perm) {
                    Button(
                        onClick = { onSimulatedCameraPermissionChanged(perm) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onSimulatedCameraPermissionChanged(perm) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Text("Location GPS Simulation", style = MaterialTheme.typography.labelMedium)
        SettingSwitch("Location Available", state.simulatedLocationAvailable, onSimulatedLocationAvailableChanged)
        Text("Location Permission", style = MaterialTheme.typography.bodySmall)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(PermissionState.Unknown, PermissionState.Granted, PermissionState.Denied).forEach { perm ->
                val label = when (perm) {
                    PermissionState.Unknown -> "Ask"
                    PermissionState.Granted -> "Allow"
                    PermissionState.Denied -> "Deny"
                    else -> perm.name
                }
                if (state.simulatedLocationPermission == perm) {
                    Button(
                        onClick = { onSimulatedLocationPermissionChanged(perm) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                } else {
                    OutlinedButton(
                        onClick = { onSimulatedLocationPermissionChanged(perm) },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) { Text(label, style = MaterialTheme.typography.bodySmall) }
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            OutlinedTextField(
                value = state.simulatedLatitude.toString(),
                onValueChange = { input ->
                    input.toDoubleOrNull()?.let { onSimulatedCoordinatesChanged(it, state.simulatedLongitude) }
                },
                label = { Text("Latitude", fontSize = 10.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
            OutlinedTextField(
                value = state.simulatedLongitude.toString(),
                onValueChange = { input ->
                    input.toDoubleOrNull()?.let { onSimulatedCoordinatesChanged(state.simulatedLatitude, it) }
                },
                label = { Text("Longitude", fontSize = 10.sp) },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )
        }
        Text("Sensor Simulation", style = MaterialTheme.typography.labelMedium)
        SettingSwitch("Proximity Close", state.simulatedProximityNear) { near ->
            onSimulatedSensorsChanged(
                state.simulatedRoll, state.simulatedPitch, state.simulatedYaw,
                state.simulatedAccelerometerX, state.simulatedAccelerometerY, state.simulatedAccelerometerZ,
                near
            )
        }
        Text("Gyro Roll: ${state.simulatedRoll.toInt()}°", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = state.simulatedRoll,
            onValueChange = { roll ->
                onSimulatedSensorsChanged(
                    roll, state.simulatedPitch, state.simulatedYaw,
                    state.simulatedAccelerometerX, state.simulatedAccelerometerY, state.simulatedAccelerometerZ,
                    state.simulatedProximityNear
                )
            },
            valueRange = -180f..180f
        )
        Text("Gyro Pitch: ${state.simulatedPitch.toInt()}°", style = MaterialTheme.typography.bodySmall)
        Slider(
            value = state.simulatedPitch,
            onValueChange = { pitch ->
                onSimulatedSensorsChanged(
                    state.simulatedRoll, pitch, state.simulatedYaw,
                    state.simulatedAccelerometerX, state.simulatedAccelerometerY, state.simulatedAccelerometerZ,
                    state.simulatedProximityNear
                )
            },
            valueRange = -90f..90f
        )

        // Animation Scenarios selector & playback progress
        val screenDef = registry.findById(state.selectedScreenId)
        val scenarios = screenDef?.animationScenarios ?: emptyList()

        if (scenarios.isNotEmpty()) {
            Text(
                "Animation Scenarios",
                modifier = Modifier.padding(top = 12.dp),
                style = MaterialTheme.typography.labelLarge,
            )

            var expandedDropdown by remember { mutableStateOf(false) }
            val currentScenario = scenarios.firstOrNull { it.id == state.selectedScenarioId }

            Box(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { expandedDropdown = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(currentScenario?.name ?: "Select Scenario...")
                }
                DropdownMenu(
                    expanded = expandedDropdown,
                    onDismissRequest = { expandedDropdown = false },
                    modifier = Modifier.width(360.dp)
                ) {
                    DropdownMenuItem(
                        text = { Text("None") },
                        onClick = {
                            onSelectScenario(null)
                            expandedDropdown = false
                        }
                    )
                    scenarios.forEach { sc ->
                        DropdownMenuItem(
                            text = {
                                Column {
                                    Text(sc.name, style = MaterialTheme.typography.bodyMedium)
                                    sc.description?.let {
                                        Text(it, style = MaterialTheme.typography.bodySmall, color = Color.Gray)
                                    }
                                }
                            },
                            onClick = {
                                onSelectScenario(sc.id)
                                expandedDropdown = false
                            }
                        )
                    }
                }
            }

            if (currentScenario != null) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = { onPlayScenario(currentScenario) },
                        enabled = !state.scenarioRunning,
                        modifier = Modifier.weight(1.5f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(if (state.scenarioRunning) "Running..." else "Play Scenario", style = MaterialTheme.typography.bodySmall)
                    }
                    OutlinedButton(
                        onClick = onResetScenario,
                        modifier = Modifier.weight(0.7f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.bodySmall)
                    }
                }

                val activeStepIndex = state.scenarioStepIndex
                Text(
                    text = "Progress: ${if (activeStepIndex >= currentScenario.steps.size) "Finished" else "${activeStepIndex + 1} / ${currentScenario.steps.size}"}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.padding(top = 4.dp)
                )
                
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color.DarkGray.copy(alpha = 0.08f), RoundedCornerShape(4.dp))
                        .padding(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    currentScenario.steps.forEachIndexed { index, step ->
                        val isPassed = activeStepIndex >= index
                        val isActive = activeStepIndex == index
                        val color = when {
                            isActive -> MaterialTheme.colorScheme.primary
                            isPassed -> MaterialTheme.colorScheme.secondary
                            else -> Color.Gray
                        }
                        Text(
                            text = "${if (isPassed) "✓" else "○"} Step ${index + 1}: ${step.action} (Wait ${step.delayMs}ms)${if (step.checkpointName != null) " [Capture: ${step.checkpointName}]" else ""}",
                            fontSize = 11.sp,
                            color = color
                        )
                    }
                }
            }
        }

        Text(
            "Screen State",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        PreviewStateSelector(
            registry = registry,
            screenId = state.selectedScreenId,
            selectedPreviewStateId = state.selectedPreviewStateId,
            onPreviewStateSelected = onPreviewStateSelected,
        )

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Events", style = MaterialTheme.typography.labelLarge)
            OutlinedButton(onClick = onClearEvents, enabled = events.isNotEmpty()) { Text("Clear") }
        }
        if (events.isEmpty()) {
            Text("No interactions yet", style = MaterialTheme.typography.bodySmall)
        } else {
            events.take(10).forEach { event ->
                Text("${event.source} · ${event.action}", style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Runtime errors · ${errorChannel.history.size}", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                OutlinedButton(onClick = { errorChannel.export() }, enabled = errorChannel.history.isNotEmpty()) { Text("Export") }
                OutlinedButton(onClick = errorChannel::clear, enabled = errorChannel.history.isNotEmpty()) { Text("Clear") }
            }
        }
        if (errorChannel.history.isEmpty()) {
            Text("No runtime errors", style = MaterialTheme.typography.bodySmall)
        } else {
            errorChannel.history.take(10).forEach { error ->
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
                    shape = RoundedCornerShape(8.dp),
                ) {
                    Column(Modifier.padding(8.dp)) {
                        Text("${error.type} · ${error.exception}", style = MaterialTheme.typography.labelMedium)
                        Text(error.message, style = MaterialTheme.typography.bodySmall, maxLines = 3, overflow = TextOverflow.Ellipsis)
                        error.source?.let { Text(it, style = MaterialTheme.typography.labelSmall) }
                    }
                }
            }
        }

        Text(
            "Screenshot",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        ScreenshotMode.entries.forEach { mode ->
            if (mode == screenshotController.mode) {
                Button(onClick = { screenshotController.selectMode(mode) }, modifier = Modifier.fillMaxWidth()) {
                    Text(mode.name)
                }
            } else {
                OutlinedButton(onClick = { screenshotController.selectMode(mode) }, modifier = Modifier.fillMaxWidth()) {
                    Text(mode.name)
                }
            }
        }
        Text("Export resolution", style = MaterialTheme.typography.labelMedium)
        ScreenshotResolution.entries.forEach { resolution ->
            OutlinedButton(
                onClick = { screenshotController.selectResolution(resolution) },
                enabled = resolution != screenshotController.resolution,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(resolution.name) }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = screenshotController::requestCapture, modifier = Modifier.weight(1f)) { Text("Capture") }
            OutlinedButton(onClick = screenshotController::approveBaseline, modifier = Modifier.weight(1f)) {
                Text("Approve")
            }
        }
        Text("Comparison view", style = MaterialTheme.typography.labelMedium)
        ComparisonView.entries.forEach { view ->
            OutlinedButton(
                onClick = { screenshotController.selectComparisonView(view) },
                enabled = view != screenshotController.comparisonView,
                modifier = Modifier.fillMaxWidth(),
            ) { Text(view.name) }
        }
        screenshotController.result?.let { result ->
            Text(result.message, style = MaterialTheme.typography.bodySmall)
            result.comparison?.changedBounds?.let { bounds ->
                Text(
                    "Changed bounds · (${bounds.left}, ${bounds.top})–(${bounds.right}, ${bounds.bottom})",
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            result.comparison?.layoutShift?.let { shift ->
                Text(
                    "Layout shift · x=${shift.horizontalPx}px, y=${shift.verticalPx}px · confidence ${"%.0f".format(shift.confidence * 100)}%",
                    color = MaterialTheme.colorScheme.tertiary,
                    style = MaterialTheme.typography.labelSmall,
                )
            }
            Text(result.currentPath, style = MaterialTheme.typography.labelSmall)
            ScreenshotComparisonPreview(result, screenshotController.comparisonView)
        }
        screenshotController.error?.let { error ->
            Text(error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
        }

        Text(
            "Calibrated profiles",
            modifier = Modifier.padding(top = 12.dp),
            style = MaterialTheme.typography.labelLarge,
        )
        Text(
            "Schema v1 · Android/iOS recorder contract",
            style = MaterialTheme.typography.bodySmall,
        )
        OutlinedTextField(
            value = profileController.jsonText,
            onValueChange = { profileController.jsonText = it },
            label = { Text("Device profile JSON") },
            minLines = 5,
            maxLines = 12,
            modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            OutlinedButton(onClick = profileController::validate, modifier = Modifier.weight(1f)) { Text("Validate") }
            Button(onClick = { profileController.import() }, modifier = Modifier.weight(1f)) { Text("Import") }
            OutlinedButton(onClick = { profileController.export(state.selectedDeviceId) }, modifier = Modifier.weight(1f)) {
                Text("Export")
            }
        }
        profileController.report?.let { report ->
            Text(
                if (report.isValid) "VALID · ${report.device?.calibration?.accuracy}" else "INVALID · ${report.errors.size} errors",
                color = if (report.isValid) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.labelMedium,
            )
            report.migratedFrom?.let { Text("Migrated schema v$it → v1", style = MaterialTheme.typography.bodySmall) }
            report.errors.forEach { Text("Error: $it", color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            report.warnings.forEach { Text("Warning: $it", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.bodySmall) }
        }
        profileController.message?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
    }
}

private data class MaterialYouSeedPreset(val name: String, val argb: Long)

private val MaterialYouSeedPresets = listOf(
    MaterialYouSeedPreset("Purple", 0xFF6750A4L),
    MaterialYouSeedPreset("Blue", 0xFF0061A4L),
    MaterialYouSeedPreset("Green", 0xFF386A20L),
    MaterialYouSeedPreset("Coral", 0xFF984061L),
)

@Composable
private fun ScreenshotComparisonPreview(result: ScreenshotResult, view: ComparisonView) {
    val current = remember(result.currentPath) { loadScreenshot(result.currentPath) }
    val baseline = remember(result.baselinePath) { result.baselinePath?.let(::loadScreenshot) }
    val difference = remember(result.differencePath) { result.differencePath?.let(::loadScreenshot) }
    if (current == null || baseline == null) return

    when (view) {
        ComparisonView.SideBySide -> Row(
            modifier = Modifier.fillMaxWidth().height(180.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Image(current, null, Modifier.weight(1f).fillMaxHeight(), contentScale = ContentScale.Fit)
            Image(baseline, null, Modifier.weight(1f).fillMaxHeight(), contentScale = ContentScale.Fit)
        }
        ComparisonView.Overlay -> Box(Modifier.fillMaxWidth().height(180.dp)) {
            Image(baseline, null, Modifier.fillMaxSize(), contentScale = ContentScale.Fit)
            Image(current, null, Modifier.fillMaxSize().alpha(0.5f), contentScale = ContentScale.Fit)
        }
        ComparisonView.Difference -> difference?.let {
            Image(it, null, Modifier.fillMaxWidth().height(180.dp), contentScale = ContentScale.Fit)
        }
    }
}

private fun loadScreenshot(path: String): ImageBitmap? = runCatching {
    Files.readAllBytes(Path.of(path)).decodeToImageBitmap()
}.getOrNull()

@Composable
private fun DevicePicker(
    selectedDeviceId: String,
    selectedDeviceIds: Set<String>,
    favoriteDeviceIds: Set<String>,
    onDeviceSelected: (String) -> Unit,
    onDeviceToggled: (String) -> Unit,
    onFavoriteToggled: (String) -> Unit,
    onDeviceSetSelected: (String) -> Unit,
    onSelectAll: () -> Unit,
    onClear: () -> Unit,
) {
    var query by remember { mutableStateOf("") }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("Quick sets", style = MaterialTheme.typography.labelMedium)
        DeviceSetRegistry.sets.forEach { set ->
            OutlinedButton(
                onClick = { onDeviceSetSelected(set.id) },
                modifier = Modifier.fillMaxWidth(),
            ) {
                Text("${set.name} · ${set.deviceIds.size}")
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(onClick = onSelectAll, modifier = Modifier.weight(1f)) { Text("All") }
            OutlinedButton(onClick = onClear, modifier = Modifier.weight(1f)) { Text("Primary only") }
        }
        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            label = { Text("Search devices") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth(),
        )
        val filtered = DeviceRegistry.devices.filter { device ->
            query.isBlank() ||
                device.name.contains(query, ignoreCase = true) ||
                device.manufacturer.contains(query, ignoreCase = true) ||
                device.category.name.contains(query, ignoreCase = true) ||
                device.variants.any { it.modelName.contains(query, ignoreCase = true) }
        }.sortedWith(
            compareByDescending<studio.devices.DeviceModel> { it.id in favoriteDeviceIds }
                .thenBy { it.platform.name }
                .thenBy { it.name },
        )
        filtered.groupBy { "${it.platform.name} · ${it.category.name}" }.forEach { (group, devices) ->
            Text(group, style = MaterialTheme.typography.labelSmall)
            devices.forEach { device ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Switch(
                        checked = device.id in selectedDeviceIds,
                        onCheckedChange = { onDeviceToggled(device.id) },
                    )
                    OutlinedButton(
                        onClick = { onDeviceSelected(device.id) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text(if (device.id == selectedDeviceId) "● ${device.name}" else device.name)
                    }
                    OutlinedButton(onClick = { onFavoriteToggled(device.id) }) {
                        Text(if (device.id in favoriteDeviceIds) "★" else "☆")
                    }
                }
            }
        }
        if (filtered.isEmpty()) Text("No devices found", style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun KeyboardBehaviorSelector(
    selected: KeyboardBehavior,
    onSelected: (KeyboardBehavior) -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        KeyboardBehavior.entries.forEach { behavior ->
            if (behavior == selected) {
                Button(onClick = { onSelected(behavior) }, modifier = Modifier.fillMaxWidth()) {
                    Text(behavior.name)
                }
            } else {
                OutlinedButton(onClick = { onSelected(behavior) }, modifier = Modifier.fillMaxWidth()) {
                    Text(behavior.name)
                }
            }
        }
    }
}

@Composable
private fun PreviewStateSelector(
    registry: StudioRegistry,
    screenId: String,
    selectedPreviewStateId: String,
    onPreviewStateSelected: (String) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val screen = registry.findById(screenId) ?: registry.defaultPreview
    val selected = screen.resolvePreviewState(selectedPreviewStateId)

    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
        Text(selected.name)
    }
    selected.description?.let {
        Text(it, style = MaterialTheme.typography.bodySmall)
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        screen.previewStates.forEach { previewState ->
            DropdownMenuItem(
                text = { Text(previewState.name) },
                onClick = {
                    onPreviewStateSelected(previewState.id)
                    expanded = false
                },
            )
        }
    }
}

private fun studio.devices.DeviceInsets.toShortText(): String =
    "T${topDp.toInt()} B${bottomDp.toInt()} S${startDp.toInt()} E${endDp.toInt()} dp"

@Composable
private fun DeviceSelector(selectedDeviceId: String, onDeviceSelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    val selected = DeviceRegistry.findById(selectedDeviceId) ?: DeviceRegistry.devices.first()

    OutlinedButton(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
        Text(selected.name)
    }
    DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
        DeviceRegistry.devices.forEach { device ->
            DropdownMenuItem(
                text = { Text("${device.manufacturer} · ${device.name}") },
                onClick = {
                    onDeviceSelected(device.id)
                    expanded = false
                },
            )
        }
    }
}

@Composable
private fun OrientationButton(label: String, selected: Boolean, onClick: () -> Unit) {
    if (selected) {
        Button(onClick = onClick) { Text(label) }
    } else {
        OutlinedButton(onClick = onClick) { Text(label) }
    }
}

@Composable
private fun SettingSwitch(label: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(label)
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
