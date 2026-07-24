package studio.mcp

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import java.io.BufferedReader
import java.io.BufferedWriter
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.util.concurrent.CopyOnWriteArrayList
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class StudioMcpProtocolTest {
    private val json = Json { ignoreUnknownKeys = true }
    private var studio: HttpServer? = null
    private var process: Process? = null

    @AfterTest
    fun tearDown() {
        process?.destroyForcibly()
        studio?.stop(0)
    }

    @Test
    fun `stdio exposes and operates all capabilities`() {
        val commands = CopyOnWriteArrayList<String>()
        studio = fakeStudio(commands)
        val session = startMcp("http://127.0.0.1:${studio!!.address.port}")

        session.initialize()
        val tools = session.request(2, "tools/list")["result"]!!.jsonObject["tools"]!!.jsonArray
        val resources = session.request(3, "resources/list")["result"]!!.jsonObject["resources"]!!.jsonArray
        val prompts = session.request(4, "prompts/list")["result"]!!.jsonObject["prompts"]!!.jsonArray
        assertEquals(5, tools.size)
        assertEquals(9, resources.size)
        assertEquals(2, prompts.size)

        val resourceUris = listOf(
            "studio://state/current",
            "studio://catalog",
            "studio://errors",
            "studio://events",
            "studio://snapshot/latest",
            "studio://inspection/selected",
            "studio://diagnostics/violations",
            "studio://context/current",
            "studio://matrix/current",
        )
        resourceUris.forEachIndexed { index, uri ->
            val response = session.request(10 + index, "resources/read", buildJsonObject { put("uri", uri) })
            assertTrue(response.containsKey("result"), "Resource failed: $uri -> $response")
        }

        listOf("studio_ui_inspection_guide", "studio_interaction_patterns").forEachIndexed { index, name ->
            val response = session.request(20 + index, "prompts/get", buildJsonObject {
                put("name", name)
                put("arguments", buildJsonObject {})
            })
            assertTrue(response.containsKey("result"), "Prompt failed: $name -> $response")
        }

        val calls = listOf(
            "studio_control" to buildJsonObject { put("action", "get_state") },
            "studio_control" to buildJsonObject { put("action", "select_screen"); put("screen", "profile-example") },
            "studio_control" to buildJsonObject { put("action", "select_state"); put("state", "default") },
            "studio_control" to buildJsonObject { put("action", "set_device"); put("device", "pixel-standard") },
            "studio_control" to buildJsonObject { put("action", "set_theme"); put("theme", "dark") },
            "studio_control" to buildJsonObject { put("action", "back"); put("progress", 0.5) },
            "studio_interact" to buildJsonObject { put("action", "tap"); put("tag", "profile.followButton") },
            "studio_interact" to buildJsonObject { put("action", "enter_text"); put("tag", "profile.name"); put("text", "Darlin") },
            "studio_inspect" to buildJsonObject { put("action", "get_snapshot") },
            "studio_inspect" to buildJsonObject { put("action", "screenshot") },
            "studio_inspect" to buildJsonObject { put("action", "get_events") },
            "studio_inspect" to buildJsonObject { put("action", "get_errors") },
            "studio_inspect" to buildJsonObject { put("action", "select_element"); put("id", "profile.followButton") },
            "studio_inspect" to buildJsonObject { put("action", "clear_selection") },
            "studio_inspect" to buildJsonObject { put("action", "get_selected_element") },
            "studio_inspect" to buildJsonObject { put("action", "get_inspection_snapshot") },
            "studio_inspect" to buildJsonObject { put("action", "run_design_checks") },
            "studio_inspect" to buildJsonObject { put("action", "get_ai_context") },
            "studio_inspect" to buildJsonObject {
                put("action", "start_matrix_run")
                put("states", "[\"default\"]"); put("devices", "[\"pixel-standard\"]")
                put("themes", "[\"light\"]"); put("fontScales", "[1.0]")
            },
            "studio_inspect" to buildJsonObject { put("action", "get_matrix_run") },
            "studio_inspect" to buildJsonObject { put("action", "cancel_matrix_run") },
            "studio_inspect" to buildJsonObject {
                put("action", "apply_matrix_cell"); put("state", "default")
                put("device", "pixel-standard"); put("theme", "light"); put("fontScale", 1f)
            },
            "studio_inspect" to buildJsonObject { put("action", "export_matrix"); put("id", "/tmp/matrix.json") },
            "studio_scenario" to buildJsonObject { put("action", "list") },
            "studio_scenario" to buildJsonObject { put("action", "run"); put("id", "smoke") },
            "studio_scenario" to buildJsonObject { put("action", "start_recording"); put("id", "recorded") },
            "studio_scenario" to buildJsonObject { put("action", "stop_recording") },
            "studio_compare" to buildJsonObject { put("action", "capture") },
            "studio_compare" to buildJsonObject { put("action", "approve_baseline") },
            "studio_compare" to buildJsonObject { put("action", "compare") },
        )
        calls.forEachIndexed { index, (name, arguments) ->
            val response = session.request(30 + index, "tools/call", buildJsonObject {
                put("name", name)
                put("arguments", arguments)
            })
            val result = response["result"]!!.jsonObject
            assertFalse(result["isError"]!!.jsonPrimitive.content.toBoolean(), "Tool failed: $name -> $response")
        }
        assertTrue(commands.containsAll(listOf(
            "select-screen", "select-state", "set-device", "set-theme", "back",
            "tap", "enter-text", "get-snapshot", "screenshot", "list-scenarios",
            "run-scenario", "start-recording", "stop-recording", "approve-baseline", "compare",
            "start-matrix-run", "get-matrix-run", "cancel-matrix-run", "apply-matrix-cell", "export-matrix",
        )))
    }

    @Test
    fun `session remains available and returns structured error when Studio is down`() {
        val unavailablePort = ServerSocket(0).use { it.localPort }
        val session = startMcp("http://127.0.0.1:$unavailablePort")
        session.initialize()

        val response = session.request(2, "tools/call", buildJsonObject {
            put("name", "studio_control")
            put("arguments", buildJsonObject { put("action", "get_state") })
        })
        val result = response["result"]!!.jsonObject
        assertTrue(result["isError"]!!.jsonPrimitive.content.toBoolean())
        val errorText = result["content"]!!.jsonArray.first().jsonObject["text"]!!.jsonPrimitive.content
        val error = json.parseToJsonElement(errorText).jsonObject["error"]!!.jsonObject
        assertEquals("studio_unavailable", error["code"]!!.jsonPrimitive.content)
        assertTrue(error["message"]!!.jsonPrimitive.content.contains("Is Studio running?"))
        assertTrue(process!!.isAlive)
    }

    private fun fakeStudio(commands: MutableList<String>): HttpServer {
        val server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        fun endpoint(path: String, data: JsonObject = buildJsonObject {}) {
            server.createContext(path) { exchange -> respond(exchange, buildJsonObject {
                put("ok", true); put("data", data)
            }) }
        }
        endpoint("/health", buildJsonObject { put("port", server.address.port) })
        endpoint("/state", buildJsonObject { put("screen", "profile-example"); put("device", "pixel-standard") })
        endpoint("/catalog", buildJsonObject {})
        endpoint("/events", buildJsonObject {})
        endpoint("/errors", buildJsonObject {})
        endpoint("/snapshot", buildJsonObject {})
        endpoint("/inspection", buildJsonObject {})
        endpoint("/violations", buildJsonObject {})
        endpoint("/context", buildJsonObject {})
        endpoint("/matrix", buildJsonObject {})
        server.createContext("/command") { exchange ->
            val body = json.parseToJsonElement(exchange.requestBody.bufferedReader().readText()).jsonObject
            commands += body["command"]!!.jsonPrimitive.content
            respond(exchange, buildJsonObject { put("ok", true); put("data", buildJsonObject {}) })
        }
        server.start()
        return server
    }

    private fun startMcp(studioUrl: String): ProtocolSession {
        val executable = System.getProperty("studio.mcp.executable")
            ?: error("studio.mcp.executable test property is missing")
        val started = ProcessBuilder(executable)
            .apply {
                environment()["STUDIO_URL"] = studioUrl
                environment()["JAVA_HOME"] = System.getProperty("java.home")
            }
            .start()
        process = started
        Thread { started.errorStream.bufferedReader().use { it.forEachLine { _ -> } } }.apply {
            isDaemon = true
            start()
        }
        return ProtocolSession(started.inputStream.bufferedReader(), started.outputStream.bufferedWriter(), json)
    }

    private fun respond(exchange: HttpExchange, body: JsonObject) {
        val bytes = body.toString().toByteArray()
        exchange.responseHeaders.set("Content-Type", "application/json")
        exchange.sendResponseHeaders(200, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
}

private class ProtocolSession(
    private val input: BufferedReader,
    private val output: BufferedWriter,
    private val json: Json,
) {
    fun initialize() {
        val response = request(1, "initialize", buildJsonObject {
            put("protocolVersion", "2024-11-05")
            put("capabilities", buildJsonObject {})
            put("clientInfo", buildJsonObject { put("name", "protocol-test"); put("version", "1") })
        })
        assertTrue(response.containsKey("result"), "Initialize failed: $response")
        notify("notifications/initialized")
    }

    fun request(id: Int, method: String, params: JsonObject = buildJsonObject {}): JsonObject {
        send(buildJsonObject {
            put("jsonrpc", "2.0"); put("id", id); put("method", method); put("params", params)
        })
        while (true) {
            val line = input.readLine() ?: error("MCP process closed while awaiting $method")
            val response = json.parseToJsonElement(line).jsonObject
            if (response["id"]?.jsonPrimitive?.content?.toIntOrNull() == id) return response
        }
    }

    private fun notify(method: String) = send(buildJsonObject {
        put("jsonrpc", "2.0"); put("method", method)
    })

    private fun send(message: JsonObject) {
        output.write(message.toString())
        output.newLine()
        output.flush()
    }
}
