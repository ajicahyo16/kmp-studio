package studio.mcp

import io.modelcontextprotocol.kotlin.sdk.*
import io.modelcontextprotocol.kotlin.sdk.server.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.runBlocking
import kotlinx.io.asSink
import kotlinx.io.asSource
import kotlinx.io.buffered
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

fun main(args: Array<String>): Unit = runBlocking {
    val client = StudioApiClient(System.getenv("STUDIO_URL") ?: "http://127.0.0.1:57321")
    val server = createStudioMcpServer(client)
    server.connect(StdioServerTransport(System.`in`.asSource().buffered(), System.out.asSink().buffered()))
    val done = Job()
    server.onClose { done.complete() }
    done.join()
}

internal fun createStudioMcpServer(client: StudioApiClient): Server = Server(
    serverInfo = Implementation(name = "kmp-ui-studio", version = "1.0.0"),
    options = ServerOptions(capabilities = ServerCapabilities(
        prompts = ServerCapabilities.Prompts(listChanged = false),
        resources = ServerCapabilities.Resources(subscribe = false, listChanged = false),
        tools = ServerCapabilities.Tools(listChanged = false),
    )),
).also { server ->
    registerTools(server, client)
    registerResources(server, client)
    registerPrompts(server, client)
}

private fun field(description: String, type: String = "string") = buildJsonObject {
    put("type", type)
    put("description", description)
}

private fun input(vararg fields: Pair<String, JsonObject>) = Tool.Input(
    properties = buildJsonObject { fields.forEach { (name, schema) -> put(name, schema) } },
    required = listOf("action"),
)

private fun registerTools(server: Server, client: StudioApiClient) {
    server.addTool(
        name = "studio_control",
        description = "Select Studio configuration and navigation.",
        inputSchema = input(
            "action" to field("select_screen, select_state, set_device, set_theme, back, get_state"),
            "screen" to field("Screen ID"), "state" to field("State ID"),
            "device" to field("Device ID"), "theme" to field("light or dark"),
            "progress" to field("Back progress", "number"),
        ),
    ) { request ->
        val a = request.arguments
        val action = a["action"]?.jsonPrimitive?.content ?: return@addTool failure("Missing action")
        respond {
            when (action) {
                "get_state" -> client.getState()
                "select_screen" -> command(client, "select-screen", "id", a, "screen")
                "select_state" -> command(client, "select-state", "id", a, "state")
                "set_device" -> command(client, "set-device", "device", a, "device")
                "set_theme" -> command(client, "set-theme", "theme", a, "theme")
                "back" -> client.executeCommand("back", buildJsonObject { put("progress", a["progress"]?.jsonPrimitive?.floatOrNull ?: 1f) })
                else -> throw IllegalArgumentException("Unknown action '$action'")
            }
        }
    }

    server.addTool(
        name = "studio_interact",
        description = "Tap or enter text by stable Studio tag.",
        inputSchema = input("action" to field("tap or enter_text"), "tag" to field("Studio tag"), "text" to field("Input text")),
    ) { request ->
        val a = request.arguments
        val action = a["action"]?.jsonPrimitive?.content ?: return@addTool failure("Missing action")
        val tag = a["tag"]?.jsonPrimitive?.content ?: return@addTool failure("Missing tag")
        respond {
            when (action) {
                "tap" -> client.executeCommand("tap", buildJsonObject { put("tag", tag) })
                "enter_text" -> client.executeCommand("enter-text", buildJsonObject {
                    put("tag", tag)
                    put("text", a["text"]?.jsonPrimitive?.content ?: error("Missing text"))
                })
                else -> throw IllegalArgumentException("Unknown action '$action'")
            }
        }
    }

    server.addTool(
        name = "studio_inspect",
        description = "Inspect semantic UI, diagnostics, AI context, and matrix runs.",
        inputSchema = input(
            "action" to field("get_snapshot, screenshot, get_events, get_errors, select_element, clear_selection, get_selected_element, run_design_checks, get_ai_context, start_matrix_run, get_matrix_run, cancel_matrix_run, apply_matrix_cell, export_matrix"),
            "id" to field("Element ID/tag or matrix export path"), "output" to field("Screenshot output path"),
            "state" to field("State ID"), "device" to field("Device ID"), "theme" to field("Theme"),
            "fontScale" to field("Font scale", "number"), "states" to field("JSON array of states"),
            "devices" to field("JSON array of devices"), "themes" to field("JSON array of themes"),
            "fontScales" to field("JSON array of font scales"), "timeoutMs" to field("Timeout", "integer"),
        ),
    ) { request ->
        val a = request.arguments
        val action = a["action"]?.jsonPrimitive?.content ?: return@addTool failure("Missing action")
        respond {
            when (action) {
                "get_snapshot" -> client.executeCommand("get-snapshot", buildJsonObject { a["timeoutMs"]?.let { put("timeoutMs", it) } })
                "screenshot" -> client.executeCommand("screenshot", buildJsonObject { a["output"]?.let { put("output", it) }; a["timeoutMs"]?.let { put("timeoutMs", it) } })
                "get_events" -> client.getEvents()
                "get_errors" -> client.getErrors()
                "select_element" -> command(client, "select-element", "id", a, "id")
                "clear_selection" -> client.executeCommand("clear-element-selection")
                "get_selected_element", "get_inspection_snapshot" -> client.getInspection()
                "run_design_checks" -> client.executeCommand("run-design-checks")
                "get_ai_context" -> client.getContext()
                "start_matrix_run" -> client.executeCommand("start-matrix-run", matrixArgs(a))
                "get_matrix_run" -> client.executeCommand("get-matrix-run")
                "cancel_matrix_run" -> client.executeCommand("cancel-matrix-run")
                "apply_matrix_cell" -> client.executeCommand("apply-matrix-cell", buildJsonObject {
                    listOf("state", "device", "theme", "fontScale").forEach { key -> a[key]?.let { put(key, it) } }
                })
                "export_matrix" -> command(client, "export-matrix", "output", a, "id")
                else -> throw IllegalArgumentException("Unknown action '$action'")
            }
        }
    }

    server.addTool(
        name = "studio_scenario",
        description = "List, run, and record interaction scenarios.",
        inputSchema = input("action" to field("list, run, start_recording, stop_recording"), "id" to field("Scenario ID"), "name" to field("Scenario name")),
    ) { request ->
        val a = request.arguments
        val action = a["action"]?.jsonPrimitive?.content ?: return@addTool failure("Missing action")
        respond {
            when (action) {
                "list" -> client.executeCommand("list-scenarios")
                "run" -> command(client, "run-scenario", "id", a, "id")
                "start_recording" -> command(client, "start-recording", "id", a, "id")
                "stop_recording" -> client.executeCommand("stop-recording")
                else -> throw IllegalArgumentException("Unknown action '$action'")
            }
        }
    }

    server.addTool(
        name = "studio_compare",
        description = "Capture and compare visual regression screenshots.",
        inputSchema = input("action" to field("capture, approve_baseline, compare"), "output" to field("Output path")),
    ) { request ->
        val a = request.arguments
        val action = a["action"]?.jsonPrimitive?.content ?: return@addTool failure("Missing action")
        respond {
            when (action) {
                "capture" -> client.executeCommand("screenshot", buildJsonObject { a["output"]?.let { put("output", it) } })
                "approve_baseline" -> client.executeCommand("approve-baseline")
                "compare" -> client.executeCommand("compare", buildJsonObject { a["output"]?.let { put("output", it) } })
                else -> throw IllegalArgumentException("Unknown action '$action'")
            }
        }
    }
}

