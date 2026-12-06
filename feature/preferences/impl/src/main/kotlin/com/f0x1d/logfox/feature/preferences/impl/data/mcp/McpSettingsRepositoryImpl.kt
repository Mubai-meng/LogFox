package com.f0x1d.logfox.feature.preferences.impl.data.mcp

import com.f0x1d.logfox.core.preferences.api.PreferenceStateFlow
import com.f0x1d.logfox.core.preferences.impl.asPreferenceStateFlow
import com.f0x1d.logfox.feature.preferences.api.data.McpSettingsRepository
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpSettingsRepositoryImpl @Inject constructor(
    private val mcpSettingsLocalDataSource: McpSettingsLocalDataSource,
) : McpSettingsRepository {

    override fun enabled(): PreferenceStateFlow<Boolean> =
        mcpSettingsLocalDataSource.enabled().asPreferenceStateFlow()

    override fun port(): PreferenceStateFlow<Int> =
        mcpSettingsLocalDataSource.port().asPreferenceStateFlow()

    override fun lanPort(): PreferenceStateFlow<Int> =
        mcpSettingsLocalDataSource.lanPort().asPreferenceStateFlow()

    override fun lanHost(): PreferenceStateFlow<String> =
        mcpSettingsLocalDataSource.lanHost().asPreferenceStateFlow()

    override fun token(): PreferenceStateFlow<String> =
        mcpSettingsLocalDataSource.token().asPreferenceStateFlow()

    override fun authEnabled(): PreferenceStateFlow<Boolean> =
        mcpSettingsLocalDataSource.authEnabled().asPreferenceStateFlow()
}