package studio.devices


import androidx.compose.ui.unit.Density
import kotlin.test.Test
import kotlin.test.assertEquals

class DeviceScaleTest {
    private val density = Density(2f)

    @Test
    fun `fit scale uses the smaller dimension`() {
        val scale = calculateDeviceScale(
            viewportWidthDp = 400f,
            viewportHeightDp = 800f,
            availableWidthPx = 1_000f,
            availableHeightPx = 1_000f,
            density = density,
            paddingPx = 0f,
        )

        assertEquals(0.625f, scale)
    }

    @Test
    fun `fit scale does not upscale past one`() {
        val scale = calculateDeviceScale(
            viewportWidthDp = 400f,
            viewportHeightDp = 800f,
            availableWidthPx = 4_000f,
            availableHeightPx = 4_000f,
            density = density,
            paddingPx = 0f,
        )

        assertEquals(1f, scale)
    }

    @Test
    fun `fit scale respects lower bound`() {
        val scale = calculateDeviceScale(
            viewportWidthDp = 800f,
            viewportHeightDp = 1_200f,
            availableWidthPx = 100f,
            availableHeightPx = 100f,
            density = density,
            paddingPx = 24f,
        )

        assertEquals(0.25f, scale)
    }
}
