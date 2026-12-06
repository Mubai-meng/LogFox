package com.f0x1d.logfox.feature.preferences.presentation.service

import android.content.Context
import com.f0x1d.logfox.core.tea.EffectHandler
import com.f0x1d.logfox.feature.logging.api.presentation.LoggingServiceDelegate
import com.f0x1d.logfox.feature.mcp.api.domain.GetMcpServerStateFlowUseCase
import com.f0x1d.logfox.feature.mcp.api.domain.SetMcpServerEnabledUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpAuthEnabledUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpLanHostUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpLanPortUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.mcp.SetMcpPortUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.terminal.GetSelectedTerminalTypeFlowUseCase
import com.f0x1d.logfox.feature.preferences.api.domain.terminal.SetSelectedTerminalTypeUseCase
import com.f0x1d.logfox.feature.terminals.api.base.Terminal
import com.f0x1d.logfox.feature.terminals.api.base.TerminalType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import javax.inject.Inject

internal class PreferencesServiceEffectHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val getSelectedTerminalTypeFlowUseCase: GetSelectedTerminalTypeFlowUseCase,
    private val setSelectedTerminalTypeUseCase: SetSelectedTerminalTypeUseCase,
    private val terminals: Map<TerminalType, @JvmSuppressWildcards Terminal>,
    private val loggingServiceDelegate: LoggingServiceDelegate,
    private val getMcpServerStateFlowUseCase: GetMcpServerStateFlowUseCase,
    private val setMcpServerEnabledUseCase: SetMcpServerEnabledUseCase,
    private val setMcpPortUseCase: SetMcpPortUseCase,
    private val setMcpLanPortUseCase: SetMcpLanPortUseCase,
    private val setMcpLanHostUseCase: SetMcpLanHostUseCase,
    private val setMcpAuthEnabledUseCase: SetMcpAuthEnabledUseCase,
) : EffectHandler<PreferencesServiceSideEffect, PreferencesServiceCommand> {

    override suspend fun handle(
        effect: PreferencesServiceSideEffect,
        onCommand: suspend (PreferencesServiceCommand) -> Unit,
    ) {
        when (effect) {
            is PreferencesServiceSideEffect.LoadPreferences -> coroutineScope {
                launch {
                    getSelectedTerminalTypeFlowUseCase().collect { selectedType ->
                        onCommand(
                            PreferencesServiceCommand.PreferencesLoaded(
                                selectedTerminalType = selectedType,
                                terminalNames = TerminalType.entries.map { type ->
                                    context.getString(terminals.getValue(type).title)
                                },
                            ),
                        )
                    }
                }

                launch {
                    getMcpServerStateFlowUseCase().collect { mcpState ->
                        onCommand(
                            PreferencesServiceCommand.McpStateLoaded(
                                enabled = mcpState.enabled,
                                running = mcpState.running,
                                port = mcpState.port,
                                endpoint = mcpState.endpoint,
                                lanRunning = mcpState.lanRunning,
                                lanPort = mcpState.lanPort,
                                lanHost = mcpState.lanHost,
                                lanEndpoint = mcpState.lanEndpoint,
                                detectedHost = mcpState.detectedHost,
                                token = mcpState.token,
                                authEnabled = mcpState.authEnabled,
                                toolCount = mcpState.toolCount,
                            ),
                        )
                    }
                }
            }

            is PreferencesServiceSideEffect.SetMcpEnabled -> {
                setMcpServerEnabledUseCase(effect.enabled)
            }

            is PreferencesServiceSideEffect.SetMcpPort -> {
                setMcpPortUseCase(effect.port)
            }

            is PreferencesServiceSideEffect.SetMcpLanPort -> {
                setMcpLanPortUseCase(effect.port)
            }

            is PreferencesServiceSideEffect.SetMcpLanHost -> {
                setMcpLanHostUseCase(effect.host)
            }

            is PreferencesServiceSideEffect.SetMcpAuthEnabled -> {
                setMcpAuthEnabledUseCase(effect.enabled)
            }

            is PreferencesServiceSideEffect.CheckTerminalSupport -> {
                val terminal = terminals.getValue(effect.type)
                if (terminal.isSupported()) {
                    onCommand(PreferencesServiceCommand.TerminalSupported(effect.type))
                } else {
                    onCommand(PreferencesServiceCommand.TerminalNotSupported)
                }
            }

            is PreferencesServiceSideEffect.SaveTerminalType -> {
                setSelectedTerminalTypeUseCase(effect.type)
            }

            is PreferencesServiceSideEffect.RestartLogging -> {
                loggingServiceDelegate.restartLogging()
            }

            // UI side effects - handled by Fragment
            is PreferencesServiceSideEffect.ShowTerminalRestartDialog -> {
                Unit
            }

            is PreferencesServiceSideEffect.ShowTerminalUnavailableToast -> {
                Unit
            }

            is PreferencesServiceSideEffect.ShowAndroid13WarningDialog -> {
                Unit
            }

            is PreferencesServiceSideEffect.ShowMcpPortsConflictToast -> {
                Unit
            }
        }
    }
}