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
}
