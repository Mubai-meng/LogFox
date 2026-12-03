package com.f0x1d.logfox.feature.preferences.api.domain.mcp

interface SetMcpAuthEnabledUseCase {
    operator fun invoke(enabled: Boolean)
}