package studio.context

import java.io.File
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import studio.diagnostics.DesignCheckResult
import studio.inspection.InspectionSnapshot
import studio.state.StudioLoggedEvent
import studio.error.StudioRuntimeError

@Serializable
data class ContextArtifacts(
    val snapshotPath: String? = null,
    val screenshotPath: String? = null,
    val baselinePath: String? = null,
    val differencePath: String? = null,
)

@Serializable
data class ContextMatrixSummary(
    val runId: String? = null,
    val running: Boolean = false,
    val completedCells: Int = 0,
    val totalCells: Int = 0,
    val warningCells: Int = 0,
    val errorCells: Int = 0,
    val cancelled: Boolean = false,
)

@Serializable
enum class ContextFormat { Json, Markdown }

@Serializable
data class PromptContext(
    val version: Int = 1,
    val screen: String,
    val previewState: String,
    val device: String,
    val theme: String,
    val fontScale: Float,
    val inspection: InspectionSnapshot? = null,
    val diagnostics: DesignCheckResult? = null,
    val events: List<PromptEvent> = emptyList(),
    val errors: List<StudioRuntimeError> = emptyList(),
    val artifacts: ContextArtifacts = ContextArtifacts(),
    val matrix: ContextMatrixSummary? = null,
    val userGoal: String? = null,
)

@Serializable
data class PromptEvent(val timestamp: Long, val source: String, val action: String)

object PromptContextExporter {
    private val json = Json { prettyPrint = true; encodeDefaults = true }

    fun build(
        screen: String,
        previewState: String,
        device: String,
        theme: String,
        fontScale: Float,
        inspection: InspectionSnapshot?,
        diagnostics: DesignCheckResult?,
        events: List<StudioLoggedEvent>,
        errors: List<StudioRuntimeError> = emptyList(),
        artifacts: ContextArtifacts = ContextArtifacts(),
        matrix: ContextMatrixSummary? = null,
        goal: String? = null,
        maxItems: Int = 20,
    ) = PromptContext(
        screen = screen,
        previewState = previewState,
        device = device,
        theme = theme,
        fontScale = fontScale,
        inspection = inspection,
        diagnostics = diagnostics,
        events = events.take(maxItems.coerceIn(0, 100)).map { PromptEvent(it.timestamp, it.source, it.action) },
        errors = errors.take(maxItems.coerceIn(0, 100)),
        artifacts = artifacts,
        matrix = matrix,
        userGoal = goal,
    )

    fun render(context: PromptContext, format: ContextFormat, template: String? = null): String = when (format) {
        ContextFormat.Json -> json.encodeToString(context)
        ContextFormat.Markdown -> template?.takeIf { it.isNotBlank() }?.let { renderTemplate(context, it) } ?: buildString {
            appendLine("# KMP UI Studio context")
            context.userGoal?.let { appendLine("Goal: $it") }
            appendLine("Configuration: `${context.screen}/${context.previewState}` · `${context.device}` · ${context.theme} · ${context.fontScale}× font")
            context.inspection?.selected?.let { appendLine("Selected: `${it.studioTag ?: it.id}` (${it.role})") } ?: appendLine("Selected: Unavailable")
            appendLine("Diagnostics: ${context.diagnostics?.violations?.size ?: 0} violation(s)")
            context.diagnostics?.violations?.forEach { appendLine("- ${it.severity} · ${it.ruleId}: ${it.message}") }
            if (context.events.isNotEmpty()) {
                appendLine("## Recent events")
                context.events.forEach { appendLine("- ${it.source}: ${it.action}") }
            }
            if (context.errors.isNotEmpty()) {
                appendLine("## Runtime errors")
                context.errors.forEach { appendLine("- ${it.type}/${it.exception}: ${it.message}") }
            }
            appendLine("## Artifacts")
            appendLine("- Snapshot: ${context.artifacts.snapshotPath ?: "Unavailable"}")
            appendLine("- Screenshot: ${context.artifacts.screenshotPath ?: "Unavailable"}")
            appendLine("- Baseline: ${context.artifacts.baselinePath ?: "Unavailable"}")
            appendLine("- Difference: ${context.artifacts.differencePath ?: "Unavailable"}")
            context.matrix?.let {
                appendLine("## Matrix")
                appendLine("- Run `${it.runId ?: "Unavailable"}` · ${it.completedCells}/${it.totalCells} · ${it.warningCells} warning · ${it.errorCells} error · cancelled=${it.cancelled}")
            }
        }.take(64 * 1024)
    }

    private fun renderTemplate(context: PromptContext, template: String): String {
        val selected = context.inspection?.selected?.let { it.studioTag ?: it.id } ?: "Unavailable"
        val diagnostics = context.diagnostics?.violations?.joinToString("\n") { "- ${it.severity} · ${it.ruleId}: ${it.message}" } ?: "None"
        val events = context.events.joinToString("\n") { "- ${it.source}: ${it.action}" }.ifBlank { "None" }
        val errors = context.errors.joinToString("\n") { "- ${it.type}/${it.exception}: ${it.message}" }.ifBlank { "None" }
        val artifacts = listOfNotNull(context.artifacts.snapshotPath, context.artifacts.screenshotPath, context.artifacts.differencePath).joinToString("\n").ifBlank { "Unavailable" }
        val matrix = context.matrix?.let { "${it.completedCells}/${it.totalCells}, warnings=${it.warningCells}, errors=${it.errorCells}" } ?: "Unavailable"
        return mapOf(
            "{screen}" to context.screen, "{state}" to context.previewState, "{device}" to context.device,
            "{theme}" to context.theme, "{fontScale}" to context.fontScale.toString(), "{selected}" to selected,
            "{diagnostics}" to diagnostics, "{events}" to events, "{errors}" to errors,
            "{artifacts}" to artifacts, "{matrix}" to matrix, "{goal}" to (context.userGoal ?: ""),
        ).entries.fold(template) { value, (placeholder, replacement) -> value.replace(placeholder, replacement) }.take(64 * 1024)
    }

    fun export(context: PromptContext, format: ContextFormat, output: File, template: String? = null): File {
        output.parentFile?.mkdirs()
        output.writeText(render(context, format, template))
        return output
    }
}
