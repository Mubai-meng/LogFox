package com.f0x1d.logfox.feature.preferences.api.domain.mcp

interface SetMcpLanHostUseCase {
    operator fun invoke(host: String)
}
