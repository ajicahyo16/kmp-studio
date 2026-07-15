package studio.devices

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import studio.shared.environment.DevicePlatform

class CalibratedProfileCodecTest {
    @Test
    fun `schema v1 round trip preserves calibration and navigation`() {
        val source = DeviceRegistry.devices.first()
        val decoded = CalibratedProfileCodec.decode(CalibratedProfileCodec.encode(source))

        assertTrue(decoded.isValid, decoded.errors.joinToString())
        assertEquals(source.calibration.source, decoded.device?.calibration?.source)
        assertEquals(source.calibration.operatingSystem, decoded.device?.calibration?.operatingSystem)
        assertEquals(source.portrait.navigationType, decoded.device?.portrait?.navigationType)
    }

    @Test
    fun `measured label requires real matching runtime recorder`() {
        val source = DeviceRegistry.devices.first().copy(
            id = "measured-without-recorder",
            calibration = DeviceRegistry.devices.first().calibration.copy(
                accuracy = CalibrationAccuracy.Measured,
                capturedAt = null,
            ),
        )
        val invalid = CalibratedProfileCodec.decode(CalibratedProfileCodec.encode(source))
        assertFalse(invalid.isValid)
        assertTrue(invalid.errors.any { "runtime recorder" in it })

        val measured = source.copy(
            calibration = source.calibration.copy(capturedAt = "2026-07-15T12:00:00Z"),
        )
        val valid = CalibratedProfileCodec.decode(
            CalibratedProfileCodec.encode(
                measured,
                ProfileRecorderContract(DevicePlatform.IOS, true, "ios-recorder/1"),
            ),
        )
        assertTrue(valid.isValid, valid.errors.joinToString())
    }

    @Test
    fun `registry rejects built in collision and accepts explicit imported profile`() {
        val builtIn = DeviceRegistry.devices.first()
        assertTrue(DeviceRegistry.import(builtIn).isFailure)

        val custom = builtIn.copy(id = "test-import-${System.nanoTime()}", category = DeviceCategory.Custom)
        assertTrue(DeviceRegistry.import(custom).isSuccess)
        assertTrue(DeviceRegistry.isImported(custom.id))
        assertTrue(DeviceRegistry.import(custom).isFailure)
        assertTrue(DeviceRegistry.import(custom.copy(name = "Updated"), replaceImported = true).isSuccess)
        assertEquals("Updated", DeviceRegistry.findById(custom.id)?.name)
        DeviceRegistry.removeImported(custom.id)
    }
}
