package studio.shared.environment

data class PerformanceStats(
    val fps: Float = 0f,
    val p50: Float = 0f,
    val p95: Float = 0f,
    val worstFrameMs: Float = 0f,
    val slowFramePercentage: Float = 0f,
    val totalSamples: Int = 0,
)

object PerformanceMetricsCalculator {
    fun calculate(frameTimesMs: List<Float>, targetRefreshRateHz: Int): PerformanceStats {
        if (frameTimesMs.isEmpty()) return PerformanceStats()

        val sorted = frameTimesMs.sorted()
        val total = sorted.size

        // P50 (median)
        val p50Index = (total * 0.50).toInt().coerceIn(0, total - 1)
        val p50 = sorted[p50Index]

        // P95
        val p95Index = (total * 0.95).toInt().coerceIn(0, total - 1)
        val p95 = sorted[p95Index]

        // Worst frame (max)
        val worst = sorted.last()

        // Average frame time for FPS calculation
        val averageFrameTime = frameTimesMs.average().toFloat()
        val fps = if (averageFrameTime > 0) 1000f / averageFrameTime else 0f

        // Budget for dropped frames
        val budgetMs = 1000f / targetRefreshRateHz
        val slowFrames = frameTimesMs.count { it > budgetMs }
        val slowFramePct = (slowFrames.toFloat() / total) * 100f

        return PerformanceStats(
            fps = fps,
            p50 = p50,
            p95 = p95,
            worstFrameMs = worst,
            slowFramePercentage = slowFramePct,
            totalSamples = total
        )
    }
}
