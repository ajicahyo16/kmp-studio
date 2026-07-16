package studio.previewdata


import studio.shared.ui.screens.examples.profile.ProfileExampleUiState
import studio.registry.StudioState
import studio.registry.studioState

object ProfileExamplePreviewData {
    private val default = ProfileExampleUiState(
        username = "darlin",
        displayName = "Darlin",
        bio = "Building thoughtful multiplatform interfaces.",
        posts = List(12) { "${it + 1}" },
    )
    val states: List<StudioState<ProfileExampleUiState>> = listOf(
        studioState("default", "Default", default),
        studioState("loading", "Loading", default.copy(isLoading = true, posts = emptyList())),
        studioState("empty", "Empty", default.copy(posts = emptyList())),
        studioState("verified", "Verified User", default.copy(isVerified = true)),
        studioState(
            "long-bio",
            "Long Bio",
            default.copy(
                bio = "A deterministic long biography used to verify wrapping across compact, medium, and expanded layouts without requesting data from a backend service.",
            ),
        ),
    )

    fun forState(id: String): ProfileExampleUiState = states.firstOrNull { it.id == id }?.value ?: states.first().value
}
