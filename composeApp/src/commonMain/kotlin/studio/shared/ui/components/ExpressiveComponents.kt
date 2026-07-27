package studio.shared.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.environment.DicebearRemoteImage
import kotlin.math.abs
import studio.shared.domain.model.AvatarSpec

@Composable
fun DicebearAvatarView(
    avatarSpec: AvatarSpec,
    size: Dp = 56.dp,
    modifier: Modifier = Modifier
) {
    val bgColor = parseHexColor(avatarSpec.backgroundHex)
    val borderColor = avatarSpec.border?.let { parseHexColor(it) } ?: MaterialTheme.colorScheme.primary

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = if (avatarSpec.border != null) 3.dp else 2.dp,
                color = borderColor,
                shape = CircleShape
            )
    ) {
        Text(
            text = avatarSpec.character.take(2).uppercase(),
            fontSize = (size.value * 0.38f).sp,
            fontWeight = FontWeight.Medium,
            color = Color.White
        )
        DicebearRemoteImage(
            url = avatarSpec.toDicebearUrl(),
            modifier = Modifier.fillMaxSize()
        )
    }
}



/**
 * Material 3 Expressive Segmented Tab Row.
 *
 * Menggunakan container Pill Tonal (Expressive 2025/2026 guidelines) dengan:
 * - Fluid Realtime Finger-Tracking & Spring Elastic Morphing Pill Indicator.
 * - Smooth color & scale morphing antar active & inactive state.
 *
 * @param items List judul tab yang akan ditampilkan.
 * @param selectedIndex Indeks tab aktif.
 * @param selectedPositionFloat Position float (misal: pagerState.currentPage + pagerState.currentPageOffsetFraction) untuk realtime finger tracking.
 * @param onTabSelected Callback saat tab diklik.
 * @param activeColor Warna utama indicator pill yang aktif (default: Navbar Orange 0xFFFF9E20).
 */
@Composable
fun ExpressiveSegmentedTabRow(
    items: List<String>,
    selectedIndex: Int,
    onTabSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedPositionFloat: Float = selectedIndex.toFloat(),
    activeColor: Color = Color(0xFFFF9E20),
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
    inactiveContentColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    badgeCounts: List<Int>? = null
) {
    val itemCount = items.size
    val clampedIndex = selectedIndex.coerceIn(0, (itemCount - 1).coerceAtLeast(0))
    val clampedPosition = selectedPositionFloat.coerceIn(0f, (itemCount - 1).coerceAtLeast(0).toFloat())

    // Animasi posisi horizontal indicator pill dengan Spring Bouncy Physics
    val indicatorBias by animateFloatAsState(
        targetValue = clampedPosition,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "expressive_tab_slide"
    )

    Surface(
        shape = CircleShape,
        color = containerColor,
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.25f)
        ),
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val tabWidth = maxWidth / itemCount.coerceAtLeast(1)

            // Dynamic stretch factor saat pill sedang meluncur di antara dua tab
            val fractionFromInteger = abs(indicatorBias - indicatorBias.toInt())
            val stretchFactor = 1f + (sinFraction(fractionFromInteger) * 0.15f) // Stretch 15% saat bergerak

            // Animated Sliding & Morphing Pill Background
            Box(
                modifier = Modifier
                    .width(tabWidth)
                    .fillMaxHeight()
                    .graphicsLayer {
                        translationX = (indicatorBias * tabWidth.toPx())
                        scaleX = stretchFactor
                    }
                    .clip(CircleShape)
                    .background(activeColor)
            )

            // Tab Text Items
            Row(
                modifier = Modifier.fillMaxSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                items.forEachIndexed { index, title ->
                    val distanceToIndicator = abs(indicatorBias - index)
                    val isSelected = index == clampedIndex || distanceToIndicator < 0.45f

                    val textColor by animateColorAsState(
                        targetValue = if (isSelected) Color.Black else inactiveContentColor,
                        animationSpec = spring(stiffness = Spring.StiffnessMedium),
                        label = "tab_text_color"
                    )

                    val textScale by animateFloatAsState(
                        targetValue = if (isSelected) 1.05f else 0.95f,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessMedium
                        ),
                        label = "tab_text_scale"
                    )

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clip(CircleShape)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onTabSelected(index) }
                            )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                            modifier = Modifier.scale(textScale)
                        ) {
                            Text(
                                text = title,
                                fontSize = 13.sp,
                                fontWeight = if (isSelected) FontWeight.Medium else FontWeight.Medium,
                                color = textColor,
                                maxLines = 1
                            )

                            // Render badge count jika tersedia
                            val badgeCount = badgeCounts?.getOrNull(index) ?: 0
                            if (badgeCount > 0) {
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    shape = CircleShape,
                                    color = if (isSelected) Color.Black else activeColor,
                                    modifier = Modifier.size(16.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = if (badgeCount > 99) "99+" else badgeCount.toString(),
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = if (isSelected) activeColor else Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

private fun sinFraction(fraction: Float): Float {
    return kotlin.math.sin(fraction * kotlin.math.PI).toFloat()
}

private fun parseHexColor(hexString: String): Color {
    val cleanHex = hexString.trim().removePrefix("#")
    val rgb = cleanHex
        .takeIf { it.length == 6 && it.all(Char::isHexDigit) }
        ?.toLongOrNull(16)
        ?: return Color(0xFF6366F1)
    return Color(rgb or 0xFF000000)
}

private fun Char.isHexDigit(): Boolean =
    this in '0'..'9' || this in 'a'..'f' || this in 'A'..'F'
