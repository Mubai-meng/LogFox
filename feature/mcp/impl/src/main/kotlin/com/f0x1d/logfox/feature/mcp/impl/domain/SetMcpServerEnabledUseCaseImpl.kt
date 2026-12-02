package com.f0x1d.logfox.feature.mcp.impl.domain

import com.f0x1d.logfox.feature.mcp.api.domain.SetMcpServerEnabledUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpEnabledUseCase
import javax.inject.Inject

internal class SetMcpServerEnabledUseCaseImpl @Inject constructor(
    private val setMcpEnabledUseCase: SetMcpEnabledUseCase,
) : SetMcpServerEnabledUseCase {

    override fun invoke(enabled: Boolean) {
        setMcpEnabledUseCase(enabled)
    }
}