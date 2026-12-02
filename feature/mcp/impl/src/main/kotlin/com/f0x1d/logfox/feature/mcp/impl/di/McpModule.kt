package com.f0x1d.logfox.feature.mcp.impl.di

import com.f0x1d.logfox.feature.mcp.api.domain.GetMcpServerStateFlowUseCase
import com.f0x1d.logfox.feature.mcp.api.domain.GetMcpToolsUseCase
import com.f0x1d.logfox.feature.mcp.api.domain.SetMcpServerEnabledUseCase
import com.f0x1d.logfox.feature.mcp.api.presentation.McpServerController
import com.f0x1d.logfox.feature.mcp.impl.domain.GetMcpServerStateFlowUseCaseImpl
import com.f0x1d.logfox.feature.mcp.impl.domain.GetMcpToolsUseCaseImpl
import com.f0x1d.logfox.feature.mcp.impl.domain.McpServerControllerImpl
import com.f0x1d.logfox.feature.mcp.impl.domain.SetMcpServerEnabledUseCaseImpl
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal interface McpModule {

    @Binds
    @Singleton
    fun bindMcpServerController(impl: McpServerControllerImpl): McpServerController

    @Binds
    @Singleton
    fun bindGetMcpServerStateFlowUseCase(
        impl: GetMcpServerStateFlowUseCaseImpl,
    ): GetMcpServerStateFlowUseCase

    @Binds
    fun bindSetMcpServerEnabledUseCase(
        impl: SetMcpServerEnabledUseCaseImpl,
    ): SetMcpServerEnabledUseCase

    @Binds
    fun bindGetMcpToolsUseCase(impl: GetMcpToolsUseCaseImpl): GetMcpToolsUseCase
}