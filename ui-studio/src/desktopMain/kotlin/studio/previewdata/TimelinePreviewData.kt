package studio.previewdata

import studio.shared.ui.screens.timeline.TimelinePost
import studio.shared.ui.screens.timeline.TimelineUiState

object TimelinePreviewData {
    private val samplePosts = listOf(
        TimelinePost("post-1", "Alya", "Compose Multiplatform keeps this UI in commonMain.", 24, isVerified = true),
        TimelinePost("post-2", "Bima", "Testing a deterministic timeline state without a backend.", 12),
        TimelinePost("post-3", "Citra", "This list remains interactive inside the Studio.", 48),
        TimelinePost("post-4", "Damar", "Rotate the device to verify responsive behavior.", 7),
        TimelinePost("post-5", "Eka", "Safe drawing insets come from the selected profile.", 31, isVerified = true),
        TimelinePost("post-6", "Farah", "All content here is stable across recompositions.", 19),
        TimelinePost("post-7", "Gilang", "Desktop hosts the production composable directly.", 42),
        TimelinePost("post-8", "Hana", "Phase 4 shared UI integration.", 64),
    )
    private val manyPosts = List(100) { index ->
        TimelinePost(
            id = "many-${index + 1}",
            author = "User ${index + 1}",
            body = "Deterministic timeline post number ${index + 1}.",
            likes = index * 3,
            isVerified = index % 10 == 0,
        )
    }
    private val states = mapOf(
        "default" to TimelineUiState(posts = samplePosts),
        "loading" to TimelineUiState(isLoading = true),
        "empty" to TimelineUiState(),
        "error" to TimelineUiState(error = "Could not load timeline"),
        "many-posts" to TimelineUiState(posts = manyPosts),
    )

    fun forState(id: String): TimelineUiState = states[id] ?: states.getValue("default")
}
