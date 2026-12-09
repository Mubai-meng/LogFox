package com.f0x1d.logfox.feature.mcp.impl.di

import com.f0x1d.logfox.feature.mcp.impl.resource.ActiveRecordingResource
import com.f0x1d.logfox.feature.mcp.impl.resource.McpResource
import com.f0x1d.logfox.feature.mcp.impl.resource.RecentCrashesResource
import com.f0x1d.logfox.feature.mcp.impl.resource.RecentLogsResource
import com.f0x1d.logfox.feature.mcp.impl.tool.CrashGetTool
import com.f0x1d.logfox.feature.mcp.impl.tool.CrashesListTool
import com.f0x1d.logfox.feature.mcp.impl.tool.DeviceInfoTool
import com.f0x1d.logfox.feature.mcp.impl.tool.DeviceLogsDumpTool
import com.f0x1d.logfox.feature.mcp.impl.tool.FiltersListTool
import com.f0x1d.logfox.feature.mcp.impl.tool.LogsClearTool
import com.f0x1d.logfox.feature.mcp.impl.tool.LogsQueryTool
import com.f0x1d.logfox.feature.mcp.impl.tool.LogsStatisticsTool
import com.f0x1d.logfox.feature.mcp.impl.tool.McpTool
import com.f0x1d.logfox.feature.mcp.impl.tool.RecordingLogsTool
import com.f0x1d.logfox.feature.mcp.impl.tool.RecordingsListTool
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import dagger.multibindings.IntoSet

@Module
@InstallIn(SingletonComponent::class)
internal object McpToolsModule {

    @Provides
    @IntoSet
    fun provideLogsQueryTool(tool: LogsQueryTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideLogsStatisticsTool(tool: LogsStatisticsTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideLogsClearTool(tool: LogsClearTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideDeviceLogsDumpTool(tool: DeviceLogsDumpTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideCrashesListTool(tool: CrashesListTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideCrashGetTool(tool: CrashGetTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideFiltersListTool(tool: FiltersListTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideRecordingsListTool(tool: RecordingsListTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideRecordingLogsTool(tool: RecordingLogsTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideDeviceInfoTool(tool: DeviceInfoTool): McpTool = tool

    @Provides
    @IntoSet
    fun provideRecentLogsResource(resource: RecentLogsResource): McpResource = resource

    @Provides
    @IntoSet
    fun provideRecentCrashesResource(resource: RecentCrashesResource): McpResource = resource

    @Provides
    @IntoSet
    fun provideActiveRecordingResource(resource: ActiveRecordingResource): McpResource = resource
}