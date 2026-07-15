package studio.shared

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import studio.shared.environment.LocalAppWindowInfo

@Composable
fun SharedScreen(
    name: String,
    description: String = "Shared UI preview",
    modifier: Modifier = Modifier,
) {
    val windowInfo = LocalAppWindowInfo.current
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(text = name, style = MaterialTheme.typography.headlineMedium)
        Text(text = description, style = MaterialTheme.typography.bodyMedium)
        Text(
            text = "${windowInfo.widthDp.value.toInt()} × ${windowInfo.heightDp.value.toInt()} dp · ${windowInfo.platform}",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}
