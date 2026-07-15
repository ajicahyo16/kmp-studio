package studio.registry

import androidx.compose.runtime.Composable
import studio.shared.environment.AnimationScenario

data class StudioPreviewState(
    val id: String,
    val name: String,
    val description: String? = null,
)

enum class StudioPreviewKind {
    Screen,
    Component,
}

data class StudioScreenDefinition(
    val id: String,
    val name: String,
    val category: String,
    val kind: StudioPreviewKind = StudioPreviewKind.Screen,
    val previewStates: List<StudioPreviewState>,
    val animationScenarios: List<AnimationScenario> = emptyList(),
    val content: @Composable (previewStateId: String, onEvent: (String) -> Unit) -> Unit,
) {
    val defaultPreviewState: StudioPreviewState
        get() = previewStates.first()

    fun resolvePreviewState(id: String): StudioPreviewState =
        previewStates.firstOrNull { it.id == id } ?: defaultPreviewState
}
