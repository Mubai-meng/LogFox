package com.f0x1d.logfox.feature.mcp.impl.domain

import com.f0x1d.logfox.feature.mcp.api.presentation.McpServerController
import com.f0x1d.logfox.feature.mcp.impl.McpServerManager
import javax.inject.Inject

internal class McpServerControllerImpl @Inject constructor(
    private val mcpServerManager: McpServerManager,
) : McpServerController {

    override fun start() {
        mcpServerManager.start()
    }
}