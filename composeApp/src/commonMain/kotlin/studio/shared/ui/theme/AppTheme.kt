package studio.shared.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import org.jetbrains.compose.resources.Font
import kmp_ui_studio.composeapp.generated.resources.Res
import kmp_ui_studio.composeapp.generated.resources.geist_bold
import kmp_ui_studio.composeapp.generated.resources.geist_light
import kmp_ui_studio.composeapp.generated.resources.geist_medium
import kmp_ui_studio.composeapp.generated.resources.geist_regular
import kmp_ui_studio.composeapp.generated.resources.geist_semibold

// Expressive Vibrant Tones
val PrimaryExpressive = Color(0xFF6366F1)      // Indigo Vibrant
val PrimaryContainerExpressive = Color(0xFFE0E7FF)
val SecondaryExpressive = Color(0xFFEC4899)    // Pink Vibrant
val SecondaryContainerExpressive = Color(0xFFFCE7F3)
val TertiaryExpressive = Color(0xFF10B981)     // Emerald Accent
val BackgroundLightExpressive = Color(0xFFF8FAFC)
val SurfaceLightExpressive = Color(0xFFEEF1F4)  // Cool gray card surface

val DarkPrimaryExpressive = Color(0xFF818CF8)
val DarkBackgroundExpressive = Color(0xFF0F0F1A)  // Deep navy from koni v2
val DarkSurfaceExpressive = Color(0xFF1A1A2E)     // Elevated navy card surface

val AppLightColorScheme = lightColorScheme(
    primary = PrimaryExpressive,
    onPrimary = Color.White,
    primaryContainer = PrimaryContainerExpressive,
    onPrimaryContainer = Color(0xFF1E1B4B),
    secondary = SecondaryExpressive,
    onSecondary = Color.White,
    secondaryContainer = SecondaryContainerExpressive,
    onSecondaryContainer = Color(0xFF831843),
    tertiary = TertiaryExpressive,
    background = BackgroundLightExpressive,
    onBackground = Color(0xFF0F172A),
    surface = SurfaceLightExpressive,
    surfaceContainerLow = SurfaceLightExpressive,
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF1F5F9),
    onSurfaceVariant = Color(0xFF475569),
    outline = Color(0xFF94A3B8)
)

val AppDarkColorScheme = darkColorScheme(
    primary = DarkPrimaryExpressive,
    onPrimary = Color(0xFF1A1050),
    primaryContainer = Color(0xFF2D2566),
    onPrimaryContainer = Color(0xFFE0E7FF),
    secondary = Color(0xFFF472B6),
    onSecondary = Color(0xFF000000),
    secondaryContainer = Color(0xFF3B0A24),
    onSecondaryContainer = Color(0xFFFCE7F3),
    tertiary = Color(0xFF34D399),
    background = DarkBackgroundExpressive,
    onBackground = Color(0xFFF1F3F5),
    surface = DarkSurfaceExpressive,
    surfaceContainerLow = DarkSurfaceExpressive,
    onSurface = Color(0xFFF1F3F5),
    surfaceVariant = Color(0xFF25253E),
    onSurfaceVariant = Color(0xFF9CA3AF),
    outline = Color(0xFF4B5563),
    outlineVariant = Color(0xFF374151)
)

// Expressive Gradients
val VibrantHeaderGradient = Brush.linearGradient(
    colors = listOf(Color(0xFF6366F1), Color(0xFF8B5CF6), Color(0xFFEC4899))
)

val CardGlowGradient = Brush.radialGradient(
    colors = listOf(Color(0x336366F1), Color.Transparent)
)

@Composable
private fun geistTypography(): Typography {
    val geist = FontFamily(
        Font(Res.font.geist_light, weight = FontWeight.Light),
        Font(Res.font.geist_regular, weight = FontWeight.Normal),
        Font(Res.font.geist_medium, weight = FontWeight.Medium),
        Font(Res.font.geist_semibold, weight = FontWeight.SemiBold),
        Font(Res.font.geist_bold, weight = FontWeight.Bold)
    )
    val defaults = Typography()
    return Typography(
        displayLarge = defaults.displayLarge.copy(fontFamily = geist),
        displayMedium = defaults.displayMedium.copy(fontFamily = geist),
        displaySmall = defaults.displaySmall.copy(fontFamily = geist),
        headlineLarge = defaults.headlineLarge.copy(fontFamily = geist),
        headlineMedium = defaults.headlineMedium.copy(fontFamily = geist),
        headlineSmall = defaults.headlineSmall.copy(fontFamily = geist),
        titleLarge = defaults.titleLarge.copy(fontFamily = geist),
        titleMedium = defaults.titleMedium.copy(fontFamily = geist),
        titleSmall = defaults.titleSmall.copy(fontFamily = geist),
        bodyLarge = defaults.bodyLarge.copy(fontFamily = geist),
        bodyMedium = defaults.bodyMedium.copy(fontFamily = geist),
        bodySmall = defaults.bodySmall.copy(fontFamily = geist),
        labelLarge = defaults.labelLarge.copy(fontFamily = geist),
        labelMedium = defaults.labelMedium.copy(fontFamily = geist),
        labelSmall = defaults.labelSmall.copy(fontFamily = geist)
    )
}

@Composable
fun AppTheme(
    darkTheme: Boolean,
    colorScheme: ColorScheme? = null,
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = colorScheme ?: if (darkTheme) AppDarkColorScheme else AppLightColorScheme,
        typography = geistTypography(),
        content = content,
    )
}
