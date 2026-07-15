package studio.shared.environment

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.assertFalse

class AnimationEnvironmentTest {
    @Test
    fun testDefaultValues() {
        val env = AnimationEnvironment()
        assertTrue(env.isPlaying)
        assertEquals(1.0f, env.durationMultiplier)
        assertFalse(env.reduceMotion)
        assertEquals(60, env.refreshRateHz)
        assertEquals(0, env.restartKey)
    }

    @Test
    fun testCustomValues() {
        val env = AnimationEnvironment(
            isPlaying = false,
            durationMultiplier = 2.0f,
            reduceMotion = true,
            refreshRateHz = 120,
            restartKey = 5
        )
        assertFalse(env.isPlaying)
        assertEquals(2.0f, env.durationMultiplier)
        assertTrue(env.reduceMotion)
        assertEquals(120, env.refreshRateHz)
        assertEquals(5, env.restartKey)
    }
}
