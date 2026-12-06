package com.f0x1d.logfox.feature.preferences.api.domain.mcp

import kotlinx.coroutines.flow.Flow

interface GetMcpLanHostFlowUseCase {
    operator fun invoke(): Flow<String>
}
