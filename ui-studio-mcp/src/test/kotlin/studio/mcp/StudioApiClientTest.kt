package studio.mcp

import com.sun.net.httpserver.HttpExchange
import com.sun.net.httpserver.HttpServer
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.net.InetSocketAddress
import kotlin.test.*

class StudioApiClientTest {
    private lateinit var server: HttpServer
    private lateinit var client: StudioApiClient
    private var port: Int = 0

    @BeforeTest
    fun setup() {
        server = HttpServer.create(InetSocketAddress("127.0.0.1", 0), 0)
        server.start()
        port = server.address.port
        client = StudioApiClient("http://127.0.0.1:$port")
    }

    @AfterTest
    fun teardown() {
        server.stop(0)
    }

    @Test
    fun `health returns successful response`() {
        server.createContext("/health") { exchange ->
            respond(exchange, buildJsonObject {
                put("ok", true)
                put("data", buildJsonObject { put("port", port) })
            })
        }

        val result = client.health()
        assertTrue(result["ok"]?.toString()?.toBoolean() == true)
    }

    @Test
    fun `getState returns current state`() {
        server.createContext("/state") { exchange ->
            respond(exchange, buildJsonObject {
                put("ok", true)
                put("data", buildJsonObject {
                    put("screen", "profile")
                    put("device", "pixel-standard")
                    put("theme", "light")
                })
            })
        }

        val result = client.getState()
        assertTrue(result.containsKey("data"))
    }

    @Test
    fun `getCatalog returns screens and devices`() {
        server.createContext("/catalog") { exchange ->
            respond(exchange, buildJsonObject {
                put("ok", true)
                put("data", buildJsonObject {
                    put("screens", buildJsonObject {})
                    put("devices", buildJsonObject {})
                })
            })
        }

        val result = client.getCatalog()
        assertTrue(result["ok"]?.toString()?.toBoolean() == true)
    }

    @Test
    fun `executeCommand posts command with args`() {
        server.createContext("/command") { exchange ->
            assertEquals("POST", exchange.requestMethod)
            respond(exchange, buildJsonObject {
                put("ok", true)
                put("data", buildJsonObject { put("screen", "profile") })
            })
        }

        val args = buildJsonObject { put("id", "profile") }
        val result = client.executeCommand("select-screen", args)
        assertTrue(result["ok"]?.toString()?.toBoolean() == true)
    }

    @Test
    fun `connection refused throws actionable exception`() {
        server.stop(0) // Stop server to simulate connection refused
        val exception = assertFails {
            client.health()
        }
        assertTrue(exception is StudioConnectionException)
        assertTrue(exception.message!!.contains("Is Studio running?"))
    }

    @Test
    fun `Studio error response is mapped correctly`() {
        server.createContext("/command") { exchange ->
            respond(
                exchange, buildJsonObject {
                    put("ok", false)
                    put("error", buildJsonObject {
                        put("code", "screen_not_found")
                        put("message", "Unknown screen 'nonexistent'")
                    })
                }, status = 404
            )
        }

        val exception = assertFails {
            client.executeCommand("select-screen", buildJsonObject { put("id", "nonexistent") })
        }
        assertTrue(exception is StudioErrorResponse)
        assertEquals("screen_not_found", exception.code)
        assertEquals(404, exception.statusCode)
    }

    @Test
    fun `timeout is configurable`() {
        server.createContext("/health") { exchange ->
            Thread.sleep(100) // Delay response
            respond(exchange, buildJsonObject { put("ok", true); put("data", buildJsonObject {}) })
        }

        val fastClient = StudioApiClient("http://127.0.0.1:$port", java.time.Duration.ofMillis(50))
        assertFails { fastClient.health() }
    }

    private fun respond(exchange: HttpExchange, body: JsonObject, status: Int = 200) {
        val bytes = body.toString().toByteArray()
        exchange.responseHeaders.set("Content-Type", "application/json")
        exchange.sendResponseHeaders(status, bytes.size.toLong())
        exchange.responseBody.use { it.write(bytes) }
    }
}
