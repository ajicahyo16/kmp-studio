package studio.control

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.net.InetSocketAddress
import java.nio.charset.StandardCharsets
import java.util.concurrent.Executors
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put

data class ControlResponse(
    val status: Int = 200,
    val body: JsonObject,
)

class StudioControlServer(
    private val port: Int = System.getProperty("studio.control.port", "57321").toInt(),
    private val commandHandler: (String, JsonObject) -> ControlResponse,
    private val stateProvider: () -> JsonObject,
    private val catalogProvider: () -> JsonObject,
    private val eventsProvider: () -> JsonElement,
    private val errorsProvider: () -> JsonElement,
    private val snapshotProvider: () -> ControlResponse,
    private val inspectionProvider: () -> ControlResponse = { error(409, "inspection_unavailable", "No inspection snapshot has been captured") },
    private val violationsProvider: () -> ControlResponse = { error(409, "violations_unavailable", "No design checks have run") },
    private val contextProvider: () -> ControlResponse = { error(409, "context_unavailable", "No AI context is available") },
    private val matrixProvider: () -> ControlResponse = { error(409, "matrix_unavailable", "No matrix run is available") },
) : AutoCloseable {
    private val json = Json { ignoreUnknownKeys = true }
    private var server: HttpServer? = null

    fun start() {
        if (server != null) return
        val created = HttpServer.create(InetSocketAddress("127.0.0.1", port), 0)
        created.executor = Executors.newCachedThreadPool { task ->
            Thread(task, "studio-control-api").apply { isDaemon = true }
        }
        created.createContext("/health") { it.respond(200, ok { put("port", port) }) }
        created.createContext("/state") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(200, ok(stateProvider())) }
        }
        created.createContext("/catalog") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(200, ok(catalogProvider())) }
        }
        created.createContext("/events") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(200, ok { put("events", eventsProvider()) }) }
        }
        created.createContext("/errors") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(200, ok { put("errors", errorsProvider()) }) }
        }
        created.createContext("/snapshot") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(snapshotProvider()) }
        }
        created.createContext("/inspection") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(inspectionProvider()) }
        }
        created.createContext("/violations") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(violationsProvider()) }
        }
        created.createContext("/context") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(contextProvider()) }
        }
        created.createContext("/matrix") { exchange ->
            exchange.requireMethod("GET") { exchange.respond(matrixProvider()) }
        }
        created.createContext("/command") { exchange ->
            exchange.requireMethod("POST") {
                val response = runCatching {
                    val request = json.parseToJsonElement(exchange.requestBody.bufferedReader().readText()).jsonObject
                    val command = request["command"]?.jsonPrimitive?.content
                        ?: return@runCatching error(400, "missing_command", "Field 'command' is required")
                    val args = request["args"] as? JsonObject ?: JsonObject(emptyMap())
                    commandHandler(command, args)
                }.getOrElse { error(400, "invalid_request", it.message ?: "Invalid JSON request") }
                exchange.respond(response)
            }
        }
        created.start()
        server = created
        println("[Control API] Listening on http://127.0.0.1:$port")
    }

    override fun close() {
        server?.stop(0)
        server = null
    }

    private fun HttpExchange.requireMethod(expected: String, block: () -> Unit) {
        if (requestMethod != expected) respond(error(405, "method_not_allowed", "Use $expected")) else block()
    }

    private fun HttpExchange.respond(response: ControlResponse) = respond(response.status, response.body)

    private fun HttpExchange.respond(status: Int, body: JsonObject) {
        val bytes = body.toString().toByteArray(StandardCharsets.UTF_8)
        responseHeaders.set("Content-Type", "application/json; charset=utf-8")
        responseHeaders.set("Cache-Control", "no-store")
        sendResponseHeaders(status, bytes.size.toLong())
        responseBody.use { it.write(bytes) }
    }
}

fun ok(data: JsonObject = JsonObject(emptyMap())) = buildJsonObject {
    put("ok", true)
    put("data", data)
}

fun ok(builder: kotlinx.serialization.json.JsonObjectBuilder.() -> Unit) = ok(buildJsonObject(builder))

fun error(status: Int, code: String, message: String) = ControlResponse(status, buildJsonObject {
    put("ok", false)
    put("error", buildJsonObject {
        put("code", code)
        put("message", message)
    })
})
