package studio.shared.environment

import androidx.compose.runtime.staticCompositionLocalOf

data class AnimationStep(
    val delayMs: Long,
    val action: String,
    val checkpointName: String? = null,
)

data class AnimationScenario(
    val id: String,
    val name: String,
    val description: String? = null,
    val initialStateId: String,
    val steps: List<AnimationStep>,
    val expectedFinalStateId: String? = null,
)

data class ScenarioAction(
    val actionId: String,
    val action: String,
)

val LocalScenarioAction = staticCompositionLocalOf<ScenarioAction?> {
    null
}
