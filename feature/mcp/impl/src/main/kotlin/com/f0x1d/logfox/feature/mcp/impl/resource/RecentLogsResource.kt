package com.f0x1d.logfox.feature.mcp.impl.resource

import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.mcp.impl.tool.LogLineText
import javax.inject.Inject

internal class RecentLogsResource @Inject constructor(
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpResource {

    override val uri = "logfox://logs/recent"

    override val name = "Recent logs"

    override val description = "The last $LINE_COUNT log lines LogFox holds in memory."

    override val mimeType = "text/plain"

    override suspend fun read(): String {
        val lines = getLogsSnapshotUseCase()

        if (lines.isEmpty()) return "Log buffer is empty."

        val formatter = LogLineText.formatter()

        return lines.takeLast(LINE_COUNT).joinToString(separator = "\n") { line ->
            LogLineText.format(line, formatter)
        }
    }

    private companion object {
        const val LINE_COUNT = 100
    }
}