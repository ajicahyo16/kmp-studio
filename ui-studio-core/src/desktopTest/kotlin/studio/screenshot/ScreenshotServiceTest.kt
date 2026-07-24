package studio.screenshot


import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.decodeToImageBitmap
import java.awt.Color
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import javax.imageio.ImageIO
import kotlin.io.path.exists
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.assertNotNull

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
            "iphone-pro-dark-verified.png",
            metadata.fileName,
        )
        assertEquals("profile-example/iphone-pro-dark-verified.png", metadata.relativePath)
    }

    @Test
    fun `capture baseline and comparison round trip`() {
        val root = Files.createTempDirectory("kmp-ui-studio-screenshot-test")
        val service = ScreenshotService(root)
        val image = ImageBitmap(4, 3)

        val first = service.saveCurrent(image, metadata)
        assertTrue(Files.exists(java.nio.file.Path.of(first.currentPath)))
        assertTrue(first.currentPath.endsWith("current/profile-example/iphone-pro-dark-verified.png"))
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

    @Test
    fun `comparison detects translated layout content`() {
        val service = ScreenshotService(Files.createTempDirectory("kmp-ui-studio-screenshot-test"))
        val baseline = testImage(rectangleX = 5)
        val current = testImage(rectangleX = 7)

        val comparison = service.compare(current, baseline)

        assertTrue(comparison.changedPixels > 0)
        assertNotNull(comparison.changedBounds)
        val shift = assertNotNull(comparison.layoutShift)
        assertEquals(2, shift.horizontalPx)
        assertEquals(0, shift.verticalPx)
        assertTrue(shift.confidence > 0.5f)
    }

    private fun testImage(rectangleX: Int): ImageBitmap {
        val image = BufferedImage(20, 20, BufferedImage.TYPE_INT_ARGB)
        val graphics = image.createGraphics()
        try {
            graphics.color = Color.WHITE
            graphics.fillRect(0, 0, 20, 20)
            graphics.color = Color.BLACK
            graphics.fillRect(rectangleX, 6, 5, 8)
        } finally {
            graphics.dispose()
        }
        val bytes = ByteArrayOutputStream().use { output ->
            ImageIO.write(image, "png", output)
            output.toByteArray()
        }
        return bytes.decodeToImageBitmap()
    }
}
