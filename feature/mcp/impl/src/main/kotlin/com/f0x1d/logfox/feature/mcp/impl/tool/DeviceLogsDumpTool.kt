package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.terminals.api.domain.GetDefaultTerminalUseCase
import com.google.gson.JsonObject
import javax.inject.Inject

internal class DeviceLogsDumpTool @Inject constructor(
    private val getDefaultTerminalUseCase: GetDefaultTerminalUseCase,
) : McpTool {

    override val name = "logcat_dump"

    override val description = "Dump a fresh snapshot straight from logcat through LogFox's " +
        "privileged backend (root, Shizuku or ADB), bypassing the in-memory buffer. " +
        "Fails when no backend is authorized."

    override val inputSchema = McpToolSchema.objectSchema(
        properties = mapOf(
            "lines" to McpToolSchema.integer(
                description = "Number of lines to ask logcat for",
                minimum = 1,
                maximum = MAX_LINES,
            ),
            "tag" to McpToolSchema.string("Dump only this tag"),
            "level" to McpToolSchema.string("Minimum level for the default filter: V, D, I, W, E, F"),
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
                text = "logcat is unavailable: ${throwable.message}",
                isError = true,
            )
        }

        if (!result.isSuccessful) {
            return McpToolCallResult(
                text = result.errorOutput.ifBlank {
                    "logcat exited with code ${result.exitCode}"
                },
                isError = true,
            )
        }

        return McpToolCallResult(result.output.ifBlank { "logcat returned no output." })
    }

    private companion object {
        const val DEFAULT_LINES = 500
        const val MAX_LINES = 5000
    }
}