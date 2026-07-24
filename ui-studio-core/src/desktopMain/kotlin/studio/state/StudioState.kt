package studio.state


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import studio.devices.DeviceRegistry
import studio.registry.StudioRegistry
import studio.core.environment.DeviceOrientation
import studio.core.environment.LifecycleState
import studio.core.environment.PermissionState
import studio.core.environment.NetworkStatus
import studio.core.environment.AnimationScenario
import studio.core.environment.ScenarioAction
import studio.accessibility.AccessibilityFilter
import studio.core.theme.MaterialYouStyle

data class StudioState(
    val selectedScreenId: String = "",
    val selectedPreviewStateId: String = "default",
    val selectedDeviceId: String = DeviceRegistry.devices.first().id,
    val selectedDeviceIds: Set<String> = setOf(DeviceRegistry.devices.first().id),
    val multiDeviceMode: Boolean = false,
    val favoriteDeviceIds: Set<String> = emptySet(),
    val orientation: DeviceOrientation = DeviceOrientation.Portrait,
    val scale: Float = 0.7f,
    val fitToCanvas: Boolean = true,
    val canvasOffsetX: Float = 0f,
    val canvasOffsetY: Float = 0f,
    val showDeviceFrame: Boolean = true,
    val showSafeArea: Boolean = false,
    val showSystemBars: Boolean = true,
    val showGrid: Boolean = false,
    val keyboardVisible: Boolean = false,
    val keyboardHeightDp: Int = 280,
    val keyboardBehavior: KeyboardBehavior = KeyboardBehavior.Overlay,
    val fontScale: Float = 1f,
    val locale: String = "id-ID",
    val previewInstanceKey: Int = 0,
    val searchRequestKey: Int = 0,
    val inspectorCollapsed: Boolean = false,
    val sidebarCollapsed: Boolean = false,
    val sidebarWidthDp: Float = 240f,
    val inspectorWidthDp: Float = 400f,
    val inspectorDock: InspectorDock = InspectorDock.Right,
    val darkTheme: Boolean = false,
    val materialYouEnabled: Boolean = false,
    val materialYouSeedArgb: Long = 0xFF6750A4L,
    val materialYouStyle: MaterialYouStyle = MaterialYouStyle.TonalSpot,
    val materialYouContrast: Float = 0f,
    val accessibilityFilter: AccessibilityFilter = AccessibilityFilter.None,
    val showTouchTargets: Boolean = false,
    val showTextDiagnostics: Boolean = false,
    val inspectionEnabled: Boolean = false,
    val reduceMotion: Boolean = false,
    val animationPlaying: Boolean = true,
    val animationDurationMultiplier: Float = 1.0f,
    val animationRefreshRateHz: Int = 60,
    val animationRestartKey: Int = 0,
    val simulatedLifecycle: LifecycleState = LifecycleState.Resumed,
    val simulatedCameraPermission: PermissionState = PermissionState.Unknown,
    val simulatedLocationPermission: PermissionState = PermissionState.Unknown,
    val simulatedCameraAvailable: Boolean = true,
    val simulatedLocationAvailable: Boolean = true,
    val simulatedLatitude: Double = -6.200000,
    val simulatedLongitude: Double = 106.816666,
    val simulatedRoll: Float = 0f,
    val simulatedPitch: Float = 0f,
    val simulatedYaw: Float = 0f,
    val simulatedAccelerometerX: Float = 0f,
    val simulatedAccelerometerY: Float = 9.8f,
    val simulatedAccelerometerZ: Float = 0f,
    val simulatedProximityNear: Boolean = false,
    val simulatedNetwork: NetworkStatus = NetworkStatus.Online,
    val selectedScenarioId: String? = null,
    val scenarioRunning: Boolean = false,
    val scenarioStepIndex: Int = -1,
    val scenarioAction: ScenarioAction? = null,
)

enum class KeyboardBehavior {
    Resize,
    Overlay,
    Pan,
}

enum class InspectorDock {
    Left,
    Right,
}

