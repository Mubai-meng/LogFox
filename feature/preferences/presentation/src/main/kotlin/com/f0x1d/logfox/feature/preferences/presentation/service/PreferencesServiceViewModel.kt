package com.f0x1d.logfox.feature.preferences.presentation.service

import com.f0x1d.logfox.core.tea.BaseStoreViewModel
import com.f0x1d.logfox.feature.terminals.api.base.TerminalType
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
internal class PreferencesServiceViewModel @Inject constructor(
    reducer: PreferencesServiceReducer,
    effectHandler: PreferencesServiceEffectHandler,
    viewStateMapper: PreferencesServiceViewStateMapper,
) : BaseStoreViewModel<PreferencesServiceViewState, PreferencesServiceState, PreferencesServiceCommand, PreferencesServiceSideEffect>(
    initialState = PreferencesServiceState(
        selectedTerminalType = TerminalType.Default,
        terminalNames = emptyList(),
        mcpEnabled = false,
        mcpRunning = false,
        mcpPort = DEFAULT_MCP_PORT,
        mcpEndpoint = "",
        mcpLanRunning = false,
        mcpLanPort = DEFAULT_MCP_LAN_PORT,
        mcpLanHost = "",
        mcpLanEndpoint = "",
        mcpDetectedHost = "",
        mcpToken = "",
        mcpAuthEnabled = true,
        mcpToolCount = 0,
    ),
    reducer = reducer,
    effectHandlers = listOf(effectHandler),
    viewStateMapper = viewStateMapper,
    initialSideEffects = listOf(PreferencesServiceSideEffect.LoadPreferences),
) {
    private companion object {
        const val DEFAULT_MCP_PORT = 8765
        const val DEFAULT_MCP_LAN_PORT = 8766
    }
}
