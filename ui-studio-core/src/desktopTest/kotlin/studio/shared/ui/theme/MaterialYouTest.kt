package studio.core.theme

import androidx.compose.ui.graphics.Color
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class MaterialYouTest {
    @Test
    fun `schemes are deterministic across themes and styles`() {
        val light = materialYouColorScheme(Color(0xFF6750A4), darkTheme = false)
        val dark = materialYouColorScheme(Color(0xFF6750A4), darkTheme = true)
        val vibrant = materialYouColorScheme(
            Color(0xFF6750A4), false, MaterialYouStyle.Vibrant, 0.5f,
        )
        val repeated = materialYouColorScheme(Color(0xFF6750A4), darkTheme = false)
        assertEquals(light.primary, repeated.primary)
        assertEquals(light.background, repeated.background)
        assertFalse(light.primary == dark.primary)
        assertFalse(light.primary == vibrant.primary)
    }
}
