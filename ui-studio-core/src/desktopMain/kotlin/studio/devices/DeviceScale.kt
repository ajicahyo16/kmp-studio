package studio.devices


import androidx.compose.ui.unit.Density
import kotlin.math.min

fun calculateDeviceScale(
    viewportWidthDp: Float,
    viewportHeightDp: Float,
    availableWidthPx: Float,
    availableHeightPx: Float,
    density: Density,
    paddingPx: Float,
): Float {
    if (viewportWidthDp <= 0f || viewportHeightDp <= 0f) return 1f

    val usableWidth = (availableWidthPx - paddingPx * 2).coerceAtLeast(0f)
    val usableHeight = (availableHeightPx - paddingPx * 2).coerceAtLeast(0f)
    val viewportWidthPx = with(density) { viewportWidthDp * this.density }
    val viewportHeightPx = with(density) { viewportHeightDp * this.density }

    return min(usableWidth / viewportWidthPx, usableHeight / viewportHeightPx)
        .coerceIn(0.25f, 1f)
}
