package studio.shared.environment

import androidx.compose.runtime.staticCompositionLocalOf

enum class LifecycleState {
    Resumed,
    Started,
    Paused,
    Stopped,
}

enum class PermissionState {
    Unknown,
    Granted,
    Denied,
    PermanentlyDenied,
}

enum class NetworkStatus {
    Online,
    Offline,
    Slow,
    Error,
}

data class CameraMock(
    val isAvailable: Boolean = true,
    val lastCapturedImagePath: String? = null,
)

data class LocationMock(
    val isAvailable: Boolean = true,
    val latitude: Double = -6.200000,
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

val LocalRuntimeEnvironment = staticCompositionLocalOf {
    RuntimeEnvironment()
}
