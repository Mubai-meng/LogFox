package com.f0x1d.logfox.feature.mcp.impl

import com.f0x1d.logfox.core.di.IODispatcher
import com.f0x1d.logfox.feature.mcp.api.model.McpServerState
import com.f0x1d.logfox.feature.mcp.impl.protocol.McpProtocolHandler
import com.f0x1d.logfox.feature.mcp.impl.server.McpHttpRequest
import com.f0x1d.logfox.feature.mcp.impl.server.McpHttpResponse
import com.f0x1d.logfox.feature.mcp.impl.server.McpHttpServer
import com.f0x1d.logfox.feature.mcp.impl.server.McpRequestHandler
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpAuthEnabledFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpEnabledFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpPortFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpTokenUseCase
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import timber.log.Timber
import java.net.Inet4Address
import java.net.NetworkInterface
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpServerManager @Inject constructor(
    private val getMcpEnabledFlowUseCase: GetMcpEnabledFlowUseCase,
    private val getMcpPortFlowUseCase: GetMcpPortFlowUseCase,
    private val getMcpAuthEnabledFlowUseCase: GetMcpAuthEnabledFlowUseCase,
    private val getMcpTokenUseCase: GetMcpTokenUseCase,
    private val mcpProtocolHandler: McpProtocolHandler,
    private val mcpToolRegistry: McpToolRegistry,
    @IODispatcher ioDispatcher: CoroutineDispatcher,
) {

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    private val mutableState = MutableStateFlow(
        McpServerState(
            enabled = false,
            running = false,
            port = DEFAULT_PORT,
            endpoint = "",
            token = "",
            authEnabled = true,
            toolCount = mcpToolRegistry.all.size,
        ),
    )

    val state: StateFlow<McpServerState> = mutableState.asStateFlow()

    private var collectJob: Job? = null
    private var httpServer: McpHttpServer? = null

    fun start() {
        if (collectJob != null) return

        collectJob = scope.launch {
            combine(
                getMcpEnabledFlowUseCase(),
                getMcpPortFlowUseCase(),
                getMcpAuthEnabledFlowUseCase(),
            ) { enabled, port, authEnabled -> Triple(enabled, port, authEnabled) }
                .collectLatest { (enabled, port, authEnabled) ->
                    restart(enabled, port, authEnabled)
                }
        }
    }

    private suspend fun restart(enabled: Boolean, port: Int, authEnabled: Boolean) {
        httpServer?.stop()
        httpServer = null

        val token = getMcpTokenUseCase()

        mutableState.value = McpServerState(
            enabled = enabled,
            running = false,
            port = port,
            endpoint = endpointOf(port),
            token = token,
            authEnabled = authEnabled,
            toolCount = mcpToolRegistry.all.size,
        )

        if (!enabled) {
            Timber.d("MCP server is disabled")

            return
        }

        val server = McpHttpServer(
            port = port,
            handler = object : McpRequestHandler {
                override suspend fun handle(request: McpHttpRequest): McpHttpResponse =
                    handleRequest(request)
            },
        )

        val started = server.start()
        httpServer = server.takeIf { started }

        mutableState.update { state -> state.copy(running = started) }

        Timber.d("MCP server started on port $port: $started")
    }

    private suspend fun handleRequest(request: McpHttpRequest): McpHttpResponse {
        if (request.path != ENDPOINT_PATH) {
            return McpHttpResponse(
                status = 404,
                body = """{"error":"not found"}""",
            )
        }

        if (mutableState.value.authEnabled && !request.hasValidToken(getMcpTokenUseCase())) {
            return McpHttpResponse(
                status = 401,
                headers = mapOf("WWW-Authenticate" to "Bearer"),
                body = """{"error":"unauthorized"}""",
            )
        }

        return when (request.method) {
            "POST" -> handleMessage(request)

            "GET" -> McpHttpResponse(
                status = 405,
                headers = mapOf("Allow" to "POST, DELETE"),
                body = """{"error":"this server answers POST requests with JSON"}""",
            )

            "DELETE" -> {
                mcpProtocolHandler.closeSession(request.header(HEADER_SESSION_ID))

                McpHttpResponse(status = 204)
            }

            else -> McpHttpResponse(
                status = 405,
                headers = mapOf("Allow" to "POST, DELETE"),
                body = """{"error":"method not allowed"}""",
            )
        }
    }

    private suspend fun handleMessage(request: McpHttpRequest): McpHttpResponse {
        val result = mcpProtocolHandler.handle(
            body = request.body,
            sessionId = request.header(HEADER_SESSION_ID),
        )

        val body = result.body
        val sessionHeaders = buildMap {
            result.sessionId?.let { sessionId -> put(HEADER_SESSION_ID, sessionId) }
        }

        return if (body == null) {
            McpHttpResponse(status = 202, headers = sessionHeaders)
        } else {
            McpHttpResponse(
                status = 200,
                headers = sessionHeaders + ("Content-Type" to "application/json; charset=utf-8"),
                body = body,
            )
        }
    }

    private fun McpHttpRequest.hasValidToken(token: String): Boolean {
        val authorization = header("authorization") ?: return false

        if (!authorization.startsWith(BEARER_PREFIX, ignoreCase = true)) return false

        val provided = authorization.drop(BEARER_PREFIX.length).trim()

        return provided.isNotEmpty() && MessageDigest.isEqual(
            provided.toByteArray(),
            token.toByteArray(),
        )
    }

    private companion object {
        const val DEFAULT_PORT = 8765
        const val ENDPOINT_PATH = "/mcp"
        const val HEADER_SESSION_ID = "mcp-session-id"
        const val BEARER_PREFIX = "Bearer "

        fun endpointOf(port: Int) = "http://${localAddress()}:$port$ENDPOINT_PATH"

        fun localAddress(): String = runCatching {
            NetworkInterface.getNetworkInterfaces().asSequence()
                .filter { networkInterface -> networkInterface.isUp && !networkInterface.isLoopback }
                .flatMap { networkInterface -> networkInterface.inetAddresses.asSequence() }
                .filterIsInstance<Inet4Address>()
                .firstOrNull { address -> address.isSiteLocalAddress }
                ?.hostAddress
        }.getOrNull() ?: LOOPBACK_ADDRESS

        const val LOOPBACK_ADDRESS = "127.0.0.1"
    }
}