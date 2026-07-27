package studio.shared.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import studio.shared.domain.model.CompetitiveTier

private data class TierBadgeStyle(
    val label: String,
    val background: List<Color>,
    val border: List<Color>,
    val content: Color,
    val glow: Color,
    val energy: Float
)

/**
 * Animated tier badge with increasing visual energy per competitive tier.
 *
 * The animation layers are deliberately lightweight: a one-shot spring entrance,
 * a breathing aura, a rotating spectral border, and a clipped light sweep.
 */
@Composable
fun KoniTierAuthorBadge(
    tier: CompetitiveTier,
    modifier: Modifier = Modifier
) {
    val style = tier.badgeStyle()
    val hasAura = tier != CompetitiveTier.Villager
    val hasSweep = tier in setOf(
        CompetitiveTier.Wolf,
        CompetitiveTier.Oracle,
        CompetitiveTier.Elder,
        CompetitiveTier.Architect
    )
    val hasRotatingBorder = tier in setOf(
        CompetitiveTier.Oracle,
        CompetitiveTier.Elder,
        CompetitiveTier.Architect
    )
    val floats = tier == CompetitiveTier.Spectre || tier == CompetitiveTier.Elder
    val breathes = tier == CompetitiveTier.Seer ||
        tier == CompetitiveTier.Elder ||
        tier == CompetitiveTier.Architect
    val isArchitect = tier == CompetitiveTier.Architect
    var isVisible by remember(tier) { mutableStateOf(false) }
    LaunchedEffect(tier) { isVisible = true }

    val transition = rememberInfiniteTransition(label = "tier_${tier.name}_energy")
    val pulse by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2100 - style.energy * 650).toInt(),
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "aura"
    )
    val shimmer by transition.animateFloat(
        initialValue = -90f,
        targetValue = 260f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (3100 - style.energy * 900).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "shine"
    )
    val borderRotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (9000 - style.energy * 4000).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "spectral_border"
    )
    val surge by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(520, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "architect_surge"
    )

    AnimatedVisibility(
        visible = isVisible,
        enter = fadeIn(tween(220)) + scaleIn(
            initialScale = 0.72f,
            animationSpec = spring(dampingRatio = 0.48f, stiffness = 520f)
        ),
        modifier = modifier
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .padding(horizontal = 3.dp, vertical = 1.dp)
                .graphicsLayer {
                    translationY = if (floats) (pulse - 0.5f) * 3.5.dp.toPx() else 0f
                    val breathingScale = if (breathes) 1f + pulse * 0.035f * style.energy else 1f
                    scaleX = breathingScale
                    scaleY = breathingScale
                }
        ) {
            if (hasAura) {
                // Higher ranks gain a wider and brighter aura.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .scale(1.03f + pulse * 0.08f * style.energy)
                        .clip(CircleShape)
                        .background(style.glow.copy(alpha = 0.04f + pulse * 0.14f * style.energy))
                )
            }

            if (tier == CompetitiveTier.Elder || isArchitect) {
                // Elite ranks get a second counter-phase halo.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .scale(1.10f + (1f - pulse) * 0.06f)
                        .clip(CircleShape)
                        .border(
                            width = 1.dp,
                            color = style.glow.copy(alpha = 0.10f + pulse * 0.20f),
                            shape = CircleShape
                        )
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Brush.linearGradient(style.background))
            ) {
                // A separate rotating border means the gradient moves while the text stays crisp.
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .graphicsLayer {
                            rotationZ = if (hasRotatingBorder) borderRotation else 0f
                        }
                        .border(
                            BorderStroke(
                                width = if (style.energy > 0.72f) 1.5.dp else 1.dp,
                                brush = Brush.sweepGradient(style.border)
                            ),
                            CircleShape
                        )
                )

                if (hasSweep) {
                    // Wolf unlocks the first moving slash; higher ranks intensify it.
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color.White.copy(alpha = 0.12f + style.energy * 0.32f),
                                        Color.Transparent
                                    ),
                                    start = androidx.compose.ui.geometry.Offset(shimmer, -24f),
                                    end = androidx.compose.ui.geometry.Offset(shimmer + 42f, 52f)
                                )
                            )
                    )
                }

                if (tier == CompetitiveTier.Spectre) {
                    // Spectre fades in and out like a ghost instead of using a sweep.
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White.copy(alpha = 0.18f + pulse * 0.20f),
                                        Color.Transparent
                                    )
                                )
                            )
                    )
                }

                if (isArchitect) {
                    // A second reverse beam creates an electrical interference effect.
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF67E8F9).copy(alpha = 0.20f + surge * 0.45f),
                                        Color.White.copy(alpha = surge * 0.38f),
                                        Color.Transparent
                                    ),
                                    start = androidx.compose.ui.geometry.Offset(250f - shimmer, 48f),
                                    end = androidx.compose.ui.geometry.Offset(300f - shimmer, -20f)
                                )
                            )
                    )
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = style.label,
                        color = style.content,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        letterSpacing = if (style.energy > 0.7f) 0.55.sp else 0.2.sp
                    )
                }
            }
        }
    }
}

