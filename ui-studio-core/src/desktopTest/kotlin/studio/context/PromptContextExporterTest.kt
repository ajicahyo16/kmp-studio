package studio.context

import kotlin.test.Test
import kotlin.test.assertTrue
import studio.state.StudioEventLogger
import studio.error.StudioRuntimeError

class PromptContextExporterTest {
    @Test fun `renders bounded json and markdown`() {
        val events = StudioEventLogger().also { it.log("test", "created") }.events
        val context = PromptContextExporter.build("login", "empty", "pixel", "dark", 1.5f, null, null, events, goal = "fix login")
        assertTrue(PromptContextExporter.render(context, ContextFormat.Json).contains("fix login"))
        assertTrue(PromptContextExporter.render(context, ContextFormat.Markdown).contains("`login/empty`"))
    }

    @Test fun `includes runtime errors artifacts and matrix summary`() {
        val context = PromptContextExporter.build(
            "login", "error", "pixel", "light", 1f, null, null, emptyList(),
            errors = listOf(StudioRuntimeError(type = "PreviewCrash", exception = "IllegalStateException", message = "boom")),
            artifacts = ContextArtifacts(snapshotPath = "snapshot.json", screenshotPath = "screen.png"),
            matrix = ContextMatrixSummary(runId = "matrix-1", completedCells = 2, totalCells = 4),
        )
        val markdown = PromptContextExporter.render(context, ContextFormat.Markdown)
        assertTrue(markdown.contains("PreviewCrash/IllegalStateException: boom"))
        assertTrue(markdown.contains("snapshot.json"))
        assertTrue(markdown.contains("matrix-1"))
    }

    @Test fun `renders customizable markdown placeholders`() {
        val context = PromptContextExporter.build("profile", "loading", "pixel", "dark", 1.5f, null, null, emptyList())
        val rendered = PromptContextExporter.render(context, ContextFormat.Markdown, "Screen={screen}; State={state}; Device={device}")
        assertTrue(rendered == "Screen=profile; State=loading; Device=pixel")
    }
}
