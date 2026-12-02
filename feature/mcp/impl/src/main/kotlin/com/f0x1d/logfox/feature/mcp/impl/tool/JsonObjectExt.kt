package com.f0x1d.logfox.feature.mcp.impl.tool

import com.google.gson.JsonObject

internal fun JsonObject.stringArgument(name: String): String? = get(name)
    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isString }
    ?.asString
    ?.takeIf { it.isNotBlank() }

internal fun JsonObject.intArgument(name: String): Int? = get(name)
    ?.takeIf { it.isJsonPrimitive }
    ?.asString
    ?.toIntOrNull()

internal fun JsonObject.longArgument(name: String): Long? = get(name)
    ?.takeIf { it.isJsonPrimitive }
    ?.asString
    ?.toLongOrNull()

internal fun JsonObject.booleanArgument(name: String): Boolean? = get(name)
    ?.takeIf { it.isJsonPrimitive && it.asJsonPrimitive.isBoolean }
    ?.asBoolean

internal fun JsonObject.stringListArgument(name: String): List<String>? = get(name)
    ?.takeIf { it.isJsonArray }
    ?.asJsonArray
    ?.mapNotNull { element -> element.takeIf { it.isJsonPrimitive }?.asString }
    ?.takeIf { it.isNotEmpty() }