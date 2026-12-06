package com.f0x1d.logfox.feature.preferences.api.data

import com.f0x1d.logfox.core.preferences.api.PreferenceStateFlow

interface McpSettingsRepository {
    fun enabled(): PreferenceStateFlow<Boolean>
    fun port(): PreferenceStateFlow<Int>
    fun lanPort(): PreferenceStateFlow<Int>
    fun lanHost(): PreferenceStateFlow<String>
    fun token(): PreferenceStateFlow<String>
    fun authEnabled(): PreferenceStateFlow<Boolean>
}