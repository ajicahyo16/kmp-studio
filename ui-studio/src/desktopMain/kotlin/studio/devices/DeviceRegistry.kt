package studio.devices

import androidx.compose.runtime.mutableStateListOf
import studio.shared.environment.DevicePlatform

object DeviceRegistry {
    private const val catalogSource = "https://screensizechecker.com/devices/iphone-viewport-sizes"
    private const val estimatedSource = "Initial UI Studio calibration; replace insets with recorder export"

    private val builtInDevices: List<DeviceModel> = listOf(
        iphoneFamily(
            id = "iphone-17-pro-max",
            name = "iPhone · 440 × 956",
            width = 440f,
            height = 956f,
            variants = listOf(variant("iPhone 17 Pro Max", 1320, 2868, 3f, 2025)),
        ),
        iphoneFamily(
            id = "iphone-402x874",
            name = "iPhone · 402 × 874",
            width = 402f,
            height = 874f,
            variants = listOf(
                variant("iPhone 17 Pro", 1206, 2622, 3f, 2025),
                variant("iPhone 17", 1206, 2622, 3f, 2025),
            ),
        ),
        iphoneFamily(
            id = "iphone-17-air",
            name = "iPhone · 420 × 912",
            width = 420f,
            height = 912f,
            variants = listOf(variant("iPhone 17 Air", 1260, 2736, 3f, 2025)),
        ),
        iphoneFamily(
            id = "iphone-430x932",
            name = "iPhone · 430 × 932",
            width = 430f,
            height = 932f,
            variants = listOf(
                variant("iPhone 16 Pro Max", 1290, 2796, 3f, 2024),
                variant("iPhone 15 Pro Max", 1290, 2796, 3f, 2023),
            ),
        ),
        iphoneFamily(
            id = "iphone-pro",
            name = "iPhone Pro · 393 × 852",
            width = 393f,
            height = 852f,
            variants = listOf(
                variant("iPhone 16 Pro", 1179, 2556, 3f, 2024),
                variant("iPhone 15 Pro", 1179, 2556, 3f, 2023),
                variant("iPhone 14 Pro", 1179, 2556, 3f, 2022),
            ),
        ),
        iphoneFamily(
            id = "iphone-428x926",
            name = "iPhone Plus/Max · 428 × 926",
            width = 428f,
            height = 926f,
            variants = listOf(
                variant("iPhone 16 Plus", 1284, 2778, 3f, 2024),
                variant("iPhone 15 Plus", 1284, 2778, 3f, 2023),
                variant("iPhone 14 Plus", 1284, 2778, 3f, 2022),
                variant("iPhone 13 Pro Max", 1284, 2778, 3f, 2021),
                variant("iPhone 12 Pro Max", 1284, 2778, 3f, 2020),
            ),
        ),
        iphoneFamily(
            id = "iphone-390x844",
            name = "iPhone Standard · 390 × 844",
            width = 390f,
            height = 844f,
            variants = listOf(
                variant("iPhone 16e", 1170, 2532, 3f, 2025),
                variant("iPhone 16", 1170, 2532, 3f, 2024),
                variant("iPhone 15", 1170, 2532, 3f, 2023),
                variant("iPhone 14", 1170, 2532, 3f, 2022),
                variant("iPhone 13 Pro", 1170, 2532, 3f, 2021),
                variant("iPhone 13", 1170, 2532, 3f, 2021),
                variant("iPhone 12 Pro", 1170, 2532, 3f, 2020),
                variant("iPhone 12", 1170, 2532, 3f, 2020),
            ),
        ),
        iphoneFamily(
            id = "iphone-mini",
            name = "iPhone Mini · 375 × 812",
            width = 375f,
            height = 812f,
            variants = listOf(
                variant("iPhone 13 mini", 1080, 2340, 3f, 2021),
                variant("iPhone 12 mini", 1080, 2340, 3f, 2020),
            ),
            topInset = 50f,
            cutout = DeviceCutout.Notch(210f, 30f),
        ),
        iphoneFamily(
            id = "iphone-se",
            name = "iPhone SE · 375 × 667",
            width = 375f,
            height = 667f,
            variants = listOf(variant("iPhone SE (3rd generation)", 750, 1334, 2f, 2022)),
            topInset = 20f,
            bottomInset = 0f,
            cutout = null,
            navigationType = NavigationType.None,
        ),
        androidPhone(
            id = "pixel-standard",
            name = "Pixel Standard",
            manufacturer = "Google",
            portraitWidth = 412f,
            portraitHeight = 915f,
            variant = variant("Pixel Standard reference", 1080, 2400, 2.625f, 2024),
            topInset = 32f,
            bottomInset = 24f,
            cameraDiameter = 12f,
            screenRadius = 28f,
        ),
        androidPhone(
            id = "galaxy-standard",
            name = "Galaxy Standard",
            manufacturer = "Samsung",
            portraitWidth = 384f,
            portraitHeight = 854f,
            variant = variant("Galaxy Standard reference", 1080, 2400, 3f, 2024),
            topInset = 30f,
            bottomInset = 24f,
            cameraDiameter = 11f,
            screenRadius = 26f,
        ),
        DeviceModel(
            id = "android-tablet",
            name = "Android Tablet",
            manufacturer = "Generic",
            platform = DevicePlatform.Android,
            variants = listOf(variant("Generic Android Tablet", 1600, 2560, 2f, 2024)),
            outerCornerRadiusDp = 24f,
            screenCornerRadiusDp = 16f,
            portrait = androidConfiguration(800f, 1280f, 24f, 24f),
            landscape = androidConfiguration(1280f, 800f, 24f, 24f),
            calibration = DeviceCalibration(
                accuracy = CalibrationAccuracy.Generic,
                operatingSystem = "Generic Android",
                source = "Responsive tablet reference profile",
            ),
            category = DeviceCategory.Tablet,
        ),
        responsiveDevice("responsive-compact", "Responsive Compact", 360f, 800f),
        responsiveDevice("responsive-medium", "Responsive Medium", 600f, 900f),
        responsiveDevice("responsive-expanded", "Responsive Expanded", 840f, 1100f),
    )
    private val importedDevices = mutableStateListOf<DeviceModel>()
    val devices: List<DeviceModel> get() = builtInDevices + importedDevices

