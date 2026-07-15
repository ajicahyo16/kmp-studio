package studio.registry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import studio.previewdata.TimelinePreviewData
import studio.state.StudioStateHolder

class StudioScreenRegistryTest {
    @Test
    fun `registry contains the three MVP screens`() {
        assertNotNull(StudioScreenRegistry.findById("timeline"))
        assertNotNull(StudioScreenRegistry.findById("profile"))
        assertNotNull(StudioScreenRegistry.findById("chat-room"))
        assertNull(StudioScreenRegistry.findById("missing"))
    }

    @Test
    fun `search matches screen name and category`() {
        assertEquals(listOf("chat-room"), StudioScreenRegistry.search("chat").map { it.id })
        assertEquals(listOf("timeline"), StudioScreenRegistry.search("feed").map { it.id })
        assertTrue(StudioScreenRegistry.search("unknown").isEmpty())
    }

    @Test
    fun `invalid preview state falls back to default`() {
        val timeline = StudioScreenRegistry.findById("timeline")!!

        assertEquals("default", timeline.resolvePreviewState("missing").id)
    }

    @Test
    fun `fake preview data is stable and deterministic`() {
        val first = TimelinePreviewData.forState("many-posts")
        val second = TimelinePreviewData.forState("many-posts")

        assertEquals(first, second)
        assertEquals(100, first.posts.size)
    }

    @Test
    fun `changing screen resets preview state to its default`() {
        val holder = StudioStateHolder()
        holder.selectPreviewState("many-posts")
        holder.selectScreen("profile")

        assertEquals("profile", holder.state.selectedScreenId)
        assertEquals("default", holder.state.selectedPreviewStateId)
    }

    @Test
    fun `invalid ids do not mutate studio state`() {
        val holder = StudioStateHolder()
        val initial = holder.state

        holder.selectScreen("missing")
        holder.selectPreviewState("missing")

        assertEquals(initial, holder.state)
    }
}
