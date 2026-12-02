package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpEnabledUseCase
import javax.inject.Inject

internal class SetMcpEnabledUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : SetMcpEnabledUseCase {

    override fun invoke(enabled: Boolean) {
        mcpSettingsRepository.enabled().set(enabled)
    }
}