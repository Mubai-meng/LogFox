package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.GetMcpTokenUseCase
import java.util.UUID
import javax.inject.Inject

internal class GetMcpTokenUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : GetMcpTokenUseCase {

    override fun invoke(): String {
        val token = mcpSettingsRepository.token()

        return token.value.ifBlank {
            UUID.randomUUID().toString().also { token.set(it) }
        }
    }
}