package studio.state


import java.util.prefs.Preferences
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import studio.devices.DeviceRegistry
import studio.accessibility.AccessibilityFilter
import studio.core.environment.LifecycleState
import studio.core.environment.PermissionState
import studio.core.environment.NetworkStatus

class StudioPersistenceTest {
    @Test
    fun `state holder publishes every state change to persistence callback`() {
        val saved = mutableListOf<StudioState>()
        val holder = StudioStateHolder(studio.state.TestRegistry, onStateChanged = saved::add)

        holder.setDarkTheme(true)
        holder.setSidebarWidth(320f)

        assertEquals(2, saved.size)
        assertTrue(saved.last().darkTheme)
        assertEquals(320f, saved.last().sidebarWidthDp)
    }

    @Test
    fun `panel sizes are clamped`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)

        holder.setSidebarWidth(20f)
        holder.setInspectorWidth(900f)

        assertEquals(180f, holder.state.sidebarWidthDp)
        assertEquals(640f, holder.state.inspectorWidthDp)
    }

    @Test
    fun `manual canvas zoom is clamped and disables auto fit`() {
        val holder = StudioStateHolder(studio.state.TestRegistry)

        holder.setScale(0.1f)
        assertEquals(0.2f, holder.state.scale)
        assertEquals(false, holder.state.fitToCanvas)

        holder.setScale(3f)
        assertEquals(2f, holder.state.scale)
    }

    @Test
    fun `preferences round trip restores workspace settings`() {
        val node = Preferences.userRoot().node("studio/kmp-ui-studio-tests/${System.nanoTime()}")
        try {
            val store = PreferencesStudioSettingsStore(studio.state.TestRegistry, node)
            val device = DeviceRegistry.devices[1].id
            val expected = StudioState(
                selectedScreenId = "test-screen",
                selectedPreviewStateId = "many-posts",
                selectedDeviceId = device,
                selectedDeviceIds = setOf(device),
                darkTheme = true,
                sidebarWidthDp = 333f,
                inspectorWidthDp = 410f,
                inspectorDock = InspectorDock.Left,
                sidebarCollapsed = true,
                accessibilityFilter = AccessibilityFilter.Protanopia,
                showTouchTargets = true,
                showTextDiagnostics = true,
                reduceMotion = true,
                animationPlaying = false,
                animationDurationMultiplier = 0.5f,
                animationRefreshRateHz = 90,
                simulatedLifecycle = LifecycleState.Paused,
                simulatedCameraPermission = PermissionState.Denied,
                simulatedLocationPermission = PermissionState.Granted,
                simulatedCameraAvailable = false,
                simulatedLocationAvailable = false,
                simulatedLatitude = 1.2345,
                simulatedLongitude = 6.7890,
                simulatedNetwork = NetworkStatus.Slow,
            )

            store.save(expected)
            val restored = store.load()

            assertEquals(expected.selectedScreenId, restored.selectedScreenId)
            assertEquals(expected.selectedPreviewStateId, restored.selectedPreviewStateId)
            assertEquals(expected.selectedDeviceIds, restored.selectedDeviceIds)
            assertEquals(expected.darkTheme, restored.darkTheme)
            assertEquals(expected.sidebarWidthDp, restored.sidebarWidthDp)
            assertEquals(expected.inspectorWidthDp, restored.inspectorWidthDp)
            assertEquals(expected.inspectorDock, restored.inspectorDock)
            assertEquals(expected.sidebarCollapsed, restored.sidebarCollapsed)
            assertEquals(expected.accessibilityFilter, restored.accessibilityFilter)
            assertEquals(expected.showTouchTargets, restored.showTouchTargets)
            assertEquals(expected.showTextDiagnostics, restored.showTextDiagnostics)
            assertEquals(expected.reduceMotion, restored.reduceMotion)
            assertEquals(expected.animationPlaying, restored.animationPlaying)
            assertEquals(expected.animationDurationMultiplier, restored.animationDurationMultiplier)
            assertEquals(expected.animationRefreshRateHz, restored.animationRefreshRateHz)
            assertEquals(expected.simulatedLifecycle, restored.simulatedLifecycle)
            assertEquals(expected.simulatedCameraPermission, restored.simulatedCameraPermission)
            assertEquals(expected.simulatedLocationPermission, restored.simulatedLocationPermission)
            assertEquals(expected.simulatedCameraAvailable, restored.simulatedCameraAvailable)
            assertEquals(expected.simulatedLocationAvailable, restored.simulatedLocationAvailable)
            assertEquals(expected.simulatedLatitude, restored.simulatedLatitude)
            assertEquals(expected.simulatedLongitude, restored.simulatedLongitude)
            assertEquals(expected.simulatedNetwork, restored.simulatedNetwork)
        } finally {
            node.removeNode()
        }
    }

    @Test
    fun `invalid persisted values fall back or clamp safely`() {
        val node = Preferences.userRoot().node("studio/kmp-ui-studio-tests/${System.nanoTime()}")
        try {
            node.put("previewId", "missing")
            node.put("primaryDeviceId", "missing")
            node.put("deviceIds", "missing")
            node.put("orientation", "upside-down")
            node.putFloat("scale", 99f)
            node.putFloat("sidebarWidthDp", -10f)
            node.put("animationDurationMultiplier", "invalid")
            node.put("animationRefreshRateHz", "invalid")

            val restored = PreferencesStudioSettingsStore(studio.state.TestRegistry, node).load()

            assertEquals(TestRegistry.defaultPreview.id, restored.selectedScreenId)
            assertEquals(StudioState().selectedDeviceId, restored.selectedDeviceId)
            assertEquals(StudioState().orientation, restored.orientation)
            assertEquals(2f, restored.scale)
            assertEquals(180f, restored.sidebarWidthDp)
            assertEquals(StudioState().animationDurationMultiplier, restored.animationDurationMultiplier)
            assertEquals(StudioState().animationRefreshRateHz, restored.animationRefreshRateHz)
        } finally {
            node.removeNode()
        }
    }
}
