package studio.performance

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.BorderStroke
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import studio.shared.environment.PerformanceMetricsCalculator
import studio.shared.environment.PerformanceStats

@Composable
fun PerformanceMonitorPanel(
    onLogEvent: (String, String) -> Unit,
    modifier: Modifier = Modifier,
) {
    var isExpanded by remember { mutableStateOf(false) }
    var isRunning by remember { mutableStateOf(false) }
    var targetHz by remember { mutableStateOf(60) }
    var sampleWindowSize by remember { mutableStateOf(200) }

    val frameTimes = remember { mutableStateListOf<Float>() }
    var stats by remember { mutableStateOf(PerformanceStats()) }

    val clipboardManager = LocalClipboardManager.current

    // Bounded frame-time sampling loop using withFrameNanos
    LaunchedEffect(isRunning, sampleWindowSize) {
        if (!isRunning) return@LaunchedEffect
        var lastNanos = System.nanoTime()
        while (true) {
            withFrameNanos { frameTimeNanos ->
                val deltaMs = (frameTimeNanos - lastNanos) / 1_000_000f
                lastNanos = frameTimeNanos

                // Keep it bounded
                if (frameTimes.size >= sampleWindowSize) {
                    frameTimes.removeAt(0)
                }
                frameTimes.add(deltaMs)
            }
        }
    }

    // Throttled UI recalculations (every 300ms) to ensure lightweight execution
    LaunchedEffect(isRunning, targetHz, sampleWindowSize) {
        if (!isRunning) return@LaunchedEffect
        while (true) {
            delay(300)
            val snapshot = frameTimes.toList()
            stats = PerformanceMetricsCalculator.calculate(snapshot, targetHz)
        }
    }

    if (!isExpanded) {
        // COLLAPSED WIDGET: Simple circular/pill shape indicator overlay
        Surface(
            onClick = { isExpanded = true },
            modifier = modifier
                .width(135.dp)
                .height(34.dp),
            shape = RoundedCornerShape(17.dp),
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
            tonalElevation = 4.dp
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .background(
                            color = if (isRunning) Color(0xFF2E7D32) else Color.Gray,
                            shape = CircleShape
                        )
                )
                Text(
                    text = "Perf: ${if (isRunning) "%.1f FPS".format(stats.fps) else "Paused"}",
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.sp),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(Modifier.weight(1f))
                Text(
                    text = "🔍",
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp)
                )
            }
        }
    } else {
        // EXPANDED PANEL
        Card(
            modifier = modifier
                .width(280.dp)
                .wrapContentHeight(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)),
            elevation = CardDefaults.cardElevation(8.dp),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.25f))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Compositor Monitor",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(
                        onClick = { isExpanded = false },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Text(
                            text = "✕",
                            color = Color.Gray,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }

                // Disclaimer
                Text(
                    text = "Note: Stats represent Desktop window compositor, not actual mobile hardware.",
                    style = MaterialTheme.typography.bodySmall.copy(fontSize = 9.sp, color = MaterialTheme.colorScheme.outline)
                )

                // Big FPS read-out
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "%.1f FPS".format(stats.fps),
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 24.sp),
                        color = if (stats.fps >= targetHz - 5) Color(0xFF2E7D32) else Color(0xFFEF6C00)
                    )
                    Text(
                        text = "Target: $targetHz Hz",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                // Canvas line graph of recent frames
                val budget = 1000f / targetHz
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(44.dp)
                        .background(Color.Black.copy(alpha = 0.15f), RoundedCornerShape(4.dp))
                        .padding(4.dp)
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val maxVal = maxOf(40f, stats.worstFrameMs)
                        val w = size.width
                        val h = size.height

                        // Draw budget line
                        val budgetY = h - (budget / maxVal) * h
                        drawLine(
                            color = Color.Red.copy(alpha = 0.4f),
                            start = Offset(0f, budgetY),
                            end = Offset(w, budgetY),
                            strokeWidth = 1f
                        )

                        // Draw frame bars
                        if (frameTimes.isNotEmpty()) {
                            val barWidth = w / sampleWindowSize
                            frameTimes.forEachIndexed { index, frameTime ->
                                val barHeight = (frameTime / maxVal) * h
                                val x = index * barWidth
                                val color = if (frameTime > budget) Color(0xFFD32F2F) else Color(0xFF2E7D32)
                                drawRect(
                                    color = color,
                                    topLeft = Offset(x, h - barHeight),
                                    size = Size(maxOf(1f, barWidth - 0.5f), barHeight)
                                )
                            }
                        }
                    }
                }

                // Grid Stats Table
                Column(
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    StatRow("P50 Median", "%.1f ms".format(stats.p50))
                    StatRow("P95 Jitter", "%.1f ms".format(stats.p95))
                    StatRow("Worst Frame", "%.1f ms".format(stats.worstFrameMs))
                    StatRow("Slow Frames", "%.1f %%".format(stats.slowFramePercentage))
                    StatRow("Total Samples", "${stats.totalSamples}")
                }

                Divider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.2f))

                // Control Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Button(
                        onClick = {
                            isRunning = !isRunning
                            onLogEvent("Performance Monitor", if (isRunning) "Started recording" else "Stopped recording")
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text(
                            text = if (isRunning) "Stop" else "Start",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            frameTimes.clear()
                            stats = PerformanceStats()
                            onLogEvent("Performance Monitor", "Reset metrics and buffer")
                        },
                        modifier = Modifier.weight(1f),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Text("Reset", style = MaterialTheme.typography.bodySmall)
                    }
                }

                // Configurations row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Window Size", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(100, 200, 500).forEach { size ->
                            val isSelected = sampleWindowSize == size
                            Card(
                                onClick = {
                                    sampleWindowSize = size
                                    frameTimes.clear()
                                },
                                shape = RoundedCornerShape(4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = if (isSelected) null else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("$size", fontSize = 10.sp) }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Target Hz", style = MaterialTheme.typography.labelSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf(60, 90, 120).forEach { hz ->
                            val isSelected = targetHz == hz
                            Card(
                                onClick = { targetHz = hz },
                                shape = RoundedCornerShape(4.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
                                    contentColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                ),
                                border = if (isSelected) null else BorderStroke(1.dp, Color.Gray.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    contentAlignment = Alignment.Center
                                ) { Text("$hz", fontSize = 10.sp) }
                            }
                        }
                    }
                }

                // Export Button
                Button(
                    onClick = {
                        val diagnostic = """
                            === KMP STUDIO DESKTOP COMPOSITOR PERFORMANCE DIAGNOSTIC ===
                            Target Refresh Rate: $targetHz Hz (Budget: %.2f ms)
                            Average Rolling FPS: %.2f FPS
                            P50 Frame Time: %.2f ms
                            P95 Frame Time: %.2f ms
                            Worst Frame Time: %.2f ms
                            Slow/Dropped Frames: %.2f%
                            Total Frame Samples: ${stats.totalSamples}
                            System OS: ${System.getProperty("os.name")}
                            ============================================================
                        """.trimIndent().format(budget, stats.fps, stats.p50, stats.p95, stats.worstFrameMs, stats.slowFramePercentage)

                        clipboardManager.setText(AnnotatedString(diagnostic))
                        onLogEvent("Performance Monitor", "Exported performance diagnostic reports to clipboard.")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondaryContainer, contentColor = MaterialTheme.colorScheme.onSecondaryContainer)
                ) {
                    Text("Export Diagnostics Report", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp), color = MaterialTheme.colorScheme.onSurface)
    }
}
