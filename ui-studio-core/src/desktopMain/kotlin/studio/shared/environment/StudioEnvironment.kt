package studio.core.environment

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class DeviceOrientation { Portrait, Landscape }
enum class DevicePlatform { Android, IOS, Desktop }
enum class LifecycleState { Resumed, Started, Paused, Stopped }
enum class PermissionState { Unknown, Granted, Denied, PermanentlyDenied }
enum class NetworkStatus { Online, Offline, Slow, Error }

data class AppWindowInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val orientation: DeviceOrientation,
    val platform: DevicePlatform,
    val fontScale: Float,
    val locale: String,
    val reduceMotion: Boolean = false,
)

data class AppInsets(val top: Dp, val bottom: Dp, val start: Dp, val end: Dp)
data class AnimationEnvironment(
    val isPlaying: Boolean = true,
    val durationMultiplier: Float = 1f,
    val reduceMotion: Boolean = false,
    val refreshRateHz: Int = 60,
    val restartKey: Int = 0,
)
data class AnimationStep(val delayMs: Long, val action: String, val checkpointName: String? = null)
data class AnimationScenario(
    val id: String,
    val name: String,
    val description: String? = null,
    val initialStateId: String,
    val steps: List<AnimationStep>,
    val expectedFinalStateId: String? = null,
)
data class ScenarioAction(val actionId: String, val action: String)
data class CameraMock(val isAvailable: Boolean = true, val lastCapturedImagePath: String? = null)
data class LocationMock(
    val isAvailable: Boolean = true,
    val latitude: Double = -6.2,
    val longitude: Double = 106.816666,
)
data class SensorState(
    val roll: Float = 0f,
    val pitch: Float = 0f,
    val yaw: Float = 0f,
    val accelerometerX: Float = 0f,
    val accelerometerY: Float = 9.8f,
    val accelerometerZ: Float = 0f,
    val isProximityNear: Boolean = false,
)
data class RuntimeEnvironment(
    val lifecycle: LifecycleState = LifecycleState.Resumed,
    val cameraPermission: PermissionState = PermissionState.Unknown,
    val locationPermission: PermissionState = PermissionState.Unknown,
    val camera: CameraMock = CameraMock(),
    val location: LocationMock = LocationMock(),
    val sensors: SensorState = SensorState(),
    val network: NetworkStatus = NetworkStatus.Online,
    val keyboardVisible: Boolean = false,
    val scenarioAction: ScenarioAction? = null,
)

val LocalAppWindowInfo = staticCompositionLocalOf {
    AppWindowInfo(0.dp, 0.dp, DeviceOrientation.Portrait, DevicePlatform.Desktop, 1f, "en-US")
}
val LocalAppInsets = staticCompositionLocalOf { AppInsets(0.dp, 0.dp, 0.dp, 0.dp) }
val LocalAnimationEnvironment = staticCompositionLocalOf { AnimationEnvironment() }
val LocalRuntimeEnvironment = staticCompositionLocalOf { RuntimeEnvironment() }
val LocalScenarioAction = staticCompositionLocalOf<ScenarioAction?> { null }
