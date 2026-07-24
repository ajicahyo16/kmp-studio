package studio.scenario

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class InteractionScenario(
    val id: String,
    val name: String,
    val description: String? = null,
    val steps: List<InteractionStep>,
)

@Serializable
sealed class InteractionStep {
    @Serializable @SerialName("startAt")
    data class StartAt(val screen: String, val state: String? = null) : InteractionStep()

    @Serializable @SerialName("enterText")
    data class EnterText(val tag: String, val text: String) : InteractionStep()

    @Serializable @SerialName("tap")
    data class Tap(val tag: String) : InteractionStep()

    @Serializable @SerialName("back")
    data class Back(val progress: Float) : InteractionStep()

    @Serializable @SerialName("capture")
    data class Capture(val name: String) : InteractionStep()

    @Serializable @SerialName("expectScreen")
    data class ExpectScreen(val screen: String) : InteractionStep()

    @Serializable @SerialName("wait")
    data class Wait(val durationMs: Long) : InteractionStep()
}

@DslMarker
annotation class InteractionScenarioDsl

@InteractionScenarioDsl
class InteractionScenarioBuilder internal constructor(private val id: String) {
    var name: String = id
    var description: String? = null
    private val steps = mutableListOf<InteractionStep>()

    fun startAt(screen: String, state: String? = null) { steps += InteractionStep.StartAt(screen, state) }
    fun enterText(tag: String, text: String) { steps += InteractionStep.EnterText(tag, text) }
    fun tap(tag: String) { steps += InteractionStep.Tap(tag) }
    fun dragBack(progress: Float) { steps += InteractionStep.Back(progress.coerceIn(0f, 1f)) }
    fun completeBack() { steps += InteractionStep.Back(1f) }
    fun capture(name: String) { steps += InteractionStep.Capture(name) }
    fun expectScreen(screen: String) { steps += InteractionStep.ExpectScreen(screen) }
    fun waitFor(durationMs: Long) { steps += InteractionStep.Wait(durationMs.coerceAtLeast(0)) }

    internal fun build(): InteractionScenario {
        require(id.isNotBlank()) { "Scenario id must not be blank" }
        require(steps.isNotEmpty()) { "Scenario '$id' must contain at least one step" }
        return InteractionScenario(id, name, description, steps.toList())
    }
}

fun studioScenario(id: String, block: InteractionScenarioBuilder.() -> Unit): InteractionScenario =
    InteractionScenarioBuilder(id).apply(block).build()
