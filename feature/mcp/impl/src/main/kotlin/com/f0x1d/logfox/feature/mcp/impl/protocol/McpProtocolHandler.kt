package com.f0x1d.logfox.feature.mcp.impl.protocol

import android.content.Context
import com.f0x1d.logfox.feature.mcp.impl.McpResourceRegistry
import com.f0x1d.logfox.feature.mcp.impl.McpToolRegistry
import com.f0x1d.logfox.feature.mcp.impl.tool.McpToolCallResult
import com.google.gson.JsonArray
import com.google.gson.JsonElement
import com.google.gson.JsonObject
import com.google.gson.JsonParser
import dagger.hilt.android.qualifiers.ApplicationContext
import timber.log.Timber
import java.util.Collections
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpProtocolHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val mcpToolRegistry: McpToolRegistry,
    private val mcpResourceRegistry: McpResourceRegistry,
) {

    private val sessions: MutableSet<String> =
        Collections.synchronizedSet(LinkedHashSet<String>())

    suspend fun handle(body: String, sessionId: String?): McpProtocolResult {
        val parsed = runCatching { JsonParser.parseString(body) }.getOrNull()
            ?: return response(McpJsonRpc.error(null, McpJsonRpc.PARSE_ERROR, "Parse error"))

        if (!parsed.isJsonObject) {
            return response(
                McpJsonRpc.error(null, McpJsonRpc.INVALID_REQUEST, "Invalid Request"),
            )
        }

        val request = parsed.asJsonObject
        val id = request.get("id")
        val method = request.get("method")
            ?.takeIf { element -> element.isJsonPrimitive }
            ?.asString
            ?: return response(
                McpJsonRpc.error(id, McpJsonRpc.INVALID_REQUEST, "Invalid Request"),
            )

        if (id == null || id.isJsonNull) {
            return McpProtocolResult(body = null)
        }

        if (method == "initialize") {
            return initialize(id, request.getAsJsonObject("params"))
        }

        if (sessionId != null && !sessions.contains(sessionId)) {
            return response(
                McpJsonRpc.error(id, McpJsonRpc.INVALID_REQUEST, "Unknown session"),
            )
        }

        return when (method) {
            "ping" -> response(McpJsonRpc.success(id, JsonObject()))

            "tools/list" -> response(McpJsonRpc.success(id, toolsList()))

            "tools/call" -> response(toolsCall(id, request.getAsJsonObject("params")))

            "resources/list" -> response(McpJsonRpc.success(id, resourcesList()))

            "resources/read" -> response(resourcesRead(id, request.getAsJsonObject("params")))

            else -> response(
                McpJsonRpc.error(
                    id,
                    McpJsonRpc.METHOD_NOT_FOUND,
                    "Method not found: $method",
                ),
            )
        }
    }

    fun closeSession(sessionId: String?) {
        if (sessionId == null) return

        sessions.remove(sessionId)
    }

    private fun initialize(id: JsonElement?, params: JsonObject?): McpProtocolResult {
        val requestedVersion = params
            ?.get("protocolVersion")
            ?.takeIf { element -> element.isJsonPrimitive }
            ?.asString
        val protocolVersion = if (requestedVersion != null &&
            requestedVersion in SUPPORTED_PROTOCOL_VERSIONS
        ) {
            requestedVersion
        } else {
            PROTOCOL_VERSION
        }

        val sessionId = UUID.randomUUID().toString()
        synchronized(sessions) {
            if (sessions.size >= MAX_SESSIONS) {
                sessions.firstOrNull()?.let { oldest -> sessions.remove(oldest) }
            }
            sessions.add(sessionId)
        }

        val result = JsonObject().apply {
            addProperty("protocolVersion", protocolVersion)
            add(
                "capabilities",
                JsonObject().apply {
                    add(
                        "tools",
                        JsonObject().apply {
                            addProperty("listChanged", false)
                        },
                    )
                    add(
                        "resources",
                        JsonObject().apply {
                            addProperty("subscribe", false)
                            addProperty("listChanged", false)
                        },
                    )
                },
            )
            add(
                "serverInfo",
                JsonObject().apply {
                    addProperty("name", SERVER_NAME)
                    addProperty("title", "LogFox")
                    addProperty("version", appVersion())
                },
            )
            addProperty("instructions", INSTRUCTIONS)
        }

        return McpProtocolResult(
            body = McpJsonRpc.success(id, result).toString(),
            sessionId = sessionId,
        )
    }

    private fun toolsList(): JsonObject {
        val tools = JsonArray()

        mcpToolRegistry.all.forEach { tool ->
            tools.add(
                JsonObject().apply {
                    addProperty("name", tool.name)
                    addProperty("description", tool.description)
                    add("inputSchema", tool.inputSchema)
                },
            )
        }

        return JsonObject().apply {
            add("tools", tools)
        }
    }

    private suspend fun toolsCall(id: JsonElement?, params: JsonObject?): JsonObject {
        val toolName = params
            ?.get("name")
            ?.takeIf { element -> element.isJsonPrimitive }
            ?.asString
            ?: return McpJsonRpc.error(
                id,
                McpJsonRpc.INVALID_PARAMS,
                "Tool name is missing",
            )

        val tool = mcpToolRegistry.find(toolName)
            ?: return McpJsonRpc.error(
                id,
                McpJsonRpc.INVALID_PARAMS,
                "Unknown tool: $toolName",
            )

        val arguments = params?.get("arguments")
            ?.takeIf { element -> element.isJsonObject }
            ?.asJsonObject
            ?: JsonObject()

        val result = try {
            tool.call(arguments)
        } catch (throwable: Throwable) {
            Timber.w(throwable, "Tool $toolName failed")

            McpToolCallResult(
                text = throwable.message ?: throwable::class.java.simpleName,
                isError = true,
            )
        }

        return McpJsonRpc.success(
            id,
            JsonObject().apply {
                add(
                    "content",
                    JsonArray().apply {
                        add(
                            JsonObject().apply {
                                addProperty("type", "text")
                                addProperty("text", result.text)
                            },
                        )
                    },
                )
                addProperty("isError", result.isError)
            },
        )
    }

    private fun resourcesList(): JsonObject {
        val resources = JsonArray()

        mcpResourceRegistry.all.forEach { resource ->
            resources.add(
                JsonObject().apply {
                    addProperty("uri", resource.uri)
                    addProperty("name", resource.name)
                    addProperty("description", resource.description)
                    addProperty("mimeType", resource.mimeType)
                },
            )
        }

        return JsonObject().apply {
            add("resources", resources)
        }
    }

    private suspend fun resourcesRead(id: JsonElement?, params: JsonObject?): JsonObject {
        val uri = params
            ?.get("uri")
            ?.takeIf { element -> element.isJsonPrimitive }
            ?.asString
            ?: return McpJsonRpc.error(
                id,
                McpJsonRpc.INVALID_PARAMS,
                "Resource uri is missing",
            )

        val resource = mcpResourceRegistry.find(uri)
            ?: return McpJsonRpc.error(
                id,
                McpJsonRpc.INVALID_PARAMS,
                "Unknown resource: $uri",
            )

        val text = try {
            resource.read()
        } catch (throwable: Throwable) {
            Timber.w(throwable, "Resource $uri failed")

            return McpJsonRpc.error(
                id,
                McpJsonRpc.INTERNAL_ERROR,
                throwable.message ?: "Resource read failed",
            )
        }

        return McpJsonRpc.success(
            id,
            JsonObject().apply {
                add(
                    "contents",
                    JsonArray().apply {
                        add(
                            JsonObject().apply {
                                addProperty("uri", resource.uri)
                                addProperty("mimeType", resource.mimeType)
                                addProperty("text", text)
                            },
                        )
                    },
                )
            },
        )
    }

    private fun appVersion(): String = runCatching {
        context.packageManager.getPackageInfo(context.packageName, 0).versionName
    }.getOrNull() ?: "unknown"

    private fun response(message: JsonObject): McpProtocolResult =
        McpProtocolResult(body = message.toString())

    private companion object {
        const val SERVER_NAME = "logfox"
        const val PROTOCOL_VERSION = "2025-06-18"
        const val MAX_SESSIONS = 16

        val SUPPORTED_PROTOCOL_VERSIONS = setOf(
            "2025-06-18",
            "2025-03-26",
            "2024-11-05",
        )

        val INSTRUCTIONS = """
            LogFox exposes the logs, crashes, filters and recordings this Android device already holds.
            Start with logs_statistics to see which tags and packages dominate, then call logs_query
            with tag, packageName, levels or keyword to read the interesting lines. crash_get returns
            the saved stack trace of one crash, logcat_dump asks the privileged backend for a fresh
            logcat snapshot when the in-memory buffer is not enough.
        """.trimIndent()
    }
}