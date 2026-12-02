package com.f0x1d.logfox.feature.mcp.impl.tool

internal data class McpToolCallResult(
    val text: String,
    val isError: Boolean = false,
)