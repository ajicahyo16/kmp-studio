package studio.screenshot


import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.graphics.decodeToImageBitmap
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import java.awt.image.BufferedImage
import java.awt.RenderingHints
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

class ScreenshotService(
    private val root: Path = Path.of("screenshots"),
) {
    fun saveCurrent(image: ImageBitmap, metadata: ScreenshotMetadata): ScreenshotResult {
        val outputImage = resize(image, metadata.outputWidthPx, metadata.outputHeightPx)
        val currentPath = root.resolve("current").resolve(metadata.fileName)
        Files.createDirectories(currentPath.parent)
        Files.write(currentPath, outputImage.encodePng())

        val baselinePath = root.resolve("baseline").resolve(metadata.fileName)
        val baselineImage = baselinePath.takeIf(Files::exists)
            ?.let { Files.readAllBytes(it).decodeToImageBitmap() }
        val comparison = baselineImage?.let { compare(outputImage, it) }
        val differencePath = baselineImage?.let { baseline ->
            root.resolve("difference").resolve(metadata.fileName).also { path ->
                writeDifferenceImage(outputImage, baseline, path)
            }
        }

        return ScreenshotResult(
            currentPath = currentPath.toAbsolutePath().toString(),
            baselinePath = baselinePath.takeIf(Files::exists)?.toAbsolutePath()?.toString(),
            differencePath = differencePath?.toAbsolutePath()?.toString(),
            comparison = comparison,
            message = if (comparison == null) {
                "Captured · no baseline"
            } else {
                "Diff ${"%.2f".format(comparison.differencePercent)}%"
            },
        )
    }

    fun approveBaseline(metadata: ScreenshotMetadata): ScreenshotResult {
        val currentPath = root.resolve("current").resolve(metadata.fileName)
        require(Files.exists(currentPath)) { "Capture a screenshot before approving a baseline" }
        val baselinePath = root.resolve("baseline").resolve(metadata.fileName)
        Files.createDirectories(baselinePath.parent)
        Files.copy(currentPath, baselinePath, StandardCopyOption.REPLACE_EXISTING)
        return ScreenshotResult(
            currentPath = currentPath.toAbsolutePath().toString(),
            baselinePath = baselinePath.toAbsolutePath().toString(),
            differencePath = null,
            comparison = ScreenshotComparison(0, 0, true),
            message = "Baseline approved",
        )
    }

    fun compare(current: ImageBitmap, baseline: ImageBitmap): ScreenshotComparison {
        if (current.width != baseline.width || current.height != baseline.height) {
            return ScreenshotComparison(
                changedPixels = current.width * current.height,
                totalPixels = current.width * current.height,
                sizeMatches = false,
            )
        }
        val currentPixels = current.toPixelMap()
        val baselinePixels = baseline.toPixelMap()
        var changed = 0
        for (y in 0 until current.height) {
            for (x in 0 until current.width) {
                if (currentPixels[x, y] != baselinePixels[x, y]) changed++
            }
        }
        return ScreenshotComparison(changed, current.width * current.height, true)
    }

    private fun ImageBitmap.encodePng(): ByteArray =
        Image.makeFromBitmap(asSkiaBitmap())
            .encodeToData(EncodedImageFormat.PNG, 100)
            ?.bytes
            ?: error("Skia could not encode PNG")

    private fun writeDifferenceImage(current: ImageBitmap, baseline: ImageBitmap, path: Path) {
        val output = BufferedImage(current.width, current.height, BufferedImage.TYPE_INT_ARGB)
        if (current.width == baseline.width && current.height == baseline.height) {
            val currentPixels = current.toPixelMap()
            val baselinePixels = baseline.toPixelMap()
            for (y in 0 until current.height) {
                for (x in 0 until current.width) {
                    output.setRGB(
                        x,
                        y,
                        if (currentPixels[x, y] == baselinePixels[x, y]) 0x14000000 else 0xFFFF1744.toInt(),
                    )
                }
            }
        }
        Files.createDirectories(path.parent)
        ImageIO.write(output, "png", path.toFile())
    }

    private fun resize(source: ImageBitmap, width: Int, height: Int): ImageBitmap {
        require(width > 0 && height > 0) { "Screenshot dimensions must be positive" }
        if (source.width == width && source.height == height) return source
        val input = ImageIO.read(ByteArrayInputStream(source.encodePng()))
        val output = BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB)
        val graphics = output.createGraphics()
        try {
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC)
            graphics.drawImage(input, 0, 0, width, height, null)
        } finally {
            graphics.dispose()
        }
        val bytes = ByteArrayOutputStream().use { stream ->
            ImageIO.write(output, "png", stream)
            stream.toByteArray()
        }
        return bytes.decodeToImageBitmap()
    }
}
