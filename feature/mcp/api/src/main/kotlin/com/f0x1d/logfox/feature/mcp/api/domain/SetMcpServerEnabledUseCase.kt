package com.f0x1d.logfox.feature.mcp.api.domain

interface SetMcpServerEnabledUseCase {
    operator fun invoke(enabled: Boolean)
}