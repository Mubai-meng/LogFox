package com.f0x1d.logfox.feature.preferences.api.domain.mcp

import kotlinx.coroutines.flow.Flow

interface GetMcpAuthEnabledFlowUseCase {
    operator fun invoke(): Flow<Boolean>
}