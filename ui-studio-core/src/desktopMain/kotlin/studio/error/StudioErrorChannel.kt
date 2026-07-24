package studio.error

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import java.nio.file.Files
import java.nio.file.Path
import java.time.Instant
import java.util.UUID
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import studio.canvas.PreviewError
import studio.control.ControlResponse
import studio.control.ok

@Serializable
data class StudioRuntimeError(
    val id: String = UUID.randomUUID().toString(),
    val type: String,
    val screen: String? = null,
    val state: String? = null,
    val exception: String,
    val message: String,
    val source: String? = null,
    val stackTrace: List<String> = emptyList(),
    val timestamp: String = Instant.now().toString(),
)

class StudioErrorChannel(private val capacity: Int = 100) {
    private val json = Json { prettyPrint = true }
    private val listeners = linkedSetOf<(String) -> Unit>()

    var history: List<StudioRuntimeError> by mutableStateOf(emptyList())
        private set

    @Synchronized
    fun publish(error: StudioRuntimeError) {
        history = (listOf(error) + history).take(capacity)
        val payload = json.encodeToString(error)
        listeners.toList().forEach { listener -> runCatching { listener(payload) } }
    }

    fun publish(error: PreviewError) {
        val frames = error.exception.stackTrace
        val sourceFrame = frames.firstOrNull { it.fileName?.endsWith(".kt") == true } ?: frames.firstOrNull()
        publish(StudioRuntimeError(
            type = "PreviewCrash",
            screen = error.screenName,
            state = error.stateId,
            exception = error.exception::class.simpleName ?: "Throwable",
            message = error.message,
            source = sourceFrame?.let { "${it.fileName}:${it.lineNumber}" },
            stackTrace = error.stackTrace.lines(),
            timestamp = Instant.ofEpochMilli(error.timestamp).toString(),
        ))
    }

    @Synchronized fun clear() { history = emptyList() }

    @Synchronized
    fun subscribe(listener: (String) -> Unit): AutoCloseable {
        listeners += listener
        return AutoCloseable { synchronized(this) { listeners -= listener } }
    }

    fun export(path: Path = Path.of("studio-errors", "errors-${System.currentTimeMillis()}.json")): Path {
        val target = path.toAbsolutePath().normalize()
        target.parent?.let(Files::createDirectories)
        Files.writeString(target, json.encodeToString(history))
        return target
    }

    fun jsonArray() = buildJsonArray {
        history.forEach { error -> add(Json.parseToJsonElement(json.encodeToString(error))) }
    }

    fun handle(command: String, args: JsonObject): ControlResponse? = when (command) {
        "report-error" -> {
            val message = args["message"]?.jsonPrimitive?.contentOrNull
                ?: return studio.control.error(400, "missing_argument", "Argument 'message' is required")
            publish(StudioRuntimeError(
                type = args["type"]?.jsonPrimitive?.contentOrNull ?: "RuntimeError",
                screen = args["screen"]?.jsonPrimitive?.contentOrNull,
                state = args["state"]?.jsonPrimitive?.contentOrNull,
                exception = args["exception"]?.jsonPrimitive?.contentOrNull ?: "ReportedError",
                message = message,
                source = args["source"]?.jsonPrimitive?.contentOrNull,
            ))
            ControlResponse(body = ok { put("reported", true); put("count", history.size) })
        }
        "get-errors" -> ControlResponse(body = ok { put("errors", jsonArray()) })
        "clear-errors" -> { clear(); ControlResponse(body = ok { put("cleared", true) }) }
        "export-errors" -> {
            val requested = args["output"]?.jsonPrimitive?.contentOrNull?.takeIf(String::isNotBlank)
            val path = export(requested?.let(Path::of) ?: Path.of("studio-errors", "errors-${System.currentTimeMillis()}.json"))
            ControlResponse(body = ok { put("output", path.toString()); put("count", history.size) })
        }
        else -> null
    }
}
