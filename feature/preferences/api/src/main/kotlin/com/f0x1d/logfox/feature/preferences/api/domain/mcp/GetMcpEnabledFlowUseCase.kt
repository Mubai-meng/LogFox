package com.f0x1d.logfox.feature.preferences.api.domain.mcp

import kotlinx.coroutines.flow.Flow

interface GetMcpEnabledFlowUseCase {
    operator fun invoke(): Flow<Boolean>
}