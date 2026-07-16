package studio.app

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.luminance
import studio.core.api.StudioPreviewHost
import studio.shared.environment.AnimationEnvironment
import studio.shared.environment.AppInsets
import studio.shared.environment.AppWindowInfo
import studio.shared.environment.CameraMock
import studio.shared.environment.DeviceOrientation
import studio.shared.environment.DevicePlatform
import studio.shared.environment.LifecycleState
import studio.shared.environment.LocalAnimationEnvironment
import studio.shared.environment.LocalAppInsets
import studio.shared.environment.LocalAppWindowInfo
import studio.shared.environment.LocalRuntimeEnvironment
import studio.shared.environment.LocalScenarioAction
import studio.shared.environment.LocationMock
import studio.shared.environment.NetworkStatus
import studio.shared.environment.PermissionState
import studio.shared.environment.RuntimeEnvironment
import studio.shared.environment.ScenarioAction
import studio.shared.environment.SensorState
import studio.shared.ui.theme.AppTheme

val ProjectPreviewHost: StudioPreviewHost = { environment, content ->
    val window = environment.windowInfo
    val runtime = environment.runtime
    CompositionLocalProvider(
        LocalAppWindowInfo provides AppWindowInfo(
            window.widthDp,
            window.heightDp,
            DeviceOrientation.valueOf(window.orientation.name),
            DevicePlatform.valueOf(window.platform.name),
            window.fontScale,
            window.locale,
            window.reduceMotion,
        ),
        LocalAppInsets provides AppInsets(
            environment.insets.top,
            environment.insets.bottom,
            environment.insets.start,
            environment.insets.end,
        ),
        LocalAnimationEnvironment provides AnimationEnvironment(
            environment.animation.isPlaying,
            environment.animation.durationMultiplier,
            environment.animation.reduceMotion,
            environment.animation.refreshRateHz,
            environment.animation.restartKey,
        ),
        LocalRuntimeEnvironment provides RuntimeEnvironment(
            lifecycle = LifecycleState.valueOf(runtime.lifecycle.name),
            cameraPermission = PermissionState.valueOf(runtime.cameraPermission.name),
            locationPermission = PermissionState.valueOf(runtime.locationPermission.name),
            camera = CameraMock(runtime.camera.isAvailable, runtime.camera.lastCapturedImagePath),
            location = LocationMock(runtime.location.isAvailable, runtime.location.latitude, runtime.location.longitude),
            sensors = SensorState(
                runtime.sensors.roll,
                runtime.sensors.pitch,
                runtime.sensors.yaw,
                runtime.sensors.accelerometerX,
                runtime.sensors.accelerometerY,
                runtime.sensors.accelerometerZ,
                runtime.sensors.isProximityNear,
            ),
            network = NetworkStatus.valueOf(runtime.network.name),
            keyboardVisible = runtime.keyboardVisible,
            scenarioAction = runtime.scenarioAction?.let { ScenarioAction(it.actionId, it.action) },
        ),
        LocalScenarioAction provides environment.scenarioAction?.let { ScenarioAction(it.actionId, it.action) },
    ) {
        AppTheme(
            darkTheme = environment.colorScheme.background.luminance() < 0.5f,
            colorScheme = environment.colorScheme,
            content = content,
        )
    }
}
