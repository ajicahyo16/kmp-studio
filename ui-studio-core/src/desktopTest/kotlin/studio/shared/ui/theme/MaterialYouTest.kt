package studio.core.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class MaterialYouTest {
    @Test
    fun `persisted argb seed is decoded as a standard color`() {
        assertEquals(Color(0xFF6750A4), colorFromArgb(0xFF6750A4L))
        assertEquals(Color(0xFF0061A4), colorFromArgb(0xFF0061A4L))
    }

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

    @Test
    fun `generated colors can be converted to argb for desktop rendering`() {
        MaterialYouStyle.entries.forEach { style ->
            listOf(false, true).forEach { darkTheme ->
                val scheme = materialYouColorScheme(
                    seed = Color(0xFF6750A4),
                    darkTheme = darkTheme,
                    style = style,
                )

                // Skia converts theme colors to ARGB before drawing. This used to
                // throw when the generated color contained an invalid color-space ID.
                scheme.primary.toArgb()
                scheme.primaryContainer.toArgb()
                scheme.background.toArgb()
                scheme.surfaceVariant.toArgb()
            }
        }
    }
}
