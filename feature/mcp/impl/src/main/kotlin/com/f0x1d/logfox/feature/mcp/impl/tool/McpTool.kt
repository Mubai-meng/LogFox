package com.f0x1d.logfox.feature.mcp.impl.tool

import com.google.gson.JsonObject

internal interface McpTool {
    val name: String
    val description: String
    val inputSchema: JsonObject

    suspend fun call(arguments: JsonObject): McpToolCallResult
}