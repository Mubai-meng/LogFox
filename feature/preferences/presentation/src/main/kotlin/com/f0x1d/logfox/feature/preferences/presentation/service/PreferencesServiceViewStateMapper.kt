package com.f0x1d.logfox.feature.preferences.presentation.service

import com.f0x1d.logfox.core.tea.ViewStateMapper
import javax.inject.Inject

internal class PreferencesServiceViewStateMapper @Inject constructor() :
    ViewStateMapper<PreferencesServiceState, PreferencesServiceViewState> {

    override fun map(state: PreferencesServiceState) = PreferencesServiceViewState(
        selectedTerminalType = state.selectedTerminalType,
        terminalNames = state.terminalNames,
        mcpEnabled = state.mcpEnabled,
        mcpRunning = state.mcpRunning,
        mcpPort = state.mcpPort,
        mcpEndpoint = state.mcpEndpoint,
        mcpLanRunning = state.mcpLanRunning,
        mcpLanPort = state.mcpLanPort,
        mcpLanHost = state.mcpLanHost,
        mcpLanEndpoint = state.mcpLanEndpoint,
        mcpDetectedHost = state.mcpDetectedHost,
        mcpToken = state.mcpToken,
        mcpAuthEnabled = state.mcpAuthEnabled,
        mcpToolCount = state.mcpToolCount,
    )
}