package studio.shared.environment

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PerformanceMetricsTest {
    @Test
    fun testEmptyFrameListReturnsZeroStats() {
        val stats = PerformanceMetricsCalculator.calculate(emptyList(), 60)
        assertEquals(0f, stats.fps)
        assertEquals(0f, stats.p50)
        assertEquals(0f, stats.p95)
        assertEquals(0f, stats.worstFrameMs)
        assertEquals(0f, stats.slowFramePercentage)
        assertEquals(0, stats.totalSamples)
    }

    @Test
    fun testMetricsCalculations() {
        // Sample frame times in ms
        // Budget at 60Hz: 16.67ms
        val frameTimes = listOf(
            16.0f, 16.2f, 16.4f, 16.6f, 17.0f, 
            15.8f, 16.1f, 16.3f, 16.5f, 32.0f
        )
        
        val stats = PerformanceMetricsCalculator.calculate(frameTimes, 60)
        
        // Average frame time: (16.0+16.2+16.4+16.6+17.0+15.8+16.1+16.3+16.5+32.0)/10 = 17.89ms
        // Expected FPS: 1000 / 17.89 = 55.9f
        assertEquals(55.9f, stats.fps, 0.1f)
        
        // Sorted: 15.8, 16.0, 16.1, 16.2, 16.3, 16.4, 16.5, 16.6, 17.0, 32.0
        // P50 (median) index = 5: 16.4f
        assertEquals(16.4f, stats.p50)
        
        // P95 index = 9: 32.0f
        assertEquals(32.0f, stats.p95)
        
        // Worst: 32.0f
        assertEquals(32.0f, stats.worstFrameMs)
        
        // Slow frames (> 16.67ms) budget:
        // Only 17.0 and 32.0 are > 16.67ms (2 slow frames out of 10)
        // Percentage: (2/10) * 100 = 20%
        assertEquals(20f, stats.slowFramePercentage)
        assertEquals(10, stats.totalSamples)
    }
}
