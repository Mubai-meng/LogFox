package com.f0x1d.logfox.feature.recordings.impl.domain

import com.f0x1d.logfox.feature.recordings.api.domain.GetActiveRecordingLogsUseCase
import com.f0x1d.logfox.feature.recordings.api.model.ActiveRecordingLogs
import com.f0x1d.logfox.feature.recordings.impl.data.RecordingLocalDataSource
import javax.inject.Inject

internal class GetActiveRecordingLogsUseCaseImpl @Inject constructor(
    private val recordingLocalDataSource: RecordingLocalDataSource,
) : GetActiveRecordingLogsUseCase {
    override suspend fun invoke(limit: Int, keyword: String?): ActiveRecordingLogs =
        recordingLocalDataSource.activeLogs(limit = limit, keyword = keyword)
}
