package com.f0x1d.logfox.feature.mcp.impl.protocol

internal data class McpProtocolResult(
    val body: String?,
    val sessionId: String? = null,
)