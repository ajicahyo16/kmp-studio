package studio.core.api

import androidx.compose.material3.ColorScheme
import androidx.compose.runtime.Composable
import studio.core.environment.AnimationEnvironment
import studio.core.environment.AppInsets
import studio.core.environment.AppWindowInfo
import studio.core.environment.RuntimeEnvironment
import studio.core.environment.ScenarioAction

data class StudioPreviewEnvironment(
    val windowInfo: AppWindowInfo,
    val insets: AppInsets,
    val animation: AnimationEnvironment,
    val runtime: RuntimeEnvironment,
    val scenarioAction: ScenarioAction?,
    val colorScheme: ColorScheme,
)

typealias StudioPreviewHost = @Composable (
    environment: StudioPreviewEnvironment,
    content: @Composable () -> Unit,
) -> Unit

val DefaultStudioPreviewHost: StudioPreviewHost = { _, content -> content() }
