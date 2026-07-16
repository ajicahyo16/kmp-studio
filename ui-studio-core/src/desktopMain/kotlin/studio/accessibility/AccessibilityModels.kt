package studio.accessibility


enum class AccessibilityFilter(val label: String) {
    None("Normal"),
    HighContrast("High contrast"),
    Grayscale("Grayscale"),
    Protanopia("Protanopia"),
    Deuteranopia("Deuteranopia"),
    Tritanopia("Tritanopia"),
}

enum class AccessibilitySeverity { Info, Warning, Error }

data class AccessibilityIssue(
    val component: String,
    val severity: AccessibilitySeverity,
    val problem: String,
    val recommendation: String,
)

data class AccessibilityAuditInput(
    val screenName: String,
    val viewportWidthDp: Int,
    val viewportHeightDp: Int,
    val fontScale: Float,
    val touchTargetsVisible: Boolean,
    val textDiagnosticsVisible: Boolean,
    val reduceMotion: Boolean,
    val filter: AccessibilityFilter,
)

object AccessibilityAuditor {
    fun audit(input: AccessibilityAuditInput): List<AccessibilityIssue> = buildList {
        if (input.fontScale >= 1.3f) add(
            AccessibilityIssue(
                component = input.screenName,
                severity = AccessibilitySeverity.Warning,
                problem = "Large text (${input.fontScale}×) can clip fixed-height labels or actions.",
                recommendation = "Check every highlighted text region and prefer wrap-content height.",
            ),
        )
        if (input.viewportWidthDp < 360) add(
            AccessibilityIssue(
                component = "${input.screenName} viewport",
                severity = AccessibilitySeverity.Warning,
                problem = "Narrow ${input.viewportWidthDp} dp viewport increases wrapping and target crowding risk.",
                recommendation = "Verify labels at 200% font scale and keep interactive targets at least 48 × 48 dp.",
            ),
        )
        if (input.touchTargetsVisible) add(
            AccessibilityIssue(
                component = "Interactive controls",
                severity = AccessibilitySeverity.Info,
                problem = "48 dp reference overlay is active; controls smaller than a reference cell need review.",
                recommendation = "Increase hit area without necessarily increasing the visual icon size.",
            ),
        )
        if (input.textDiagnosticsVisible) add(
            AccessibilityIssue(
                component = "Text content",
                severity = AccessibilitySeverity.Info,
                problem = "Text overflow inspection is active for the current screen state.",
                recommendation = "Inspect truncation, ellipsis, wrapping, and fixed-height containers visually.",
            ),
        )
        if (!input.reduceMotion) add(
            AccessibilityIssue(
                component = "Motion environment",
                severity = AccessibilitySeverity.Info,
                problem = "Reduce motion is disabled.",
                recommendation = "Enable it to verify that essential state changes do not depend on animation.",
            ),
        )
        if (input.filter == AccessibilityFilter.None) add(
            AccessibilityIssue(
                component = "Color system",
                severity = AccessibilitySeverity.Info,
                problem = "No color-vision simulation is active.",
                recommendation = "Review grayscale and color-vision presets; do not communicate state by color alone.",
            ),
        )
    }
}

val AccessibilityFontScalePresets = listOf(1f, 1.15f, 1.3f, 1.5f, 2f)
