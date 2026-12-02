package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.feature.recordings.api.domain.GetAllRecordingsFlowUseCase
import com.f0x1d.logfox.feature.recordings.api.model.LogRecording
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class RecordingsListTool @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getAllRecordingsFlowUseCase: GetAllRecordingsFlowUseCase,
) : McpTool {

    override val name = "recordings_list"

    override val description: String
        get() = context.getString(Strings.mcp_tool_recordings_list_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val recordings = getAllRecordingsFlowUseCase().first()

        if (recordings.isEmpty()) {
            return McpToolCallResult(context.getString(Strings.mcp_recordings_empty))
        }

        val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

        return McpToolCallResult(
            text = recordings.joinToString(separator = "\n") { recording ->
                recording.describe(formatter)
            },
        )
    }

    private fun LogRecording.describe(formatter: SimpleDateFormat): String = buildString {
        append('#')
        append(id)
        append(' ')
        append(title)
        append(' ')
        append(formatter.format(Date(dateAndTime)))
        append(' ')
        append(file.name)
        append(" (")
        append(file.length())
        append(" bytes)")
    }
}