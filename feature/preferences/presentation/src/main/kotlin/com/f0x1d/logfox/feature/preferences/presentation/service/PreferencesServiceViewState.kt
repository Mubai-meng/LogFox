package com.f0x1d.logfox.feature.preferences.presentation.service

import com.f0x1d.logfox.feature.terminals.api.base.TerminalType

internal data class PreferencesServiceViewState(
    val selectedTerminalType: TerminalType,
    val terminalNames: List<String>,
    val mcpEnabled: Boolean,
    val mcpRunning: Boolean,
    val mcpPort: Int,
    val mcpEndpoint: String,
    val mcpLanRunning: Boolean,
    val mcpLanPort: Int,
    val mcpLanHost: String,
    val mcpLanEndpoint: String,
    val mcpDetectedHost: String,
    val mcpToken: String,
    val mcpAuthEnabled: Boolean,
    val mcpToolCount: Int,
)
