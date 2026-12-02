package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.logging.api.domain.ClearLogsUseCase
import com.google.gson.JsonObject
import javax.inject.Inject

internal class LogsClearTool @Inject constructor(
    private val clearLogsUseCase: ClearLogsUseCase,
) : McpTool {

    override val name = "logs_clear"

    override val description = "Drop every log line LogFox currently holds, " +
        "which is useful right before reproducing a bug."

    override val inputSchema = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        clearLogsUseCase()

        return McpToolCallResult("Log buffer cleared.")
    }
}