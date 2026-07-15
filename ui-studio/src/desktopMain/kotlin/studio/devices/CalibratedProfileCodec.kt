package studio.devices

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.float
import kotlinx.serialization.json.int
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import studio.shared.environment.DevicePlatform

data class ProfileRecorderContract(
    val platform: DevicePlatform,
    val runtimeMeasured: Boolean,
    val recorderVersion: String,
)

data class ProfileValidationReport(
    val device: DeviceModel?,
    val errors: List<String>,
    val warnings: List<String>,
    val migratedFrom: Int? = null,
) {
    val isValid: Boolean get() = device != null && errors.isEmpty()
}

object CalibratedProfileCodec {
    const val CurrentSchemaVersion = 1
    private val json = Json { prettyPrint = true; ignoreUnknownKeys = true }

    fun decode(source: String): ProfileValidationReport = runCatching {
        val root = json.parseToJsonElement(source).jsonObject
        val version = root.int("schemaVersion")
        require(version in 0..CurrentSchemaVersion) { "Unsupported schemaVersion $version" }
        val profile = if (version == 0) migrateV0(root) else root
        val recorder = profile["recorder"]?.takeUnless { it is JsonNull }?.jsonObject?.let {
            ProfileRecorderContract(
                platform = enum<DevicePlatform>(it.string("platform")),
                runtimeMeasured = it.boolean("runtimeMeasured"),
                recorderVersion = it.string("version"),
            )
        }
        val accuracy = enum<CalibrationAccuracy>(profile.string("accuracy"))
        val capturedAt = profile.optionalString("capturedAt")
        val device = DeviceModel(
            id = profile.string("id"),
            name = profile.string("name"),
            manufacturer = profile.string("manufacturer"),
            platform = enum(profile.string("platform")),
            variants = profile["variants"]!!.jsonArray.map(::decodeVariant),
            outerCornerRadiusDp = profile.float("outerCornerRadiusDp"),
            screenCornerRadiusDp = profile.float("screenCornerRadiusDp"),
            portrait = decodeConfiguration(profile["portrait"]!!.jsonObject),
            landscape = decodeConfiguration(profile["landscape"]!!.jsonObject),
            calibration = DeviceCalibration(
                accuracy = accuracy,
                operatingSystem = profile.string("operatingSystem"),
                source = profile.string("source"),
                capturedAt = capturedAt,
            ),
            category = enum(profile.string("category")),
        )
        val errors = device.validationErrors().toMutableList()
        if (accuracy == CalibrationAccuracy.Measured) {
            if (recorder == null || !recorder.runtimeMeasured) errors += "Measured requires runtime recorder metadata"
            if (capturedAt.isNullOrBlank()) errors += "Measured requires capturedAt"
            if (recorder != null && recorder.platform != device.platform) errors += "Recorder platform must match device platform"
            if (device.platform == DevicePlatform.Desktop) errors += "Measured is only valid for Android or iOS recorder exports"
        }
        ProfileValidationReport(
            device = device.takeIf { errors.isEmpty() },
            errors = errors,
            warnings = device.calibrationWarnings(),
            migratedFrom = version.takeIf { it != CurrentSchemaVersion },
        )
    }.getOrElse { ProfileValidationReport(null, listOf(it.message ?: "Invalid JSON"), emptyList()) }

    fun encode(device: DeviceModel, recorder: ProfileRecorderContract? = null): String = json.encodeToString(
        JsonElement.serializer(),
        buildJsonObject {
            put("schemaVersion", CurrentSchemaVersion)
            put("id", device.id); put("name", device.name); put("manufacturer", device.manufacturer)
            put("platform", device.platform.name); put("category", device.category.name)
            put("outerCornerRadiusDp", device.outerCornerRadiusDp); put("screenCornerRadiusDp", device.screenCornerRadiusDp)
            put("accuracy", device.calibration.accuracy.name); put("operatingSystem", device.calibration.operatingSystem)
            put("source", device.calibration.source)
            device.calibration.capturedAt?.let { put("capturedAt", it) }
            put("variants", JsonArray(device.variants.map(::encodeVariant)))
            put("portrait", encodeConfiguration(device.portrait)); put("landscape", encodeConfiguration(device.landscape))
            recorder?.let { value -> put("recorder", buildJsonObject {
                put("platform", value.platform.name); put("runtimeMeasured", value.runtimeMeasured); put("version", value.recorderVersion)
            }) }
        },
    )