    init {
        val errors = devices.flatMap { device ->
            device.validationErrors().map { "${device.id}: $it" }
        }
        require(errors.isEmpty()) { errors.joinToString(separator = "\n") }
        require(devices.map { it.id }.distinct().size == devices.size) { "Device ids must be unique" }
    }

    fun findById(id: String): DeviceModel? = devices.firstOrNull { it.id == id }

    fun import(device: DeviceModel, replaceImported: Boolean = false): Result<Unit> = runCatching {
        require(device.validationErrors().isEmpty()) { device.validationErrors().joinToString() }
        require(builtInDevices.none { it.id == device.id }) { "ID '${device.id}' belongs to a built-in profile" }
        val existing = importedDevices.indexOfFirst { it.id == device.id }
        require(existing < 0 || replaceImported) { "Imported profile '${device.id}' already exists" }
        if (existing >= 0) importedDevices[existing] = device else importedDevices += device
    }

    fun removeImported(id: String): Boolean = importedDevices.removeAll { it.id == id }

    fun isImported(id: String): Boolean = importedDevices.any { it.id == id }

    fun byCategory(category: DeviceCategory): List<DeviceModel> =
        devices.filter { it.category == category }

    private fun responsiveDevice(id: String, name: String, width: Float, height: Float) = DeviceModel(
        id = id,
        name = name,
        manufacturer = "Responsive",
        platform = DevicePlatform.Desktop,
        variants = listOf(variant(name, width.toInt(), height.toInt(), 1f, 2026)),
        outerCornerRadiusDp = 8f,
        screenCornerRadiusDp = 4f,
        portrait = DeviceConfiguration(
            widthDp = width,
            heightDp = height,
            safeDrawingInsets = DeviceInsets(),
            systemBarInsets = DeviceInsets(),
            systemGestureInsets = DeviceInsets(),
            displayCutoutInsets = DeviceInsets(),
            navigationType = NavigationType.None,
        ),
        landscape = DeviceConfiguration(
            widthDp = height,
            heightDp = width,
            safeDrawingInsets = DeviceInsets(),
            systemBarInsets = DeviceInsets(),
            systemGestureInsets = DeviceInsets(),
            displayCutoutInsets = DeviceInsets(),
            navigationType = NavigationType.None,
        ),
        calibration = DeviceCalibration(
            accuracy = CalibrationAccuracy.Generic,
            operatingSystem = "Responsive logical viewport",
            source = "KMP UI Studio responsive width classes",
        ),
        category = DeviceCategory.Custom,
    )

