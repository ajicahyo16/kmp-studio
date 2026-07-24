package studio.diagnostics

import kotlinx.serialization.Serializable
import studio.inspection.allElements
import studio.semantic.BoundsInfo
import studio.semantic.UIElement
import studio.semantic.UISnapshot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow

@Serializable
enum class ViolationSeverity { Info, Warning, Error }

@Serializable
enum class DiagnosticConfidence { High, Medium, Low }

@Serializable
data class DesignViolation(
    val id: String,
    val ruleId: String,
    val severity: ViolationSeverity,
    val elementId: String? = null,
    val studioTag: String? = null,
    val message: String,
    val evidence: Map<String, String>,
    val recommendation: String,
    val confidence: DiagnosticConfidence,
)

@Serializable
data class RuleEvaluation(
    val ruleId: String,
    val evaluated: Boolean,
    val reason: String? = null,
)

@Serializable
data class DesignCheckResult(
    val violations: List<DesignViolation>,
    val rules: List<RuleEvaluation>,
)

data class DesignCheckInput(
    val snapshot: UISnapshot,
    val density: Float = 1f,
    val safeBounds: BoundsInfo? = null,
    val fontScale: Float = 1f,
    val viewportBounds: BoundsInfo? = null,
)

object DesignRuleEngine {
    private const val TargetDp = 48f

    fun evaluate(input: DesignCheckInput): DesignCheckResult {
        val viewport = input.viewportBounds ?: input.snapshot.root.bounds
        val allElements = input.snapshot.allElements().map { it.first }
        val elements = if (input.viewportBounds == null) allElements else allElements.filter { element ->
            element.isVisible && contains(viewport, element.bounds)
        }
        val violations = buildList {
            elements.filter { it.isClickable }.forEach { element ->
                val widthDp = element.bounds.width / input.density
                val heightDp = element.bounds.height / input.density
                if (widthDp < TargetDp || heightDp < TargetDp) add(violation(
                    "touch-target", element, ViolationSeverity.Warning,
                    "Interactive target is ${widthDp.toInt()} × ${heightDp.toInt()} dp; minimum is 48 × 48 dp.",
                    mapOf("widthDp" to widthDp.toString(), "heightDp" to heightDp.toString(), "minimumDp" to TargetDp.toString()),
                    "Increase the hit area to at least 48 × 48 dp.", DiagnosticConfidence.High,
                ))
                if (element.label.isNullOrBlank() && element.contentDescription.isNullOrBlank() && element.textContent.isNullOrBlank()) add(violation(
                    "semantic-label", element, ViolationSeverity.Error,
                    "Interactive element has no meaningful semantic label.", emptyMap(),
                    "Add visible text or a content description.", DiagnosticConfidence.High,
                ))
            }
            elements.filter { element -> element.isVisible && !contains(viewport, element.bounds) }.forEach { element -> add(violation(
                "outside-bounds", element, ViolationSeverity.Warning,
                "Visible element extends outside the preview viewport.",
                mapOf("elementBounds" to element.bounds.toString(), "viewport" to viewport.toString()),
                "Constrain or scroll the content within the preview viewport.", DiagnosticConfidence.High,
            )) }
            input.safeBounds?.let { safe ->
                elements.filter { it.isClickable && !contains(safe, it.bounds) }.forEach { element ->
                    add(violation(
                        "safe-area", element, ViolationSeverity.Warning,
                        "Interactive element extends into the unsafe device area.",
                        mapOf("elementBounds" to element.bounds.toString(), "safeBounds" to safe.toString()),
                        "Move important interactive content inside safe drawing insets.", DiagnosticConfidence.High,
                    ))
                }
            }
            elements.filter { it.layout?.clipped == true }.forEach { element -> add(violation(
                "text-overflow", element, ViolationSeverity.Warning,
                "Instrumented layout reports clipped content.", mapOf("clipped" to "true"),
                "Allow content to wrap, scroll, or grow vertically.", DiagnosticConfidence.High,
            )) }
            elements.forEach { element -> contrast(element)?.takeIf { it < contrastThreshold(element) }?.let { ratio -> add(violation(
                "contrast", element, ViolationSeverity.Error,
                "Foreground/background contrast is ${"%.2f".format(ratio)}:1.",
                mapOf("ratio" to ratio.toString(), "required" to contrastThreshold(element).toString()),
                "Increase color contrast to the WCAG threshold.", DiagnosticConfidence.High,
            )) } }
            if (input.fontScale >= 1.3f) {
                elements.filter { element ->
                    element.layout?.clipped == true || (element.isVisible && !contains(viewport, element.bounds))
                }.forEach { element ->
                    add(violation(
                        "large-font", element, ViolationSeverity.Warning,
                        "Content clips or leaves the viewport at ${input.fontScale}× font scale.",
                        mapOf("fontScale" to input.fontScale.toString(), "bounds" to element.bounds.toString()),
                        "Use flexible height, wrapping, or scrolling for large text.", DiagnosticConfidence.High,
                    ))
                }
                val candidates = elements.filter { it.isVisible && (it.role == "Text" || it.isClickable) }
                candidates.forEachIndexed { index, first ->
                    candidates.drop(index + 1).firstOrNull { second -> overlaps(first.bounds, second.bounds) }?.let { second ->
                        add(violation(
                            "large-font", first, ViolationSeverity.Warning,
                            "Content overlaps '${second.studioTag ?: second.id}' at ${input.fontScale}× font scale.",
                            mapOf("fontScale" to input.fontScale.toString(), "overlapWith" to second.id),
                            "Allow text and adjacent controls to reflow at large font scale.", DiagnosticConfidence.Medium,
                        ))
                    }
                }
            }
        }
        val evaluated = buildSet<String> {
            add("touch-target")
            add("semantic-label")
            add("outside-bounds")
            if (input.safeBounds != null) add("safe-area")
            if (elements.any { element -> element.layout?.clipped != null }) add("text-overflow")
            if (elements.any { element -> contrast(element) != null }) add("contrast")
        }
        val rules = listOf(
            status("touch-target", evaluated), status("semantic-label", evaluated), status("outside-bounds", evaluated),
            status("contrast", evaluated, "Foreground and effective background metadata are unavailable."),
            status("text-overflow", evaluated, "No instrumented clipping metadata is available."),
            RuleEvaluation("large-font", input.fontScale >= 1.3f, if (input.fontScale >= 1.3f) null else "Evaluate using font scale 1.3× or larger."),
            status("safe-area", evaluated, "Safe drawing insets are unavailable."),
        )
        return DesignCheckResult(violations, rules)
    }

