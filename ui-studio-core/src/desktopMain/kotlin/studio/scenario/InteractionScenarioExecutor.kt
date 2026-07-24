package studio.scenario

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import studio.control.ControlResponse

data class ScenarioStepResult(
    val index: Int,
    val step: InteractionStep,
    val success: Boolean,
    val message: String,
    val durationMs: Long,
)

data class ScenarioRunReport(
    val scenarioId: String,
    val success: Boolean,
    val startedAt: Long,
    val durationMs: Long,
    val steps: List<ScenarioStepResult>,
)

class InteractionScenarioExecutor(
    private val command: (String, JsonObject) -> ControlResponse,
    private val state: () -> JsonObject,
) {
    suspend fun run(scenario: InteractionScenario): ScenarioRunReport {
        val started = System.currentTimeMillis()
        val results = mutableListOf<ScenarioStepResult>()
        for ((index, step) in scenario.steps.withIndex()) {
            val stepStarted = System.currentTimeMillis()
            val result = runCatching { execute(step) }
            results += ScenarioStepResult(
                index = index,
                step = step,
                success = result.isSuccess,
                message = result.fold({ it }, { it.message ?: "Step failed" }),
                durationMs = System.currentTimeMillis() - stepStarted,
            )
            if (result.isFailure) break
        }
        return ScenarioRunReport(
            scenarioId = scenario.id,
            success = results.size == scenario.steps.size && results.all { it.success },
            startedAt = started,
            durationMs = System.currentTimeMillis() - started,
            steps = results,
        )
    }

    private suspend fun execute(step: InteractionStep): String = when (step) {
        is InteractionStep.StartAt -> {
            call("select-screen") { put("id", step.screen) }
            step.state?.let { call("select-state") { put("id", it) } }
            "Started at ${step.screen}${step.state?.let { "/$it" } ?: ""}"
        }
        is InteractionStep.EnterText -> call("enter-text") { put("tag", step.tag); put("text", step.text) }
        is InteractionStep.Tap -> call("tap") { put("tag", step.tag) }
        is InteractionStep.Back -> call("back") { put("progress", step.progress) }
        is InteractionStep.Capture -> call("screenshot") { put("output", "scenario-captures/${step.name}.png") }
        is InteractionStep.ExpectScreen -> {
            val actual = withContext(Dispatchers.IO) { state()["screen"]?.jsonPrimitive?.content }
            check(actual == step.screen) { "Expected screen '${step.screen}', was '$actual'" }
            "Screen is ${step.screen}"
        }
        is InteractionStep.Wait -> { delay(step.durationMs); "Waited ${step.durationMs}ms" }
    }

    private suspend fun call(name: String, args: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit): String {
        val response = withContext(Dispatchers.IO) { command(name, buildJsonObject(args)) }
        check(response.status in 200..299) { response.body.toString() }
        delay(50)
        return "$name completed"
    }
}
