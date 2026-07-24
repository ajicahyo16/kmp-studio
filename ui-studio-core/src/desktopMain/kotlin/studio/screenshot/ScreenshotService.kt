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
        val currentPath = root.resolve("current").resolve(metadata.relativePath)
        Files.createDirectories(currentPath.parent)
        Files.write(currentPath, outputImage.encodePng())

        val baselinePath = root.resolve("baseline").resolve(metadata.relativePath)
        val baselineImage = baselinePath.takeIf(Files::exists)
            ?.let { Files.readAllBytes(it).decodeToImageBitmap() }
        val comparison = baselineImage?.let { compare(outputImage, it) }
        val differencePath = baselineImage?.let { baseline ->
            root.resolve("difference").resolve(metadata.relativePath).also { path ->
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
        val currentPath = root.resolve("current").resolve(metadata.relativePath)
        require(Files.exists(currentPath)) { "Capture a screenshot before approving a baseline" }
        val baselinePath = root.resolve("baseline").resolve(metadata.relativePath)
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
        var left = current.width
        var top = current.height
        var right = -1
        var bottom = -1
        for (y in 0 until current.height) {
            for (x in 0 until current.width) {
                if (currentPixels[x, y] != baselinePixels[x, y]) {
                    changed++
                    left = minOf(left, x)
                    top = minOf(top, y)
                    right = maxOf(right, x)
                    bottom = maxOf(bottom, y)
                }
            }
        }
        val total = current.width * current.height
        return ScreenshotComparison(
            changedPixels = changed,
            totalPixels = total,
            sizeMatches = true,
            changedBounds = if (changed == 0) null else PixelBounds(left, top, right, bottom),
            layoutShift = detectLayoutShift(current, baseline, changed.toFloat() / total),
        )
    }

    private fun detectLayoutShift(current: ImageBitmap, baseline: ImageBitmap, rawDifference: Float): LayoutShift? {
        if (rawDifference == 0f) return null
        val currentPixels = current.toPixelMap()
        val baselinePixels = baseline.toPixelMap()
        val sampleStep = if (current.width * current.height > 500_000) 3 else 1
        var bestDx = 0
        var bestDy = 0
        var bestMismatch = Int.MAX_VALUE
        var bestSamples = 1
        for (dy in -8..8) for (dx in -8..8) {
            if (dx == 0 && dy == 0) continue
            var mismatch = 0
            var samples = 0
            var y = maxOf(0, -dy)
            while (y < minOf(current.height, baseline.height - dy)) {
                var x = maxOf(0, -dx)
                while (x < minOf(current.width, baseline.width - dx)) {
                    if (currentPixels[x, y] != baselinePixels[x + dx, y + dy]) mismatch++
                    samples++
                    x += sampleStep
                }
                y += sampleStep
            }
            if (samples > 0 && mismatch.toFloat() / samples < bestMismatch.toFloat() / bestSamples) {
                bestMismatch = mismatch
                bestSamples = samples
                bestDx = dx
                bestDy = dy
            }
        }
        val alignedDifference = bestMismatch.toFloat() / bestSamples
        val improvement = (rawDifference - alignedDifference).coerceAtLeast(0f)
        val confidence = if (rawDifference == 0f) 0f else (improvement / rawDifference).coerceIn(0f, 1f)
        if (confidence < 0.15f) return null
        return LayoutShift(
            horizontalPx = -bestDx,
            verticalPx = -bestDy,
            confidence = confidence,
            alignedDifferencePercent = alignedDifference * 100f,
        )
    }

    private fun ImageBitmap.encodePng(): ByteArray =
        Image.makeFromBitmap(asSkiaBitmap())
            .encodeToData(EncodedImageFormat.PNG, 100)
            ?.bytes
            ?: error("Skia could not encode PNG")

    private fun writeDifferenceImage(current: ImageBitmap, baseline: ImageBitmap, path: Path) {
        val output = BufferedImage(maxOf(current.width, baseline.width), maxOf(current.height, baseline.height), BufferedImage.TYPE_INT_ARGB)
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
        } else {
            val graphics = output.createGraphics()
            try {
                graphics.color = java.awt.Color(0xFF, 0x17, 0x44, 0xCC)
                graphics.fillRect(0, 0, output.width, output.height)
            } finally {
                graphics.dispose()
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
