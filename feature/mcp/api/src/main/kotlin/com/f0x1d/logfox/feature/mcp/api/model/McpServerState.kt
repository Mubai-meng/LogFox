package com.f0x1d.logfox.feature.mcp.api.model

data class McpServerState(
    val enabled: Boolean,
    /** Local listener bound to loopback, reachable through `adb forward`. */
    val running: Boolean,
    val port: Int,
    /** Stable loopback endpoint, only changes when the port is edited by hand. */
    val endpoint: String,
    /** LAN listener bound to every interface, for other devices on the network. */
    val lanRunning: Boolean,
    val lanPort: Int,
    /** Address pinned for the LAN endpoint, empty until one is detected or typed. */
    val lanHost: String,
    val lanEndpoint: String,
    /** Address detected on the network interfaces right now, may differ from [lanHost]. */
    val detectedHost: String,
    val token: String,
    val authEnabled: Boolean,
    val toolCount: Int,
)
