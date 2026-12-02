package com.f0x1d.logfox.feature.mcp.impl.server

internal interface McpRequestHandler {
    suspend fun handle(request: McpHttpRequest): McpHttpResponse
}