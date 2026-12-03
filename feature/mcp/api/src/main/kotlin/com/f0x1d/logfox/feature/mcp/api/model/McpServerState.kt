package com.f0x1d.logfox.feature.mcp.api.model

data class McpServerState(
    val enabled: Boolean,
    val running: Boolean,
    val port: Int,
    val endpoint: String,
    val token: String,
    val authEnabled: Boolean,
    val toolCount: Int,
)