package com.f0x1d.logfox.feature.preferences.impl.data.mcp

import com.fredporciuncula.flow.preferences.Preference

internal interface McpSettingsLocalDataSource {
    fun enabled(): Preference<Boolean>
    fun port(): Preference<Int>
    fun lanPort(): Preference<Int>
    fun lanHost(): Preference<String>
    fun token(): Preference<String>
    fun authEnabled(): Preference<Boolean>
}