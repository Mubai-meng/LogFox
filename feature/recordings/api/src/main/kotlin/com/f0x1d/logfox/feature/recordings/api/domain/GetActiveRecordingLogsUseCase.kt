package com.f0x1d.logfox.feature.recordings.api.domain

import com.f0x1d.logfox.feature.recordings.api.model.ActiveRecordingLogs

interface GetActiveRecordingLogsUseCase {

    /**
     * Reads the tail of the recording file that is currently being written.
     *
     * Pending lines that are still buffered in memory are flushed to the file first, so the
     * returned snapshot always contains the newest line LogFox accepted.
     *
     * @param limit maximum number of trailing lines to return
     * @param keyword optional case-insensitive substring matched against the whole line
     */
    suspend operator fun invoke(limit: Int, keyword: String? = null): ActiveRecordingLogs
}
