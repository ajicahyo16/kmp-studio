package studio.registry

import androidx.compose.runtime.Composable
import studio.shared.environment.AnimationScenario
import studio.shared.environment.AnimationStep

@DslMarker
annotation class StudioPreviewDsl

@StudioPreviewDsl
class StudioPreviewDefinitionBuilder internal constructor(
    private val id: String,
    private val kind: StudioPreviewKind,
) {
    var name: String = id
    var category: String = "General"
    private val states = mutableListOf<StudioPreviewState>()
    private val scenarios = mutableListOf<AnimationScenario>()
    private var renderer: (@Composable (String, (String) -> Unit) -> Unit)? = null

    fun state(id: String, name: String, description: String? = null) {
        states += StudioPreviewState(id, name, description)
    }

    fun render(content: @Composable (previewStateId: String, onEvent: (String) -> Unit) -> Unit) {
        renderer = content
    }

    fun scenario(
        id: String,
        name: String,
        description: String? = null,
        initialStateId: String,
        expectedFinalStateId: String? = null,
        block: AnimationScenarioBuilder.() -> Unit
    ) {
        val builder = AnimationScenarioBuilder().apply(block)
        scenarios += AnimationScenario(
            id = id,
            name = name,
            description = description,
            initialStateId = initialStateId,
            steps = builder.steps,
            expectedFinalStateId = expectedFinalStateId
        )
    }

    internal fun build(): StudioScreenDefinition {
        require(id.isNotBlank()) { "Preview id must not be blank" }
        require(states.isNotEmpty()) { "Preview $id requires at least one state" }
        require(states.map { it.id }.distinct().size == states.size) { "Preview state ids must be unique for $id" }
        val content = requireNotNull(renderer) { "Preview $id requires a renderer" }
        return StudioScreenDefinition(id, name, category, kind, states.toList(), scenarios.toList(), content)
    }
}

fun studioComponent(
    id: String,
    block: StudioPreviewDefinitionBuilder.() -> Unit,
): StudioScreenDefinition = StudioPreviewDefinitionBuilder(id, StudioPreviewKind.Component)
    .apply(block)
    .build()

/** A named, deterministic value rendered by a typed Studio preview. */
data class StudioState<T>(
    val id: String,
    val name: String,
    val value: T,
    val description: String? = null,
)

fun <T> studioState(
    id: String,
    name: String,
    value: T,
    description: String? = null,
): StudioState<T> = StudioState(id, name, value, description)

class StudioRenderScope internal constructor(
    private val eventSink: (String) -> Unit,
) {
    fun emitEvent(event: Any) = eventSink(event.toString())
}

/**
 * Registers a stateless Compose screen without exposing Studio's internal renderer contract.
 * The selected state value is resolved and passed directly to [content].
 */
fun <T> studioScreen(
    id: String,
    name: String,
    states: List<StudioState<T>>,
    category: String = "General",
    content: @Composable StudioRenderScope.(state: T) -> Unit,
): StudioScreenDefinition {
    require(id.isNotBlank()) { "Screen id must not be blank" }
    require(states.isNotEmpty()) { "Screen $id requires at least one state" }
    require(states.map { it.id }.distinct().size == states.size) { "Screen state ids must be unique for $id" }
    return StudioScreenDefinition(
        id = id,
        name = name,
        category = category,
        previewStates = states.map { StudioPreviewState(it.id, it.name, it.description) },
        content = { stateId, onEvent ->
            val state = states.firstOrNull { it.id == stateId } ?: states.first()
            StudioRenderScope(onEvent).content(state.value)
        },
    )
}

@StudioPreviewDsl
class AnimationScenarioBuilder {
    internal val steps = mutableListOf<AnimationStep>()

    fun step(delayMs: Long, action: String, checkpointName: String? = null) {
        steps += AnimationStep(delayMs, action, checkpointName)
    }
}
