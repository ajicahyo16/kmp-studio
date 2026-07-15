package studio.devices

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.environment.DevicePlatform

@Composable
fun DeviceCutoutOverlay(cutout: DeviceCutout?, viewportWidth: Dp) {
    when (cutout) {
        is DeviceCutout.Bounds -> Box(
            modifier = Modifier
                .offset(x = cutout.startDp.dp, y = cutout.topDp.dp)
                .width(cutout.widthDp.dp.coerceAtMost(viewportWidth))
                .height(cutout.heightDp.dp)
                .background(Color.Black, RoundedCornerShape(4.dp)),
        )

        is DeviceCutout.DynamicIsland -> Box(
            modifier = Modifier
                .offset(y = cutout.topOffsetDp.dp)
                .width(cutout.widthDp.dp)
                .height(cutout.heightDp.dp)
                .background(Color.Black, RoundedCornerShape(50)),
        )

        is DeviceCutout.CameraHole -> Box(
            modifier = Modifier
                .offset(y = cutout.topOffsetDp.dp)
                .size(cutout.diameterDp.dp)
                .background(Color.Black, CircleShape),
        )

        is DeviceCutout.Notch -> Box(
            modifier = Modifier
                .width(cutout.widthDp.dp.coerceAtMost(viewportWidth))
                .height(cutout.heightDp.dp)
                .background(
                    Color.Black,
                    RoundedCornerShape(bottomStart = 14.dp, bottomEnd = 14.dp),
                ),
        )

        null -> Unit
    }
}

@Composable
fun StatusBarMock(platform: DevicePlatform, height: Dp, foregroundColor: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(height)
            .padding(horizontal = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = if (platform == DevicePlatform.IOS) "9:41" else "15:30",
            color = foregroundColor,
            fontSize = 11.sp,
        )
        Text(
            text = if (platform == DevicePlatform.IOS) "●  Wi-Fi  ▰" else "▮  Wi-Fi  ▰",
            color = foregroundColor,
            fontSize = 10.sp,
        )
    }
}

@Composable
fun NavigationBarMock(type: NavigationType, height: Dp, foregroundColor: Color) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(height),
        contentAlignment = Alignment.Center,
    ) {
        when (type) {
            NavigationType.Gesture -> Box(
                Modifier
                    .width(110.dp)
                    .height(4.dp)
                    .background(foregroundColor.copy(alpha = 0.8f), RoundedCornerShape(50)),
            )

            NavigationType.ThreeButton -> Text("◁     ○     □", color = foregroundColor)
            NavigationType.None -> Unit
        }
    }
}
