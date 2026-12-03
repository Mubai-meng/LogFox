package com.f0x1d.logfox.feature.preferences.api.data

import com.f0x1d.logfox.core.preferences.api.PreferenceStateFlow

interface McpSettingsRepository {
    fun enabled(): PreferenceStateFlow<Boolean>
    fun port(): PreferenceStateFlow<Int>
    fun token(): PreferenceStateFlow<String>
    fun authEnabled(): PreferenceStateFlow<Boolean>
}