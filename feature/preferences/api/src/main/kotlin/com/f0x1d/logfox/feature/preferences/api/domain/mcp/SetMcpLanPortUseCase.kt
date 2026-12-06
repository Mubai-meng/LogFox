package com.f0x1d.logfox.feature.preferences.api.domain.mcp

interface SetMcpLanPortUseCase {
    operator fun invoke(port: Int)
}
