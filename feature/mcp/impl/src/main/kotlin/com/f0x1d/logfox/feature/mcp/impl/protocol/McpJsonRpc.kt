package com.f0x1d.logfox.feature.mcp.impl.protocol

import com.google.gson.JsonElement
import com.google.gson.JsonNull
import com.google.gson.JsonObject

internal object McpJsonRpc {

    const val PARSE_ERROR = -32700
    const val INVALID_REQUEST = -32600
    const val METHOD_NOT_FOUND = -32601
    const val INVALID_PARAMS = -32602
    const val INTERNAL_ERROR = -32603

    fun success(id: JsonElement?, result: JsonObject): JsonObject = JsonObject().apply {
        addProperty("jsonrpc", VERSION)
        add("id", id ?: JsonNull.INSTANCE)
        add("result", result)
    }

    fun error(id: JsonElement?, code: Int, message: String): JsonObject = JsonObject().apply {
        addProperty("jsonrpc", VERSION)
        add("id", id ?: JsonNull.INSTANCE)
        add(
            "error",
            JsonObject().apply {
                addProperty("code", code)
                addProperty("message", message)
            },
        )
    }

    private const val VERSION = "2.0"
}