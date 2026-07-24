package studio.control

import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption
import javax.swing.SwingUtilities
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.float
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import studio.context.ContextFormat
import studio.context.PromptContextExporter
import studio.devices.DeviceRegistry
import studio.inspection.InspectionSelection
import studio.matrix.MatrixCellDefinition
import studio.matrix.MatrixDefinition
import studio.matrix.StateMatrixController
import studio.registry.StudioRegistry
import studio.screenshot.ScreenshotController
import studio.semantic.SnapshotController
import studio.state.StudioEventLogger
import studio.state.StudioState
import studio.state.StudioStateHolder
import studio.context.ContextArtifacts
import studio.context.ContextMatrixSummary
import studio.error.StudioRuntimeError
import studio.matrix.MatrixCellStatus
import studio.matrix.MatrixArtifacts

class StudioControlBridge(
    private val registry: StudioRegistry,
    private val stateHolder: StudioStateHolder,
    private val events: StudioEventLogger,
    private val screenshots: ScreenshotController,
    private val snapshots: SnapshotController,
    private val errorsProvider: () -> List<StudioRuntimeError> = { emptyList() },
) {
    var successfulCommandObserver: ((String, JsonObject) -> Unit)? = null
    val matrix = StateMatrixController()

    fun execute(command: String, args: JsonObject): ControlResponse {
        val response = when (command) {
            "select-screen" -> required(args, "id") { id ->
                if (registry.findById(id) == null) notFound("screen", id)
                else success(command) { stateHolder.selectScreen(id) }
            }
            "select-state" -> required(args, "id") { id ->
                val screen = registry.findById(stateHolder.state.selectedScreenId)
                if (screen?.previewStates?.none { it.id == id } != false) notFound("state", id)
                else success(command) { stateHolder.selectPreviewState(id) }
            }
            "set-device" -> required(args, "device") { id ->
                if (DeviceRegistry.findById(id) == null) notFound("device", id)
                else success(command) { stateHolder.selectDevice(id) }
            }
            "set-theme" -> required(args, "theme") { theme ->
                when (theme.lowercase()) {
                    "light" -> success(command) { stateHolder.setDarkTheme(false) }
                    "dark" -> success(command) { stateHolder.setDarkTheme(true) }
                    else -> error(400, "invalid_theme", "Theme must be 'light' or 'dark'")
                }
            }
            "screenshot" -> captureScreenshot(args)
            "compare" -> captureScreenshot(args)
            "approve-baseline" -> approveBaseline()
            "get-snapshot" -> captureSnapshot(args)
            "get-events" -> ControlResponse(body = ok { put("events", eventsJson()) })
            "select-element" -> required(args, "id") { id ->
                when (val selection = onUiThread { snapshots.selectElement(id) }) {
                    is InspectionSelection.Selected -> inspectionResponse()
                    is InspectionSelection.Missing -> error(404, "element_not_found", "No element matches '${selection.identity}'")
                    is InspectionSelection.Ambiguous -> error(409, "element_ambiguous", "Multiple elements match '${selection.identity}': ${selection.matches.joinToString()}")
                }
            }
            "clear-element-selection" -> success(command) { snapshots.clearElementSelection() }
            "get-selected-element", "get-inspection-snapshot" -> inspectionResponse()
            "run-design-checks" -> designChecksResponse()
            "get-ai-context" -> contextResponse(args)
            "export-ai-context" -> required(args, "output") { output -> exportContext(args, output) }
            "start-matrix-run" -> startMatrix(args)
            "get-matrix-run" -> matrixResponse()
            "cancel-matrix-run" -> success(command) { matrix.cancel() }
            "apply-matrix-cell" -> applyMatrixCell(args)
            "export-matrix" -> required(args, "output") { output -> exportMatrix(output) }
            "tap" -> required(args, "tag") { tag -> semanticAction(command) { snapshots.tap(tag) } }
            "enter-text" -> required(args, "tag") { tag ->
                required(args, "text") { text -> semanticAction(command) { snapshots.enterText(tag, text) } }
            }
            "back" -> {
                val progress = args["progress"]?.jsonPrimitive?.floatOrNull ?: 1f
                if (progress !in 0f..1f) error(400, "invalid_progress", "Back progress must be between 0 and 1")
                else success(command) {
                    stateHolder.triggerScenarioAction(if (progress >= 1f) "POP" else "BACK_PROGRESS:$progress")
                }
            }
            else -> error(404, "unknown_command", "Unknown command '$command'")
        }
        if (response.status in 200..299) successfulCommandObserver?.invoke(command, args)
        return response
    }

    fun stateJson(): JsonObject = onUiThread {
        val state = stateHolder.state
        buildJsonObject {
            put("screen", state.selectedScreenId)
            put("previewState", state.selectedPreviewStateId)
            put("device", state.selectedDeviceId)
            put("theme", if (state.darkTheme) "dark" else "light")
            put("materialYou", state.materialYouEnabled)
        }
    }

    fun catalogJson(): JsonObject = onUiThread {
        buildJsonObject {
            put("screens", buildJsonArray {
                registry.previews.forEach { preview ->
                    add(buildJsonObject {
                        put("id", preview.id)
                        put("name", preview.name)
                        put("category", preview.category)
                        put("kind", preview.kind.name.lowercase())
                        put("states", buildJsonArray {
                            preview.previewStates.forEach { state ->
                                add(buildJsonObject {
                                    put("id", state.id)
                                    put("name", state.name)
                                    state.description?.let { put("description", it) }
                                })
                            }
                        })
                    })
                }
            })
            put("devices", buildJsonArray {
                DeviceRegistry.devices.forEach { device ->
                    add(buildJsonObject {
                        put("id", device.id)
                        put("name", device.name)
                        put("manufacturer", device.manufacturer)
                        put("platform", device.platform.name)
                        put("category", device.category.name)
                    })
                }
            })
            put("themes", kotlinx.serialization.json.JsonArray(listOf(
                kotlinx.serialization.json.JsonPrimitive("light"),
                kotlinx.serialization.json.JsonPrimitive("dark")
            )))
        }
    }

    fun eventsJson(): JsonArray = onUiThread {
        buildJsonArray {
            events.events.forEach { event ->
                add(buildJsonObject {
                    put("timestamp", event.timestamp)
                    put("source", event.source)
                    put("action", event.action)
                })
            }
        }
    }

    fun snapshot(): ControlResponse {
        val value = onUiThread { snapshots.getLatestSnapshotJson() }
            ?: return error(409, "snapshot_unavailable", "No semantic snapshot has been captured")
        return ControlResponse(body = buildJsonObject { put("ok", true); put("data", kotlinx.serialization.json.Json.parseToJsonElement(value)) })
    }

    fun inspectionResponse(): ControlResponse {
        val value = onUiThread { snapshots.inspectionSnapshot() }
            ?: return error(409, "inspection_unavailable", "No semantic snapshot has been captured")
        return ControlResponse(body = buildJsonObject { put("ok", true); put("data", Json.parseToJsonElement(Json.encodeToString(value))) })
    }

    fun designChecksResponse(): ControlResponse {
        val value = onUiThread { snapshots.runDesignChecks() ?: snapshots.latestDesignChecks }
            ?: return error(409, "violations_unavailable", "No semantic snapshot has been captured")
        return ControlResponse(body = buildJsonObject { put("ok", true); put("data", Json.parseToJsonElement(Json.encodeToString(value))) })
    }

    fun contextResponse(args: JsonObject = JsonObject(emptyMap())): ControlResponse {
        val context = onUiThread {
            val state = stateHolder.state
            PromptContextExporter.build(
                screen = state.selectedScreenId,
                previewState = state.selectedPreviewStateId,
                device = state.selectedDeviceId,
                theme = if (state.darkTheme) "dark" else "light",
                fontScale = state.fontScale,
                inspection = snapshots.inspectionSnapshot(),
                diagnostics = snapshots.latestDesignChecks ?: snapshots.runDesignChecks(),
                events = events.events,
                errors = errorsProvider(),
                artifacts = ContextArtifacts(
                    snapshotPath = snapshots.latestExportPath,
                    screenshotPath = screenshots.result?.currentPath,
                    baselinePath = screenshots.result?.baselinePath,
                    differencePath = screenshots.result?.differencePath,
                ),
                matrix = ContextMatrixSummary(
                    runId = matrix.runId,
                    running = matrix.running,
                    completedCells = matrix.completedCells,
                    totalCells = matrix.totalCells,
                    warningCells = matrix.result?.cells?.count { it.status == MatrixCellStatus.Warning } ?: 0,
                    errorCells = matrix.result?.cells?.count { it.status == MatrixCellStatus.Error || it.status == MatrixCellStatus.ExecutionError } ?: 0,
                    cancelled = matrix.result?.cancelled ?: false,
                ),
                goal = args["goal"]?.jsonPrimitive?.contentOrNull,
                maxItems = args["maxItems"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 20,
            )
        }
        val format = if (args["format"]?.jsonPrimitive?.contentOrNull.equals("markdown", true)) ContextFormat.Markdown else ContextFormat.Json
        return ControlResponse(body = ok {
            put("format", format.name.lowercase())
            put("content", PromptContextExporter.render(context, format, args["template"]?.jsonPrimitive?.contentOrNull))
        })
    }

    private fun exportContext(args: JsonObject, output: String): ControlResponse {
        val response = contextResponse(args)
        val content = response.body["data"]?.let { (it as? JsonObject)?.get("content")?.jsonPrimitive?.contentOrNull }
            ?: return response
        val path = Path.of(output).toAbsolutePath().normalize()
        path.parent?.let(Files::createDirectories)
        Files.writeString(path, content)
        return ControlResponse(body = ok { put("output", path.toString()); put("bytes", content.length) })
    }

    private fun startMatrix(args: JsonObject): ControlResponse {
        val state = onUiThread { stateHolder.state }
        val definition = runCatching { matrixDefinition(args, state) }
            .getOrElse { return error(400, "invalid_matrix", it.message ?: "Invalid matrix definition") }
        val original = state
        val id = runCatching {
            matrix.start(
                definition = definition,
                apply = { cell -> onUiThread { applyMatrixCell(cell) } },
                runChecks = {
                    val before = onUiThread { snapshots.latestSnapshot?.timestamp ?: -1L }
                    onUiThread(snapshots::requestCapture)
                    if (!await(5_000) { onUiThread { (snapshots.latestSnapshot?.timestamp ?: -1L) > before } }) null
                    else onUiThread(snapshots::runDesignChecks)
                },
                captureArtifacts = {
                    val before = onUiThread { screenshots.completionCounter }
                    onUiThread(screenshots::requestCapture)
                    if (!await(15_000) { onUiThread { screenshots.completionCounter > before } }) {
                        error("Screenshot timed out")
                    }
                    val capture = onUiThread { screenshots.result }
                    MatrixArtifacts(
                        snapshotPath = onUiThread { snapshots.latestExportPath },
                        screenshotPath = capture?.currentPath,
                        differencePath = capture?.differencePath,
                    )
                },
                restore = { onUiThread { restoreState(original) } },
                perCellTimeoutMs = args["perCellTimeoutMs"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 30_000,
                totalTimeoutMs = args["totalTimeoutMs"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 10 * 60_000,
            )
        }.getOrElse { return error(409, "matrix_unavailable", it.message ?: "Matrix could not start") }
        return ControlResponse(body = ok { put("runId", id); put("totalCells", definition.cells().size) })
    }

    fun matrixResponse(): ControlResponse {
        val result = matrix.result
        return ControlResponse(body = ok {
            put("running", matrix.running)
            put("completedCells", matrix.completedCells)
            put("totalCells", matrix.totalCells)
            matrix.runId?.let { put("runId", it) }
            matrix.failure?.let { put("failure", it) }
            result?.let { put("result", Json.parseToJsonElement(Json.encodeToString(it))) }
        })
    }

    private fun applyMatrixCell(args: JsonObject): ControlResponse = runCatching {
        val state = onUiThread { stateHolder.state }
        applyMatrixCell(MatrixCellDefinition(
            state = args["state"]?.jsonPrimitive?.contentOrNull ?: state.selectedPreviewStateId,
            device = args["device"]?.jsonPrimitive?.contentOrNull ?: state.selectedDeviceId,
            theme = args["theme"]?.jsonPrimitive?.contentOrNull ?: if (state.darkTheme) "dark" else "light",
            fontScale = args["fontScale"]?.jsonPrimitive?.floatOrNull ?: state.fontScale,
        ))
        ControlResponse(body = ok(stateJson()))
    }.getOrElse { error(400, "invalid_matrix_cell", it.message ?: "Invalid matrix cell") }

    private fun applyMatrixCell(cell: MatrixCellDefinition) {
        val screen = registry.findById(stateHolder.state.selectedScreenId) ?: error("Current screen is missing")
        require(screen.previewStates.any { it.id == cell.state }) { "Unknown state '${cell.state}'" }
        require(DeviceRegistry.findById(cell.device) != null) { "Unknown device '${cell.device}'" }
        require(cell.theme in setOf("light", "dark")) { "Theme must be light or dark" }
        stateHolder.selectPreviewState(cell.state)
        stateHolder.selectDevice(cell.device)
        stateHolder.setDarkTheme(cell.theme == "dark")
        stateHolder.setFontScale(cell.fontScale)
    }

    private fun exportMatrix(output: String): ControlResponse = runCatching {
        val path = matrix.export(Path.of(output).toAbsolutePath().normalize().toFile())
        ControlResponse(body = ok { put("output", path.toString()) })
    }.getOrElse { error(409, "matrix_export_failed", it.message ?: "No matrix result is available") }

    private fun matrixDefinition(args: JsonObject, state: StudioState): MatrixDefinition {
        fun strings(name: String, default: List<String>) = args[name]?.jsonArray?.map { it.jsonPrimitive.content } ?: default
        fun scales() = args["fontScales"]?.jsonArray?.map { it.jsonPrimitive.float } ?: listOf(state.fontScale)
        val definition = MatrixDefinition(
            screen = state.selectedScreenId,
            states = strings("states", listOf(state.selectedPreviewStateId)),
            devices = strings("devices", listOf(state.selectedDeviceId)),
            themes = strings("themes", listOf(if (state.darkTheme) "dark" else "light")),
            fontScales = scales(),
        )
        val screen = registry.findById(definition.screen) ?: error("Unknown screen '${definition.screen}'")
        require(definition.states.isNotEmpty() && definition.devices.isNotEmpty() && definition.themes.isNotEmpty() && definition.fontScales.isNotEmpty()) {
            "Every matrix dimension must contain at least one value"
        }
        require(definition.states.all { candidate -> screen.previewStates.any { it.id == candidate } }) { "Matrix contains an unknown preview state" }
        require(definition.devices.all { DeviceRegistry.findById(it) != null }) { "Matrix contains an unknown device" }
        require(definition.themes.all { it in setOf("light", "dark") }) { "Matrix themes must be light or dark" }
        require(definition.fontScales.all { it in 0.75f..2f }) { "Matrix font scales must be between 0.75 and 2.0" }
        require(definition.cells().size <= 256) { "Matrix is limited to 256 cells" }
        return definition
    }

    private fun restoreState(original: StudioState) {
        stateHolder.restore(original)
    }

    private fun success(command: String, mutation: () -> Unit): ControlResponse {
        onUiThread {
            mutation()
            events.log("Control API", command)
        }
        return ControlResponse(body = ok(stateJson()))
    }

    private fun semanticAction(command: String, action: () -> Result<Unit>): ControlResponse {
        if (!onUiThread(snapshots::hasSemanticsOwner)) {
            return error(409, "semantics_unavailable", "Preview semantics are not attached yet")
        }
        val result = onUiThread(action)
        return result.fold(
            onSuccess = { success(command) {} },
            onFailure = { error(404, "interaction_failed", it.message ?: "Interaction failed") },
        )
    }

    private fun captureScreenshot(args: JsonObject): ControlResponse {
        val timeout = timeoutMs(args)
        val before = onUiThread { screenshots.completionCounter }
        onUiThread(screenshots::requestCapture)
        if (!await(timeout) { onUiThread { screenshots.completionCounter > before } }) {
            return error(504, "screenshot_timeout", "Screenshot did not complete within ${timeout}ms")
        }
        onUiThread { screenshots.error }?.let { return error(500, "screenshot_failed", it) }
        val result = onUiThread { screenshots.result } ?: return error(500, "screenshot_failed", "No result produced")
        val requestedOutput = args["output"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank)
        val output = requestedOutput?.let {
            val target = Path.of(it).toAbsolutePath().normalize()
            target.parent?.let(Files::createDirectories)
            Files.copy(Path.of(result.currentPath), target, StandardCopyOption.REPLACE_EXISTING)
            target.toString()
        } ?: result.currentPath
        onUiThread { events.log("Control API", "screenshot") }
        return ControlResponse(body = ok {
            put("output", output)
            put("baseline", result.baselinePath ?: "")
            put("difference", result.differencePath ?: "")
            put("message", result.message)
            result.comparison?.let { comparison ->
                put("changedPixels", comparison.changedPixels)
                put("totalPixels", comparison.totalPixels)
                put("differencePercent", comparison.differencePercent)
                put("sizeMatches", comparison.sizeMatches)
                comparison.changedBounds?.let { bounds ->
                    put("changedBounds", buildJsonObject {
                        put("left", bounds.left); put("top", bounds.top)
                        put("right", bounds.right); put("bottom", bounds.bottom)
                    })
                }
                comparison.layoutShift?.let { shift ->
                    put("layoutShift", buildJsonObject {
                        put("horizontalPx", shift.horizontalPx)
                        put("verticalPx", shift.verticalPx)
                        put("confidence", shift.confidence)
                        put("alignedDifferencePercent", shift.alignedDifferencePercent)
                    })
                }
            }
        })
    }

    private fun approveBaseline(): ControlResponse {
        onUiThread(screenshots::approveBaseline)
        val error = onUiThread { screenshots.error }
        if (error != null) return error(409, "baseline_failed", error)
        val result = onUiThread { screenshots.result }
            ?: return error(409, "baseline_failed", "Capture a screenshot before approving a baseline")
        onUiThread { events.log("Control API", "approve-baseline") }
        return ControlResponse(body = ok {
            put("current", result.currentPath)
            put("baseline", result.baselinePath ?: "")
            put("message", result.message)
        })
    }

    private fun captureSnapshot(args: JsonObject): ControlResponse {
        val timeout = timeoutMs(args)
        val before = onUiThread { snapshots.latestSnapshot?.timestamp ?: -1L }
        onUiThread(snapshots::requestCapture)
        if (!await(timeout) { onUiThread { (snapshots.latestSnapshot?.timestamp ?: -1L) > before } }) {
            return error(504, "snapshot_timeout", "Snapshot did not complete within ${timeout}ms")
        }
        return snapshot()
    }

    private fun timeoutMs(args: JsonObject): Long =
        (args["timeoutMs"]?.jsonPrimitive?.contentOrNull?.toLongOrNull() ?: 5_000L).coerceIn(100L, 30_000L)

    private fun await(timeoutMs: Long, complete: () -> Boolean): Boolean {
        val deadline = System.nanoTime() + timeoutMs * 1_000_000
        while (System.nanoTime() < deadline) {
            if (complete()) return true
            Thread.sleep(20)
        }
        return complete()
    }

    private fun required(args: JsonObject, name: String, block: (String) -> ControlResponse): ControlResponse {
        val value = args[name]?.jsonPrimitive?.contentOrNull
            ?: return error(400, "missing_argument", "Argument '$name' is required")
        return block(value)
    }

    private fun notFound(type: String, id: String) = error(404, "${type}_not_found", "Unknown $type '$id'")

    private fun <T> onUiThread(block: () -> T): T {
        if (SwingUtilities.isEventDispatchThread()) return block()
        var result: Result<T>? = null
        SwingUtilities.invokeAndWait { result = runCatching(block) }
        return result!!.getOrThrow()
    }
}
