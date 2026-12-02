package com.f0x1d.logfox.feature.preferences.api.domain.mcp

interface SetMcpPortUseCase {
    operator fun invoke(port: Int)
}