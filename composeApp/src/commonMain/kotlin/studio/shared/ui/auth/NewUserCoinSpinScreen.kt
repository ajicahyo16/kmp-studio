package studio.shared.ui.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import studio.shared.environment.LocalAppInsets
import studio.shared.ui.components.ButtonLoadingIndicator

data class NewUserCoinSpinState(
    val isSpinning: Boolean = false,
    val isCompleting: Boolean = false,
    val rewardCoins: Int? = null,
    val targetRewardCoins: Int? = null,
    val errorMessage: String? = null
)

sealed interface NewUserCoinSpinAction {
    data object SpinClicked : NewUserCoinSpinAction
    data class SpinCompleted(val rewardCoins: Int) : NewUserCoinSpinAction
    data object ContinueClicked : NewUserCoinSpinAction
}

// Three ZONK sectors make the welcome spin exciting without inflating the economy.
private val spinRewards = listOf(0, 2, 3, 0, 5, 2, 3, 0)
private val spinColors = listOf(
    Color(0xFF252A35),
    Color(0xFF4F46E5),
    Color(0xFFFF9E20),
    Color(0xFF343A46),
    Color(0xFF7C3AED),
    Color(0xFF2563EB),
    Color(0xFFDB2777),
    Color(0xFF202530)
)

@Composable
fun NewUserCoinSpinScreen(
    state: NewUserCoinSpinState,
    onAction: (NewUserCoinSpinAction) -> Unit,
    modifier: Modifier = Modifier
) {
    val rotation = remember { Animatable(0f) }
    val previewInsets = LocalAppInsets.current
    val previewSafeArea = if (
        previewInsets.top > 0.dp || previewInsets.bottom > 0.dp ||
        previewInsets.start > 0.dp || previewInsets.end > 0.dp
    ) {
        Modifier.padding(
            start = previewInsets.start,
            top = previewInsets.top,
            end = previewInsets.end,
            bottom = previewInsets.bottom
        )
    } else {
        Modifier
    }

    LaunchedEffect(state.isSpinning) {
        if (state.isSpinning && state.rewardCoins == null && state.targetRewardCoins != null) {
            val matchingIndices = spinRewards.indices.filter {
                spinRewards[it] == state.targetRewardCoins
            }
            val selectedIndex = matchingIndices.randomOrNull() ?: Random.nextInt(spinRewards.size)
            val segmentAngle = 360f / spinRewards.size
            val landingAngle = 360f - (selectedIndex * segmentAngle + segmentAngle / 2f)
            rotation.animateTo(
                targetValue = rotation.value + 360f * 6f + landingAngle,
                animationSpec = tween(3400, easing = FastOutSlowInEasing)
            )
            onAction(NewUserCoinSpinAction.SpinCompleted(spinRewards[selectedIndex]))
        }
    }

    Scaffold(
        contentWindowInsets = WindowInsets.safeDrawing,
        containerColor = MaterialTheme.colorScheme.background,
        modifier = modifier
    ) { safePadding ->
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(safePadding)
                .consumeWindowInsets(safePadding)
                .then(previewSafeArea)
        ) {
            val compact = maxHeight < 680.dp
            val wheelDiameter = if (compact) 230.dp else 278.dp
            val wheelFrame = wheelDiameter + 30.dp
            val labelRadius = wheelDiameter.value * 0.35f

            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .offset(y = (-110).dp)
                    .size(320.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.07f))
            )

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(
                        horizontal = if (compact) 18.dp else 22.dp,
                        vertical = if (compact) 12.dp else 20.dp
                    )
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF9E20).copy(alpha = 0.14f)
                ) {
                    Text(
                        text = "1 FREE SPIN",
                        color = Color(0xFFFF9E20),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = 0.9.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                    )
                }
                Spacer(Modifier.height(if (compact) 7.dp else 10.dp))
                Text(
                    text = "Try your luck",
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = if (compact) 24.sp else 28.sp,
                    lineHeight = 31.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(5.dp))
                Text(
                    text = "Win up to 25 coins. Some sectors may be ZONK.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(Modifier.weight(0.45f))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(wheelFrame)
                ) {
                    // Stationary illuminated cabinet ring.
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawCircle(
                            color = Color(0xFF151923),
                            radius = size.minDimension / 2f
                        )
                        drawCircle(
                            brush = Brush.sweepGradient(
                                listOf(
                                    Color(0xFFFF9E20),
                                    Color(0xFF7C3AED),
                                    Color(0xFF4F46E5),
                                    Color(0xFFFF9E20)
                                )
                            ),
                            radius = size.minDimension / 2f - 2.dp.toPx(),
                            style = Stroke(4.dp.toPx())
                        )
                        val lightRadius = size.minDimension / 2f - 9.dp.toPx()
                        repeat(20) { index ->
                            val angle = index * (2.0 * PI / 20.0)
                            val centerX = center.x + cos(angle).toFloat() * lightRadius
                            val centerY = center.y + sin(angle).toFloat() * lightRadius
                            drawCircle(
                                color = if (index % 2 == 0) {
                                    Color(0xFFFFD28A)
                                } else {
                                    Color(0xFFA5B4FC)
                                },
                                radius = 2.5.dp.toPx(),
                                center = androidx.compose.ui.geometry.Offset(centerX, centerY)
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(wheelDiameter)
                            .shadow(
                                elevation = 18.dp,
                                shape = CircleShape,
                                ambientColor = Color(0xFF7C3AED).copy(alpha = 0.25f),
                                spotColor = Color(0xFFFF9E20).copy(alpha = 0.28f)
                            )
                            .graphicsLayer { rotationZ = rotation.value }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val sweep = 360f / spinRewards.size
                            spinColors.forEachIndexed { index, color ->
                                drawArc(
                                    color = color,
                                    startAngle = -90f + index * sweep,
                                    sweepAngle = sweep,
                                    useCenter = true
                                )
                            }
                            repeat(spinRewards.size) { index ->
                                val angle = (-90.0 + index * sweep) * PI / 180.0
                                drawLine(
                                    color = Color.White.copy(alpha = 0.34f),
                                    start = center,
                                    end = androidx.compose.ui.geometry.Offset(
                                        center.x + cos(angle).toFloat() * size.minDimension / 2f,
                                        center.y + sin(angle).toFloat() * size.minDimension / 2f
                                    ),
                                    strokeWidth = 1.5.dp.toPx()
                                )
                            }
                            drawCircle(
                                color = Color.White.copy(alpha = 0.72f),
                                style = Stroke(width = 3.dp.toPx())
                            )
                        }

                        spinRewards.forEachIndexed { index, reward ->
                            val angle = (-90.0 + index * 45.0 + 22.5) * PI / 180.0
                            Text(
                                text = if (reward == 0) "ZONK" else reward.toString(),
                                color = Color.White,
                                fontSize = if (reward == 0) 9.sp else 13.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = if (reward == 0) 0.5.sp else 0.sp,
                                modifier = Modifier
                                    .align(Alignment.Center)
                                    .offset(
                                        x = (cos(angle) * labelRadius).toFloat().dp,
                                        y = (sin(angle) * labelRadius).toFloat().dp
                                    )
                            )
                        }
                    }

                    Surface(
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .size(if (compact) 72.dp else 82.dp)
                            .border(3.dp, Color(0xFFFF9E20), CircleShape)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = "COIN",
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = if (compact) 13.sp else 15.sp,
                                fontWeight = FontWeight.Medium,
                                letterSpacing = 0.7.sp
                            )
                        }
                    }

                    // Two-layer pointer stays above the rotating wheel.
                    Canvas(
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .offset(y = 1.dp)
                            .size(width = 38.dp, height = 44.dp)
                    ) {
                        val outline = Path().apply {
                            moveTo(size.width / 2f, size.height)
                            lineTo(0f, 0f)
                            lineTo(size.width, 0f)
                            close()
                        }
                        drawPath(outline, Color.White)
                        val pointer = Path().apply {
                            moveTo(size.width / 2f, size.height - 5.dp.toPx())
                            lineTo(5.dp.toPx(), 3.dp.toPx())
                            lineTo(size.width - 5.dp.toPx(), 3.dp.toPx())
                            close()
                        }
                        drawPath(pointer, Color(0xFFFF9E20))
                    }
                }

                Spacer(Modifier.weight(0.35f))

                AnimatedVisibility(
                    visible = state.rewardCoins != null,
                    enter = fadeIn(tween(220)) + scaleIn(
                        initialScale = 0.82f,
                        animationSpec = tween(380, easing = FastOutSlowInEasing)
                    )
                ) {
                    val isZonk = state.rewardCoins == 0
                    Surface(
                        shape = RoundedCornerShape(17.dp),
                        color = if (isZonk) {
                            MaterialTheme.colorScheme.surfaceVariant
                        } else {
                            MaterialTheme.colorScheme.primaryContainer
                        },
                        modifier = Modifier.padding(bottom = 10.dp)
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.padding(horizontal = 22.dp, vertical = 9.dp)
                        ) {
                            Text(
                                text = if (isZonk) "ZONK" else "${state.rewardCoins} coins unlocked",
                                color = if (isZonk) {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = if (isZonk) {
                                    "No coins this time. Your account is still ready."
                                } else {
                                    "Added to your new account"
                                },
                                color = if (isZonk) {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.68f)
                                } else {
                                    MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.68f)
                                },
                                fontSize = 10.sp
                            )
                        }
                    }
                }

                state.errorMessage?.let { message ->
                    Text(
                        text = message,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                    )
                }

                val actionInProgress = state.isSpinning || state.isCompleting
                Surface(
                    onClick = {
                        if (state.rewardCoins == null) {
                            onAction(NewUserCoinSpinAction.SpinClicked)
                        } else {
                            onAction(NewUserCoinSpinAction.ContinueClicked)
                        }
                    },
                    enabled = !actionInProgress,
                    color = Color.Transparent,
                    shape = RoundedCornerShape(19.dp),
                    shadowElevation = if (actionInProgress) 0.dp else 8.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    if (actionInProgress) {
                                        listOf(
                                            MaterialTheme.colorScheme.surfaceVariant,
                                            MaterialTheme.colorScheme.surfaceVariant
                                        )
                                    } else {
                                        listOf(
                                            Color(0xFF4F46E5),
                                            Color(0xFF7C3AED),
                                            Color(0xFFFF9E20)
                                        )
                                    }
                                )
                            )
                    ) {
                        if (actionInProgress) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ButtonLoadingIndicator(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(
                                    text = if (state.isCompleting) "Entering" else "Spinning",
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        } else {
                            Text(
                                text = if (state.rewardCoins == null) {
                                    "Spin for free"
                                } else {
                                    "Enter Lacify"
                                },
                                color = Color.White,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
