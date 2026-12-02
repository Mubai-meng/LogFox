package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpPortFlowUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class GetMcpPortFlowUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : GetMcpPortFlowUseCase {

    override fun invoke(): Flow<Int> = mcpSettingsRepository.port()
}