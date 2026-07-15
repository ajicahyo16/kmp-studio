package studio.shared

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import studio.shared.environment.AppWindowInfo
import studio.shared.environment.DeviceOrientation
import studio.shared.environment.DevicePlatform
import studio.shared.environment.LocalAppWindowInfo

@Composable
fun App(platform: DevicePlatform, modifier: Modifier = Modifier) {
    MaterialTheme {
        BoxWithConstraints(modifier) {
            val density = LocalDensity.current
            CompositionLocalProvider(
                LocalAppWindowInfo provides AppWindowInfo(
                    widthDp = maxWidth,
                    heightDp = maxHeight,
                    orientation = if (maxWidth > maxHeight) DeviceOrientation.Landscape else DeviceOrientation.Portrait,
                    platform = platform,
                    fontScale = density.fontScale,
                    locale = "system",
                ),
            ) {
                SharedScreen(
                    name = "KMP Starter",
                    description = "UI ini berasal dari composeApp/commonMain",
                )
            }
        }
    }
}
