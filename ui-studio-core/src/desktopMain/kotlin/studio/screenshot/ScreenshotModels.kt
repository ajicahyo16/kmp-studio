package studio.screenshot


enum class ScreenshotMode {
    Viewport,
    DeviceFrame,
}

enum class ScreenshotResolution {
    Logical,
    Physical,
}

enum class ComparisonView {
    SideBySide,
    Overlay,
    Difference,
}

data class ScreenshotMetadata(
    val previewId: String,
    val deviceId: String,
    val theme: String,
    val stateId: String,
    val mode: ScreenshotMode,
    val resolution: ScreenshotResolution,
    val outputWidthPx: Int,
    val outputHeightPx: Int,
) {
    val fileName: String
        get() = listOf(previewId, deviceId, theme.lowercase(), stateId, mode.name.lowercase())
            .plus(resolution.name.lowercase())
            .joinToString("_") { it.replace(Regex("[^a-zA-Z0-9-]"), "-") } + ".png"
}

data class ScreenshotComparison(
    val changedPixels: Int,
    val totalPixels: Int,
    val sizeMatches: Boolean,
) {
    val differencePercent: Float
        get() = if (totalPixels == 0) 0f else changedPixels * 100f / totalPixels
}

data class ScreenshotResult(
    val currentPath: String,
    val baselinePath: String?,
    val differencePath: String?,
    val comparison: ScreenshotComparison?,
    val message: String,
)
