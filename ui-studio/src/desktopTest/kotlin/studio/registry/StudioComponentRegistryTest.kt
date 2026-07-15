package studio.registry

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import studio.state.StudioStateHolder

class StudioComponentRegistryTest {
    @Test
    fun `combined registry contains screens and components`() {
        assertNotNull(StudioPreviewRegistry.findById("timeline"))
        assertNotNull(StudioPreviewRegistry.findById("component-post-card"))
        assertNotNull(StudioPreviewRegistry.findById("component-avatar"))
        assertNotNull(StudioPreviewRegistry.findById("component-button"))
    }

    @Test
    fun `component search matches name category and kind`() {
        assertEquals(listOf("component-post-card"), StudioPreviewRegistry.search("Post Card").map { it.id })
        assertTrue(StudioPreviewRegistry.search("Controls").any { it.id == "component-button" })
        assertEquals(3, StudioPreviewRegistry.search("Component").size)
    }

    @Test
    fun `dsl rejects component without states`() {
        assertFailsWith<IllegalArgumentException> {
            studioComponent("invalid") {
                name = "Invalid"
                render { _, _ -> }
            }
        }
    }

    @Test
    fun `dsl rejects component without renderer`() {
        assertFailsWith<IllegalArgumentException> {
            studioComponent("invalid") {
                state("default", "Default")
            }
        }
    }

    @Test
    fun `selecting component resets to component default state`() {
        val holder = StudioStateHolder()
        holder.selectPreviewState("many-posts")

        holder.selectScreen("component-post-card")

        assertEquals("component-post-card", holder.state.selectedScreenId)
        assertEquals("default", holder.state.selectedPreviewStateId)
    }

    @Test
    fun `preview ids are globally unique`() {
        val ids = StudioPreviewRegistry.previews.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }
}
