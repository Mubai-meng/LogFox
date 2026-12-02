package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.strings.Strings
import com.f0x1d.logfox.feature.terminals.api.domain.GetDefaultTerminalUseCase
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DeviceLogsDumpTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getDefaultTerminalUseCase: GetDefaultTerminalUseCase,
) : McpTool {

    override val name = "logcat_dump"

    override val description: String
        get() = context.getString(Strings.mcp_tool_logcat_dump_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(
            properties = mapOf(
                "lines" to McpToolSchema.integer(
                    description = context.getString(Strings.mcp_arg_limit),
                    minimum = 1,
                    maximum = MAX_LINES,
                ),
                "tag" to McpToolSchema.string(context.getString(Strings.mcp_arg_single_tag)),
                "level" to McpToolSchema.string(context.getString(Strings.mcp_arg_min_level)),
            ),
        )

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val lines = (arguments.intArgument("lines") ?: DEFAULT_LINES).coerceIn(1, MAX_LINES)
        val tag = arguments.stringArgument("tag")
        val level = arguments.stringArgument("level")

        val command = buildList {
            add("logcat")
            add("-v")
            add("epoch")
            add("-d")
            add("-t")
            add(lines.toString())

            if (tag != null) {
                add("-s")
                add(tag)
            }

            if (level != null) {
                add("*:${level.uppercase()}")
            }
        }

        val result = try {
            getDefaultTerminalUseCase().executeNow(*command.toTypedArray())
        } catch (throwable: Throwable) {
            return McpToolCallResult(
                text = context.getString(
                    Strings.mcp_logcat_unavailable,
                    throwable.message.orEmpty(),
                ),
                isError = true,
            )
        }

        if (!result.isSuccessful) {
            return McpToolCallResult(
                text = result.errorOutput.ifBlank {
                    context.getString(Strings.mcp_logcat_failed, result.exitCode)
                },
                isError = true,
            )
        }

        return McpToolCallResult(
            result.output.ifBlank { context.getString(Strings.mcp_logcat_no_output) },
        )
    }

    private companion object {
        const val DEFAULT_LINES = 500
        const val MAX_LINES = 5000
    }
}