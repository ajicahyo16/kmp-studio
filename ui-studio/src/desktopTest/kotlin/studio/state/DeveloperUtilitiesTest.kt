package studio.state

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class DeveloperUtilitiesTest {
    @Test
    fun `reset preview increments instance key`() {
        val holder = StudioStateHolder()

        holder.resetPreview()
        holder.resetPreview()

        assertEquals(2, holder.state.previewInstanceKey)
    }

    @Test
    fun `environment values are clamped and updated`() {
        val holder = StudioStateHolder()

        holder.setFontScale(3f)
        holder.setKeyboardHeight(50)
        holder.setLocale("en-US")
        holder.setKeyboardBehavior(KeyboardBehavior.Resize)

        assertEquals(2f, holder.state.fontScale)
        assertEquals(160, holder.state.keyboardHeightDp)
        assertEquals("en-US", holder.state.locale)
        assertEquals(KeyboardBehavior.Resize, holder.state.keyboardBehavior)
    }

    @Test
    fun `event logger records newest first and can clear`() {
        val logger = StudioEventLogger()
        logger.log("Timeline", "LikeClicked")
        logger.log("Chat", "SendClicked")

        assertEquals("Chat", logger.events.first().source)
        assertTrue(logger.events.first().timestamp > 0)
        logger.clear()
        assertTrue(logger.events.isEmpty())
    }

    @Test
    fun `inspector can collapse and expand`() {
        val holder = StudioStateHolder()

        holder.setInspectorCollapsed(true)
        assertTrue(holder.state.inspectorCollapsed)
        holder.setInspectorCollapsed(false)
        assertEquals(false, holder.state.inspectorCollapsed)
    }
}
