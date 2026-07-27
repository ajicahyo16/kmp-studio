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
        assertNotNull(ProjectStudioRegistry.registry.findById("profile-example"))
        assertNotNull(ProjectStudioRegistry.registry.findById("component-post-card"))
        assertNotNull(ProjectStudioRegistry.registry.findById("component-avatar"))
        assertNotNull(ProjectStudioRegistry.registry.findById("component-button"))
    }

    @Test
    fun `component search matches name category and kind`() {
        assertEquals(listOf("component-post-card"), ProjectStudioRegistry.registry.search("Post Card").map { it.id })
        assertTrue(ProjectStudioRegistry.registry.search("Controls").any { it.id == "component-button" })
        assertEquals(4, ProjectStudioRegistry.registry.search("Component").size)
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
        val holder = StudioStateHolder(ProjectStudioRegistry.registry)
        holder.selectPreviewState("verified")

        holder.selectScreen("component-post-card")

        assertEquals("component-post-card", holder.state.selectedScreenId)
        assertEquals("default", holder.state.selectedPreviewStateId)
    }

    @Test
    fun `preview ids are globally unique`() {
        val ids = ProjectStudioRegistry.registry.previews.map { it.id }
        assertEquals(ids.size, ids.distinct().size)
    }

    @Test
    fun `typed screen can drive an injected registry`() {
        val screen = studioScreen(
            id = "external-profile",
            name = "External Profile",
            states = listOf(
                studioState("default", "Default", "Darlin"),
                studioState("empty", "Empty", ""),
            ),
        ) { _ -> }
        val registry = StudioRegistry(listOf(screen))
        val holder = StudioStateHolder(
            initialState = studio.state.StudioState(
                selectedScreenId = screen.id,
                selectedPreviewStateId = screen.defaultPreviewState.id,
            ),
            registry = registry,
        )

        holder.selectPreviewState("empty")

        assertEquals("empty", holder.state.selectedPreviewStateId)
        assertEquals(screen, registry.findById("external-profile"))
    }

    @Test
    fun `typed screen rejects duplicate state ids`() {
        assertFailsWith<IllegalArgumentException> {
            studioScreen(
                id = "duplicate-states",
                name = "Duplicate states",
                states = listOf(
                    studioState("default", "One", 1),
                    studioState("default", "Two", 2),
                ),
            ) { _ -> }
        }
    }
}
