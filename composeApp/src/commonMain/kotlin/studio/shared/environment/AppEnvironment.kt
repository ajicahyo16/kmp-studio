package studio.shared.environment

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceOrientation {
    Portrait,
    Landscape,
}

enum class DevicePlatform {
    Android,
    IOS,
    Desktop,
}

data class AppWindowInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val orientation: DeviceOrientation,
    val platform: DevicePlatform,
    val fontScale: Float,
    val locale: String,
    val reduceMotion: Boolean = false,
)

data class AppInsets(
    val top: Dp,
    val bottom: Dp,
    val start: Dp,
    val end: Dp,
)

val LocalAppWindowInfo = staticCompositionLocalOf {
    AppWindowInfo(
        widthDp = 0.dp,
        heightDp = 0.dp,
        orientation = DeviceOrientation.Portrait,
        platform = DevicePlatform.Desktop,
        fontScale = 1f,
        locale = "en-US",
        reduceMotion = false,
    )
}

val LocalAppInsets = staticCompositionLocalOf {
    AppInsets(top = 0.dp, bottom = 0.dp, start = 0.dp, end = 0.dp)
}

enum class WindowWidthClass {
    Compact,
    Medium,
    Expanded,
}

fun calculateWindowWidthClass(width: Dp): WindowWidthClass = when {
    width < 600.dp -> WindowWidthClass.Compact
    width < 840.dp -> WindowWidthClass.Medium
    else -> WindowWidthClass.Expanded
}
