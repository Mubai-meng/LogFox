package com.f0x1d.logfox.feature.mcp.impl.server

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.OutputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket

internal class McpHttpServer(
    private val port: Int,
    /**
     * Address to bind to. Loopback keeps the listener on this device only,
     * while `null` binds every interface so other devices on the LAN can connect.
     */
    private val bindAddress: InetAddress? = null,
    private val handler: McpRequestHandler,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private var serverSocket: ServerSocket? = null
    private var acceptJob: Job? = null

    val isRunning: Boolean get() = serverSocket != null

    fun start(): Boolean {
        if (serverSocket != null) return true

        return try {
            val socket = ServerSocket().apply {
                reuseAddress = true
                bind(InetSocketAddress(bindAddress, port))
            }

            serverSocket = socket
            acceptJob = scope.launch { acceptLoop(socket) }

            true
        } catch (throwable: Throwable) {
            Timber.w(throwable, "Unable to start MCP server on $bindAddress:$port")

            false
        }
    }

    fun stop() {
        acceptJob?.cancel()
        acceptJob = null

        runCatching { serverSocket?.close() }
        serverSocket = null

        scope.cancel()
    }

    private suspend fun acceptLoop(socket: ServerSocket) {
        while (currentCoroutineContext().isActive) {
            val client = try {
                socket.accept()
            } catch (throwable: Throwable) {
                break
            }

            scope.launch { handleClient(client) }
        }
    }

    private suspend fun handleClient(client: Socket) {
        try {
            client.soTimeout = SOCKET_TIMEOUT_MILLIS

            val request = try {
                HttpRequestReader.read(client.getInputStream())
            } catch (throwable: Throwable) {
                Timber.w(throwable, "Unable to read MCP request")

                null
            }

            val response = if (request == null) {
                McpHttpResponse(status = 400, body = """{"error":"bad request"}""")
            } else {
                try {
                    handler.handle(request)
                } catch (throwable: Throwable) {
                    Timber.w(throwable, "MCP request failed")

                    McpHttpResponse(
                        status = 500,
                        body = """{"error":"internal error"}""",
                    )
                }
            }

            writeResponse(client.getOutputStream(), response)
        } catch (throwable: Throwable) {
            Timber.w(throwable, "MCP connection failed")
        } finally {
            runCatching { client.close() }
        }
    }

    private fun writeResponse(output: OutputStream, response: McpHttpResponse) {
        val bodyBytes = response.body.toByteArray(Charsets.UTF_8)

        val head = buildString {
            append("HTTP/1.1 ")
            append(response.status)
            append(' ')
            append(reason(response.status))
            append("\r\n")
            append("Content-Length: ")
            append(bodyBytes.size)
            append("\r\n")
            append("Connection: close\r\n")

            if (bodyBytes.isNotEmpty() &&
                response.headers.keys.none { name -> name.equals("Content-Type", ignoreCase = true) }
            ) {
                append("Content-Type: application/json; charset=utf-8\r\n")
            }

            response.headers.forEach { (name, value) ->
                append(name)
                append(": ")
                append(value)
                append("\r\n")
            }

            append("\r\n")
        }

        output.write(head.toByteArray(Charsets.UTF_8))

        if (bodyBytes.isNotEmpty()) output.write(bodyBytes)

        output.flush()
    }

    private fun reason(status: Int): String = when (status) {
        200 -> "OK"
        202 -> "Accepted"
        204 -> "No Content"
        400 -> "Bad Request"
        401 -> "Unauthorized"
        404 -> "Not Found"
        405 -> "Method Not Allowed"
        413 -> "Payload Too Large"
        else -> "Internal Server Error"
    }

    private companion object {
        const val SOCKET_TIMEOUT_MILLIS = 15_000
    }
}