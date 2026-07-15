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
        val chatRoomPreview = StudioScreenRegistry.screens.first { it.id == "chat-room" }
        assertNotNull(chatRoomPreview)
        assertEquals(1, chatRoomPreview.animationScenarios.size)

        val scenario = chatRoomPreview.animationScenarios.first()
        assertEquals("chat-send-message", scenario.id)
        assertEquals("Send Message Timeline", scenario.name)
        assertEquals("empty", scenario.initialStateId)
        assertEquals("default", scenario.expectedFinalStateId)
        assertEquals(2, scenario.steps.size)
        assertEquals(500, scenario.steps[0].delayMs)
        assertEquals("DRAFT_HELLO", scenario.steps[0].action)
        assertEquals("message-drafted", scenario.steps[0].checkpointName)
    }
}
