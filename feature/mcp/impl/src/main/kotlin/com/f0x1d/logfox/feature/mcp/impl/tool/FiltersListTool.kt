package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.filters.api.domain.GetAllFiltersFlowUseCase
import com.f0x1d.logfox.feature.filters.api.model.UserFilter
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class FiltersListTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getAllFiltersFlowUseCase: GetAllFiltersFlowUseCase,
) : McpTool {

    override val name = "filters_list"

    override val description: String
        get() = context.getString(Strings.mcp_tool_filters_list_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val filters = getAllFiltersFlowUseCase().first()

        if (filters.isEmpty()) {
            return McpToolCallResult(context.getString(Strings.mcp_filters_empty))
        }

        return McpToolCallResult(
            text = filters.joinToString(separator = "\n") { filter -> filter.describe() },
        )
    }

    private fun UserFilter.describe(): String = buildString {
        append('#')
        append(id)
        append(' ')
        append(name ?: context.getString(Strings.mcp_filters_untitled))
        append(" enabled=")
        append(enabled)
        append(" including=")
        append(including)

        if (allowedLevels.isNotEmpty()) {
            append(" levels=")
            append(allowedLevels.joinToString(",") { level -> level.letter })
        }

        uid?.let { append(" uid=$it") }
        pid?.let { append(" pid=$it") }
        tid?.let { append(" tid=$it") }
        packageName?.let { append(" package=$it") }
        tag?.let { append(" tag=$it") }
        content?.let { append(" content=$it") }
    }
}