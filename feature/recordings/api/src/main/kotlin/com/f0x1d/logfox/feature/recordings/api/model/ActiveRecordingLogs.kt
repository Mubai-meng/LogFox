package com.f0x1d.logfox.feature.recordings.api.model

import com.f0x1d.logfox.feature.recordings.api.data.RecordingState

/**
 * Snapshot of the recording LogFox is writing right now.
 *
 * [lines] are already formatted the same way the recording file stores them, so they can be
 * handed to a reader without further conversion. The recording file is append-only, which makes
 * these lines immune to the trimming the in-memory log buffer performs.
 */
data class ActiveRecordingLogs(
    val state: RecordingState,
    val fileName: String?,
    val fileLength: Long,
    val scannedLines: Int,
    val lines: List<String>,
)
