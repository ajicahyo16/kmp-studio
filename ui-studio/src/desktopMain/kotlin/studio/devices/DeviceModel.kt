package studio.devices

import studio.shared.environment.DeviceOrientation
import studio.shared.environment.DevicePlatform

data class DeviceModel(
    val id: String,
    val name: String,
    val manufacturer: String,
    val platform: DevicePlatform,
    val variants: List<DeviceVariant>,
    val outerCornerRadiusDp: Float,
    val screenCornerRadiusDp: Float,
    val portrait: DeviceConfiguration,
    val landscape: DeviceConfiguration,
    val calibration: DeviceCalibration,
    val defaultFontScale: Float = 1f,
    val category: DeviceCategory,
) {
    val primaryVariant: DeviceVariant
        get() = variants.first()

    fun configuration(orientation: DeviceOrientation): DeviceConfiguration =
        if (orientation == DeviceOrientation.Portrait) portrait else landscape
}

data class DeviceVariant(
    val modelName: String,
    val physicalWidthPx: Int,
    val physicalHeightPx: Int,
    val devicePixelRatio: Float,
    val releaseYear: Int,
) {
    val expectedLogicalWidth: Float
        get() = physicalWidthPx / devicePixelRatio

    val expectedLogicalHeight: Float
        get() = physicalHeightPx / devicePixelRatio
}

data class DeviceConfiguration(
    val widthDp: Float,
    val heightDp: Float,
    val safeDrawingInsets: DeviceInsets,
    val systemBarInsets: DeviceInsets,
    val systemGestureInsets: DeviceInsets,
    val displayCutoutInsets: DeviceInsets,
    val navigationType: NavigationType,
    val cutout: DeviceCutout? = null,
)

data class DeviceCalibration(
    val accuracy: CalibrationAccuracy,
    val operatingSystem: String,
    val source: String,
    val capturedAt: String? = null,
)

enum class CalibrationAccuracy {
    Measured,
    Estimated,
    Generic,
}

data class DeviceInsets(
    val topDp: Float = 0f,
    val bottomDp: Float = 0f,
    val startDp: Float = 0f,
    val endDp: Float = 0f,
)

enum class DeviceCategory {
    Phone,
    Tablet,
    Foldable,
    Custom,
}

enum class NavigationType {
    Gesture,
    ThreeButton,
    None,
}

sealed interface DeviceCutout {
    data class Bounds(
        val startDp: Float,
        val topDp: Float,
        val widthDp: Float,
        val heightDp: Float,
        val pathData: String? = null,
    ) : DeviceCutout

    data class DynamicIsland(
        val widthDp: Float,
        val heightDp: Float,
        val topOffsetDp: Float,
    ) : DeviceCutout

    data class CameraHole(
        val diameterDp: Float,
        val topOffsetDp: Float,
    ) : DeviceCutout

    data class Notch(
        val widthDp: Float,
        val heightDp: Float,
    ) : DeviceCutout
}

fun DeviceModel.validationErrors(): List<String> = buildList {
    if (id.isBlank()) add("Device id must not be blank")
    if (variants.isEmpty()) add("At least one device variant is required")
    variants.forEach { variant ->
        if (variant.modelName.isBlank()) add("Variant model name must not be blank")
        if (variant.physicalWidthPx <= 0 || variant.physicalHeightPx <= 0) {
            add("${variant.modelName} physical resolution must be positive")
        }
        if (variant.devicePixelRatio <= 0f) add("${variant.modelName} DPR must be positive")
        if (variant.releaseYear !in 2000..2100) add("${variant.modelName} release year is invalid")
    }
    listOf("portrait" to portrait, "landscape" to landscape).forEach { (label, configuration) ->
        if (configuration.widthDp <= 0f || configuration.heightDp <= 0f) {
            add("$label viewport must be positive")
        }
        val insets = listOf(
            configuration.safeDrawingInsets,
            configuration.systemBarInsets,
            configuration.systemGestureInsets,
            configuration.displayCutoutInsets,
        )
        if (insets.any { it.topDp < 0f || it.bottomDp < 0f || it.startDp < 0f || it.endDp < 0f }) {
            add("$label insets must not be negative")
        }
    }
}

fun DeviceModel.calibrationWarnings(toleranceDp: Float = 1f): List<String> = buildList {
    variants.filter { it.devicePixelRatio > 0f }.forEach { variant ->
        val widthDelta = kotlin.math.abs(variant.expectedLogicalWidth - portrait.widthDp)
        val heightDelta = kotlin.math.abs(variant.expectedLogicalHeight - portrait.heightDp)
        if (widthDelta > toleranceDp || heightDelta > toleranceDp) {
            add(
                "${variant.modelName}: physical resolution ÷ DPR differs from viewport " +
                    "(${variant.expectedLogicalWidth.toInt()}×${variant.expectedLogicalHeight.toInt()} vs " +
                    "${portrait.widthDp.toInt()}×${portrait.heightDp.toInt()})",
            )
        }
    }
}
