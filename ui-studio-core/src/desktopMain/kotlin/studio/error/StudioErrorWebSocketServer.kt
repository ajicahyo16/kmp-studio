package studio.error

import java.io.BufferedInputStream
import java.net.InetAddress
import java.net.ServerSocket
import java.net.Socket
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import java.util.Base64
import java.util.concurrent.CopyOnWriteArrayList
import kotlin.concurrent.thread

class StudioErrorWebSocketServer(
    private val channel: StudioErrorChannel,
    private val port: Int = System.getProperty("studio.error.websocket.port", "57322").toInt(),
) : AutoCloseable {
    private var socket: ServerSocket? = null
    private val clients = CopyOnWriteArrayList<Socket>()
    private var subscription: AutoCloseable? = null

    fun start() {
        if (socket != null) return
        val server = ServerSocket(port, 20, InetAddress.getByName("127.0.0.1"))
        socket = server
        subscription = channel.subscribe(::broadcast)
        thread(name = "studio-error-websocket", isDaemon = true) {
            while (!server.isClosed) {
                runCatching { server.accept() }.onSuccess(::handshake).onFailure {
                    if (!server.isClosed) println("[Error WebSocket] ${it.message}")
                }
            }
        }
        println("[Error WebSocket] Listening on ws://127.0.0.1:$port/errors")
    }

    private fun handshake(client: Socket) {
        thread(name = "studio-error-websocket-client", isDaemon = true) {
            runCatching {
                client.soTimeout = 10_000
                val input = BufferedInputStream(client.getInputStream())
                val request = readHeaders(input)
                require(request.lineSequence().firstOrNull()?.contains(" /errors ") == true) { "Invalid WebSocket path" }
                val key = request.lineSequence()
                    .firstOrNull { it.startsWith("Sec-WebSocket-Key:", ignoreCase = true) }
                    ?.substringAfter(':')?.trim() ?: error("Missing Sec-WebSocket-Key")
                val accept = Base64.getEncoder().encodeToString(
                    MessageDigest.getInstance("SHA-1").digest((key + WEB_SOCKET_GUID).toByteArray(StandardCharsets.UTF_8)),
                )
                val response = "HTTP/1.1 101 Switching Protocols\r\n" +
                    "Upgrade: websocket\r\nConnection: Upgrade\r\nSec-WebSocket-Accept: $accept\r\n\r\n"
                client.getOutputStream().write(response.toByteArray(StandardCharsets.UTF_8))
                client.getOutputStream().flush()
                client.soTimeout = 0
                clients += client
                send(client, "{\"type\":\"Subscribed\",\"historySize\":${channel.history.size}}")
                while (!client.isClosed && input.read() != -1) Unit
            }.onFailure { client.close() }
            clients -= client
        }
    }

    private fun readHeaders(input: BufferedInputStream): String {
        val bytes = ArrayList<Byte>()
        var matched = 0
        val ending = byteArrayOf(13, 10, 13, 10)
        while (matched < ending.size) {
            val value = input.read()
            require(value != -1 && bytes.size < 16_384) { "Invalid HTTP upgrade request" }
            bytes += value.toByte()
            matched = if (value.toByte() == ending[matched]) matched + 1 else 0
        }
        return bytes.toByteArray().toString(StandardCharsets.UTF_8)
    }

    private fun broadcast(payload: String) {
        clients.forEach { client -> if (runCatching { send(client, payload) }.isFailure) { clients -= client; client.close() } }
    }

    private fun send(client: Socket, payload: String) {
        val bytes = payload.toByteArray(StandardCharsets.UTF_8)
        val output = client.getOutputStream()
        output.write(0x81)
        when {
            bytes.size < 126 -> output.write(bytes.size)
            bytes.size <= 0xFFFF -> { output.write(126); output.write(bytes.size shr 8); output.write(bytes.size) }
            else -> { output.write(127); repeat(4) { output.write(0) }; output.write(bytes.size shr 24); output.write(bytes.size shr 16); output.write(bytes.size shr 8); output.write(bytes.size) }
        }
        output.write(bytes)
        output.flush()
    }

    override fun close() {
        subscription?.close()
        clients.forEach(Socket::close)
        clients.clear()
        socket?.close()
        socket = null
    }

    private companion object { const val WEB_SOCKET_GUID = "258EAFA5-E914-47DA-95CA-C5AB0DC85B11" }
}
