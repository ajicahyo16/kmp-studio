package studio.registry


import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class AnimationPreviewDslTest {
    @Test
    fun testComponentRegistryAnimationScenarios() {
        val postCardPreview = StudioComponentRegistry.components.first { it.id == "component-post-card" }
        assertNotNull(postCardPreview)
        assertEquals(1, postCardPreview.animationScenarios.size)

        val scenario = postCardPreview.animationScenarios.first()
        assertEquals("like-toggle", scenario.id)
        assertEquals("Like Button Pulse", scenario.name)
        assertEquals("default", scenario.initialStateId)
        assertEquals("default", scenario.expectedFinalStateId)
        
        assertEquals(2, scenario.steps.size)
        assertEquals(500, scenario.steps[0].delayMs)
        assertEquals("LIKE", scenario.steps[0].action)
        assertEquals("liked-pulsing", scenario.steps[0].checkpointName)

        assertEquals(1000, scenario.steps[1].delayMs)
        assertEquals("LIKE", scenario.steps[1].action)
        assertEquals("unliked-pulsing", scenario.steps[1].checkpointName)
    }

    @Test
    fun testScreenRegistryAnimationScenarios() {
        val sandbox = StudioScreenRegistry.screens.first { it.id == "navigation-sandbox" }
        assertNotNull(sandbox)
        assertEquals(1, sandbox.animationScenarios.size)

        val scenario = sandbox.animationScenarios.first()
        assertEquals("sandbox-push-pop", scenario.id)
        assertEquals("Push & Pop Stack Flow", scenario.name)
        assertEquals("default", scenario.initialStateId)
        assertEquals("default", scenario.expectedFinalStateId)
        assertEquals(2, scenario.steps.size)
        assertEquals(500, scenario.steps[0].delayMs)
        assertEquals("PUSH_DETAILS", scenario.steps[0].action)
        assertEquals("details-pushed", scenario.steps[0].checkpointName)
    }
}
