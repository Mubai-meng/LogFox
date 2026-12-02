package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.logging.api.model.LogLevel
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class LogsStatisticsTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpTool {

    override val name = "logs_statistics"

    override val description: String
        get() = context.getString(Strings.mcp_tool_logs_statistics_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "top" to McpToolSchema.integer(
                    description = context.getString(Strings.mcp_arg_top),
                    minimum = 1,
                    maximum = MAX_TOP,
                ),
            ),
        )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val lines = getLogsSnapshotUseCase()

        if (lines.isEmpty()) {
            return McpToolCallResult(context.getString(Strings.mcp_logs_stats_empty))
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

        val levels = LogLevel.entries.joinToString(", ") { level ->
            "${level.letter}=${byLevel[level] ?: 0}"
        }
        val tags = byTag.joinToString(", ") { (tag, count) -> "$tag=$count" }
        val packages = byPackage.joinToString(", ") { (packageName, count) ->
            "$packageName=$count"
        }.ifEmpty { "-" }

        return McpToolCallResult(
            text = buildString {
                append(
                    context.getString(
                        Strings.mcp_logs_stats_total,
                        lines.size,
                        formatter.format(Date(first)),
                        formatter.format(Date(last)),
                    ),
                )
                append('\n')
                append(context.getString(Strings.mcp_logs_stats_levels, levels))
                append('\n')
                append(context.getString(Strings.mcp_logs_stats_top_tags, tags))
                append('\n')
                append(context.getString(Strings.mcp_logs_stats_top_packages, packages))
                append('\n')
            },
        )
    }

    private companion object {
        const val DEFAULT_TOP = 15
        const val MAX_TOP = 100
    }
}