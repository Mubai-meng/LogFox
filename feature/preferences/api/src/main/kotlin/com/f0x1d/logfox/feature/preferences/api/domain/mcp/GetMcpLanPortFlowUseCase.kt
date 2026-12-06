package com.f0x1d.logfox.feature.preferences.api.domain.mcp

import kotlinx.coroutines.flow.Flow

interface GetMcpLanPortFlowUseCase {
    operator fun invoke(): Flow<Int>
}
