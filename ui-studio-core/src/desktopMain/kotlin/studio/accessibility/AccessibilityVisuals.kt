package studio.accessibility


import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.unit.dp

fun Modifier.accessibilityFilter(filter: AccessibilityFilter): Modifier {
    if (filter == AccessibilityFilter.None) return this
    val colorFilter = ColorFilter.colorMatrix(ColorMatrix(filter.matrix))
    return drawWithContent {
        drawIntoCanvas { canvas ->
            val paint = Paint().apply { this.colorFilter = colorFilter }
            canvas.saveLayer(Rect(Offset.Zero, size), paint)
            drawContent()
            canvas.restore()
        }
    }
}

@Composable
fun AccessibilityOverlay(
    showTouchTargets: Boolean,
    showTextDiagnostics: Boolean,
) {
    Box(Modifier.fillMaxSize()) {
        if (showTouchTargets) {
            Canvas(Modifier.fillMaxSize()) {
                val step = 48.dp.toPx()
                var x = 0f
                while (x <= size.width) {
                    drawLine(Color(0x99FF9800), Offset(x, 0f), Offset(x, size.height), 1f)
                    x += step
                }
                var y = 0f
                while (y <= size.height) {
                    drawLine(Color(0x99FF9800), Offset(0f, y), Offset(size.width, y), 1f)
                    y += step
                }
            }
        }
        if (showTextDiagnostics) {
            Text(
                "TEXT CHECK · clipping · ellipsis · wrapping",
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .background(Color(0xDD7B1FA2))
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                color = Color.White,
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}

private val AccessibilityFilter.matrix: FloatArray
    get() = when (this) {
        AccessibilityFilter.None -> identity
        AccessibilityFilter.HighContrast -> floatArrayOf(
            1.35f, 0f, 0f, 0f, -44f, 0f, 1.35f, 0f, 0f, -44f,
            0f, 0f, 1.35f, 0f, -44f, 0f, 0f, 0f, 1f, 0f,
        )
        AccessibilityFilter.Grayscale -> floatArrayOf(
            .213f, .715f, .072f, 0f, 0f, .213f, .715f, .072f, 0f, 0f,
            .213f, .715f, .072f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
        )
        AccessibilityFilter.Protanopia -> floatArrayOf(
            .567f, .433f, 0f, 0f, 0f, .558f, .442f, 0f, 0f, 0f,
            0f, .242f, .758f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
        )
        AccessibilityFilter.Deuteranopia -> floatArrayOf(
            .625f, .375f, 0f, 0f, 0f, .7f, .3f, 0f, 0f, 0f,
            0f, .3f, .7f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
        )
        AccessibilityFilter.Tritanopia -> floatArrayOf(
            .95f, .05f, 0f, 0f, 0f, 0f, .433f, .567f, 0f, 0f,
            0f, .475f, .525f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
        )
    }

private val identity = floatArrayOf(
    1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f, 0f, 0f,
    0f, 0f, 1f, 0f, 0f, 0f, 0f, 0f, 1f, 0f,
)
