package studio.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.environment.LocalAppInsets

// ═══════════════════════════════════════════════════════════════════
// CustomPillNavBar — Animated pill-indicator bottom navigation bar
//
// Active tab: icon + label inside a white capsule/pill
// Inactive tab: icon-only, tinted gray
// Pill slides smoothly between tabs via spring animation
// ═══════════════════════════════════════════════════════════════════

data class PillNavItem(
    val label: String,
    val icon: ImageVector,
    val badgeCount: Int = 0,
    val showBadgeDot: Boolean = false
)

enum class NavDestination(val index: Int) {
    HOME(0), MESSAGES(1), NOTIFICATIONS(2), PROFILE(3)
}

@Composable
fun CustomPillNavBar(
    items: List<PillNavItem>,
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    onFabClick: (() -> Unit)? = null,
    onHybridFabClick: (() -> Unit)? = null,
    isClaimReady: Boolean = true,
    cooldownTimerFormatted: String = "14:20",
    backgroundColor: Color = Color(0xFF131313),
    pillColor: Color = Color(0xFFFF9E20),
    activeIconColor: Color = Color.Black,
    inactiveIconColor: Color = Color(0xFF9A9A9A),
) {
    require(items.isNotEmpty()) { "NavBar must have at least one item" }
    val previewBottomInset = LocalAppInsets.current.bottom
    val safeAreaModifier = if (previewBottomInset > 0.dp) {
        Modifier.padding(bottom = previewBottomInset)
    } else {
        Modifier.navigationBarsPadding()
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = modifier
            .then(safeAreaModifier)
            .padding(bottom = 8.dp)
            .wrapContentSize()
    ) {
        Surface(
            shape = RoundedCornerShape(50.dp),
            color = backgroundColor,
            shadowElevation = 12.dp,
            modifier = Modifier.height(52.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.padding(horizontal = 5.dp, vertical = 5.dp)
            ) {
                items.forEachIndexed { index, item ->
                    PillNavTabItem(
                        item = item,
                        isSelected = selectedIndex == index,
                        pillColor = pillColor,
                        activeIconColor = activeIconColor,
                        inactiveIconColor = inactiveIconColor,
                        onClick = { onItemSelected(index) }
                    )
                }
            }
        }

        // Integrated Column for Create Post FAB + Hybrid Smart FAB (Coin Claim / Shop)
        if (onFabClick != null) {
            Box(contentAlignment = Alignment.BottomCenter) {
                // HYBRID SMART FAB FLOATING ABOVE CREATE POST FAB
                if (onHybridFabClick != null) {
                    Box(
                        modifier = Modifier
                            .offset(y = (-56).dp)
                            .align(Alignment.TopCenter)
                    ) {
                        HybridSmartFab(
                            isClaimReady = isClaimReady,
                            timerText = cooldownTimerFormatted,
                            onClick = onHybridFabClick
                        )
                    }
                }

                // CREATE POST (+) FAB
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFFF9E20),
                    shadowElevation = 12.dp,
                    modifier = Modifier
                        .size(46.dp)
                        .clickable(onClick = onFabClick)
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Icon(
                            imageVector = studio.shared.ui.icons.FabAddCircleIcon,
                            contentDescription = "Buat Postingan Baru",
                            tint = Color.White,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Hybrid Smart FAB (Positioned above Create Post FAB).
 *
 * 1. Mode Claim Koin (isClaimReady = true):
 *    - Golden glowing Coin FAB (🪙 CLAIM!) dengan animasi pulsing spring & sebaran pendaran emas.
 *    - Mengklaim koin saat diklik.
 *
 * 2. Mode Shop (isClaimReady = false):
 *    - Glassmorphic Shop FAB (🛒 + mini timer 14:20).
 *    - Membuka Toko (Shop Modal) saat diklik.
 */
@Composable
private fun HybridSmartFab(
    isClaimReady: Boolean,
    timerText: String,
    onClick: () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "hybrid_fab_pulse")

    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.10f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "claim_pulse"
    )

    val glowAlpha by infiniteTransition.animateFloat(
        initialValue = 0.4f,
        targetValue = 0.9f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_alpha"
    )

    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val clickScale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else (if (isClaimReady) pulseScale else 1.0f),
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "click_scale"
    )

    Surface(
        shape = CircleShape,
        color = if (isClaimReady) Color(0xFFFFB703) else Color(0xFF1E293B).copy(alpha = 0.95f),
        shadowElevation = 14.dp,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.5.dp,
            color = if (isClaimReady) Color(0xFFFFF5C0).copy(alpha = glowAlpha) else Color(0xFF3B82F6).copy(alpha = 0.5f)
        ),
        modifier = Modifier
            .scale(clickScale)
            .height(38.dp)
            .wrapContentWidth()
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        ) {
            if (isClaimReady) {
                Text(text = "🪙", fontSize = 16.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "CLAIM!",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color.Black
                )
            } else {
                Text(text = "🛒", fontSize = 14.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = timerText,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF60A5FA)
                )
            }
        }
    }
}

@Composable
private fun PillNavTabItem(
    item: PillNavItem,
    isSelected: Boolean,
    pillColor: Color,
    activeIconColor: Color,
    inactiveIconColor: Color,
    onClick: () -> Unit
) {
    val scale by animateFloatAsState(
        targetValue = if (isSelected) 1f else 0.92f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tab_scale"
    )
    val contentColor by animateColorAsState(
        targetValue = if (isSelected) activeIconColor else inactiveIconColor,
        animationSpec = tween(durationMillis = 180),
        label = "icon_color"
    )
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) pillColor else Color.Transparent,
        animationSpec = tween(durationMillis = 220, easing = FastOutSlowInEasing),
        label = "pill_color"
    )
    val itemWidth by animateDpAsState(
        targetValue = if (isSelected) (item.label.length * 7 + 64).dp else 42.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "pill_width"
    )

    val interactionSource = remember { MutableInteractionSource() }

    Surface(
        shape = CircleShape,
        color = containerColor,
        modifier = Modifier
            .width(itemWidth)
            .height(42.dp)
            .scale(scale)
            .clip(CircleShape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = item.icon,
                    contentDescription = item.label,
                    tint = contentColor,
                    modifier = Modifier.size(if (isSelected) 20.dp else 22.dp)
                )

                if (!isSelected && item.badgeCount > 0) {
                    Surface(
                        shape = CircleShape,
                        color = pillColor,
                        modifier = Modifier
                            .size(16.dp)
                            .align(Alignment.TopEnd)
                            .offset(x = 6.dp, y = (-6).dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                color = Color.Black,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                } else if (!isSelected && item.showBadgeDot) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(pillColor)
                            .align(Alignment.TopEnd)
                            .offset(x = 5.dp, y = (-5).dp)
                    )
                }
            }

            AnimatedVisibility(
                visible = isSelected,
                enter = fadeIn(tween(160, delayMillis = 60)) +
                    expandHorizontally(tween(200), expandFrom = Alignment.Start),
                exit = fadeOut(tween(100)) +
                    shrinkHorizontally(tween(160), shrinkTowards = Alignment.Start)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(start = 6.dp)
                ) {
                    Text(
                        text = item.label,
                        color = contentColor,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}
