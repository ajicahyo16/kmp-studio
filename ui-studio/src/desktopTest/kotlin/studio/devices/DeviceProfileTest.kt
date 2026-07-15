package studio.devices

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import studio.shared.environment.DeviceOrientation

class DeviceProfileTest {
    @Test
    fun `every registered profile is valid`() {
        DeviceRegistry.devices.forEach { device ->
            assertTrue(device.validationErrors().isEmpty(), device.id)
        }
    }

    @Test
    fun `orientation selects explicitly calibrated configuration`() {
        val device = DeviceRegistry.findById("iphone-pro")!!

        assertEquals(393f, device.configuration(DeviceOrientation.Portrait).widthDp)
        assertEquals(852f, device.configuration(DeviceOrientation.Landscape).widthDp)
        assertEquals(59f, device.configuration(DeviceOrientation.Landscape).safeDrawingInsets.startDp)
    }

    @Test
    fun `invalid profile reports calibration errors`() {
        val valid = DeviceRegistry.devices.first()
        val invalidVariant = valid.primaryVariant.copy(devicePixelRatio = 0f)
        val invalid = valid.copy(variants = listOf(invalidVariant))

        assertTrue(invalid.validationErrors().any { it.endsWith("DPR must be positive") })
    }
}
