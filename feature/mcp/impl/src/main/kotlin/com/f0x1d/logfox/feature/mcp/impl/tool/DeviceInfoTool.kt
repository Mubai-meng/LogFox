package com.f0x1d.logfox.feature.mcp.impl.tool

import android.content.Context
import com.f0x1d.logfox.core.context.deviceData
import com.google.gson.JsonObject
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

internal class DeviceInfoTool @Inject constructor(
    @ApplicationContext private val context: Context,
) : McpTool {

    override val name = "device_info"

    override val description = "Describe the device and the LogFox build that serves these tools: " +
        "model, Android version, ABI list and the app version."

    override val inputSchema = McpToolSchema.objectSchema(properties = emptyMap())

    override suspend fun call(arguments: JsonObject): McpToolCallResult {
        val versionName = context.packageManager
            .getPackageInfo(context.packageName, 0)
            .versionName
            ?: "unknown"

        return McpToolCallResult(
            text = buildString {
                append("App: ")
                append(context.packageName)
                append(' ')
                append(versionName)
                append('\n')
                append(deviceData)
            },
        )
    }
}