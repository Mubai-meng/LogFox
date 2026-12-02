package com.f0x1d.logfox.feature.mcp.impl.server

internal data class McpHttpRequest(
    val method: String,
    val path: String,
    val headers: Map<String, String>,
    val body: String,
) {
    fun header(name: String): String? = headers[name.lowercase()]
}