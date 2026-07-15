package studio.devices

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import studio.shared.environment.DevicePlatform

@Composable
fun GridOverlay(modifier: Modifier = Modifier, spacing: Dp = 8.dp) {
    Canvas(modifier) {
        val step = spacing.toPx()
        var x = 0f
        while (x <= size.width) {
            drawLine(Color(0xFF00A8FF).copy(alpha = 0.18f), Offset(x, 0f), Offset(x, size.height))
            x += step
        }
        var y = 0f
        while (y <= size.height) {
            drawLine(Color(0xFF00A8FF).copy(alpha = 0.18f), Offset(0f, y), Offset(size.width, y))
            y += step
        }
    }
}

@Composable
fun SimulatedKeyboard(height: Dp, platform: DevicePlatform, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            text = if (platform == DevicePlatform.IOS) "iOS Keyboard" else "Android Keyboard",
            style = MaterialTheme.typography.labelSmall,
        )
        listOf("Q W E R T Y U I O P", "A S D F G H J K L", "Z X C V B N M").forEach { keys ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(6.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Text(keys, style = MaterialTheme.typography.labelMedium)
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("123        space        return")
        }
    }
}
