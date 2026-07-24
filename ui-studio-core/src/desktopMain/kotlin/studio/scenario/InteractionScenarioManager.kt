package studio.scenario

import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import studio.control.ControlResponse
import studio.control.StudioControlBridge
import studio.control.error
import studio.control.ok
import studio.state.StudioEventLogger

class InteractionScenarioManager(
    private val bridge: StudioControlBridge,
    private val events: StudioEventLogger,
    private val repository: ScenarioRepository = ScenarioRepository(),
    private val recorder: InteractionScenarioRecorder = InteractionScenarioRecorder(),
) {
    private val executor = InteractionScenarioExecutor(bridge::execute, bridge::stateJson)

    init {
        bridge.successfulCommandObserver = recorder::record
    }

    fun handle(command: String, args: JsonObject): ControlResponse? = when (command) {
        "list-scenarios" -> ControlResponse(body = ok {
            put("scenarios", buildJsonArray {
                repository.list().forEach { scenario -> add(buildJsonObject {
                    put("id", scenario.id); put("name", scenario.name); put("steps", scenario.steps.size)
                }) }
            })
        })
        "run-scenario" -> required(args, "id") { id ->
            runCatching {
                events.log("Interaction Scenario", "Starting $id")
                val report = runBlocking { executor.run(repository.load(id)) }
                events.log("Interaction Scenario", "${if (report.success) "Completed" else "Failed"} $id")
                ControlResponse(status = if (report.success) 200 else 409, body = reportJson(report))
            }.getOrElse { error(404, "scenario_failed", it.message ?: "Scenario failed") }
        }
        "start-recording" -> required(args, "id") { id ->
            recorder.start(id, args["name"]?.jsonPrimitive?.contentOrNull ?: id)
            ControlResponse(body = ok { put("recording", id) })
        }
        "stop-recording" -> runCatching {
            val scenario = recorder.stop()
            val path = repository.save(scenario)
            ControlResponse(body = ok { put("id", scenario.id); put("steps", scenario.steps.size); put("path", path.toString()) })
        }.getOrElse { error(409, "recorder_not_running", it.message ?: "Recorder is not running") }
        else -> null
    }

    private fun reportJson(report: ScenarioRunReport) = buildJsonObject {
        put("ok", report.success)
        put("data", buildJsonObject {
            put("scenarioId", report.scenarioId)
            put("success", report.success)
            put("startedAt", report.startedAt)
            put("durationMs", report.durationMs)
            put("steps", buildJsonArray {
                report.steps.forEach { result -> add(buildJsonObject {
                    put("index", result.index)
                    put("type", result.step::class.simpleName ?: "Step")
                    put("success", result.success)
                    put("message", result.message)
                    put("durationMs", result.durationMs)
                }) }
            })
        })
    }

    private fun required(args: JsonObject, key: String, block: (String) -> ControlResponse): ControlResponse {
        val value = args[key]?.jsonPrimitive?.contentOrNull
            ?: return error(400, "missing_argument", "Argument '$key' is required")
        return block(value)
    }
}
