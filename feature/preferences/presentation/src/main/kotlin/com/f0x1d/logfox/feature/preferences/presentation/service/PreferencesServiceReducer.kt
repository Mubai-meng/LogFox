package com.f0x1d.logfox.feature.preferences.presentation.service

import com.f0x1d.logfox.core.compat.isAtLeastAndroid13
import com.f0x1d.logfox.core.tea.ReduceResult
import com.f0x1d.logfox.core.tea.Reducer
import com.f0x1d.logfox.core.tea.noSideEffects
import com.f0x1d.logfox.core.tea.withSideEffects
import com.f0x1d.logfox.feature.terminals.api.base.TerminalType
import javax.inject.Inject

internal class PreferencesServiceReducer @Inject constructor() : Reducer<PreferencesServiceState, PreferencesServiceCommand, PreferencesServiceSideEffect> {

    override fun reduce(
        state: PreferencesServiceState,
        command: PreferencesServiceCommand,
    ): ReduceResult<PreferencesServiceState, PreferencesServiceSideEffect> = when (command) {
        is PreferencesServiceCommand.Load -> {
            state.withSideEffects(PreferencesServiceSideEffect.LoadPreferences)
        }

        is PreferencesServiceCommand.PreferencesLoaded -> {
            state.copy(
                selectedTerminalType = command.selectedTerminalType,
                terminalNames = command.terminalNames,
            ).noSideEffects()
        }

        is PreferencesServiceCommand.McpStateLoaded -> {
            state.copy(
                mcpEnabled = command.enabled,
                mcpRunning = command.running,
                mcpPort = command.port,
                mcpEndpoint = command.endpoint,
                mcpLanRunning = command.lanRunning,
                mcpLanPort = command.lanPort,
                mcpLanHost = command.lanHost,
                mcpLanEndpoint = command.lanEndpoint,
                mcpDetectedHost = command.detectedHost,
                mcpToken = command.token,
                mcpAuthEnabled = command.authEnabled,
                mcpToolCount = command.toolCount,
            ).noSideEffects()
        }

        is PreferencesServiceCommand.McpAuthEnabledChanged -> {
            state.copy(mcpAuthEnabled = command.enabled).withSideEffects(
                PreferencesServiceSideEffect.SetMcpAuthEnabled(command.enabled),
            )
        }

        is PreferencesServiceCommand.McpEnabledChanged -> {
            state.copy(mcpEnabled = command.enabled).withSideEffects(
                PreferencesServiceSideEffect.SetMcpEnabled(command.enabled),
            )
        }

        is PreferencesServiceCommand.McpPortChanged -> {
            when {
                command.port !in MIN_MCP_PORT..MAX_MCP_PORT -> state.noSideEffects()

                command.port == state.mcpLanPort -> state.withSideEffects(
                    PreferencesServiceSideEffect.ShowMcpPortsConflictToast,
                )

                else -> state.withSideEffects(
                    PreferencesServiceSideEffect.SetMcpPort(command.port),
                )
            }
        }

        is PreferencesServiceCommand.McpLanPortChanged -> {
            when {
                command.port !in MIN_MCP_PORT..MAX_MCP_PORT -> state.noSideEffects()

                command.port == state.mcpPort -> state.withSideEffects(
                    PreferencesServiceSideEffect.ShowMcpPortsConflictToast,
                )

                else -> state.withSideEffects(
                    PreferencesServiceSideEffect.SetMcpLanPort(command.port),
                )
            }
        }

        is PreferencesServiceCommand.McpLanHostChanged -> {
            state.withSideEffects(
                PreferencesServiceSideEffect.SetMcpLanHost(command.host.trim()),
            )
        }

        is PreferencesServiceCommand.TerminalSelected -> {
            if (state.selectedTerminalType == command.type) {
                // Same terminal selected, just restart logging
                state.withSideEffects(PreferencesServiceSideEffect.RestartLogging)
            } else {
                // Different terminal, check if it's supported
                state.withSideEffects(
                    PreferencesServiceSideEffect.CheckTerminalSupport(command.type),
                )
            }
        }

        is PreferencesServiceCommand.TerminalSupported -> {
            state.copy(selectedTerminalType = command.type).withSideEffects(
                PreferencesServiceSideEffect.SaveTerminalType(command.type),
                PreferencesServiceSideEffect.ShowTerminalRestartDialog,
            )
        }

        is PreferencesServiceCommand.TerminalNotSupported -> {
            state.withSideEffects(PreferencesServiceSideEffect.ShowTerminalUnavailableToast)
        }

        is PreferencesServiceCommand.StartOnBootChanged -> {
            val isDefaultTerminal = state.selectedTerminalType == TerminalType.Default
            if (isAtLeastAndroid13 && command.enabled && isDefaultTerminal) {
                state.withSideEffects(PreferencesServiceSideEffect.ShowAndroid13WarningDialog)
            } else {
                state.noSideEffects()
            }
        }

        is PreferencesServiceCommand.ShowLogsFromAppLaunchChanged -> {
            if (!command.enabled) {
                state.withSideEffects(PreferencesServiceSideEffect.RestartLogging)
            } else {
                state.noSideEffects()
            }
        }

        is PreferencesServiceCommand.ConfirmRestartLogging -> {
            state.withSideEffects(PreferencesServiceSideEffect.RestartLogging)
        }
    }

    private companion object {
        const val MIN_MCP_PORT = 1024
        const val MAX_MCP_PORT = 65535
    }
}