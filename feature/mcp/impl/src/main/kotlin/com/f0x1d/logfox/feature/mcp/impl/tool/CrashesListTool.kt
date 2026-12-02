package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.crashes.api.domain.GetAllCrashesFlowUseCase
import com.f0x1d.logfox.feature.crashes.api.model.AppCrash
import com.f0x1d.logfox.feature.crashes.api.model.CrashType
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class CrashesListTool @Inject constructor(
    private val getAllCrashesFlowUseCase: GetAllCrashesFlowUseCase,
) : McpTool {

    override val name = "crashes_list"

    override val description = "List crashes captured by LogFox, optionally narrowed down by " +
        "crash type or package name. Each entry carries the id needed by crash_get."

    override val inputSchema = McpToolSchema.objectSchema(
        properties = mapOf(
            "type" to McpToolSchema.string("Crash type to keep: JAVA, JNI or ANR"),
            "packageName" to McpToolSchema.string("Exact package name to keep"),
            "limit" to McpToolSchema.integer(
                description = "Maximum number of crashes to return",
                minimum = 1,
                maximum = MAX_LIMIT,
            ),
        ),
    )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val type = arguments.stringArgument("type")
            ?.let { value -> CrashType.entries.firstOrNull { it.name.equals(value, ignoreCase = true) } }
        val packageName = arguments.stringArgument("packageName")
        val limit = (arguments.intArgument("limit") ?: DEFAULT_LIMIT).coerceIn(1, MAX_LIMIT)

        val crashes = getAllCrashesFlowUseCase().first()
            .filter { crash -> type == null || crash.crashType == type }
            .filter { crash -> packageName == null || crash.packageName == packageName }
            .sortedByDescending(AppCrash::dateAndTime)
            .take(limit)

        if (crashes.isEmpty()) {
            return McpToolCallResult("No crash matched.")
        }

        val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

        return McpToolCallResult(
            text = buildString {
                crashes.forEach { crash ->
                    append('#')
                    append(crash.id)
                    append(' ')
                    append(crash.crashType.readableName)
                    append(' ')
                    append(formatter.format(Date(crash.dateAndTime)))
                    append(' ')
                    append(crash.packageName)
                    crash.appName?.let { appName ->
                        append(" (")
                        append(appName)
                        append(')')
                    }
                    append('\n')
                }
            },
        )
    }

    private companion object {
        const val DEFAULT_LIMIT = 20
        const val MAX_LIMIT = 200
    }
}