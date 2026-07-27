package studio.shared.environment

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import coil3.compose.AsyncImage

@Composable
actual fun DicebearRemoteImage(url: String, modifier: Modifier) {
    AsyncImage(
        model = url,
        contentDescription = "Anonymous DiceBear avatar",
        contentScale = ContentScale.Crop,
        modifier = modifier
    )
}
