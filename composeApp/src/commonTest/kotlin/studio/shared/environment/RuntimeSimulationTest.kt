package studio.shared.environment

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class RuntimeSimulationTest {
    @Test
    fun testDefaultRuntimeEnvironment() {
        val env = RuntimeEnvironment()
        assertEquals(LifecycleState.Resumed, env.lifecycle)
        assertEquals(PermissionState.Unknown, env.cameraPermission)
        assertEquals(PermissionState.Unknown, env.locationPermission)
        assertEquals(NetworkStatus.Online, env.network)
        assertTrue(env.camera.isAvailable)
        assertTrue(env.location.isAvailable)
        assertFalse(env.keyboardVisible)
        assertEquals(0f, env.sensors.roll)
        assertEquals(9.8f, env.sensors.accelerometerY)
    }

    @Test
    fun testCustomRuntimeEnvironmentCopy() {
        val base = RuntimeEnvironment()
        val custom = base.copy(
            lifecycle = LifecycleState.Paused,
            network = NetworkStatus.Offline,
            keyboardVisible = true,
            camera = CameraMock(isAvailable = false),
            sensors = SensorState(roll = 45f, isProximityNear = true)
        )
        assertEquals(LifecycleState.Paused, custom.lifecycle)
        assertEquals(NetworkStatus.Offline, custom.network)
        assertTrue(custom.keyboardVisible)
        assertFalse(custom.camera.isAvailable)
        assertEquals(45f, custom.sensors.roll)
        assertTrue(custom.sensors.isProximityNear)
    }
}
