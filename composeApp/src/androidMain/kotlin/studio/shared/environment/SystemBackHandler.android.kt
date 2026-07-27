package studio.shared.environment

import androidx.compose.runtime.Composable
import androidx.activity.compose.BackHandler

@Composable
actual fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) {
    BackHandler(enabled = enabled, onBack = onBack)
}