private fun command(client: StudioApiClient, command: String, target: String, args: JsonObject, source: String) =
    client.executeCommand(command, buildJsonObject { put(target, args[source]?.jsonPrimitive?.content ?: error("Missing $source")) })

private fun matrixArgs(args: JsonObject) = buildJsonObject {
    listOf("states", "devices", "themes", "fontScales").forEach { name ->
        args[name]?.jsonPrimitive?.contentOrNull?.let { Json.parseToJsonElement(it) }.let { value -> if (value != null) put(name, value) }
    }
}

private fun respond(block: () -> Any): CallToolResult = try {
    CallToolResult(content = listOf(TextContent(block().toString())))
} catch (error: Throwable) {
    failure(error)
}

private fun failure(message: String) = failure(IllegalArgumentException(message))

private fun failure(error: Throwable) = CallToolResult(content = listOf(TextContent(buildJsonObject {
    put("ok", false)
    put("error", buildJsonObject {
        when (error) {
            is StudioErrorResponse -> { put("code", error.code); put("status", error.statusCode) }
            is StudioHttpException -> { put("code", "studio_http_error"); put("status", error.statusCode) }
            is StudioTimeoutException -> put("code", "studio_timeout")
            is StudioConnectionException -> put("code", "studio_unavailable")
            else -> put("code", "mcp_operation_failed")
        }
        put("message", error.message ?: "Studio operation failed")
    })
}.toString())), isError = true)

private fun registerResources(server: Server, client: StudioApiClient) {
    val resources = listOf(
        Triple("studio://state/current", "Current Studio State") { client.getState() },
        Triple("studio://catalog", "Studio Catalog") { client.getCatalog() },
        Triple("studio://errors", "Runtime Errors") { client.getErrors() },
        Triple("studio://events", "Interaction Events") { client.getEvents() },
        Triple("studio://snapshot/latest", "Latest Semantic Snapshot") { client.getSnapshot() },
        Triple("studio://inspection/selected", "Selected Element") { client.getInspection() },
        Triple("studio://diagnostics/violations", "Design Diagnostics") { client.getViolations() },
        Triple("studio://context/current", "AI Context") { client.getContext() },
        Triple("studio://matrix/current", "State Matrix") { client.getMatrix() },
    )
    resources.forEach { (uri, name, fetch) ->
        server.addResource(uri = uri, name = name, description = name, mimeType = "application/json") { _ ->
            ReadResourceResult(contents = listOf(TextResourceContents(text = fetch().toString(), uri = uri, mimeType = "application/json")))
        }
    }
}

private fun registerPrompts(server: Server, client: StudioApiClient) {
    server.addPrompt(
        name = "studio_ui_inspection_guide",
        description = "Inspect Studio UI",
        arguments = listOf(PromptArgument(name = "goal", description = "Goal", required = false)),
    ) { request ->
        val goal = request.arguments?.get("goal") ?: "inspect the UI"
        GetPromptResult(description = "Studio inspection guide", messages = listOf(PromptMessage(Role.user, TextContent("Read studio://catalog, select a configuration, call studio_inspect(get_snapshot), run design checks, then inspect errors. Goal: $goal"))))
    }
    server.addPrompt(
        name = "studio_interaction_patterns",
        description = "Reliable Studio interaction workflow",
        arguments = emptyList(),
    ) {
        GetPromptResult(description = "Interaction patterns", messages = listOf(PromptMessage(Role.user, TextContent("Capture snapshot, use Studio tags for interactions, then review events, diagnostics, and screenshots."))))
    }
}
