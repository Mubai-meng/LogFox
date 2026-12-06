package com.f0x1d.logfox.feature.preferences.presentation.service.ui

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.preference.EditTextPreference
import androidx.preference.Preference
import androidx.preference.SwitchPreferenceCompat
import com.f0x1d.logfox.core.context.isHorizontalOrientation
import com.f0x1d.logfox.core.context.toast
import com.f0x1d.logfox.core.copy.copyText
import com.f0x1d.logfox.core.tea.BaseStorePreferenceFragment
import com.f0x1d.logfox.core.ui.icons.Icons
import com.f0x1d.logfox.core.ui.preference.setupAsListPreference
import com.f0x1d.logfox.core.ui.view.setupBackButtonForNavController
import com.f0x1d.logfox.feature.preferences.presentation.R
import com.f0x1d.logfox.feature.preferences.presentation.service.PreferencesServiceCommand
import com.f0x1d.logfox.feature.preferences.presentation.service.PreferencesServiceSideEffect
import com.f0x1d.logfox.feature.preferences.presentation.service.PreferencesServiceState
import com.f0x1d.logfox.feature.preferences.presentation.service.PreferencesServiceViewModel
import com.f0x1d.logfox.feature.preferences.presentation.service.PreferencesServiceViewState
import com.f0x1d.logfox.feature.strings.Strings
import com.f0x1d.logfox.feature.terminals.api.base.TerminalType
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import dagger.hilt.android.AndroidEntryPoint
import dev.chrisbanes.insetter.applyInsetter

