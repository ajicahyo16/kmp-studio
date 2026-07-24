package studio.core.theme


import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min

enum class MaterialYouStyle {
    TonalSpot,
    Vibrant,
    Expressive,
    Neutral,
    Monochrome,
    Fidelity,
}

/** Converts the persisted 0xAARRGGBB value without treating it as Compose's packed color format. */
fun colorFromArgb(argb: Long): Color = Color(argb.toInt())

/** Deterministic Material You-style palette for previews on every KMP target. */
fun materialYouColorScheme(
    seed: Color,
    darkTheme: Boolean,
    style: MaterialYouStyle = MaterialYouStyle.TonalSpot,
    contrastLevel: Float = 0f,
): ColorScheme {
    val hsl = seed.toHsl()
    val saturation = when (style) {
        MaterialYouStyle.TonalSpot -> 0.48f
        MaterialYouStyle.Vibrant -> 0.78f
        MaterialYouStyle.Expressive -> 0.62f
        MaterialYouStyle.Neutral -> 0.16f
        MaterialYouStyle.Monochrome -> 0f
        MaterialYouStyle.Fidelity -> hsl.s.coerceAtLeast(0.3f)
    }
    val secondaryHue = when (style) {
        MaterialYouStyle.Expressive -> hsl.h + 75f
        MaterialYouStyle.Vibrant -> hsl.h + 22f
        else -> hsl.h + 8f
    }
    val tertiaryHue = when (style) {
        MaterialYouStyle.Expressive -> hsl.h + 145f
        else -> hsl.h + 60f
    }
    val contrast = contrastLevel.coerceIn(-1f, 1f)
    fun tone(h: Float, s: Float, light: Float): Color {
        val adjusted = if (light >= 0.5f) light + contrast * 0.07f else light - contrast * 0.07f
        return Hsl(normalizeHue(h), s.coerceIn(0f, 1f), adjusted.coerceIn(0.02f, 0.98f)).toColor()
    }
    val neutralSaturation = when (style) {
        MaterialYouStyle.Monochrome -> 0f
        MaterialYouStyle.Neutral -> 0.025f
        else -> min(saturation * 0.12f, 0.08f)
    }
    return if (!darkTheme) {
        lightColorScheme(
            primary = tone(hsl.h, saturation, 0.40f),
            onPrimary = Color.White,
            primaryContainer = tone(hsl.h, saturation * 0.72f, 0.90f),
            onPrimaryContainer = tone(hsl.h, saturation, 0.10f),
            secondary = tone(secondaryHue, saturation * 0.55f, 0.40f),
            onSecondary = Color.White,
            secondaryContainer = tone(secondaryHue, saturation * 0.38f, 0.90f),
            onSecondaryContainer = tone(secondaryHue, saturation * 0.55f, 0.10f),
            tertiary = tone(tertiaryHue, saturation * 0.62f, 0.40f),
            onTertiary = Color.White,
            tertiaryContainer = tone(tertiaryHue, saturation * 0.42f, 0.90f),
            onTertiaryContainer = tone(tertiaryHue, saturation * 0.62f, 0.10f),
            background = tone(hsl.h, neutralSaturation, 0.98f),
            onBackground = tone(hsl.h, neutralSaturation, 0.10f),
            surface = tone(hsl.h, neutralSaturation, 0.98f),
            onSurface = tone(hsl.h, neutralSaturation, 0.10f),
            surfaceVariant = tone(hsl.h, neutralSaturation + 0.05f, 0.90f),
            onSurfaceVariant = tone(hsl.h, neutralSaturation + 0.06f, 0.30f),
            outline = tone(hsl.h, neutralSaturation + 0.04f, 0.50f),
        )
    } else {
        darkColorScheme(
            primary = tone(hsl.h, saturation * 0.78f, 0.80f),
            onPrimary = tone(hsl.h, saturation, 0.20f),
            primaryContainer = tone(hsl.h, saturation, 0.30f),
            onPrimaryContainer = tone(hsl.h, saturation * 0.72f, 0.90f),
            secondary = tone(secondaryHue, saturation * 0.45f, 0.80f),
            onSecondary = tone(secondaryHue, saturation * 0.55f, 0.20f),
            secondaryContainer = tone(secondaryHue, saturation * 0.55f, 0.30f),
            onSecondaryContainer = tone(secondaryHue, saturation * 0.38f, 0.90f),
            tertiary = tone(tertiaryHue, saturation * 0.52f, 0.80f),
            onTertiary = tone(tertiaryHue, saturation * 0.62f, 0.20f),
            tertiaryContainer = tone(tertiaryHue, saturation * 0.62f, 0.30f),
            onTertiaryContainer = tone(tertiaryHue, saturation * 0.42f, 0.90f),
            background = tone(hsl.h, neutralSaturation, 0.06f),
            onBackground = tone(hsl.h, neutralSaturation, 0.90f),
            surface = tone(hsl.h, neutralSaturation, 0.06f),
            onSurface = tone(hsl.h, neutralSaturation, 0.90f),
            surfaceVariant = tone(hsl.h, neutralSaturation + 0.05f, 0.30f),
            onSurfaceVariant = tone(hsl.h, neutralSaturation + 0.05f, 0.80f),
            outline = tone(hsl.h, neutralSaturation + 0.04f, 0.60f),
        )
    }
}

private data class Hsl(val h: Float, val s: Float, val l: Float)

private fun Color.toHsl(): Hsl {
    val maximum = max(red, max(green, blue))
    val minimum = min(red, min(green, blue))
    val delta = maximum - minimum
    val light = (maximum + minimum) / 2f
    val saturation = if (delta == 0f) 0f else delta / (1f - abs(2f * light - 1f))
    val hue = when {
        delta == 0f -> 0f
        maximum == red -> 60f * (((green - blue) / delta) % 6f)
        maximum == green -> 60f * ((blue - red) / delta + 2f)
        else -> 60f * ((red - green) / delta + 4f)
    }
    return Hsl(normalizeHue(hue), saturation, light)
}

private fun Hsl.toColor(): Color {
    val chroma = (1f - abs(2f * l - 1f)) * s
    val x = chroma * (1f - abs((h / 60f) % 2f - 1f))
    val (r, g, b) = when (h) {
        in 0f..<60f -> Triple(chroma, x, 0f)
        in 60f..<120f -> Triple(x, chroma, 0f)
        in 120f..<180f -> Triple(0f, chroma, x)
        in 180f..<240f -> Triple(0f, x, chroma)
        in 240f..<300f -> Triple(x, 0f, chroma)
        else -> Triple(chroma, 0f, x)
    }
    val m = l - chroma / 2f
    // Explicitly use sRGB color space to avoid index out of bounds errors
    return Color(
        red = (r + m).coerceIn(0f, 1f),
        green = (g + m).coerceIn(0f, 1f),
        blue = (b + m).coerceIn(0f, 1f),
        alpha = 1f,
        colorSpace = androidx.compose.ui.graphics.colorspace.ColorSpaces.Srgb
    )
}

private fun normalizeHue(value: Float): Float = ((value % 360f) + 360f) % 360f
