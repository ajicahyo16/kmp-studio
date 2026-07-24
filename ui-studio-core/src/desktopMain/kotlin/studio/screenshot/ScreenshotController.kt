package studio.screenshot


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

class ScreenshotController(
    private val service: ScreenshotService = ScreenshotService(),
) {
    var mode by mutableStateOf(ScreenshotMode.Viewport)
        private set
    var comparisonView by mutableStateOf(ComparisonView.SideBySide)
        private set
    var resolution by mutableStateOf(ScreenshotResolution.Logical)
        private set
    var captureRequest by mutableIntStateOf(0)
        private set
    var result by mutableStateOf<ScreenshotResult?>(null)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var completionCounter by mutableIntStateOf(0)
        private set
    internal var metadata: ScreenshotMetadata? = null

    fun selectMode(value: ScreenshotMode) { mode = value }
    fun selectComparisonView(value: ComparisonView) { comparisonView = value }
    fun selectResolution(value: ScreenshotResolution) { resolution = value }
    fun requestCapture() { captureRequest++ }

    fun captureSucceeded(value: ScreenshotResult) {
        result = value
        error = null
        completionCounter++
    }

    fun captureFailed(throwable: Throwable) {
        error = throwable.message ?: "Screenshot capture failed"
        completionCounter++
    }

    fun approveBaseline() {
        runCatching { service.approveBaseline(requireNotNull(metadata)) }
            .onSuccess(::captureSucceeded)
            .onFailure(::captureFailed)
    }

    internal fun save(image: androidx.compose.ui.graphics.ImageBitmap, metadata: ScreenshotMetadata) =
        service.saveCurrent(image, metadata)
}
