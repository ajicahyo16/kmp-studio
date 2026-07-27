package studio.shared.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import studio.shared.TransitionDirection
import studio.shared.transitionDirection
import studio.shared.ui.screens.examples.profile.ProfileExampleAction
import studio.shared.ui.screens.examples.profile.ProfileExampleUiState
import androidx.compose.ui.unit.dp
import studio.shared.environment.WindowWidthClass
import studio.shared.environment.calculateWindowWidthClass
import studio.shared.ui.theme.AppDarkColorScheme
import studio.shared.ui.theme.AppLightColorScheme
import androidx.compose.ui.graphics.Color

class ProductionUiStateTest {
    @Test
    fun `example state is immutable through copy`() {
        val original = ProfileExampleUiState("darlin", "Darlin", "Bio")
        val updated = original.copy(isFollowing = true)

        assertFalse(original.isFollowing)
        assertEquals(true, updated.isFollowing)
    }

    @Test
    fun `example action carries production identifier`() {
        assertEquals("post-2", ProfileExampleAction.PostClicked("post-2").postId)
    }

    @Test
    fun `window width class uses responsive boundaries`() {
        assertEquals(WindowWidthClass.Compact, calculateWindowWidthClass(599.dp))
        assertEquals(WindowWidthClass.Medium, calculateWindowWidthClass(600.dp))
        assertEquals(WindowWidthClass.Expanded, calculateWindowWidthClass(840.dp))
    }

    @Test
    fun `tab transition direction follows index movement`() {
        assertEquals(TransitionDirection.Forward, transitionDirection(0, 3))
        assertEquals(TransitionDirection.Backward, transitionDirection(3, 1))
        assertEquals(TransitionDirection.None, transitionDirection(2, 2))
    }

    @Test
    fun `production color schemes are explicit and stable`() {
        assertEquals(Color(0xFF6366F1), AppLightColorScheme.primary)
        assertEquals(Color(0xFFF8FAFC), AppLightColorScheme.background)
        assertEquals(Color(0xFFEEF1F4), AppLightColorScheme.surface)
        assertEquals(Color(0xFFEEF1F4), AppLightColorScheme.surfaceContainerLow)
        assertEquals(Color(0xFF818CF8), AppDarkColorScheme.primary)
        assertEquals(Color(0xFF000000), AppDarkColorScheme.background)
        assertEquals(Color(0xFF181A1D), AppDarkColorScheme.surface)
        assertEquals(Color(0xFF181A1D), AppDarkColorScheme.surfaceContainerLow)
    }

}
