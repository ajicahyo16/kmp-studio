package studio.registry


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import studio.previewdata.ProfileExamplePreviewData
import studio.state.StudioStateHolder

class StudioScreenRegistryTest {
    @Test
    fun `template contains one example and optional sandboxes`() {
        assertNotNull(StudioScreenRegistry.findById("profile-example"))
        assertNotNull(StudioScreenRegistry.findById("navigation-sandbox"))
        assertNotNull(StudioScreenRegistry.findById("runtime-sandbox"))
        assertNull(StudioScreenRegistry.findById("missing"))
    }

    @Test
    fun `search makes template intent discoverable`() {
        assertEquals(listOf("profile-example"), StudioScreenRegistry.search("safe to delete").map { it.id })
        assertEquals(2, StudioScreenRegistry.search("sandbox").size)
        assertTrue(StudioScreenRegistry.search("unknown").isEmpty())
    }

    @Test
    fun `example preview data is deterministic`() {
        assertEquals(ProfileExamplePreviewData.forState("verified"), ProfileExamplePreviewData.forState("verified"))
    }

    @Test
    fun `changing screen resets preview state`() {
        val holder = StudioStateHolder(ProjectStudioRegistry.registry)
        holder.selectPreviewState("verified")
        holder.selectScreen("runtime-sandbox")

        assertEquals("runtime-sandbox", holder.state.selectedScreenId)
        assertEquals("default", holder.state.selectedPreviewStateId)
    }

    @Test
    fun `invalid ids do not mutate studio state`() {
        val holder = StudioStateHolder(ProjectStudioRegistry.registry)
        val initial = holder.state
        holder.selectScreen("missing")
        holder.selectPreviewState("missing")
        assertEquals(initial, holder.state)
    }
}
