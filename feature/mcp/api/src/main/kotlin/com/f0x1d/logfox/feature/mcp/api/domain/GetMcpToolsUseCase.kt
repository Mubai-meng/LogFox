package com.f0x1d.logfox.feature.mcp.api.domain

import com.f0x1d.logfox.feature.mcp.api.model.McpToolInfo

interface GetMcpToolsUseCase {
    operator fun invoke(): List<McpToolInfo>
}