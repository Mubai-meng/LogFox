package com.f0x1d.logfox.feature.mcp.impl.tool

import com.google.gson.JsonArray
import com.google.gson.JsonObject
import com.google.gson.JsonPrimitive

internal object McpToolSchema {

    fun objectSchema(
        properties: Map<String, JsonObject>,
        required: List<String> = emptyList(),
    ): JsonObject = JsonObject().apply {
        addProperty("type", "object")
        add(
            "properties",
            JsonObject().apply {
                properties.forEach { (name, schema) -> add(name, schema) }
            },
        )
        if (required.isNotEmpty()) {
            add(
                "required",
                JsonArray().apply {
                    required.forEach { add(JsonPrimitive(it)) }
                },
            )
        }
        addProperty("additionalProperties", false)
    }

    fun string(description: String): JsonObject = JsonObject().apply {
        addProperty("type", "string")
        addProperty("description", description)
    }

    fun integer(description: String, minimum: Int? = null, maximum: Int? = null): JsonObject =
        JsonObject().apply {
            addProperty("type", "integer")
            addProperty("description", description)
            minimum?.let { addProperty("minimum", it) }
            maximum?.let { addProperty("maximum", it) }
        }

    fun boolean(description: String): JsonObject = JsonObject().apply {
        addProperty("type", "boolean")
        addProperty("description", description)
    }

    fun stringArray(description: String): JsonObject = JsonObject().apply {
        addProperty("type", "array")
        addProperty("description", description)
        add(
            "items",
            JsonObject().apply {
                addProperty("type", "string")
            },
        )
    }
}