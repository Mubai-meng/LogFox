package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.crashes.api.domain.GetCrashAndLogByIdFlowUseCase
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class CrashGetTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getCrashAndLogByIdFlowUseCase: GetCrashAndLogByIdFlowUseCase,
) : McpTool {

    override val name = "crash_get"

    override val description: String
        get() = context.getString(Strings.mcp_tool_crash_get_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "id" to McpToolSchema.integer(
                    context.getString(Strings.mcp_arg_crash_id),
                ),
                "logLimit" to McpToolSchema.integer(
                    description = context.getString(Strings.mcp_arg_log_limit),
                    minimum = 1,
                    maximum = MAX_LOG_LIMIT,
                ),
            ),
            required = listOf("id"),
        )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val id = arguments.longArgument("id") ?: return McpToolCallResult(
            text = context.getString(Strings.mcp_crash_id_required),
            isError = true,
        )
        val logLimit = (arguments.intArgument("logLimit") ?: DEFAULT_LOG_LIMIT)
            .coerceIn(1, MAX_LOG_LIMIT)

        val crashAndLog = getCrashAndLogByIdFlowUseCase(id).first()
            ?: return McpToolCallResult(
                text = context.getString(Strings.mcp_crash_not_found, id),
                isError = true,
            )

        val (crash, log) = crashAndLog
        val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

        val logText = log.orEmpty()
        val logBody = if (logText.length > logLimit) logText.takeLast(logLimit) else logText

        return McpToolCallResult(
            text = buildString {
                append(context.getString(Strings.mcp_crash_id_label, crash.id))
                append('\n')
                append(
                    context.getString(
                        Strings.mcp_crash_type_label,
                        crash.crashType.readableName,
                    ),
                )
                append('\n')
                append(
                    context.getString(
                        Strings.mcp_crash_package_label,
                        crash.packageName,
                    ),
                )
                append('\n')
                crash.appName?.let { appName ->
                    append(context.getString(Strings.mcp_crash_app_label, appName))
                    append('\n')
                }
                append(
                    context.getString(
                        Strings.mcp_crash_time_label,
                        formatter.format(Date(crash.dateAndTime)),
                    ),
                )
                append('\n')

                if (logBody.isNotBlank()) {
                    append('\n')
                    append(logBody)
                } else {
                    append('\n')
                    append(context.getString(Strings.mcp_crash_no_log))
                }
            },
        )
    }

    private companion object {
        const val DEFAULT_LOG_LIMIT = 20_000
        const val MAX_LOG_LIMIT = 200_000
    }
}