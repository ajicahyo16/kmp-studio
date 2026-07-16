package studio.shared.ui

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import studio.shared.ui.screens.chat.ChatRoomAction
import studio.shared.ui.screens.chat.ChatRoomUiState
import studio.shared.ui.screens.profile.ProfileAction
import studio.shared.ui.screens.profile.ProfileUiState
import studio.shared.ui.screens.timeline.TimelineAction
import studio.shared.ui.screens.timeline.TimelinePost
import studio.shared.ui.screens.timeline.TimelineUiState
import androidx.compose.ui.unit.dp
import studio.shared.environment.WindowWidthClass
import studio.shared.environment.calculateWindowWidthClass
import studio.shared.ui.theme.AppDarkColorScheme
import studio.shared.ui.theme.AppLightColorScheme
import androidx.compose.ui.graphics.Color
import studio.shared.ui.theme.MaterialYouStyle
import studio.shared.ui.theme.materialYouColorScheme

class ProductionUiStateTest {
    @Test
    fun `timeline state is immutable through copy`() {
        val original = TimelineUiState(posts = listOf(TimelinePost("1", "Alya", "Hello", 1)))
        val updated = original.copy(posts = original.posts.map { it.copy(isLiked = true) })

        assertFalse(original.posts.first().isLiked)
        assertEquals(true, updated.posts.first().isLiked)
    }

    @Test
    fun `screen actions carry production identifiers`() {
        assertEquals("post-1", (TimelineAction.LikeClicked("post-1") as TimelineAction.LikeClicked).postId)
        assertEquals("post-2", (ProfileAction.PostClicked("post-2") as ProfileAction.PostClicked).postId)
        assertEquals("Hello", (ChatRoomAction.DraftChanged("Hello") as ChatRoomAction.DraftChanged).value)
    }

    @Test
    fun `profile and chat defaults require no runtime dependency`() {
        val profile = ProfileUiState("darlin", "Darlin", "Bio")
        val chat = ChatRoomUiState("Alya", isOnline = false)

        assertEquals(emptyList(), profile.posts)
        assertEquals(emptyList(), chat.messages)
    }

    @Test
    fun `window width class uses responsive boundaries`() {
        assertEquals(WindowWidthClass.Compact, calculateWindowWidthClass(599.dp))
        assertEquals(WindowWidthClass.Medium, calculateWindowWidthClass(600.dp))
        assertEquals(WindowWidthClass.Expanded, calculateWindowWidthClass(840.dp))
    }

    @Test
    fun `production color schemes are explicit and stable`() {
        assertEquals(Color(0xFF4F46E5), AppLightColorScheme.primary)
        assertEquals(Color(0xFFFFFBFE), AppLightColorScheme.background)
        assertEquals(Color(0xFFC5C0FF), AppDarkColorScheme.primary)
        assertEquals(Color(0xFF1C1B1F), AppDarkColorScheme.background)
    }

    @Test
    fun `material you schemes are deterministic across themes and styles`() {
        val light = materialYouColorScheme(Color(0xFF6750A4), darkTheme = false)
        val dark = materialYouColorScheme(Color(0xFF6750A4), darkTheme = true)
        val vibrant = materialYouColorScheme(
            Color(0xFF6750A4),
            darkTheme = false,
            style = MaterialYouStyle.Vibrant,
            contrastLevel = 0.5f,
        )

        val repeated = materialYouColorScheme(Color(0xFF6750A4), darkTheme = false)
        assertEquals(light.primary, repeated.primary)
        assertEquals(light.background, repeated.background)
        assertEquals(light.surface, repeated.surface)
        assertFalse(light.primary == dark.primary)
        assertFalse(light.primary == vibrant.primary)
    }
}
