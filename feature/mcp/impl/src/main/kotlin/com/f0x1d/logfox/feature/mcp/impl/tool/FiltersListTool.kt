package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.filters.api.domain.GetAllFiltersFlowUseCase
import com.f0x1d.logfox.feature.filters.api.model.UserFilter
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.first
import javax.inject.Inject

internal class FiltersListTool @Inject constructor(
    private val getAllFiltersFlowUseCase: GetAllFiltersFlowUseCase,
) : McpTool {

    override val name = "filters_list"

    override val description = "List the filters the user saved in LogFox together with " +
        "their matching rules, so an agent can reuse the same criteria while querying logs."

    override val inputSchema = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val filters = getAllFiltersFlowUseCase().first()

        if (filters.isEmpty()) {
            return McpToolCallResult("No filter is saved.")
        }

        return McpToolCallResult(
            text = filters.joinToString(separator = "\n") { filter -> filter.describe() },
        )
    }

    private fun UserFilter.describe(): String = buildString {
        append('#')
        append(id)
        append(' ')
        append(name ?: "Untitled")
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