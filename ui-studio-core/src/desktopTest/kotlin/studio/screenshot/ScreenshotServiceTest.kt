package studio.screenshot


import androidx.compose.ui.graphics.ImageBitmap
import java.nio.file.Files
import kotlin.io.path.exists
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ScreenshotServiceTest {
    private val metadata = ScreenshotMetadata(
        previewId = "profile-example",
        deviceId = "iphone-pro",
        theme = "dark",
        stateId = "verified",
        mode = ScreenshotMode.Viewport,
        resolution = ScreenshotResolution.Logical,
        outputWidthPx = 4,
        outputHeightPx = 3,
    )

    @Test
    fun `file name is deterministic and safe`() {
        assertEquals(
            "profile-example_iphone-pro_dark_verified_viewport_logical.png",
            metadata.fileName,
        )
    }

    @Test
    fun `capture baseline and comparison round trip`() {
        val root = Files.createTempDirectory("kmp-ui-studio-screenshot-test")
        val service = ScreenshotService(root)
        val image = ImageBitmap(4, 3)

        val first = service.saveCurrent(image, metadata)
        assertTrue(Files.exists(java.nio.file.Path.of(first.currentPath)))
        assertEquals(null, first.baselinePath)

        val approved = service.approveBaseline(metadata)
        assertTrue(Files.exists(java.nio.file.Path.of(approved.baselinePath!!)))

        val compared = service.saveCurrent(image, metadata)
        assertEquals(0, compared.comparison?.changedPixels)
        assertEquals(12, compared.comparison?.totalPixels)
        assertTrue(Files.exists(java.nio.file.Path.of(compared.differencePath!!)))
    }

    @Test
    fun `different dimensions report full mismatch`() {
        val root = Files.createTempDirectory("kmp-ui-studio-screenshot-test")
        val service = ScreenshotService(root)

        val comparison = service.compare(ImageBitmap(4, 4), ImageBitmap(2, 2))

        assertFalse(comparison.sizeMatches)
        assertEquals(16, comparison.changedPixels)
        assertEquals(100f, comparison.differencePercent)
    }
}
