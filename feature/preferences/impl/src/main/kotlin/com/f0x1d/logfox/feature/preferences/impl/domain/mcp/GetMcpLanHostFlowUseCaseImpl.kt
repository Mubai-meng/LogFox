package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpLanHostFlowUseCase
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

internal class GetMcpLanHostFlowUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : GetMcpLanHostFlowUseCase {

    override fun invoke(): Flow<String> = mcpSettingsRepository.lanHost()
}
