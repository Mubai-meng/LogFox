package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.logging.api.domain.ClearLogsUseCase
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class LogsClearTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val clearLogsUseCase: ClearLogsUseCase,
) : McpTool {

    override val name = "logs_clear"

    override val description: String
        get() = context.getString(Strings.mcp_tool_logs_clear_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        clearLogsUseCase()

        return McpToolCallResult(context.getString(Strings.mcp_logs_cleared))
    }
}