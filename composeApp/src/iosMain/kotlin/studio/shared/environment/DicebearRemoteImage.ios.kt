package studio.shared.environment

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
actual fun DicebearRemoteImage(url: String, modifier: Modifier) {
    // The initials beneath this layer remain the offline iOS fallback.
    Box(modifier = modifier)
}
