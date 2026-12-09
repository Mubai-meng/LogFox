package com.f0x1d.logfox.feature.mcp.impl.resource

import android.content.Context
import com.f0x1d.logfox.feature.recordings.api.data.RecordingState
import com.f0x1d.logfox.feature.recordings.api.domain.GetActiveRecordingLogsUseCase
import com.f0x1d.logfox.feature.strings.Strings
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class ActiveRecordingResource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getActiveRecordingLogsUseCase: GetActiveRecordingLogsUseCase,
) : McpResource {

    override val uri = "logfox://recordings/active"

    override val name: String
        get() = context.getString(Strings.mcp_resource_active_recording)

    override val description: String
        get() = context.getString(Strings.mcp_resource_active_recording_desc, LINE_COUNT)

    override val mimeType = "text/plain"

    override suspend fun read(): String {
        val logs = getActiveRecordingLogsUseCase(limit = LINE_COUNT)

        if (logs.state != RecordingState.RECORDING && logs.state != RecordingState.PAUSED) {
            return context.getString(Strings.mcp_recording_not_active)
        }

        if (logs.lines.isEmpty()) return context.getString(Strings.mcp_recording_empty)

        return logs.lines.joinToString(separator = "\n")
    }

    private companion object {
        const val LINE_COUNT = 100
    }
}
