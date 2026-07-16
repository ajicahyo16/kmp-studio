package studio.registry

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import studio.previewdata.ProfileExamplePreviewData
import studio.shared.environment.AnimationScenario
import studio.shared.environment.AnimationStep
import studio.shared.ui.screens.examples.profile.ProfileExampleAction
import studio.shared.ui.screens.examples.profile.ProfileExampleScreen
import studio.shared.ui.screens.sandbox.navigation.NavigationSandboxScreen
import studio.shared.ui.screens.sandbox.runtime.RuntimeSandboxScreen

/**
 * Template previews. `profile-example` is intentionally safe to delete after
 * replacing it with the consuming project's first real screen.
 */
object StudioScreenRegistry {
    val screens: List<StudioScreenDefinition> = listOf(
        studioScreen(
            id = "profile-example",
            name = "Profile Example",
            category = "Example · Safe to delete",
            states = ProfileExamplePreviewData.states,
        ) { initialState ->
            var state by remember(initialState) { mutableStateOf(initialState) }
            ProfileExampleScreen(
                state = state,
                onAction = { action ->
                    emitEvent(action)
                    when (action) {
                        ProfileExampleAction.FollowClicked -> state = state.copy(isFollowing = !state.isFollowing)
                        ProfileExampleAction.MessageClicked,
                        is ProfileExampleAction.PostClicked,
                        -> Unit
                    }
                },
            )
        },
        StudioScreenDefinition(
            id = "navigation-sandbox",
            name = "Navigation & Back Sandbox",
            category = "Sandbox · Optional",
            previewStates = listOf(
                state("default", "Default", "Interactive navigation stack and predictive back simulator"),
            ),
            animationScenarios = listOf(
                AnimationScenario(
                    id = "sandbox-push-pop",
                    name = "Push & Pop Stack Flow",
                    description = "Navigates forward and pops back to verify stack transitions",
                    initialStateId = "default",
                    steps = listOf(
                        AnimationStep(delayMs = 500, action = "PUSH_DETAILS", checkpointName = "details-pushed"),
                        AnimationStep(delayMs = 1000, action = "POP", checkpointName = "popped-to-root"),
                    ),
                    expectedFinalStateId = "default",
                ),
            ),
            content = { _, _ -> NavigationSandboxScreen() },
        ),
        StudioScreenDefinition(
            id = "runtime-sandbox",
            name = "Runtime Simulation Sandbox",
            category = "Sandbox · Optional",
            previewStates = listOf(
                state("default", "Default", "Live permissions, lifecycle, network, and sensor parameters"),
            ),
            content = { _, _ -> RuntimeSandboxScreen() },
        ),
    )

    init {
        require(screens.map { it.id }.distinct().size == screens.size) { "Screen ids must be unique" }
        require(screens.all { it.previewStates.isNotEmpty() }) { "Every screen requires a preview state" }
    }

    fun findById(id: String): StudioScreenDefinition? = screens.firstOrNull { it.id == id }

    fun search(query: String): List<StudioScreenDefinition> {
        val normalized = query.trim()
        if (normalized.isEmpty()) return screens
        return screens.filter {
            it.name.contains(normalized, ignoreCase = true) ||
                it.category.contains(normalized, ignoreCase = true)
        }
    }

    fun grouped(query: String = ""): Map<String, List<StudioScreenDefinition>> =
        search(query).groupBy { it.category }

    private fun state(id: String, name: String, description: String? = null) =
        StudioPreviewState(id, name, description)
}