@AndroidEntryPoint
internal class PreferencesServiceFragment :
    BaseStorePreferenceFragment<
        PreferencesServiceViewState,
        PreferencesServiceState,
        PreferencesServiceCommand,
        PreferencesServiceSideEffect,
        PreferencesServiceViewModel,
        >() {

    override val viewModel by viewModels<PreferencesServiceViewModel>()

    private var localEndpoint: String = ""
    private var lanEndpoint: String = ""

    override fun onCreatePreferences(savedInstanceState: Bundle?, rootKey: String?) {
        addPreferencesFromResource(R.xml.settings_service)

        findPreference<SwitchPreferenceCompat>("pref_start_on_boot")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                send(PreferencesServiceCommand.StartOnBootChanged(newValue as Boolean))
                true
            }
        }

        findPreference<SwitchPreferenceCompat>("pref_show_logs_from_app_launch")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                send(PreferencesServiceCommand.ShowLogsFromAppLaunchChanged(newValue as Boolean))
                true
            }
        }

        findPreference<SwitchPreferenceCompat>("pref_mcp_enabled")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                send(PreferencesServiceCommand.McpEnabledChanged(newValue as Boolean))
                true
            }
        }

        findPreference<SwitchPreferenceCompat>("pref_mcp_auth_enabled")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                send(PreferencesServiceCommand.McpAuthEnabledChanged(newValue as Boolean))
                true
            }
        }

        findPreference<EditTextPreference>("pref_mcp_port")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                val port = (newValue as? String)?.toIntOrNull()

                if (port == null) {
                    false
                } else {
                    send(PreferencesServiceCommand.McpPortChanged(port))
                    true
                }
            }
        }

        findPreference<EditTextPreference>("pref_mcp_lan_port")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                val port = (newValue as? String)?.toIntOrNull()

                if (port == null) {
                    false
                } else {
                    send(PreferencesServiceCommand.McpLanPortChanged(port))
                    true
                }
            }
        }

        findPreference<EditTextPreference>("pref_mcp_lan_host")?.apply {
            setOnPreferenceChangeListener { _, newValue ->
                send(PreferencesServiceCommand.McpLanHostChanged((newValue as? String).orEmpty()))
                true
            }
        }

        findPreference<Preference>("pref_mcp_endpoint")?.apply {
            setOnPreferenceClickListener {
                copyText(localEndpoint)
                true
            }
        }

        findPreference<Preference>("pref_mcp_lan_endpoint")?.apply {
            setOnPreferenceClickListener {
                copyText(lanEndpoint)
                true
            }
        }

        findPreference<Preference>("pref_mcp_auth_token")?.apply {
            setOnPreferenceClickListener { preference ->
                copyText(preference.summary?.toString().orEmpty())
                true
            }
        }
    }

    private fun copyText(text: String) {
        if (text.isBlank()) return

        requireContext().copyText(text)
        requireContext().toast(Strings.mcp_copied)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        view.findViewById<MaterialToolbar>(R.id.toolbar).apply {
            setTitle(Strings.service)
            setupBackButtonForNavController()
        }

        listView.apply {
            clipToPadding = false
            applyInsetter {
                type(navigationBars = true) {
                    padding(vertical = requireContext().isHorizontalOrientation)
                }
            }
        }
    }

    override fun render(state: PreferencesServiceViewState) {
        findPreference<SwitchPreferenceCompat>("pref_mcp_enabled")?.apply {
            isChecked = state.mcpEnabled
            summary = if (state.mcpRunning) {
                requireContext().getString(
                    Strings.mcp_running,
                    state.mcpPort,
                    state.mcpLanPort,
                    state.mcpToolCount,
                )
            } else {
                requireContext().getString(Strings.mcp_stopped)
            }
        }

        findPreference<EditTextPreference>("pref_mcp_port")?.apply {
            setText(state.mcpPort.toString())
            summary = state.mcpPort.toString()
        }

        localEndpoint = state.mcpEndpoint

        findPreference<Preference>("pref_mcp_endpoint")?.apply {
            summary = state.mcpEndpoint
            isEnabled = state.mcpRunning
        }

        renderLanPort(state)

        renderLanHost(state)

        renderLanEndpoint(state)

        findPreference<Preference>("pref_mcp_auth_token")?.apply {
            summary = if (state.mcpAuthEnabled) {
                state.mcpToken
            } else {
                requireContext().getString(Strings.mcp_auth_disabled)
            }
            isEnabled = state.mcpAuthEnabled && state.mcpToken.isNotBlank()
        }

        findPreference<SwitchPreferenceCompat>("pref_mcp_auth_enabled")?.apply {
            isChecked = state.mcpAuthEnabled
            isEnabled = state.mcpEnabled
        }

        if (state.terminalNames.isEmpty()) return

        findPreference<Preference>("pref_selected_terminal_index")?.apply {
            val terminalNamesArray = state.terminalNames.toTypedArray()
            val selectedIndex = TerminalType.entries.indexOf(state.selectedTerminalType)

            setupAsListPreference(
                setupDialog = { setIcon(Icons.ic_dialog_terminal) },
                items = terminalNamesArray,
                selected = { selectedIndex },
                onSelected = { index ->
                    val type = TerminalType.entries[index]
                    send(PreferencesServiceCommand.TerminalSelected(type))
                },
            )

            summary = terminalNamesArray.getOrNull(selectedIndex) ?: ""
        }
    }

    private fun renderLanPort(state: PreferencesServiceViewState) {
        findPreference<EditTextPreference>("pref_mcp_lan_port")?.apply {
            setText(state.mcpLanPort.toString())
            summary = state.mcpLanPort.toString()
        }
    }

    private fun renderLanHost(state: PreferencesServiceViewState) {
        findPreference<EditTextPreference>("pref_mcp_lan_host")?.apply {
            setText(state.mcpLanHost)

            summary = state.mcpLanHost.ifBlank {
                requireContext().getString(Strings.mcp_lan_unknown)
            }

            dialogMessage = buildString {
                append(requireContext().getString(Strings.mcp_lan_host_desc))

                if (state.mcpDetectedHost.isNotBlank()) {
                    append("\n\n")
                    append(
                        requireContext().getString(
                            Strings.mcp_lan_host_hint,
                            state.mcpDetectedHost,
                        ),
                    )
                }
            }
        }
    }

    private fun renderLanEndpoint(state: PreferencesServiceViewState) {
        lanEndpoint = state.mcpLanEndpoint

        findPreference<Preference>("pref_mcp_lan_endpoint")?.apply {
            val endpointText = when {
                !state.mcpEnabled -> state.mcpLanEndpoint.ifBlank {
                    requireContext().getString(Strings.mcp_lan_unknown)
                }

                !state.mcpLanRunning -> requireContext().getString(
                    Strings.mcp_lan_failed,
                    state.mcpLanPort,
                )

                state.mcpLanEndpoint.isBlank() -> requireContext().getString(
                    Strings.mcp_lan_unknown,
                )

                else -> state.mcpLanEndpoint
            }

            summary = buildString {
                append(endpointText)

                if (state.mcpEnabled &&
                    state.mcpLanHost.isNotBlank() &&
                    state.mcpDetectedHost.isNotBlank() &&
                    state.mcpLanHost != state.mcpDetectedHost
                ) {
                    append("\n")
                    append(
                        requireContext().getString(
                            Strings.mcp_lan_host_missing,
                            state.mcpLanHost,
                            state.mcpDetectedHost,
                        ),
                    )
                }
            }

            isEnabled = state.mcpLanRunning && state.mcpLanEndpoint.isNotBlank()
        }
    }

    override fun handleSideEffect(sideEffect: PreferencesServiceSideEffect) {
        when (sideEffect) {
            is PreferencesServiceSideEffect.ShowTerminalRestartDialog -> {
                MaterialAlertDialogBuilder(requireContext())
                    .setIcon(Icons.ic_dialog_terminal)
                    .setTitle(Strings.new_terminal_selected)
                    .setMessage(Strings.new_terminal_selected_question)
                    .setPositiveButton(Strings.yes) { _, _ ->
                        send(PreferencesServiceCommand.ConfirmRestartLogging)
                    }
                    .setNeutralButton(Strings.no, null)
                    .show()
            }

            is PreferencesServiceSideEffect.ShowTerminalUnavailableToast -> {
                requireContext().toast(Strings.terminal_unavailable)
            }

            is PreferencesServiceSideEffect.ShowMcpPortsConflictToast -> {
                requireContext().toast(Strings.mcp_ports_conflict)
            }

            is PreferencesServiceSideEffect.ShowAndroid13WarningDialog -> {
                MaterialAlertDialogBuilder(requireContext())
                    .setIcon(Icons.ic_dialog_warning)
                    .setTitle(Strings.warning)
                    .setMessage(Strings.android13_start_on_boot_warning)
                    .setCancelable(false)
                    .setPositiveButton(android.R.string.ok, null)
                    .show()
            }

            // Business logic side effects - handled by EffectHandler
            else -> Unit
        }
    }
}
