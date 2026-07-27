package studio.shared.environment

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
expect fun DicebearRemoteImage(
    url: String,
    modifier: Modifier = Modifier
)
