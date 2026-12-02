package com.f0x1d.logfox.feature.mcp.api.domain

import com.f0x1d.logfox.feature.mcp.api.model.McpServerState
import kotlinx.coroutines.flow.StateFlow

interface GetMcpServerStateFlowUseCase {
    operator fun invoke(): StateFlow<McpServerState>
}