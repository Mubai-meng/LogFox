package com.f0x1d.logfox.feature.mcp.impl.tool

import com.f0x1d.logfox.feature.logging.api.model.LogLine
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

internal object LogLineText {

    private const val PATTERN = "MM-dd HH:mm:ss.SSS"

    fun formatter(): SimpleDateFormat = SimpleDateFormat(PATTERN, Locale.US)

    fun format(logLine: LogLine, formatter: SimpleDateFormat): String = buildString {
        append(formatter.format(Date(logLine.dateAndTime)))
        append(' ')
        append(logLine.level.letter)
        append('/')
        append(logLine.tag)
        append('(')
        append(logLine.pid)
        append("): ")
        logLine.packageName?.let {
            append('[')
            append(it)
            append("] ")
        }
        append(logLine.content)
    }
}