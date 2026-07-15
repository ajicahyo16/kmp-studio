package studio.shared

import androidx.compose.ui.window.ComposeUIViewController
import studio.shared.environment.DevicePlatform

fun MainViewController() = ComposeUIViewController {
    App(DevicePlatform.IOS)
}
