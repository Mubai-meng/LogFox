package com.f0x1d.logfox.feature.mcp.impl

import java.net.Inet4Address
import java.net.NetworkInterface

/**
 * Picks the IPv4 address other devices on the same network can reach this device at.
 *
 * The order is deliberately stable and prefers real network interfaces over
 * virtual ones, so the address detected on the first run is the one that keeps
 * showing up afterwards.
 */
internal object LanAddressResolver {

    fun detect(): String = candidates().firstOrNull().orEmpty()

    fun addresses(): List<String> = candidates()

    fun isPresent(host: String): Boolean = host.isNotBlank() && addresses().any { address ->
        address == host
    }

    private fun candidates(): List<String> = runCatching {
        NetworkInterface.getNetworkInterfaces()
            .asSequence()
            .filter { networkInterface -> networkInterface.isUp }
            .filterNot { networkInterface -> networkInterface.isLoopback }
            .flatMap { networkInterface ->
                val priority = priorityOf(networkInterface.name)

                networkInterface.inetAddresses.asSequence()
                    .filterIsInstance<Inet4Address>()
                    .filter { address -> address.isSiteLocalAddress && !address.isLoopbackAddress }
                    .map { address -> priority to address.hostAddress.orEmpty() }
            }
            .filter { candidate -> candidate.second.isNotBlank() }
            .sortedWith(compareBy({ candidate -> candidate.first }, { candidate -> candidate.second }))
            .map { candidate -> candidate.second }
            .toList()
    }.getOrDefault(emptyList())

    private fun priorityOf(name: String): Int {
        val normalized = name.lowercase()

        return when {
            normalized.startsWith("wlan") ||
                normalized.startsWith("wifi") ||
                normalized.startsWith("eth") ||
                normalized.startsWith("ap") ||
                normalized.startsWith("softap") -> PRIORITY_PHYSICAL

            normalized.startsWith("tun") ||
                normalized.startsWith("tap") ||
                normalized.startsWith("ppp") ||
                normalized.startsWith("rmnet") ||
                normalized.startsWith("ccmni") ||
                normalized.startsWith("radio") ||
                normalized.startsWith("v4-") -> PRIORITY_VIRTUAL

            else -> PRIORITY_OTHER
        }
    }

    private const val PRIORITY_PHYSICAL = 0
    private const val PRIORITY_OTHER = 1
    private const val PRIORITY_VIRTUAL = 2
}
