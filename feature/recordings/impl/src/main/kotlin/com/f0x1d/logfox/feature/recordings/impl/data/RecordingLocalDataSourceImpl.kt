package com.f0x1d.logfox.feature.recordings.impl.data

import android.content.Context
import com.f0x1d.logfox.core.di.IODispatcher
import com.f0x1d.logfox.feature.database.api.data.LogRecordingDataSource
import com.f0x1d.logfox.feature.datetime.api.DateTimeFormatter
import com.f0x1d.logfox.feature.filters.api.domain.GetAllEnabledFiltersFlowUseCase
import com.f0x1d.logfox.feature.filters.api.model.UserFilter
import com.f0x1d.logfox.feature.filters.api.model.suits
import com.f0x1d.logfox.feature.logging.api.data.LogLineFormatterRepository
import com.f0x1d.logfox.feature.logging.api.model.LogLine
import com.f0x1d.logfox.feature.preferences.api.data.LogsSettingsRepository
import com.f0x1d.logfox.feature.recordings.api.data.RecordingState
import com.f0x1d.logfox.feature.recordings.api.model.ActiveRecordingLogs
import com.f0x1d.logfox.feature.recordings.api.model.LogRecording
import com.f0x1d.logfox.feature.recordings.impl.mapper.toEntity
import com.f0x1d.logfox.feature.strings.Strings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class RecordingLocalDataSourceImpl @Inject constructor(
    @ApplicationContext private val context: Context,
    private val logRecordingDataSource: LogRecordingDataSource,
    private val dateTimeFormatter: DateTimeFormatter,
    private val logLineFormatterRepository: LogLineFormatterRepository,
    private val logsSettingsRepository: LogsSettingsRepository,
    private val notificationsLocalDataSource: RecordingNotificationsLocalDataSource,
    private val getAllEnabledFiltersFlowUseCase: GetAllEnabledFiltersFlowUseCase,
    @IODispatcher private val ioDispatcher: CoroutineDispatcher,
) : RecordingLocalDataSource {

    private val scope = CoroutineScope(ioDispatcher + SupervisorJob())

    private val enabledFilters = MutableStateFlow<List<UserFilter>>(emptyList())
    private var filtersCollectionJob: Job? = null

    private val recordingsDir = File("${context.filesDir.absolutePath}/recordings").apply {
        if (!exists()) mkdirs()
    }

    private val state = MutableStateFlow(RecordingState.IDLE)
    override val recordingState: StateFlow<RecordingState> = state

    private var recordingTime = 0L
    private var recordingFile: File? = null
    private val fileMutex = Mutex()

    private val recordedLines = mutableListOf<LogLine>()
    private val linesMutex = Mutex()

    override suspend fun record() = withContext(ioDispatcher) {
        linesMutex.withLock {
            recordedLines.clear()
        }

        recordingTime = System.currentTimeMillis()

        fileMutex.withLock {
            recordingFile = File(
                recordingsDir,
                "${dateTimeFormatter.formatForExport(recordingTime)}.log",
            )
        }

        startFiltersCollection()

        state.update { RecordingState.RECORDING }
        notificationsLocalDataSource.sendRecordingNotification()
    }

    private fun startFiltersCollection() {
        filtersCollectionJob?.cancel()
        filtersCollectionJob = scope.launch {
            getAllEnabledFiltersFlowUseCase().collect { filters ->
                enabledFilters.value = filters
            }
        }
    }

    private fun stopFiltersCollection() {
        filtersCollectionJob?.cancel()
        filtersCollectionJob = null
    }

    override suspend fun pause() = withContext(ioDispatcher) {
        state.update { RecordingState.PAUSED }
        notificationsLocalDataSource.sendRecordingPausedNotification()
    }

    override suspend fun resume() = withContext(ioDispatcher) {
        state.update { RecordingState.RECORDING }
        notificationsLocalDataSource.sendRecordingNotification()
    }

    override suspend fun end(): LogRecording? = withContext(ioDispatcher) {
        state.update { RecordingState.SAVING }
        stopFiltersCollection()
        dumpLines()
        notificationsLocalDataSource.cancelRecordingNotification()

        val file = recordingFile ?: return@withContext null

        val logRecording = LogRecording(
            title = "${context.getString(Strings.record_file)} ${logRecordingDataSource.count() + 1}",
            dateAndTime = recordingTime,
            file = file,
        ).let {
            it.copy(id = logRecordingDataSource.insert(it.toEntity()))
        }

        state.update { RecordingState.IDLE }

        return@withContext logRecording
    }

    override suspend fun loggingStopped(): Unit = withContext(ioDispatcher) {
        when (state.value) {
            RecordingState.RECORDING,
            RecordingState.PAUSED,
            -> end()

            else -> Unit
        }
    }

    override suspend fun activeLogs(limit: Int, keyword: String?): ActiveRecordingLogs =
        withContext(ioDispatcher) {
            // Buffered lines only reach the file once the display limit is hit, so flush them
            // before reading; appending is lossless and keeps the recording file complete.
            dumpLines()

            val currentState = state.value
            val file = fileMutex.withLock { recordingFile }

            if (file == null || !file.exists()) {
                return@withContext ActiveRecordingLogs(
                    state = currentState,
                    fileName = file?.name,
                    fileLength = 0L,
                    scannedLines = 0,
                    lines = emptyList(),
                )
            }

            val scanned = readTailLines(
                file = file,
                maxLines = if (keyword.isNullOrBlank()) limit else MAX_SCAN_LINES,
            )
            val matched = if (keyword.isNullOrBlank()) {
                scanned
            } else {
                scanned.filter { line -> line.contains(keyword, ignoreCase = true) }
            }

            ActiveRecordingLogs(
                state = currentState,
                fileName = file.name,
                fileLength = file.length(),
                scannedLines = scanned.size,
                lines = matched.takeLast(limit),
            )
        }

    override suspend fun processLogLine(logLine: LogLine) {
        if (state.value != RecordingState.RECORDING) return
        if (!logLine.suits(enabledFilters.value)) return

        val shouldDump = linesMutex.withLock {
            recordedLines.add(logLine)
            recordedLines.size >= logsSettingsRepository.logsDisplayLimit().value
        }

        if (shouldDump) {
            dumpLines()
        }
    }

    private suspend fun dumpLines() {
        val content = linesMutex.withLock {
            if (recordedLines.isEmpty()) return@withLock ""

            val formatted = recordedLines.joinToString("\n") {
                logLineFormatterRepository.formatForExport(
                    logLine = it,
                )
            }
            recordedLines.clear()

            formatted
        }

        if (content.isNotEmpty()) {
            fileMutex.withLock {
                recordingFile?.appendText(content + "\n")
            }
        }
    }

    private fun readTailLines(file: File, maxLines: Int): List<String> {
        if (maxLines <= 0) return emptyList()

        val length = file.length()
        if (length <= 0L) return emptyList()

        val start = (length - MAX_TAIL_BYTES).coerceAtLeast(0L)

        val text = RandomAccessFile(file, "r").use { access ->
            access.seek(start)
            val bytes = ByteArray((length - start).toInt())
            access.readFully(bytes)
            String(bytes, Charsets.UTF_8)
        }

        val lines = text.split('\n')
            .map { line -> line.trimEnd('\r') }
            .filter { line -> line.isNotEmpty() }

        // A byte window can cut the first line in half, so drop it unless we read from the start.
        val relevant = if (start > 0L) lines.drop(1) else lines

        return relevant.takeLast(maxLines)
    }

    private companion object {
        const val MAX_TAIL_BYTES = 4L * 1024 * 1024
        const val MAX_SCAN_LINES = 20_000
    }
}
