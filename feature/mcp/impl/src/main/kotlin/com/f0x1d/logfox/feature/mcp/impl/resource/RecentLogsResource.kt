package com.f0x1d.logfox.feature.mcp.impl.resource

import android.content.Context
import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.mcp.impl.tool.LogLineText
import com.f0x1d.logfox.feature.strings.Strings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class RecentLogsResource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpResource {

    override val uri = "logfox://logs/recent"

    override val name: String
        get() = context.getString(Strings.mcp_resource_recent_logs)

    override val description: String
        get() = context.getString(Strings.mcp_resource_recent_logs_desc, LINE_COUNT)

    override val mimeType = "text/plain"

    override suspend fun read(): String {
        val lines = getLogsSnapshotUseCase()

        if (lines.isEmpty()) return context.getString(Strings.mcp_resource_logs_empty)

        val formatter = LogLineText.formatter()

        return lines.takeLast(LINE_COUNT).joinToString(separator = "\n") { line ->
            LogLineText.format(line, formatter)
        }
    }

    private companion object {
        const val LINE_COUNT = 100
    }
}