package studio.previewdata

import studio.shared.ui.screens.profile.ProfileUiState
import studio.registry.StudioState
import studio.registry.studioState

object ProfilePreviewData {
    private val default = ProfileUiState(
        username = "darlin",
        displayName = "Darlin",
        bio = "Building thoughtful multiplatform interfaces.",
        posts = List(12) { "${it + 1}" },
    )
    val states: List<StudioState<ProfileUiState>> = listOf(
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

    fun forState(id: String): ProfileUiState = states.firstOrNull { it.id == id }?.value ?: states.first().value
}
