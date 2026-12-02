package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.logging.api.model.LogLevel
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class LogsQueryTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpTool {

    override val name = "logs_query"

    override val description: String
        get() = context.getString(Strings.mcp_tool_logs_query_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "levels" to McpToolSchema.stringArray(
                    context.getString(Strings.mcp_arg_levels),
                ),
                "tag" to McpToolSchema.string(context.getString(Strings.mcp_arg_tag)),
                "packageName" to McpToolSchema.string(context.getString(Strings.mcp_arg_package)),
                "pid" to McpToolSchema.string(context.getString(Strings.mcp_arg_pid)),
                "keyword" to McpToolSchema.string(context.getString(Strings.mcp_arg_keyword)),
                "since" to McpToolSchema.integer(context.getString(Strings.mcp_arg_since)),
                "limit" to McpToolSchema.integer(
                    description = context.getString(Strings.mcp_arg_limit),
                    minimum = 1,
                    maximum = MAX_LIMIT,
                ),
                "newestFirst" to McpToolSchema.boolean(
                    context.getString(Strings.mcp_arg_newest_first),
                ),
            ),
        )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val allLines = getLogsSnapshotUseCase()

        val levels = arguments.stringListArgument("levels")
            ?.mapNotNull { value ->
                LogLevel.entries.firstOrNull { level ->
                    level.letter.equals(value, ignoreCase = true) ||
                        level.name.equals(value, ignoreCase = true)
                }
            }
            ?.toSet()
            ?.takeIf { it.isNotEmpty() }

        val tag = arguments.stringArgument("tag")
        val packageName = arguments.stringArgument("packageName")
        val pid = arguments.stringArgument("pid")
        val keyword = arguments.stringArgument("keyword")
        val since = arguments.longArgument("since")
        val limit = (arguments.intArgument("limit") ?: DEFAULT_LIMIT).coerceIn(1, MAX_LIMIT)
        val newestFirst = arguments.booleanArgument("newestFirst") ?: true

        val matched = allLines.filter { line ->
            matches(line, levels, tag, packageName, pid, keyword, since)
        }

        if (matched.isEmpty()) {
            return McpToolCallResult(
                text = context.getString(Strings.mcp_logs_empty, allLines.size),
            )
        }

        val ordered = if (newestFirst) matched.asReversed() else matched
        val returned = ordered.take(limit)

        val formatter = LogLineText.formatter()

        return McpToolCallResult(
            text = buildString {
                append(
                    context.getString(
                        Strings.mcp_logs_header,
                        allLines.size,
                        matched.size,
                        returned.size,
                    ),
                )
                append('\n')
                returned.forEach { line ->
                    append(LogLineText.format(line, formatter))
                    append('\n')
                }
            },
        )
    }

    private fun matches(
        line: LogLine,
        levels: Set<LogLevel>?,
        tag: String?,
        packageName: String?,
        pid: String?,
        keyword: String?,
        since: Long?,
    ): Boolean {
        if (levels != null && line.level !in levels) return false
        if (tag != null && !line.tag.contains(tag, ignoreCase = true)) return false
        if (packageName != null && line.packageName != packageName) return false
        if (pid != null && line.pid != pid) return false
        if (since != null && line.dateAndTime < since) return false
        if (keyword != null &&
            !line.tag.contains(keyword, ignoreCase = true) &&
            !line.content.contains(keyword, ignoreCase = true)
        ) {
            return false
        }

        return true
    }

    private companion object {
        const val DEFAULT_LIMIT = 200
        const val MAX_LIMIT = 2000
    }
}