package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.logging.api.model.LogLevel
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.google.gson.JsonObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class LogsStatisticsTool @Inject constructor(
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpTool {

    override val name = "logs_statistics"

    override val description = "Summarize the log buffer: total line count, time range, " +
        "line count per level and the most frequent tags and packages. " +
        "Use it first to decide which tag or package to query in detail."

    override val inputSchema = McpToolSchema.objectSchema(
        properties = mapOf(
            "top" to McpToolSchema.integer(
                description = "How many tags and packages to list",
                minimum = 1,
                maximum = MAX_TOP,
            ),
        ),
    )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val lines = getLogsSnapshotUseCase()

        if (lines.isEmpty()) {
            return McpToolCallResult("Log buffer is empty.")
        }

        val top = (arguments.intArgument("top") ?: DEFAULT_TOP).coerceIn(1, MAX_TOP)
        val formatter = SimpleDateFormat("MM-dd HH:mm:ss.SSS", Locale.US)

        val byLevel = lines.groupingBy(LogLine::level).eachCount()
        val byTag = lines.groupingBy(LogLine::tag).eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(top)
        val byPackage = lines.filter { it.packageName != null }
            .groupingBy { it.packageName.orEmpty() }
            .eachCount()
            .entries
            .sortedByDescending { it.value }
            .take(top)

        val first = lines.minOf(LogLine::dateAndTime)
        val last = lines.maxOf(LogLine::dateAndTime)

        return McpToolCallResult(
            text = buildString {
                append("Total: ")
                append(lines.size)
                append(" line(s) from ")
                append(formatter.format(Date(first)))
                append(" to ")
                append(formatter.format(Date(last)))
                append('\n')

                append("Levels: ")
                append(
                    LogLevel.entries.joinToString(", ") { level ->
                        "${level.letter}=${byLevel[level] ?: 0}"
                    },
                )
                append('\n')

                append("Top tags: ")
                append(byTag.joinToString(", ") { (tag, count) -> "$tag=$count" })
                append('\n')

                append("Top packages: ")
                append(
                    byPackage.joinToString(", ") { (packageName, count) ->
                        "$packageName=$count"
                    }.ifEmpty { "none" },
                )
                append('\n')
            },
        )
    }

    private companion object {
        const val DEFAULT_TOP = 15
        const val MAX_TOP = 100
    }
}