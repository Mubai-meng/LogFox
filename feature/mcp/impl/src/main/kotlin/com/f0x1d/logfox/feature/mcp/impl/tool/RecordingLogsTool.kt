package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.recordings.api.data.RecordingState
import com.f0x1d.logfox.feature.recordings.api.domain.GetActiveRecordingLogsUseCase
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class RecordingLogsTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getActiveRecordingLogsUseCase: GetActiveRecordingLogsUseCase,
) : McpTool {

    override val name = "recording_logs"

    override val description: String
        get() = context.getString(Strings.mcp_tool_recording_logs_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "keyword" to McpToolSchema.string(
                    context.getString(Strings.mcp_arg_recording_keyword),
                ),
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
        val limit = (arguments.intArgument("limit") ?: DEFAULT_LIMIT).coerceIn(1, MAX_LIMIT)
        val keyword = arguments.stringArgument("keyword")
        val newestFirst = arguments.booleanArgument("newestFirst") ?: true

        val logs = getActiveRecordingLogsUseCase(limit = limit, keyword = keyword)

        if (logs.state != RecordingState.RECORDING && logs.state != RecordingState.PAUSED) {
            return McpToolCallResult(
                text = context.getString(Strings.mcp_recording_not_active),
                isError = true,
            )
        }

        if (logs.lines.isEmpty()) {
            return McpToolCallResult(context.getString(Strings.mcp_recording_empty))
        }

        val stateText = context.getString(
            if (logs.state == RecordingState.PAUSED) {
                Strings.mcp_recording_state_paused
            } else {
                Strings.mcp_recording_state_recording
            },
        )
        val returned = if (newestFirst) logs.lines.asReversed() else logs.lines

        return McpToolCallResult(
            text = buildString {
                append(
                    context.getString(
                        Strings.mcp_recording_header,
                        stateText,
                        logs.fileName.orEmpty(),
                        logs.fileLength,
                        logs.scannedLines,
                        logs.lines.size,
                        returned.size,
                    ),
                )
                append('\n')
                returned.forEach { line ->
                    append(line)
                    append('\n')
                }
            },
        )
    }

    private companion object {
        const val DEFAULT_LIMIT = 200
        const val MAX_LIMIT = 2000
    }
}
