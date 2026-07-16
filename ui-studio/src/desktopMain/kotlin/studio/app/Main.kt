package studio.app

import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.application
import studio.registry.StudioPreviewRegistry

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "KMP UI Studio",
    ) {
        window.minimumSize = java.awt.Dimension(900, 600)
        UiStudioApp(registry = StudioPreviewRegistry.default)
    }
}
