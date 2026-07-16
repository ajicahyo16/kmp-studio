package studio.devices


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeviceCatalogTest {
    @Test
    fun `catalog contains all nine unique iPhone viewports`() {
        val actual = DeviceRegistry.devices
            .filter { it.manufacturer == "Apple" }
            .map { it.portrait.widthDp.toInt() to it.portrait.heightDp.toInt() }
            .toSet()

        val expected = setOf(
            440 to 956,
            402 to 874,
            420 to 912,
            430 to 932,
            393 to 852,
            428 to 926,
            390 to 844,
            375 to 812,
            375 to 667,
        )

        assertEquals(expected, actual)
    }

    @Test
    fun `model aliases share one viewport family`() {
        val standard = DeviceRegistry.findById("iphone-390x844")!!

        assertTrue(standard.variants.any { it.modelName == "iPhone 12" })
        assertTrue(standard.variants.any { it.modelName == "iPhone 16" })
    }

    @Test
    fun `mini resolution mismatch is retained as calibration warning`() {
        val mini = DeviceRegistry.findById("iphone-mini")!!

        assertTrue(mini.validationErrors().isEmpty())
        assertTrue(mini.calibrationWarnings().any { it.contains("iPhone 13 mini") })
    }

    @Test
    fun `device ids are unique`() {
        val ids = DeviceRegistry.devices.map { it.id }

        assertEquals(ids.size, ids.distinct().size)
    }
}
