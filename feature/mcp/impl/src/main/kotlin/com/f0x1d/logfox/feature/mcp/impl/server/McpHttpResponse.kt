package com.f0x1d.logfox.feature.mcp.impl.server

internal data class McpHttpResponse(
    val status: Int,
    val headers: Map<String, String> = emptyMap(),
    val body: String = "",
)