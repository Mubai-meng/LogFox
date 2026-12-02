package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.logging.api.domain.GetLogsSnapshotUseCase
import com.f0x1d.logfox.feature.logging.api.model.LogLevel
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.google.gson.JsonObject
import javax.inject.Inject

internal class LogsQueryTool @Inject constructor(
    private val getLogsSnapshotUseCase: GetLogsSnapshotUseCase,
) : McpTool {

    override val name = "logs_query"

    override val description = "Query the log lines LogFox currently holds in memory. " +
        "Supports filtering by level, tag, package name, pid, keyword and timestamp, " +
        "so a whole crash report can be narrowed down before reading it."

    override val inputSchema = McpToolSchema.objectSchema(
        properties = mapOf(
            "levels" to McpToolSchema.stringArray(
                "Only keep lines of these log levels: V, D, I, W, E, F",
            ),
            "tag" to McpToolSchema.string("Case-insensitive substring of the log tag"),
            "packageName" to McpToolSchema.string("Exact package name the line belongs to"),
            "pid" to McpToolSchema.string("Exact process id"),
            "keyword" to McpToolSchema.string("Case-insensitive substring searched in tag and content"),
            "since" to McpToolSchema.integer("Keep only lines emitted at or after this Unix epoch time in milliseconds"),
            "limit" to McpToolSchema.integer(
                description = "Maximum number of lines to return",
                minimum = 1,
                maximum = MAX_LIMIT,
            ),
            "newestFirst" to McpToolSchema.boolean("Return the newest lines first, defaults to true"),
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
                text = "No log line matched. Buffer holds ${allLines.size} line(s).",
            )
        }

        val ordered = if (newestFirst) matched.asReversed() else matched
        val returned = ordered.take(limit)

        val formatter = LogLineText.formatter()

        return McpToolCallResult(
            text = buildString {
                append("Buffer: ")
                append(allLines.size)
                append(" line(s), matched: ")
                append(matched.size)
                append(", returned: ")
                append(returned.size)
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