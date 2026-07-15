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

@StudioPreviewDsl
class AnimationScenarioBuilder {
    internal val steps = mutableListOf<AnimationStep>()

    fun step(delayMs: Long, action: String, checkpointName: String? = null) {
        steps += AnimationStep(delayMs, action, checkpointName)
    }
}
