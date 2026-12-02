package com.f0x1d.logfox.feature.mcp.impl.domain

import com.f0x1d.logfox.feature.mcp.api.domain.GetMcpToolsUseCase
import com.f0x1d.logfox.feature.mcp.api.model.McpToolInfo
import com.f0x1d.logfox.feature.mcp.impl.McpToolRegistry
import javax.inject.Inject

internal class GetMcpToolsUseCaseImpl @Inject constructor(
    private val mcpToolRegistry: McpToolRegistry,
) : GetMcpToolsUseCase {

    override fun invoke(): List<McpToolInfo> = mcpToolRegistry.all.map { tool ->
        McpToolInfo(
            name = tool.name,
            description = tool.description,
        )
    }
}