    private fun iphoneFamily(
        id: String,
        name: String,
        width: Float,
        height: Float,
        variants: List<DeviceVariant>,
        topInset: Float = 59f,
        bottomInset: Float = 34f,
        cutout: DeviceCutout? = DeviceCutout.DynamicIsland(126f, 37f, 11f),
        navigationType: NavigationType = NavigationType.Gesture,
    ) = DeviceModel(
        id = id,
        name = name,
        manufacturer = "Apple",
        platform = DevicePlatform.IOS,
        variants = variants,
        outerCornerRadiusDp = 55f,
        screenCornerRadiusDp = 48f,
        portrait = DeviceConfiguration(
            widthDp = width,
            heightDp = height,
            safeDrawingInsets = DeviceInsets(topDp = topInset, bottomDp = bottomInset),
            systemBarInsets = DeviceInsets(topDp = topInset, bottomDp = bottomInset),
            systemGestureInsets = DeviceInsets(bottomDp = bottomInset),
            displayCutoutInsets = DeviceInsets(topDp = if (cutout == null) 0f else topInset),
            navigationType = navigationType,
            cutout = cutout,
        ),
        landscape = DeviceConfiguration(
            widthDp = height,
            heightDp = width,
            safeDrawingInsets = DeviceInsets(
                bottomDp = if (navigationType == NavigationType.Gesture) 21f else 0f,
                startDp = if (cutout == null) 0f else topInset,
                endDp = if (cutout == null) 0f else topInset,
            ),
            systemBarInsets = DeviceInsets(bottomDp = if (navigationType == NavigationType.Gesture) 21f else 0f),
            systemGestureInsets = DeviceInsets(bottomDp = if (navigationType == NavigationType.Gesture) 21f else 0f),
            displayCutoutInsets = DeviceInsets(
                startDp = if (cutout == null) 0f else topInset,
                endDp = if (cutout == null) 0f else topInset,
            ),
            navigationType = navigationType,
        ),
        calibration = DeviceCalibration(
            accuracy = CalibrationAccuracy.Estimated,
            operatingSystem = "iOS viewport family",
            source = "$catalogSource; insets: $estimatedSource",
        ),
        category = DeviceCategory.Phone,
    )

    private fun androidPhone(
        id: String,
        name: String,
        manufacturer: String,
        portraitWidth: Float,
        portraitHeight: Float,
        variant: DeviceVariant,
        topInset: Float,
        bottomInset: Float,
        cameraDiameter: Float,
        screenRadius: Float,
    ) = DeviceModel(
        id = id,
        name = name,
        manufacturer = manufacturer,
        platform = DevicePlatform.Android,
        variants = listOf(variant),
        outerCornerRadiusDp = screenRadius + 6f,
        screenCornerRadiusDp = screenRadius,
        portrait = androidConfiguration(
            width = portraitWidth,
            height = portraitHeight,
            top = topInset,
            bottom = bottomInset,
            cutout = DeviceCutout.CameraHole(cameraDiameter, 9f),
        ),
        landscape = androidConfiguration(portraitHeight, portraitWidth, 24f, 24f),
        calibration = DeviceCalibration(
            accuracy = CalibrationAccuracy.Estimated,
            operatingSystem = "Android reference profile · Gesture",
            source = estimatedSource,
        ),
        category = DeviceCategory.Phone,
    )

    private fun androidConfiguration(
        width: Float,
        height: Float,
        top: Float,
        bottom: Float,
        cutout: DeviceCutout? = null,
    ) = DeviceConfiguration(
        widthDp = width,
        heightDp = height,
        safeDrawingInsets = DeviceInsets(topDp = top, bottomDp = bottom),
        systemBarInsets = DeviceInsets(topDp = top, bottomDp = bottom),
        systemGestureInsets = DeviceInsets(bottomDp = bottom),
        displayCutoutInsets = DeviceInsets(topDp = if (cutout == null) 0f else top),
        navigationType = NavigationType.Gesture,
        cutout = cutout,
    )

    private fun variant(
        name: String,
        widthPx: Int,
        heightPx: Int,
        dpr: Float,
        year: Int,
    ) = DeviceVariant(name, widthPx, heightPx, dpr, year)
}