    private fun migrateV0(root: JsonObject) = JsonObject(root + ("schemaVersion" to JsonPrimitive(CurrentSchemaVersion)))
    private fun decodeVariant(element: JsonElement) = element.jsonObject.let {
        DeviceVariant(it.string("modelName"), it.int("physicalWidthPx"), it.int("physicalHeightPx"), it.float("devicePixelRatio"), it.int("releaseYear"))
    }
    private fun encodeVariant(value: DeviceVariant) = buildJsonObject {
        put("modelName", value.modelName); put("physicalWidthPx", value.physicalWidthPx); put("physicalHeightPx", value.physicalHeightPx)
        put("devicePixelRatio", value.devicePixelRatio); put("releaseYear", value.releaseYear)
    }
    private fun decodeConfiguration(value: JsonObject) = DeviceConfiguration(
        widthDp = value.float("widthDp"), heightDp = value.float("heightDp"),
        safeDrawingInsets = decodeInsets(value["safeDrawingInsets"]!!.jsonObject),
        systemBarInsets = decodeInsets(value["systemBarInsets"]!!.jsonObject),
        systemGestureInsets = decodeInsets(value["systemGestureInsets"]!!.jsonObject),
        displayCutoutInsets = decodeInsets(value["displayCutoutInsets"]!!.jsonObject),
        navigationType = enum(value.string("navigationType")), cutout = decodeCutout(value["cutout"]),
    )
    private fun encodeConfiguration(value: DeviceConfiguration) = buildJsonObject {
        put("widthDp", value.widthDp); put("heightDp", value.heightDp); put("safeDrawingInsets", encodeInsets(value.safeDrawingInsets))
        put("systemBarInsets", encodeInsets(value.systemBarInsets)); put("systemGestureInsets", encodeInsets(value.systemGestureInsets))
        put("displayCutoutInsets", encodeInsets(value.displayCutoutInsets)); put("navigationType", value.navigationType.name)
        put("cutout", encodeCutout(value.cutout))
    }
    private fun decodeInsets(value: JsonObject) = DeviceInsets(value.float("topDp"), value.float("bottomDp"), value.float("startDp"), value.float("endDp"))
    private fun encodeInsets(value: DeviceInsets) = buildJsonObject {
        put("topDp", value.topDp); put("bottomDp", value.bottomDp); put("startDp", value.startDp); put("endDp", value.endDp)
    }
    private fun decodeCutout(value: JsonElement?): DeviceCutout? = value?.takeUnless { it is JsonNull }?.jsonObject?.let {
        when (it.string("type")) {
            "bounds" -> DeviceCutout.Bounds(it.float("startDp"), it.float("topDp"), it.float("widthDp"), it.float("heightDp"), it.optionalString("pathData"))
            "dynamicIsland" -> DeviceCutout.DynamicIsland(it.float("widthDp"), it.float("heightDp"), it.float("topOffsetDp"))
            "cameraHole" -> DeviceCutout.CameraHole(it.float("diameterDp"), it.float("topOffsetDp"))
            "notch" -> DeviceCutout.Notch(it.float("widthDp"), it.float("heightDp"))
            else -> error("Unknown cutout type")
        }
    }
    private fun encodeCutout(value: DeviceCutout?): JsonElement = when (value) {
        null -> JsonNull
        is DeviceCutout.Bounds -> buildJsonObject { put("type", "bounds"); put("startDp", value.startDp); put("topDp", value.topDp); put("widthDp", value.widthDp); put("heightDp", value.heightDp); value.pathData?.let { put("pathData", it) } }
        is DeviceCutout.DynamicIsland -> buildJsonObject { put("type", "dynamicIsland"); put("widthDp", value.widthDp); put("heightDp", value.heightDp); put("topOffsetDp", value.topOffsetDp) }
        is DeviceCutout.CameraHole -> buildJsonObject { put("type", "cameraHole"); put("diameterDp", value.diameterDp); put("topOffsetDp", value.topOffsetDp) }
        is DeviceCutout.Notch -> buildJsonObject { put("type", "notch"); put("widthDp", value.widthDp); put("heightDp", value.heightDp) }
    }
    private fun JsonObject.string(key: String) = getValue(key).jsonPrimitive.content
    private fun JsonObject.optionalString(key: String) = get(key)?.takeUnless { it is JsonNull }?.jsonPrimitive?.content
    private fun JsonObject.int(key: String) = getValue(key).jsonPrimitive.int
    private fun JsonObject.float(key: String) = getValue(key).jsonPrimitive.float
    private fun JsonObject.boolean(key: String) = getValue(key).jsonPrimitive.content.toBooleanStrict()
    private inline fun <reified T : Enum<T>> enum(value: String): T = enumValues<T>().firstOrNull { it.name.equals(value, true) } ?: error("Invalid ${T::class.simpleName}: $value")
}
