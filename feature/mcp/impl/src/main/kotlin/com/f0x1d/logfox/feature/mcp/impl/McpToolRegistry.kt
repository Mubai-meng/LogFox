package com.f0x1d.logfox.feature.mcp.impl

import com.f0x1d.logfox.feature.mcp.impl.tool.McpTool
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpToolRegistry @Inject constructor(
    tools: Set<@JvmSuppressWildcards McpTool>,
) {

    val all: List<McpTool> = tools.sortedBy { tool -> tool.name }

    fun find(name: String): McpTool? = all.firstOrNull { tool -> tool.name == name }
}