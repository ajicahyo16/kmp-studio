package studio.mcp

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

/**
 * Exception types for Studio API errors
 */
open class StudioApiException(message: String, cause: Throwable? = null) : Exception(message, cause)

class StudioConnectionException(message: String, cause: Throwable? = null) : StudioApiException(message, cause)
class StudioTimeoutException(message: String) : StudioApiException(message)
class StudioHttpException(val statusCode: Int, message: String) : StudioApiException(message)
class StudioErrorResponse(
    val code: String,
    val statusCode: Int,
    message: String,
) : StudioApiException(message)

/**
 * Typed HTTP client for Studio Control API
 */
class StudioApiClient(
    private val baseUrl: String = "http://127.0.0.1:57321",
    private val timeout: Duration = Duration.ofSeconds(30)
) {
    private val httpClient = HttpClient.newBuilder()
        .connectTimeout(timeout)
        .build()
    
    private val json = Json { ignoreUnknownKeys = true }

    /**
     * Check if Studio is running and healthy
     */
    fun health(): JsonObject {
        return getJson("/health")
    }

    /**
     * Get current Studio state (screen, device, theme, etc.)
     */
    fun getState(): JsonObject {
        return getJson("/state")
    }

    /**
     * Get catalog of available screens, devices, and themes
     */
    fun getCatalog(): JsonObject {
        return getJson("/catalog")
    }

    /**
     * Get recent events
     */
    fun getEvents(): JsonElement {
        return getJson("/events")
    }

    /**
     * Get runtime errors
     */
    fun getErrors(): JsonElement {
        return getJson("/errors")
    }

    /**
     * Get semantic snapshot
     */
    fun getSnapshot(): JsonObject {
        return getJson("/snapshot")
    }

    fun getInspection(): JsonObject = getJson("/inspection")

    fun getViolations(): JsonObject = getJson("/violations")

    fun getContext(): JsonObject = getJson("/context")

    fun getMatrix(): JsonObject = getJson("/matrix")

    /**
     * Execute a command (POST /command)
     */
    fun executeCommand(command: String, args: JsonObject = JsonObject(emptyMap())): JsonObject {
        val payload = buildJsonObject {
            put("command", command)
            put("args", args)
        }
        return postJson("/command", payload)
    }

    private fun getJson(path: String): JsonObject {
        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl$path"))
            .timeout(timeout)
            .GET()
            .build()

        return executeRequest(request)
    }

    private fun postJson(path: String, body: JsonObject): JsonObject {
        val request = HttpRequest.newBuilder()
            .uri(URI.create("$baseUrl$path"))
            .timeout(timeout)
            .header("Content-Type", "application/json")
            .POST(HttpRequest.BodyPublishers.ofString(body.toString()))
            .build()

        return executeRequest(request)
    }

    private fun executeRequest(request: HttpRequest): JsonObject {
        val response = try {
            httpClient.send(request, HttpResponse.BodyHandlers.ofString())
        } catch (e: java.net.ConnectException) {
            throw StudioConnectionException(
                "Could not connect to Studio at $baseUrl. Is Studio running? Start it with: ./gradlew :ui-studio-app:run",
                e
            )
        } catch (e: java.net.http.HttpTimeoutException) {
            throw StudioTimeoutException("Request to Studio timed out after ${timeout.seconds}s")
        } catch (e: Exception) {
            throw StudioConnectionException("Failed to communicate with Studio: ${e.message}", e)
        }

        // Parse the envelope before checking status so Studio error codes are
        // preserved for non-2xx responses such as screen_not_found (404).
        val jsonResponse = try {
            json.parseToJsonElement(response.body()).jsonObject
        } catch (e: Exception) {
            if (response.statusCode() !in 200..299) {
                throw StudioHttpException(
                    response.statusCode(),
                    "Studio returned HTTP ${response.statusCode()}: ${response.body()}"
                )
            }
            throw StudioApiException("Invalid JSON response from Studio: ${e.message}", e)
        }

        // Check for Studio error envelope
        val ok = jsonResponse["ok"]?.jsonPrimitive?.content?.toBoolean() ?: true
        if (!ok) {
            val error = jsonResponse["error"]?.jsonObject
            val code = error?.get("code")?.jsonPrimitive?.content ?: "unknown_error"
            val message = error?.get("message")?.jsonPrimitive?.content ?: "Unknown error"
            throw StudioErrorResponse(code, response.statusCode(), message)
        }

        if (response.statusCode() !in 200..299) {
            throw StudioHttpException(
                response.statusCode(),
                "Studio returned HTTP ${response.statusCode()}: ${response.body()}"
            )
        }

        return jsonResponse
    }
}