private fun CompetitiveTier.badgeStyle(): TierBadgeStyle = when (this) {
    CompetitiveTier.Villager -> TierBadgeStyle(
        label = "villager",
        background = listOf(Color(0x263E4652), Color(0x264B5563)),
        border = listOf(Color(0xFF7C8796), Color(0xFFB0B8C4), Color(0xFF7C8796)),
        content = Color(0xFF9CA7B7),
        glow = Color(0xFF94A3B8),
        energy = 0.16f
    )
    CompetitiveTier.Seer -> TierBadgeStyle(
        label = "seer",
        background = listOf(Color(0xFF292B62), Color(0xFF4338CA)),
        border = listOf(Color(0xFF818CF8), Color(0xFFC7D2FE), Color(0xFF6366F1)),
        content = Color(0xFFE0E7FF),
        glow = Color(0xFF818CF8),
        energy = 0.34f
    )
    CompetitiveTier.Spectre -> TierBadgeStyle(
        label = "spectre",
        background = listOf(Color(0xFF4A183A), Color(0xFF831843)),
        border = listOf(Color(0xFFF472B6), Color(0xFFFBCFE8), Color(0xFFDB2777)),
        content = Color(0xFFFCE7F3),
        glow = Color(0xFFEC4899),
        energy = 0.50f
    )
    CompetitiveTier.Wolf -> TierBadgeStyle(
        label = "wolf",
        background = listOf(Color(0xFF111827), Color(0xFF334155)),
        border = listOf(Color(0xFF64748B), Color(0xFFE2E8F0), Color(0xFF475569)),
        content = Color.White,
        glow = Color(0xFF94A3B8),
        energy = 0.62f
    )
    CompetitiveTier.Oracle -> TierBadgeStyle(
        label = "oracle",
        background = listOf(Color(0xFF432C7A), Color(0xFF7C3AED), Color(0xFF4C1D95)),
        border = listOf(Color(0xFFF59E0B), Color(0xFFFFF3B0), Color(0xFFA78BFA), Color(0xFFF59E0B)),
        content = Color(0xFFFFF3B0),
        glow = Color(0xFFF59E0B),
        energy = 0.76f
    )
    CompetitiveTier.Elder -> TierBadgeStyle(
        label = "ELDER",
        background = listOf(Color(0xFF5B247A), Color(0xFFB91C73), Color(0xFF6D28D9)),
        border = listOf(
            Color(0xFF22D3EE), Color(0xFFF472B6), Color(0xFFFDE047),
            Color(0xFF34D399), Color(0xFF22D3EE)
        ),
        content = Color.White,
        glow = Color(0xFFE879F9),
        energy = 0.90f
    )
    CompetitiveTier.Architect -> TierBadgeStyle(
        label = "ARCHITECT",
        background = listOf(Color(0xFF07111F), Color(0xFF123B67), Color(0xFF0F172A)),
        border = listOf(
            Color(0xFF67E8F9), Color.White, Color(0xFF818CF8),
            Color(0xFFFDE68A), Color(0xFF67E8F9)
        ),
        content = Color.White,
        glow = Color(0xFF38BDF8),
        energy = 1f
    )
}
