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
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpLanHostFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpLanPortFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpPortFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpTokenUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpLanHostUseCase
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
import java.net.InetAddress
import java.security.MessageDigest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpServerManager @Inject constructor(
    private val getMcpEnabledFlowUseCase: GetMcpEnabledFlowUseCase,
    private val getMcpPortFlowUseCase: GetMcpPortFlowUseCase,
    private val getMcpLanPortFlowUseCase: GetMcpLanPortFlowUseCase,
    private val getMcpLanHostFlowUseCase: GetMcpLanHostFlowUseCase,
    private val setMcpLanHostUseCase: SetMcpLanHostUseCase,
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
            endpoint = loopbackEndpoint(DEFAULT_PORT),
            lanRunning = false,
            lanPort = DEFAULT_LAN_PORT,
            lanHost = "",
            lanEndpoint = "",
            detectedHost = "",
            token = "",
            authEnabled = true,
            toolCount = mcpToolRegistry.all.size,
        ),
    )

    val state: StateFlow<McpServerState> = mutableState.asStateFlow()

    private var collectJob: Job? = null
    private var localServer: McpHttpServer? = null
    private var lanServer: McpHttpServer? = null

    private val requestHandler = object : McpRequestHandler {
        override suspend fun handle(request: McpHttpRequest): McpHttpResponse =
            handleRequest(request)
    }

    fun start() {
        if (collectJob != null) return

        collectJob = scope.launch {
            combine(
                getMcpEnabledFlowUseCase(),
                getMcpPortFlowUseCase(),
                getMcpLanPortFlowUseCase(),
                getMcpLanHostFlowUseCase(),
                getMcpAuthEnabledFlowUseCase(),
            ) { enabled, port, lanPort, lanHost, authEnabled ->
                ServerConfig(
                    enabled = enabled,
                    port = port,
                    lanPort = lanPort,
                    lanHost = lanHost,
                    authEnabled = authEnabled,
                )
            }.collectLatest { config -> restart(config) }
        }
    }

    private suspend fun restart(config: ServerConfig) {
        stopServers()

        val token = getMcpTokenUseCase()
        val detectedHost = LanAddressResolver.detect()
        val lanHost = config.lanHost.ifBlank {
            // Pin the address the first time it is resolved, so the LAN endpoint
            // keeps the same value across restarts instead of following DHCP.
            if (detectedHost.isNotBlank()) {
                scope.launch { setMcpLanHostUseCase(detectedHost) }
            }

            detectedHost
        }

        mutableState.value = McpServerState(
            enabled = config.enabled,
            running = false,
            port = config.port,
            endpoint = loopbackEndpoint(config.port),
            lanRunning = false,
            lanPort = config.lanPort,
            lanHost = lanHost,
            lanEndpoint = lanEndpoint(lanHost, config.lanPort),
            detectedHost = detectedHost,
            token = token,
            authEnabled = config.authEnabled,
            toolCount = mcpToolRegistry.all.size,
        )

        if (!config.enabled) {
            Timber.d("MCP server is disabled")

            return
        }

        val localStarted = startLocal(config.port)
        val lanStarted = startLan(config)

        mutableState.update { state ->
            state.copy(running = localStarted, lanRunning = lanStarted)
        }

        Timber.d(
            "MCP server started: loopback=${config.port}:$localStarted, " +
                "lan=${config.lanPort}:$lanStarted",
        )
    }

    private fun startLocal(port: Int): Boolean {
        // Bind the IPv4 loopback explicitly: `InetAddress.getLoopbackAddress()`
        // may resolve to ::1, which `adb forward tcp:...` would never reach.
        val server = McpHttpServer(
            port = port,
            bindAddress = InetAddress.getByName(LOOPBACK_ADDRESS),
            handler = requestHandler,
        )

        val started = server.start()
        if (started) localServer = server

        return started
    }

    private fun startLan(config: ServerConfig): Boolean {
        if (config.lanPort == config.port) {
            Timber.w(
                "MCP LAN port ${config.lanPort} is already used by the loopback listener",
            )

            return false
        }

        // A null bind address listens on every interface, which is what other
        // devices on the same network need.
        val server = McpHttpServer(
            port = config.lanPort,
            bindAddress = null,
            handler = requestHandler,
        )

        val started = server.start()
        if (started) lanServer = server

        return started
    }

    private fun stopServers() {
        localServer?.stop()
        localServer = null

        lanServer?.stop()
        lanServer = null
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

    private data class ServerConfig(
        val enabled: Boolean,
        val port: Int,
        val lanPort: Int,
        val lanHost: String,
        val authEnabled: Boolean,
    )

    private companion object {
        const val DEFAULT_PORT = 8765
        const val DEFAULT_LAN_PORT = 8766
        const val ENDPOINT_PATH = "/mcp"
        const val HEADER_SESSION_ID = "mcp-session-id"
        const val BEARER_PREFIX = "Bearer "
        const val LOOPBACK_ADDRESS = "127.0.0.1"

        fun loopbackEndpoint(port: Int) = "http://$LOOPBACK_ADDRESS:$port$ENDPOINT_PATH"

        fun lanEndpoint(host: String, port: Int): String =
            if (host.isBlank()) "" else "http://$host:$port$ENDPOINT_PATH"
    }
}
