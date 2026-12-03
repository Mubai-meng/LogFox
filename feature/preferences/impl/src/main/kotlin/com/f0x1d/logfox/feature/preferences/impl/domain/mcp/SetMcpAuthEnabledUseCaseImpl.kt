package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpAuthEnabledUseCase
import javax.inject.Inject

internal class SetMcpAuthEnabledUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : SetMcpAuthEnabledUseCase {

    override fun invoke(enabled: Boolean) {
        mcpSettingsRepository.authEnabled().set(enabled)
    }
}