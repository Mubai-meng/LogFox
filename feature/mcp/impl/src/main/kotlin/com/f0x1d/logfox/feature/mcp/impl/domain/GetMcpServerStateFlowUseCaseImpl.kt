package com.f0x1d.logfox.feature.mcp.impl.domain

import com.f0x1d.logfox.feature.mcp.api.domain.GetMcpServerStateFlowUseCase
import com.f0x1d.logfox.feature.mcp.api.model.McpServerState
import com.f0x1d.logfox.feature.mcp.impl.McpServerManager
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

internal class GetMcpServerStateFlowUseCaseImpl @Inject constructor(
    private val mcpServerManager: McpServerManager,
) : GetMcpServerStateFlowUseCase {

    override fun invoke(): StateFlow<McpServerState> = mcpServerManager.state
}