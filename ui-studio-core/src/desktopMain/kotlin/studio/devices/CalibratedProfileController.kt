package studio.devices


import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.nio.file.Files
import java.nio.file.Path

class CalibratedProfileController(
    private val directory: Path = Path.of("device-profiles"),
) {
    var jsonText by mutableStateOf("")
    var report by mutableStateOf<ProfileValidationReport?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    init { loadSavedProfiles() }

    fun validate() { report = CalibratedProfileCodec.decode(jsonText); message = null }

    fun import(replaceImported: Boolean = false) {
        val validation = CalibratedProfileCodec.decode(jsonText)
        report = validation
        val device = validation.device ?: return
        DeviceRegistry.import(device, replaceImported).fold(
            onSuccess = {
                Files.createDirectories(directory)
                Files.writeString(directory.resolve("${device.id}.json"), jsonText)
                message = "Imported ${device.name} · ${device.calibration.accuracy}"
            },
            onFailure = { message = it.message },
        )
    }

    fun export(deviceId: String) {
        val device = DeviceRegistry.findById(deviceId) ?: return
        Files.createDirectories(directory)
        val path = directory.resolve("${device.id}.json")
        jsonText = if (DeviceRegistry.isImported(deviceId) && Files.exists(path)) {
            Files.readString(path)
        } else {
            CalibratedProfileCodec.encode(device).also { Files.writeString(path, it) }
        }
        report = CalibratedProfileCodec.decode(jsonText)
        message = "Exported ${path.toAbsolutePath()}"
    }

    private fun loadSavedProfiles() {
        if (!Files.isDirectory(directory)) return
        Files.list(directory).use { paths ->
            paths.filter { it.fileName.toString().endsWith(".json") }.forEach { path ->
                runCatching { CalibratedProfileCodec.decode(Files.readString(path)) }
                    .getOrNull()?.device?.let { DeviceRegistry.import(it) }
            }
        }
    }
}
