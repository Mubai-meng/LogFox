package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.crashes.api.domain.GetCrashAndLogByIdFlowUseCase
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class CrashGetTool @Inject constructor(
    private val getCrashAndLogByIdFlowUseCase: GetCrashAndLogByIdFlowUseCase,
) : McpTool {

    override val name = "crash_get"

    override val description = "Return one crash with the log file LogFox saved for it, " +
        "which is where the Java, JNI or ANR stack trace lives."

    override val inputSchema = McpToolSchema.objectSchema(
        properties = mapOf(
            "id" to McpToolSchema.integer(description = "Crash id shown by crashes_list"),
            "logLimit" to McpToolSchema.integer(
                description = "Maximum number of trailing log characters to return",
                minimum = 1,
                maximum = MAX_LOG_LIMIT,
            ),
        ),
        required = listOf("id"),
    )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val id = arguments.longArgument("id") ?: return McpToolCallResult(
            text = "Argument \"id\" is required.",
            isError = true,
        )
        val logLimit = (arguments.intArgument("logLimit") ?: DEFAULT_LOG_LIMIT)
            .coerceIn(1, MAX_LOG_LIMIT)

        val crashAndLog = getCrashAndLogByIdFlowUseCase(id).first()
            ?: return McpToolCallResult(text = "Crash #$id does not exist.", isError = true)

        val (crash, log) = crashAndLog
        val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

        val logText = log.orEmpty()
        val logBody = if (logText.length > logLimit) logText.takeLast(logLimit) else logText

        return McpToolCallResult(
            text = buildString {
                append("Crash #")
                append(crash.id)
                append('\n')
                append("Type: ")
                append(crash.crashType.readableName)
                append('\n')
                append("Package: ")
                append(crash.packageName)
                append('\n')
                crash.appName?.let { appName ->
                    append("App: ")
                    append(appName)
                    append('\n')
                }
                append("Time: ")
                append(formatter.format(Date(crash.dateAndTime)))
                append('\n')

                if (logBody.isNotBlank()) {
                    append('\n')
                    append(logBody)
                } else {
                    append("\nNo log file is attached to this crash.")
                }
            },
        )
    }

    private companion object {
        const val DEFAULT_LOG_LIMIT = 20_000
        const val MAX_LOG_LIMIT = 200_000
    }
}