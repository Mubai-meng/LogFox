package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.recordings.api.domain.GetAllRecordingsFlowUseCase
import com.f0x1d.logfox.feature.recordings.api.model.LogRecording
import com.google.gson.JsonObject
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class RecordingsListTool @Inject constructor(
    private val getAllRecordingsFlowUseCase: GetAllRecordingsFlowUseCase,
) : McpTool {

    override val name = "recordings_list"

    override val description = "List the log recordings the user saved in LogFox with their " +
        "creation time and the file that holds them."

    override val inputSchema = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val recordings = getAllRecordingsFlowUseCase().first()

        if (recordings.isEmpty()) {
            return McpToolCallResult("No recording is saved.")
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