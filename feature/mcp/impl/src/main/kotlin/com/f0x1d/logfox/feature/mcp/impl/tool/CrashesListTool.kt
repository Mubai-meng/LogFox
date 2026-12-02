package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.crashes.api.domain.GetAllCrashesFlowUseCase
import com.f0x1d.logfox.feature.crashes.api.model.AppCrash
import com.f0x1d.logfox.feature.crashes.api.model.CrashType
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class CrashesListTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getAllCrashesFlowUseCase: GetAllCrashesFlowUseCase,
) : McpTool {

    override val name = "crashes_list"

    override val description: String
        get() = context.getString(Strings.mcp_tool_crashes_list_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "type" to McpToolSchema.string(context.getString(Strings.mcp_arg_crash_type)),
                "packageName" to McpToolSchema.string(
                    context.getString(Strings.mcp_arg_crash_package),
                ),
                "limit" to McpToolSchema.integer(
                    description = context.getString(Strings.mcp_arg_limit),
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
            return McpToolCallResult(context.getString(Strings.mcp_crashes_empty))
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