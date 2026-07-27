package studio.previewdata

import studio.registry.StudioState
import studio.registry.studioState
import studio.shared.ui.auth.RegisterState
import studio.shared.ui.auth.AuthLandingState
import studio.shared.ui.auth.NewUserCoinSpinState

object AuthPreviewData {
    val landingStates: List<StudioState<AuthLandingState>> = listOf(
        studioState(
            id = "auth-landing",
            name = "Auth Landing",
            value = AuthLandingState(),
            description = "Animated Lacify authentication landing page"
        ),
        studioState(
            id = "auth-signing-in",
            name = "Signing In",
            value = AuthLandingState(isSigningIn = true),
            description = "Existing-account authentication in progress"
        )
    )

    val coinSpinStates: List<StudioState<NewUserCoinSpinState>> = listOf(
        studioState(
            id = "ready",
            name = "Free Spin Ready",
            value = NewUserCoinSpinState(),
            description = "New-user reward wheel before the first spin"
        ),
        studioState(
            id = "reward",
            name = "Reward Unlocked",
            value = NewUserCoinSpinState(rewardCoins = 15),
            description = "Completed free spin with an unlocked coin reward"
        ),
        studioState(
            id = "zonk",
            name = "Zonk Result",
            value = NewUserCoinSpinState(rewardCoins = 0),
            description = "Completed free spin without a coin reward"
        )
    )

    val states: List<StudioState<RegisterState>> = listOf(
        studioState(
            id = "default",
            name = "Registration Page",
            value = RegisterState(nickname = ""),
            description = "Single-page anonymous registration flow"
        ),
        studioState(
            id = "filled-nickname",
            name = "Filled Nickname",
            value = RegisterState(nickname = "CyberWanderer", selectedSeed = "cyber", selectedBgColor = "#EC4899"),
            description = "Form filled ready for Google binding"
        ),
        studioState(
            id = "loading",
            name = "Google Binding Loading",
            value = RegisterState(nickname = "CyberWanderer", isLoading = true),
            description = "Google One Tap sign in progress"
        )
    )
}
