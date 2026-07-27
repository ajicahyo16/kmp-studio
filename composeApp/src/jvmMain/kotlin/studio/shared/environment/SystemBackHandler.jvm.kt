package studio.shared.environment

import androidx.compose.runtime.Composable

@Composable
actual fun SystemBackHandler(enabled: Boolean, onBack: () -> Unit) {
    // Desktop platform: Back handling handled via drag gesture / UI action
}
