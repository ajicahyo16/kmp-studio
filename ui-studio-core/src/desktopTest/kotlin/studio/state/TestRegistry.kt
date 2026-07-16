package studio.state

import studio.registry.StudioPreviewState
import studio.registry.StudioRegistry
import studio.registry.StudioScreenDefinition

val TestRegistry = StudioRegistry(
    listOf(
        StudioScreenDefinition(
            id = "test-screen",
            name = "Test Screen",
            category = "Test",
            previewStates = listOf(
                StudioPreviewState("default", "Default"),
                StudioPreviewState("many-posts", "Many Posts"),
            ),
            content = { _, _ -> },
        ),
        StudioScreenDefinition(
            id = "component-post-card",
            name = "Post Card",
            category = "Test",
            previewStates = listOf(StudioPreviewState("default", "Default")),
            content = { _, _ -> },
        ),
    ),
)
