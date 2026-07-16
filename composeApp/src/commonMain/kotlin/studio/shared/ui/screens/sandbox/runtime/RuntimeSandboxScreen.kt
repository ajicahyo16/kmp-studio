package studio.shared.ui.screens.sandbox.runtime

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.environment.LocalRuntimeEnvironment
import studio.shared.environment.LifecycleState
import studio.shared.environment.PermissionState
import studio.shared.environment.NetworkStatus

@Composable
fun RuntimeSandboxScreen(
    modifier: Modifier = Modifier,
) {
    val env = LocalRuntimeEnvironment.current

    // Local overrides for simulation flow inside sandbox
    var cameraPermissionOverride by remember { mutableStateOf<PermissionState?>(null) }
    var locationPermissionOverride by remember { mutableStateOf<PermissionState?>(null) }
    val cameraPermission = cameraPermissionOverride ?: env.cameraPermission
    val locationPermission = locationPermissionOverride ?: env.locationPermission

    var activePrompt by remember { mutableStateOf<String?>(null) } // "camera" or "location"
    var capturedPhoto by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // 1. App Header & Simulated Network Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp))
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Runtime Environment Lab",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                // Network Status Indicator
                AnimatedVisibility(env.network != NetworkStatus.Online) {
                    val (bannerBg, bannerText) = when (env.network) {
                        NetworkStatus.Offline -> Color(0xFFD32F2F) to "Simulated Offline — Connection Lost"
                        NetworkStatus.Slow -> Color(0xFFFFA000) to "Simulated 2G/3G connection is very slow"
                        NetworkStatus.Error -> Color(0xFFC2185B) to "Network simulation error triggered"
                        else -> Color.Gray to "Network state changed"
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                            .background(bannerBg, RoundedCornerShape(4.dp))
                            .padding(vertical = 4.dp, horizontal = 12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = bannerText,
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }
            }

            // 2. Lifecycle Visualizer Card
            val (lifecycleColor, lifecycleDesc) = when (env.lifecycle) {
                LifecycleState.Resumed -> Color(0xFF2E7D32) to "Active, focused, and receiving user inputs."
                LifecycleState.Started -> Color(0xFFFBC02D) to "Visible but partially obscured or unfocused."
                LifecycleState.Paused -> Color(0xFFEF6C00) to "Backgrounded. UI updates might be frozen."
                LifecycleState.Stopped -> Color(0xFFC62828) to "Stopped. Resources released."
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = lifecycleColor.copy(alpha = 0.15f)),
                border = BorderStroke(2.dp, lifecycleColor)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .background(lifecycleColor, CircleShape)
                    )
                    Column {
                        Text("Lifecycle: ${env.lifecycle.name}", style = MaterialTheme.typography.titleMedium, color = lifecycleColor)
                        Text(lifecycleDesc, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }

            // 3. Grid containing Camera Viewfinder & Map GPS Mockup
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left: Camera Viewfinder Mock
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Camera API", style = MaterialTheme.typography.labelMedium)
                        
                        if (!env.camera.isAvailable) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Camera Hardware\nUnavailable", fontSize = 11.sp, color = Color.Gray)
                            }
                        } else if (cameraPermission != PermissionState.Granted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Color.DarkGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .clickable { activePrompt = "camera" },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Permission Required", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    Text("Click to Request", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        } else {
                            // Viewfinder Active
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Color.Black, RoundedCornerShape(8.dp))
                                    .clip(RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (capturedPhoto != null) {
                                    // Captured snapshot render
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawRect(Color(0xFF006064))
                                        drawCircle(Color(0xFF00ACC1), radius = 40f)
                                        drawCircle(Color.White, radius = 10f)
                                    }
                                    Text("Snapshot Captured", modifier = Modifier.align(Alignment.BottomCenter).padding(4.dp), color = Color.White, fontSize = 9.sp)
                                } else {
                                    // Live camera lines mock
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        drawLine(Color.Gray.copy(alpha = 0.5f), start = androidx.compose.ui.geometry.Offset(0f, size.height/2), end = androidx.compose.ui.geometry.Offset(size.width, size.height/2))
                                        drawLine(Color.Gray.copy(alpha = 0.5f), start = androidx.compose.ui.geometry.Offset(size.width/2, 0f), end = androidx.compose.ui.geometry.Offset(size.width/2, size.height))
                                    }
                                    IconButton(
                                        onClick = { capturedPhoto = "photo-captured" },
                                        modifier = Modifier.align(Alignment.Center)
                                    ) {
                                        Box(modifier = Modifier.size(32.dp).border(2.dp, Color.White, CircleShape).padding(4.dp).background(Color.Red, CircleShape))
                                    }
                                }
                            }
                        }

                        Row(
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            TextButton(
                                onClick = { capturedPhoto = null },
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("Clear", fontSize = 10.sp) }
                            TextButton(
                                onClick = { cameraPermissionOverride = PermissionState.Unknown },
                                contentPadding = PaddingValues(0.dp)
                            ) { Text("Reset Perm", fontSize = 10.sp) }
                        }
                    }
                }

                // Right: GPS Location Mock
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("GPS Location", style = MaterialTheme.typography.labelMedium)

                        if (!env.location.isAvailable) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Color.DarkGray.copy(alpha = 0.3f), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("GPS Hardware\nUnavailable", fontSize = 11.sp, color = Color.Gray)
                            }
                        } else if (locationPermission != PermissionState.Granted) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                                    .background(Color.DarkGray.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                    .clickable { activePrompt = "location" },
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Text("Permission Required", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                    Text("Click to Request", fontSize = 9.sp, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        } else {
                            // Active Map coordinates
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                        .background(Color(0xFFE0F2F1), RoundedCornerShape(8.dp))
                                        .clip(RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    // Renders a mock green grid map representation
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val step = 30f
                                        for (x in 0..size.width.toInt() step step.toInt()) {
                                            drawLine(Color.LightGray, start = androidx.compose.ui.geometry.Offset(x.toFloat(), 0f), end = androidx.compose.ui.geometry.Offset(x.toFloat(), size.height))
                                        }
                                        for (y in 0..size.height.toInt() step step.toInt()) {
                                            drawLine(Color.LightGray, start = androidx.compose.ui.geometry.Offset(0f, y.toFloat()), end = androidx.compose.ui.geometry.Offset(size.width, y.toFloat()))
                                        }
                                        // Draw simulated pin dot
                                        drawCircle(Color(0xFF00796B), radius = 12f)
                                        drawCircle(Color.White, radius = 4f)
                                    }
                                }
                                Text("Lat: ${env.location.latitude.toCoordinateText()}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("Lon: ${env.location.longitude.toCoordinateText()}", fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }

                        TextButton(
                            onClick = { locationPermissionOverride = PermissionState.Unknown },
                            contentPadding = PaddingValues(0.dp)
                        ) { Text("Reset Permission", fontSize = 10.sp) }
                    }
                }
            }

            // 4. Gyro Sensor 3D Device rotation visualizer
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceAround
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("Gyro Sensors Preset", style = MaterialTheme.typography.labelMedium)
                        Text("Roll: ${env.sensors.roll.toInt()}°", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("Pitch: ${env.sensors.pitch.toInt()}°", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                        Text("Proximity: ${if (env.sensors.isProximityNear) "NEAR" else "FAR"}", fontSize = 11.sp, color = MaterialTheme.colorScheme.outline)
                    }

                    // 3D orientation simulation shape
                    Box(
                        modifier = Modifier
                            .size(70.dp, 100.dp)
                            .graphicsLayer {
                                rotationZ = env.sensors.roll
                                rotationX = env.sensors.pitch
                                cameraDistance = 8f * density
                            }
                            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.primaryContainer, RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        // Speaker notch mock
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopCenter)
                                .padding(top = 4.dp)
                                .size(24.dp, 4.dp)
                                .background(Color.DarkGray, RoundedCornerShape(2.dp))
                        )
                        Text("3D Mock", fontSize = 10.sp, color = MaterialTheme.colorScheme.onPrimaryContainer)
                    }
                }
            }
        }

        // SIMULATED PERMISSION POPUP PROMPT
        if (activePrompt != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.5f))
                    .clickable { activePrompt = null },
                contentAlignment = Alignment.Center
            ) {
                Card(
                    modifier = Modifier
                        .width(280.dp)
                        .padding(16.dp),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        val permName = if (activePrompt == "camera") "Camera" else "Location GPS"
                        Text(
                            "Simulated Permission Request",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "Allow Runtime Lab Sandbox to access your device's $permName?",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    if (activePrompt == "camera") cameraPermissionOverride = PermissionState.Denied
                                    else locationPermissionOverride = PermissionState.Denied
                                    activePrompt = null
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Deny") }

                            Button(
                                onClick = {
                                    if (activePrompt == "camera") cameraPermissionOverride = PermissionState.Granted
                                    else locationPermissionOverride = PermissionState.Granted
                                    activePrompt = null
                                },
                                modifier = Modifier.weight(1f)
                            ) { Text("Allow") }
                        }
                    }
                }
            }
        }

        // PROXIMITY BLACKOUT EFFECT
        if (env.sensors.isProximityNear) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                Text(
                    text = "Screen turned off by Proximity Sensor (Near)",
                    color = Color.DarkGray,
                    fontSize = 12.sp,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}

private fun Double.toCoordinateText(): String {
    val scaled = kotlin.math.round(this * 10_000).toLong()
    val sign = if (scaled < 0) "-" else ""
    val absolute = kotlin.math.abs(scaled)
    val fraction = (absolute % 10_000).toString().padStart(4, '0')
    return "$sign${absolute / 10_000}.$fraction"
}
