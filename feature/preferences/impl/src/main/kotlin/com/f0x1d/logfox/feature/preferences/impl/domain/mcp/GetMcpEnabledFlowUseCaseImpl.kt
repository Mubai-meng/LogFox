package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpEnabledFlowUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class GetMcpEnabledFlowUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : GetMcpEnabledFlowUseCase {

    override fun invoke(): Flow<Boolean> = mcpSettingsRepository.enabled()
}