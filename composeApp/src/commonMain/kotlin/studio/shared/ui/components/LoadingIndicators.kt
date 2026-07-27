package studio.shared.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Material 3 Expressive Multi-Shape Morphing Loading Indicator.
 *
 * Menganimasikan transisi bentuk geometri (Polygon / Morphing Shapes):
 * 1. Circle / 8-pointed star
 * 2. 4-corner Rounded Cookie / Clover
 * 3. Rounded Pentagon
 * 4. Rounded Square / Squircle
 *
 * Sesuai panduan Google Material Design 3 Expressive Loading Indicator (2025/2026 spec).
 */
@Composable
fun MorphingLoadingIndicator(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    color: Color = Color.Unspecified
) {
    val resolvedColor = if (color == Color.Unspecified) MaterialTheme.colorScheme.primary else color

    val infiniteTransition = rememberInfiniteTransition(label = "m3_expressive_morph")

    // Animasi morphing progress (0.0 .. 4.0) untuk 4 tahap bentuk
    val morphProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 4f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shape_morph"
    )

    // Animasi rotasi halus khas M3 Expressive
    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    Canvas(modifier = modifier.size(size)) {
        val width = size.toPx()
        val height = size.toPx()
        val centerX = width / 2f
        val centerY = height / 2f
        val radius = width.coerceAtMost(height) / 2f * 0.85f

        val stage = morphProgress.toInt() % 4
        val fraction = morphProgress - morphProgress.toInt()

        val path = createMorphingShapePath(
            centerX = centerX,
            centerY = centerY,
            radius = radius,
            stage = stage,
            fraction = fraction
        )

        rotate(rotationAngle, pivot = androidx.compose.ui.geometry.Offset(centerX, centerY)) {
            drawPath(
                path = path,
                color = resolvedColor
            )
        }
    }
}

@Composable
fun ButtonLoadingIndicator(
    modifier: Modifier = Modifier,
    color: Color = Color.Unspecified
) {
    MorphingLoadingIndicator(
        modifier = modifier,
        size = 22.dp,
        color = color
    )
}

/**
 * Menghitung interpolasi bentuk (Multi-Shape Polygon Path) antar 4 bentuk M3 Expressive.
 */
private fun createMorphingShapePath(
    centerX: Float,
    centerY: Float,
    radius: Float,
    stage: Int,
    fraction: Float
): Path {
    val path = Path()
    val numPoints = 72 // Smoothing resolution

    // Stage 0: 4-pointed Star/Clover -> Stage 1: Rounded Pentagon -> Stage 2: 8-pointed Star -> Stage 3: Squircle
    for (i in 0 until numPoints) {
        val angle = (i.toFloat() / numPoints) * 2f * PI.toFloat()

        val r1 = getShapeRadius(stage % 4, angle, radius)
        val r2 = getShapeRadius((stage + 1) % 4, angle, radius)

        // Interpolasi Smooth Easing
        val smoothFraction = FastOutSlowInEasing.transform(fraction)
        val currentRadius = r1 + (r2 - r1) * smoothFraction

        val x = centerX + currentRadius * cos(angle.toDouble()).toFloat()
        val y = centerY + currentRadius * sin(angle.toDouble()).toFloat()

        if (i == 0) {
            path.moveTo(x, y)
        } else {
            path.lineTo(x, y)
        }
    }
    path.close()
    return path
}

/**
 * Mendapatkan radius polar R(θ) untuk setiap bentuk M3 Expressive Polygon.
 */
private fun getShapeRadius(shapeType: Int, angle: Float, baseRadius: Float): Float {
    return when (shapeType) {
        // Shape 0: 4-Corner Clover / Star
        0 -> {
            val factor = 0.75f + 0.25f * cos(4 * angle).toDouble().toFloat()
            baseRadius * factor
        }
        // Shape 1: Rounded Pentagon (5 Sides)
        1 -> {
            val factor = 0.82f + 0.18f * cos(5 * angle).toDouble().toFloat()
            baseRadius * factor
        }
        // Shape 2: 8-Pointed Star
        2 -> {
            val factor = 0.78f + 0.22f * cos(8 * angle).toDouble().toFloat()
 baseRadius * factor
        }
        // Shape 3: Squircle (Rounded Superellipse)
        else -> {
            val factor = 0.85f + 0.15f * cos(4 * angle + PI.toFloat()).toDouble().toFloat()
            baseRadius * factor
        }
    }
}
