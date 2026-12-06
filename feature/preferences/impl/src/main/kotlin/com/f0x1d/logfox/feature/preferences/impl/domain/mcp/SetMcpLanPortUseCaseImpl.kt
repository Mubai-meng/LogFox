package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpLanPortUseCase
import javax.inject.Inject

internal class SetMcpLanPortUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : SetMcpLanPortUseCase {

    override fun invoke(port: Int) {
        mcpSettingsRepository.lanPort().set(port.coerceIn(MIN_PORT, MAX_PORT))
    }

    private companion object {
        const val MIN_PORT = 1024
        const val MAX_PORT = 65535
    }
}
