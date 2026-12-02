package com.f0x1d.logfox.feature.mcp.impl

import com.f0x1d.logfox.feature.mcp.impl.resource.McpResource
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpResourceRegistry @Inject constructor(
    resources: Set<@JvmSuppressWildcards McpResource>,
) {

    val all: List<McpResource> = resources.sortedBy { resource -> resource.uri }

    fun find(uri: String): McpResource? = all.firstOrNull { resource -> resource.uri == uri }
}