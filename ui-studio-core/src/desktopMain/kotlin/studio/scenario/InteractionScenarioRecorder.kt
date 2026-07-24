package studio.scenario

import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.floatOrNull
import kotlinx.serialization.json.jsonPrimitive

class InteractionScenarioRecorder {
    private var id: String? = null
    private var name: String? = null
    private val steps = mutableListOf<InteractionStep>()

    val isRecording: Boolean get() = id != null

    fun start(id: String, name: String = id) {
        require(id.isNotBlank()) { "Recording id must not be blank" }
        this.id = id
        this.name = name
        steps.clear()
    }

    fun record(command: String, args: JsonObject) {
        if (!isRecording) return
        if (command == "select-state") {
            val state = args.string("id") ?: return
            val index = steps.indexOfLast { it is InteractionStep.StartAt }
            if (index >= 0) {
                val start = steps[index] as InteractionStep.StartAt
                steps[index] = start.copy(state = state)
            }
            return
        }
        val step = when (command) {
            "select-screen" -> args.string("id")?.let { InteractionStep.StartAt(it) }
            "enter-text" -> args.string("tag")?.let { tag -> args.string("text")?.let { InteractionStep.EnterText(tag, it) } }
            "tap" -> args.string("tag")?.let(InteractionStep::Tap)
            "back" -> InteractionStep.Back(args["progress"]?.jsonPrimitive?.floatOrNull ?: 1f)
            "screenshot", "compare" -> InteractionStep.Capture(args.string("name") ?: "capture-${steps.size}")
            else -> null
        }
        if (step != null) steps += step
    }

    fun stop(): InteractionScenario {
        val scenarioId = requireNotNull(id) { "Recorder is not running" }
        val scenario = InteractionScenario(scenarioId, name ?: scenarioId, steps = steps.toList())
        id = null
        name = null
        steps.clear()
        return scenario
    }

    private fun JsonObject.string(key: String) = this[key]?.jsonPrimitive?.contentOrNull
}
