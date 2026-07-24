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
    private fun safe(value: String): String = value.replace(Regex("[^a-zA-Z0-9-]"), "-")

    val fileName: String
        get() = listOf(deviceId, theme.lowercase(), stateId).joinToString("-") { safe(it) } + ".png"

    val relativePath: String
        get() = "${safe(previewId)}/$fileName"
}

data class LayoutShift(
    val horizontalPx: Int,
    val verticalPx: Int,
    val confidence: Float,
    val alignedDifferencePercent: Float,
)

data class ScreenshotComparison(
    val changedPixels: Int,
    val totalPixels: Int,
    val sizeMatches: Boolean,
    val changedBounds: PixelBounds? = null,
    val layoutShift: LayoutShift? = null,
) {
    val differencePercent: Float
        get() = if (totalPixels == 0) 0f else changedPixels * 100f / totalPixels
}

data class PixelBounds(
    val left: Int,
    val top: Int,
    val right: Int,
    val bottom: Int,
)

data class ScreenshotResult(
    val currentPath: String,
    val baselinePath: String?,
    val differencePath: String?,
    val comparison: ScreenshotComparison?,
    val message: String,
)
