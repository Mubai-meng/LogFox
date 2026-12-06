package com.f0x1d.logfox.feature.preferences.impl.data.mcp

import android.content.Context
import com.f0x1d.logfox.feature.preferences.impl.base.BasePreferences
import com.fredporciuncula.flow.preferences.Preference
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
internal class McpSettingsLocalDataSourceImpl @Inject constructor(
    @ApplicationContext context: Context,
) : BasePreferences(context),
    McpSettingsLocalDataSource {

    override fun enabled(): Preference<Boolean> = booleanPreference(
        key = KEY_ENABLED,
        defaultValue = false,
    )

    override fun port(): Preference<Int> = intPreference(
        key = KEY_PORT,
        defaultValue = DEFAULT_PORT,
    )

    override fun lanPort(): Preference<Int> = intPreference(
        key = KEY_LAN_PORT,
        defaultValue = DEFAULT_LAN_PORT,
    )

    override fun lanHost(): Preference<String> = stringPreference(
        key = KEY_LAN_HOST,
        defaultValue = "",
    )

    override fun token(): Preference<String> = stringPreference(
        key = KEY_TOKEN,
        defaultValue = "",
    )

    override fun authEnabled(): Preference<Boolean> = booleanPreference(
        key = KEY_AUTH_ENABLED,
        defaultValue = true,
    )

    private companion object {
        const val DEFAULT_PORT = 8765
        const val DEFAULT_LAN_PORT = 8766

        const val KEY_ENABLED = "pref_mcp_enabled"
        const val KEY_PORT = "pref_mcp_port"
        const val KEY_LAN_PORT = "pref_mcp_lan_port"
        const val KEY_LAN_HOST = "pref_mcp_lan_host"
        const val KEY_TOKEN = "pref_mcp_token"
        const val KEY_AUTH_ENABLED = "pref_mcp_auth_enabled"
    }
}