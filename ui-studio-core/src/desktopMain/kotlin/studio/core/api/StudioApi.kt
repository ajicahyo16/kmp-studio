package studio.core.api

import androidx.compose.runtime.Composable

typealias StudioRegistry = studio.registry.StudioRegistry
typealias StudioScreenDefinition = studio.registry.StudioScreenDefinition
typealias StudioPreviewState = studio.registry.StudioPreviewState
typealias StudioState<T> = studio.registry.StudioState<T>
typealias StudioRenderScope = studio.registry.StudioRenderScope

fun <T> studioState(
    id: String,
    name: String,
    value: T,
    description: String? = null,
): StudioState<T> = studio.registry.studioState(id, name, value, description)

fun <T> studioScreen(
    id: String,
    name: String,
    states: List<StudioState<T>>,
    category: String = "General",
    content: @Composable StudioRenderScope.(state: T) -> Unit,
): StudioScreenDefinition = studio.registry.studioScreen(id, name, states, category, content)

@Composable
fun UiStudioApp(
    registry: StudioRegistry,
    previewHost: StudioPreviewHost = DefaultStudioPreviewHost,
) = studio.app.UiStudioApp(registry, previewHost)
