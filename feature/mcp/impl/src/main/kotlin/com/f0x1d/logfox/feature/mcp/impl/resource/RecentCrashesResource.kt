package com.f0x1d.logfox.feature.mcp.impl.resource

import android.content.Context
import com.f0x1d.logfox.feature.crashes.api.domain.GetAllCrashesFlowUseCase
import com.f0x1d.logfox.feature.crashes.api.model.AppCrash
import com.f0x1d.logfox.feature.strings.Strings
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

internal class RecentCrashesResource @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getAllCrashesFlowUseCase: GetAllCrashesFlowUseCase,
) : McpResource {

    override val uri = "logfox://crashes/recent"

    override val name: String
        get() = context.getString(Strings.mcp_resource_recent_crashes)

    override val description: String
        get() = context.getString(Strings.mcp_resource_recent_crashes_desc, CRASH_COUNT)

    override val mimeType = "text/plain"

    override suspend fun read(): String {
        val crashes = getAllCrashesFlowUseCase().first()

        if (crashes.isEmpty()) return context.getString(Strings.mcp_resource_crashes_empty)

        val formatter = SimpleDateFormat("MM-dd HH:mm:ss", Locale.US)

        return crashes.sortedByDescending(AppCrash::dateAndTime)
            .take(CRASH_COUNT)
            .joinToString(separator = "\n") { crash ->
                "#${crash.id} ${crash.crashType.readableName} " +
                    "${formatter.format(Date(crash.dateAndTime))} ${crash.packageName}"
            }
    }

    private companion object {
        const val CRASH_COUNT = 20
    }
}