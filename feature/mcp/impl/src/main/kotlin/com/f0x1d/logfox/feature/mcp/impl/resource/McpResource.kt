package com.f0x1d.logfox.feature.mcp.impl.resource

internal interface McpResource {
    val uri: String
    val name: String
    val description: String
    val mimeType: String

    suspend fun read(): String
}