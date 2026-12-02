package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.core.context.deviceData
import com.f0x1d.logfox.feature.strings.Strings
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DeviceInfoTool @Inject constructor(
    @ApplicationContext private val context: Context,
) : McpTool {

    override val name = "device_info"

    override val description: String
        get() = context.getString(Strings.mcp_tool_device_info_desc)

    override val inputSchema: JsonObject
        get() = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val versionName = context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            ?: "unknown"

        return McpToolCallResult(
            text = buildString {
                append(
                    context.getString(
                        Strings.mcp_device_app_label,
                        context.packageName,
                        versionName,
                    ),
                )
                append('\n')
                append(deviceData)
            },
        )
    }
}