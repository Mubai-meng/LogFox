package com.f0x1d.logfox.feature.preferences.impl.domain.mcp

import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpLanHostUseCase
import javax.inject.Inject

internal class SetMcpLanHostUseCaseImpl @Inject constructor(
    private val mcpSettingsRepository: McpSettingsRepository,
) : SetMcpLanHostUseCase {

    override fun invoke(host: String) {
        // An empty value means "no address pinned yet": the server detects the
        // current LAN address once and stores it, so the endpoint stays stable.
        mcpSettingsRepository.lanHost().set(normalize(host))
    }

    /**
     * Keeps only the host part, so pasting a whole `http://1.2.3.4:8766/mcp`
     * endpoint does not end up as a broken address.
     */
    private fun normalize(host: String): String {
        val trimmed = host.trim()

        if (trimmed.isEmpty()) return ""

        val withoutScheme = when {
            trimmed.startsWith(HTTP_PREFIX, ignoreCase = true) ->
                trimmed.substring(HTTP_PREFIX.length)

            trimmed.startsWith(HTTPS_PREFIX, ignoreCase = true) ->
                trimmed.substring(HTTPS_PREFIX.length)

            else -> trimmed
        }

        return withoutScheme
            .substringBefore('/')
            .substringBefore(' ')
            .substringBefore(':')
            .trim()
    }

    private companion object {
        const val HTTP_PREFIX = "http://"
        const val HTTPS_PREFIX = "https://"
    }
}
