package studio.previewdata

import studio.shared.ui.screens.profile.ProfileUiState

object ProfilePreviewData {
    private val default = ProfileUiState(
        username = "darlin",
        displayName = "Darlin",
        bio = "Building thoughtful multiplatform interfaces.",
        posts = List(12) { "${it + 1}" },
    )
    private val states = mapOf(
        "default" to default,
        "loading" to default.copy(isLoading = true, posts = emptyList()),
        "empty" to default.copy(posts = emptyList()),
        "verified" to default.copy(isVerified = true),
        "long-bio" to default.copy(
            bio = "A deterministic long biography used to verify wrapping across compact, medium, and expanded layouts without requesting data from a backend service.",
        ),
    )

    fun forState(id: String): ProfileUiState = states[id] ?: states.getValue("default")
}