    fun contrastRatio(foregroundArgb: Long, backgroundArgb: Long): Float {
        val a = luminance(foregroundArgb)
        val b = luminance(backgroundArgb)
        return ((max(a, b) + 0.05) / (min(a, b) + 0.05)).toFloat()
    }

    private fun status(id: String, evaluated: Set<String>, unavailable: String = "Unavailable") =
        RuleEvaluation(id, id in evaluated, if (id in evaluated) null else unavailable)

    private fun violation(rule: String, element: UIElement, severity: ViolationSeverity, message: String, evidence: Map<String, String>, recommendation: String, confidence: DiagnosticConfidence) =
        DesignViolation("$rule:${element.id}", rule, severity, element.id, element.studioTag, message, evidence, recommendation, confidence)

    private fun contains(outer: BoundsInfo, inner: BoundsInfo) = inner.left >= outer.left && inner.top >= outer.top && inner.right <= outer.right && inner.bottom <= outer.bottom
    private fun overlaps(a: BoundsInfo, b: BoundsInfo) = a.left < b.right && a.right > b.left && a.top < b.bottom && a.bottom > b.top
    private fun contrast(element: UIElement) = element.style?.foregroundArgb?.let { foreground -> element.style.backgroundArgb?.let { contrastRatio(foreground, it) } }
    private fun contrastThreshold(element: UIElement) = if ((element.style?.fontSizeSp ?: 0f) >= 18f) 3f else 4.5f
    private fun luminance(argb: Long): Double {
        fun channel(shift: Int): Double {
            val value = ((argb shr shift) and 0xFF).toDouble() / 255.0
            return if (value <= 0.04045) value / 12.92 else ((value + 0.055) / 1.055).pow(2.4)
        }
        return 0.2126 * channel(16) + 0.7152 * channel(8) + 0.0722 * channel(0)
    }
}
