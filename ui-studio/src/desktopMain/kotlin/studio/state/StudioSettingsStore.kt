package studio.state

import java.util.prefs.Preferences
import studio.devices.DeviceRegistry
import studio.registry.StudioPreviewRegistry
import studio.registry.StudioRegistry
import studio.shared.environment.DeviceOrientation
import studio.shared.environment.LifecycleState
import studio.shared.environment.PermissionState
import studio.shared.environment.NetworkStatus
import studio.accessibility.AccessibilityFilter
import studio.shared.ui.theme.MaterialYouStyle

interface StudioSettingsStore {
    fun load(): StudioState
    fun save(state: StudioState)
}

class PreferencesStudioSettingsStore(
    private val preferences: Preferences = Preferences.userRoot().node("studio/kmp-ui-studio"),
    private val registry: StudioRegistry = StudioPreviewRegistry.default,
) : StudioSettingsStore {
    override fun load(): StudioState = runCatching {
        val defaults = StudioState()
        val previewId = preferences.get("previewId", defaults.selectedScreenId)
            .takeIf { registry.findById(it) != null }
            ?: registry.defaultPreview.id
        val preview = registry.findById(previewId)!!
        val previewStateId = preferences.get("previewStateId", defaults.selectedPreviewStateId)
            .takeIf { id -> preview.previewStates.any { it.id == id } }
            ?: preview.defaultPreviewState.id
        val storedDeviceIds = preferences.get("deviceIds", defaults.selectedDeviceIds.joinToString(","))
            .split(',')
            .filterTo(linkedSetOf()) { DeviceRegistry.findById(it) != null }
            .ifEmpty { defaults.selectedDeviceIds }
        val primaryDevice = preferences.get("primaryDeviceId", defaults.selectedDeviceId)
            .takeIf { it in storedDeviceIds }
            ?: storedDeviceIds.first()

        defaults.copy(
            selectedScreenId = previewId,
            selectedPreviewStateId = previewStateId,
            selectedDeviceId = primaryDevice,
            selectedDeviceIds = storedDeviceIds,
            favoriteDeviceIds = preferences.get("favoriteDeviceIds", "")
                .split(',')
                .filterTo(linkedSetOf()) { DeviceRegistry.findById(it) != null },
            multiDeviceMode = preferences.getBoolean("multiDeviceMode", defaults.multiDeviceMode),
            orientation = enumValue(preferences.get("orientation", defaults.orientation.name), defaults.orientation),
            scale = preferences.getFloat("scale", defaults.scale).coerceIn(0.2f, 2f),
            fitToCanvas = preferences.getBoolean("fitToCanvas", defaults.fitToCanvas),
            showDeviceFrame = preferences.getBoolean("showDeviceFrame", defaults.showDeviceFrame),
            showSafeArea = preferences.getBoolean("showSafeArea", defaults.showSafeArea),
            showSystemBars = preferences.getBoolean("showSystemBars", defaults.showSystemBars),
            showGrid = preferences.getBoolean("showGrid", defaults.showGrid),
            keyboardVisible = preferences.getBoolean("keyboardVisible", defaults.keyboardVisible),
            keyboardHeightDp = preferences.getInt("keyboardHeightDp", defaults.keyboardHeightDp).coerceIn(160, 420),
            keyboardBehavior = enumValue(
                preferences.get("keyboardBehavior", defaults.keyboardBehavior.name),
                defaults.keyboardBehavior,
            ),
            fontScale = preferences.getFloat("fontScale", defaults.fontScale).coerceIn(0.75f, 2f),
            locale = preferences.get("locale", defaults.locale).ifBlank { defaults.locale },
            darkTheme = preferences.getBoolean("darkTheme", defaults.darkTheme),
            materialYouEnabled = preferences.getBoolean("materialYouEnabled", defaults.materialYouEnabled),
            materialYouSeedArgb = preferences.getLong("materialYouSeedArgb", defaults.materialYouSeedArgb),
            materialYouStyle = enumValue(
                preferences.get("materialYouStyle", defaults.materialYouStyle.name),
                defaults.materialYouStyle,
            ),
            materialYouContrast = preferences.getFloat("materialYouContrast", defaults.materialYouContrast).coerceIn(-1f, 1f),
            accessibilityFilter = enumValue(
                preferences.get("accessibilityFilter", defaults.accessibilityFilter.name),
                defaults.accessibilityFilter,
            ),
            showTouchTargets = preferences.getBoolean("showTouchTargets", defaults.showTouchTargets),
            showTextDiagnostics = preferences.getBoolean("showTextDiagnostics", defaults.showTextDiagnostics),
            reduceMotion = preferences.getBoolean("reduceMotion", defaults.reduceMotion),
            animationPlaying = preferences.getBoolean("animationPlaying", defaults.animationPlaying),
            animationDurationMultiplier = preferences.getFloat("animationDurationMultiplier", defaults.animationDurationMultiplier).coerceIn(0.25f, 2f),
            animationRefreshRateHz = preferences.getInt("animationRefreshRateHz", defaults.animationRefreshRateHz),
            simulatedLifecycle = enumValue(preferences.get("simulatedLifecycle", defaults.simulatedLifecycle.name), defaults.simulatedLifecycle),
            simulatedCameraPermission = enumValue(preferences.get("simulatedCameraPermission", defaults.simulatedCameraPermission.name), defaults.simulatedCameraPermission),
            simulatedLocationPermission = enumValue(preferences.get("simulatedLocationPermission", defaults.simulatedLocationPermission.name), defaults.simulatedLocationPermission),
            simulatedCameraAvailable = preferences.getBoolean("simulatedCameraAvailable", defaults.simulatedCameraAvailable),
            simulatedLocationAvailable = preferences.getBoolean("simulatedLocationAvailable", defaults.simulatedLocationAvailable),
            simulatedLatitude = preferences.getDouble("simulatedLatitude", defaults.simulatedLatitude),
            simulatedLongitude = preferences.getDouble("simulatedLongitude", defaults.simulatedLongitude),
            simulatedNetwork = enumValue(preferences.get("simulatedNetwork", defaults.simulatedNetwork.name), defaults.simulatedNetwork),
            inspectorCollapsed = preferences.getBoolean("inspectorCollapsed", defaults.inspectorCollapsed),
            sidebarCollapsed = preferences.getBoolean("sidebarCollapsed", defaults.sidebarCollapsed),
            sidebarWidthDp = preferences.getFloat("sidebarWidthDp", defaults.sidebarWidthDp).coerceIn(180f, 420f),
            inspectorWidthDp = preferences.getFloat("inspectorWidthDp", defaults.inspectorWidthDp).coerceIn(380f, 640f),
            inspectorDock = enumValue(
                preferences.get("inspectorDock", defaults.inspectorDock.name),
                defaults.inspectorDock,
            ),
        )
    }.getOrElse {
        StudioState(
            selectedScreenId = registry.defaultPreview.id,
            selectedPreviewStateId = registry.defaultPreview.defaultPreviewState.id,
        )
    }

    override fun save(state: StudioState) {
        runCatching {
            preferences.put("previewId", state.selectedScreenId)
            preferences.put("previewStateId", state.selectedPreviewStateId)
            preferences.put("primaryDeviceId", state.selectedDeviceId)
            preferences.put("deviceIds", state.selectedDeviceIds.joinToString(","))
            preferences.put("favoriteDeviceIds", state.favoriteDeviceIds.joinToString(","))
            preferences.putBoolean("multiDeviceMode", state.multiDeviceMode)
            preferences.put("orientation", state.orientation.name)
            preferences.putFloat("scale", state.scale)
            preferences.putBoolean("fitToCanvas", state.fitToCanvas)
            preferences.putBoolean("showDeviceFrame", state.showDeviceFrame)
            preferences.putBoolean("showSafeArea", state.showSafeArea)
            preferences.putBoolean("showSystemBars", state.showSystemBars)
            preferences.putBoolean("showGrid", state.showGrid)
            preferences.putBoolean("keyboardVisible", state.keyboardVisible)
            preferences.putInt("keyboardHeightDp", state.keyboardHeightDp)
            preferences.put("keyboardBehavior", state.keyboardBehavior.name)
            preferences.putFloat("fontScale", state.fontScale)
            preferences.put("locale", state.locale)
            preferences.putBoolean("darkTheme", state.darkTheme)
            preferences.putBoolean("materialYouEnabled", state.materialYouEnabled)
            preferences.putLong("materialYouSeedArgb", state.materialYouSeedArgb)
            preferences.put("materialYouStyle", state.materialYouStyle.name)
            preferences.putFloat("materialYouContrast", state.materialYouContrast)
            preferences.put("accessibilityFilter", state.accessibilityFilter.name)
            preferences.putBoolean("showTouchTargets", state.showTouchTargets)
            preferences.putBoolean("showTextDiagnostics", state.showTextDiagnostics)
            preferences.putBoolean("reduceMotion", state.reduceMotion)
            preferences.putBoolean("animationPlaying", state.animationPlaying)
            preferences.putFloat("animationDurationMultiplier", state.animationDurationMultiplier)
            preferences.putInt("animationRefreshRateHz", state.animationRefreshRateHz)
            preferences.put("simulatedLifecycle", state.simulatedLifecycle.name)
            preferences.put("simulatedCameraPermission", state.simulatedCameraPermission.name)
            preferences.put("simulatedLocationPermission", state.simulatedLocationPermission.name)
            preferences.putBoolean("simulatedCameraAvailable", state.simulatedCameraAvailable)
            preferences.putBoolean("simulatedLocationAvailable", state.simulatedLocationAvailable)
            preferences.putDouble("simulatedLatitude", state.simulatedLatitude)
            preferences.putDouble("simulatedLongitude", state.simulatedLongitude)
            preferences.put("simulatedNetwork", state.simulatedNetwork.name)
            preferences.putBoolean("inspectorCollapsed", state.inspectorCollapsed)
            preferences.putBoolean("sidebarCollapsed", state.sidebarCollapsed)
            preferences.putFloat("sidebarWidthDp", state.sidebarWidthDp)
            preferences.putFloat("inspectorWidthDp", state.inspectorWidthDp)
            preferences.put("inspectorDock", state.inspectorDock.name)
        }
    }

    private inline fun <reified T : Enum<T>> enumValue(value: String, fallback: T): T =
        enumValues<T>().firstOrNull { it.name == value } ?: fallback
}
