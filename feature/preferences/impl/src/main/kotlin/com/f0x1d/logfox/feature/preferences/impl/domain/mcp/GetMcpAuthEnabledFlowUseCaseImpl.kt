package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpAuthEnabledFlowUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class GetMcpAuthEnabledFlowUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : GetMcpAuthEnabledFlowUseCase {

    override fun invoke(): Flow<Boolean> = mcpSettingsRepository.authEnabled()
}