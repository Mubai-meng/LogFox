package com.f0x1d.logfox.feature.preferences.presentation.service

import com.f0x1d.logfox.feature.terminals.api.base.TerminalType

internal sealed interface PreferencesServiceCommand {
    data object Load : PreferencesServiceCommand

    data class TerminalSelected(val type: TerminalType) : PreferencesServiceCommand
    data class StartOnBootChanged(val enabled: Boolean) : PreferencesServiceCommand
    data class ShowLogsFromAppLaunchChanged(val enabled: Boolean) : PreferencesServiceCommand
    data class McpEnabledChanged(val enabled: Boolean) : PreferencesServiceCommand
    data class McpPortChanged(val port: Int) : PreferencesServiceCommand
    data class McpLanPortChanged(val port: Int) : PreferencesServiceCommand
    data class McpLanHostChanged(val host: String) : PreferencesServiceCommand
    data class McpAuthEnabledChanged(val enabled: Boolean) : PreferencesServiceCommand
    data object ConfirmRestartLogging : PreferencesServiceCommand

    // Commands from effect handler
    data class PreferencesLoaded(
        val selectedTerminalType: TerminalType,
        val terminalNames: List<String>,
    ) : PreferencesServiceCommand

    data class McpStateLoaded(
        val enabled: Boolean,
        val running: Boolean,
        val port: Int,
        val endpoint: String,
        val lanRunning: Boolean,
        val lanPort: Int,
        val lanHost: String,
        val lanEndpoint: String,
        val detectedHost: String,
        val token: String,
        val authEnabled: Boolean,
        val toolCount: Int,
    ) : PreferencesServiceCommand

    data class TerminalSupported(val type: TerminalType) : PreferencesServiceCommand
    data object TerminalNotSupported : PreferencesServiceCommand
}