class StudioStateHolder(
    private val registry: StudioRegistry,
    initialState: StudioState = StudioState(),
    private val onStateChanged: (StudioState) -> Unit = {},
) {
    private val stateValue = mutableStateOf(
        if (registry.findById(initialState.selectedScreenId) != null) initialState else initialState.copy(
            selectedScreenId = registry.defaultPreview.id,
            selectedPreviewStateId = registry.defaultPreview.defaultPreviewState.id,
        ),
    )
    var state: StudioState
        get() = stateValue.value
        private set(value) {
            stateValue.value = value
            onStateChanged(value)
        }

    /** Restores an exact previously captured Studio state after a temporary batch run. */
    fun restore(snapshot: StudioState) {
        state = snapshot
    }

    fun selectScreen(screenId: String) {
        val screen = registry.findById(screenId) ?: return
        state = state.copy(
            selectedScreenId = screen.id,
            selectedPreviewStateId = screen.defaultPreviewState.id,
        )
    }

    fun selectPreviewState(previewStateId: String) {
        val screen = registry.findById(state.selectedScreenId) ?: return
        val previewState = screen.previewStates.firstOrNull { it.id == previewStateId } ?: return
        state = state.copy(selectedPreviewStateId = previewState.id)
    }

    fun setDarkTheme(enabled: Boolean) {
        state = state.copy(darkTheme = enabled)
    }

    fun setMaterialYouEnabled(enabled: Boolean) {
        state = state.copy(materialYouEnabled = enabled)
    }

    fun setMaterialYouSeed(argb: Long) {
        state = state.copy(materialYouSeedArgb = argb)
    }

    fun setMaterialYouStyle(style: MaterialYouStyle) {
        state = state.copy(materialYouStyle = style)
    }

    fun setMaterialYouContrast(contrast: Float) {
        state = state.copy(materialYouContrast = contrast.coerceIn(-1f, 1f))
    }

    fun setAccessibilityFilter(filter: AccessibilityFilter) {
        state = state.copy(accessibilityFilter = filter)
    }

    fun setShowTouchTargets(enabled: Boolean) {
        state = state.copy(showTouchTargets = enabled)
    }

    fun setShowTextDiagnostics(enabled: Boolean) {
        state = state.copy(showTextDiagnostics = enabled)
    }

    fun setInspectionEnabled(enabled: Boolean) {
        state = state.copy(inspectionEnabled = enabled)
    }

    fun setReduceMotion(enabled: Boolean) {
        state = state.copy(reduceMotion = enabled)
    }

    fun setAnimationPlaying(enabled: Boolean) {
        state = state.copy(animationPlaying = enabled)
    }

    fun setAnimationDurationMultiplier(multiplier: Float) {
        state = state.copy(animationDurationMultiplier = multiplier.coerceIn(0.25f, 2f))
    }

    fun setAnimationRefreshRateHz(hz: Int) {
        state = state.copy(animationRefreshRateHz = hz)
    }

    fun triggerAnimationRestart() {
        state = state.copy(animationRestartKey = state.animationRestartKey + 1)
    }

    fun setSimulatedLifecycle(lifecycle: LifecycleState) {
        state = state.copy(simulatedLifecycle = lifecycle)
    }

    fun setSimulatedCameraPermission(permission: PermissionState) {
        state = state.copy(simulatedCameraPermission = permission)
    }

    fun setSimulatedLocationPermission(permission: PermissionState) {
        state = state.copy(simulatedLocationPermission = permission)
    }

    fun setSimulatedCameraAvailable(available: Boolean) {
        state = state.copy(simulatedCameraAvailable = available)
    }

    fun setSimulatedLocationAvailable(available: Boolean) {
        state = state.copy(simulatedLocationAvailable = available)
    }

    fun setSimulatedCoordinates(latitude: Double, longitude: Double) {
        state = state.copy(simulatedLatitude = latitude, simulatedLongitude = longitude)
    }

    fun setSimulatedSensors(
        roll: Float,
        pitch: Float,
        yaw: Float,
        accelX: Float,
        accelY: Float,
        accelZ: Float,
        proximity: Boolean,
    ) {
        state = state.copy(
            simulatedRoll = roll,
            simulatedPitch = pitch,
            simulatedYaw = yaw,
            simulatedAccelerometerX = accelX,
            simulatedAccelerometerY = accelY,
            simulatedAccelerometerZ = accelZ,
            simulatedProximityNear = proximity,
        )
    }

    fun setSimulatedNetwork(network: NetworkStatus) {
        state = state.copy(simulatedNetwork = network)
    }

    fun setSelectedScenarioId(id: String?) {
        state = state.copy(selectedScenarioId = id, scenarioStepIndex = -1, scenarioRunning = false, scenarioAction = null)
    }

    fun setScenarioRunning(running: Boolean) {
        state = state.copy(scenarioRunning = running)
    }

    fun setScenarioStepIndex(index: Int) {
        state = state.copy(scenarioStepIndex = index)
    }

    fun triggerScenarioAction(action: String) {
        state = state.copy(
            scenarioAction = ScenarioAction(
                actionId = java.util.UUID.randomUUID().toString(),
                action = action
            )
        )
    }

    fun clearScenarioAction() {
        state = state.copy(scenarioAction = null)
    }

    fun selectDevice(deviceId: String) {
        if (DeviceRegistry.findById(deviceId) != null) {
            state = state.copy(
                selectedDeviceId = deviceId,
                selectedDeviceIds = state.selectedDeviceIds + deviceId,
            )
        }
    }

    fun toggleDevice(deviceId: String) {
        if (DeviceRegistry.findById(deviceId) == null) return
        val updated = if (deviceId in state.selectedDeviceIds) {
            state.selectedDeviceIds - deviceId
        } else {
            state.selectedDeviceIds + deviceId
        }
        if (updated.isEmpty()) return
        state = state.copy(
            selectedDeviceIds = updated,
            selectedDeviceId = if (state.selectedDeviceId in updated) {
                state.selectedDeviceId
            } else {
                updated.first()
            },
        )
    }

    fun setMultiDeviceMode(enabled: Boolean) {
        state = state.copy(multiDeviceMode = enabled)
    }

    fun applyDeviceSet(deviceIds: Set<String>) {
        val validIds = DeviceRegistry.devices.map { it.id }.filterTo(linkedSetOf()) { it in deviceIds }
        if (validIds.isEmpty()) return
        state = state.copy(
            selectedDeviceIds = validIds,
            selectedDeviceId = if (state.selectedDeviceId in validIds) {
                state.selectedDeviceId
            } else {
                validIds.first()
            },
            multiDeviceMode = true,
        )
    }

    fun selectAllDevices() {
        applyDeviceSet(DeviceRegistry.devices.mapTo(linkedSetOf()) { it.id })
    }

    fun clearDeviceSelection() {
        state = state.copy(selectedDeviceIds = setOf(state.selectedDeviceId))
    }

    fun toggleFavoriteDevice(deviceId: String) {
        if (DeviceRegistry.findById(deviceId) == null) return
        state = state.copy(
            favoriteDeviceIds = if (deviceId in state.favoriteDeviceIds) {
                state.favoriteDeviceIds - deviceId
            } else {
                state.favoriteDeviceIds + deviceId
            },
        )
    }

    fun setOrientation(orientation: DeviceOrientation) {
        state = state.copy(orientation = orientation)
    }

    fun setScale(scale: Float) {
        state = state.copy(scale = scale.coerceIn(0.2f, 2f), fitToCanvas = false)
    }

    fun setCanvasOffset(x: Float, y: Float) {
        state = state.copy(canvasOffsetX = x, canvasOffsetY = y)
    }

    fun panCanvas(deltaX: Float, deltaY: Float) {
        state = state.copy(
            canvasOffsetX = state.canvasOffsetX + deltaX,
            canvasOffsetY = state.canvasOffsetY + deltaY,
            fitToCanvas = false,
        )
    }

    fun setFitToCanvas(enabled: Boolean) {
        state = state.copy(fitToCanvas = enabled, canvasOffsetX = 0f, canvasOffsetY = 0f)
    }

    fun setShowDeviceFrame(enabled: Boolean) {
        state = state.copy(showDeviceFrame = enabled)
    }

    fun setShowSafeArea(enabled: Boolean) {
        state = state.copy(showSafeArea = enabled)
    }

    fun setShowSystemBars(enabled: Boolean) {
        state = state.copy(showSystemBars = enabled)
    }

    fun setShowGrid(enabled: Boolean) {
        state = state.copy(showGrid = enabled)
    }

    fun setKeyboardVisible(enabled: Boolean) {
        state = state.copy(keyboardVisible = enabled)
    }

    fun setKeyboardHeight(heightDp: Int) {
        state = state.copy(keyboardHeightDp = heightDp.coerceIn(160, 420))
    }

    fun setKeyboardBehavior(behavior: KeyboardBehavior) {
        state = state.copy(keyboardBehavior = behavior)
    }

    fun setFontScale(fontScale: Float) {
        state = state.copy(fontScale = fontScale.coerceIn(0.75f, 2f))
    }

    fun setLocale(locale: String) {
        if (locale.isNotBlank()) state = state.copy(locale = locale)
    }

    fun resetPreview() {
        state = state.copy(previewInstanceKey = state.previewInstanceKey + 1)
    }

    fun requestSearch() {
        state = state.copy(searchRequestKey = state.searchRequestKey + 1)
    }

    fun setInspectorCollapsed(collapsed: Boolean) {
        state = state.copy(inspectorCollapsed = collapsed)
    }

    fun setSidebarCollapsed(collapsed: Boolean) {
        state = state.copy(sidebarCollapsed = collapsed)
    }

    fun setSidebarWidth(widthDp: Float) {
        state = state.copy(sidebarWidthDp = widthDp.coerceIn(180f, 420f))
    }

    fun setInspectorWidth(widthDp: Float) {
        state = state.copy(inspectorWidthDp = widthDp.coerceIn(380f, 640f))
    }

    fun setInspectorDock(dock: InspectorDock) {
        state = state.copy(inspectorDock = dock)
    }
}
