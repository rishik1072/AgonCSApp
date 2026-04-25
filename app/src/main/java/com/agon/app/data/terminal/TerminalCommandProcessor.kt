package com.agon.app.data.terminal

import com.agon.app.data.wifi.WifiInfoReader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Maps terminal user input to safe, simulated (or read-only) output lines.
 */
class TerminalCommandProcessor(
    private val context: android.content.Context,
) {
    private val wifiReader = WifiInfoReader(context)
    private val openPorts = listOf(21, 22, 80, 443)

    suspend fun process(
        line: String,
        hasLoc: Boolean,
        hasWifi: Boolean,
    ): List<TerminalLine> = withContext(Dispatchers.Default) {
        val cmd = line.trim()
        if (cmd.isEmpty()) return@withContext emptyList()
        val parts = cmd.split(Regex("\\s+"))
        val name = parts[0].lowercase()
        when (name) {
            "help" -> help()
            "scan" -> {
                if (parts.size > 1 && parts[1].lowercase() == "network") {
                    listOf(
                        TerminalLine("> Starting safe subnet sweep (educational)…", isMeta = true),
                    ) + simulateNetworkList()
                } else {
                    listOf(TerminalLine("Usage: scan network", isError = true))
                }
            }
            "check" -> {
                if (parts.size > 1 && parts[1].lowercase() == "ports") {
                    checkPorts()
                } else {
                    listOf(TerminalLine("Usage: check ports", isError = true))
                }
            }
            "analyze" -> {
                if (parts.size > 1 && parts[1].lowercase() == "wifi") {
                    withContext(Dispatchers.IO) { analyzeWifi(hasLoc, hasWifi) }
                } else {
                    listOf(TerminalLine("Usage: analyze wifi", isError = true))
                }
            }
            "clear" -> listOf(
                TerminalLine("Clear is handled by the UI; long-press output or report export.", isMeta = true),
            )
            else -> listOf(
                TerminalLine("Unknown command. Type: help", isError = true),
            )
        }
    }

    private fun help(): List<TerminalLine> = listOf(
        TerminalLine("AGON console — local-only education mode"),
        TerminalLine("Commands:"),
        TerminalLine("  scan network   – simulated / same-day host list (no real exploit)"),
        TerminalLine("  check ports   – show common open ports to probe (21, 22, 80, 443)"),
        TerminalLine("  analyze wifi  – read Wi‑Fi / IP info (needs permissions)"),
        TerminalLine("  help          – this message"),
    )

    private fun simulateNetworkList(): List<TerminalLine> = listOf(
        TerminalLine("host 192.168.1.1    state UP  ports 22,80,443  [lab template]"),
        TerminalLine("host 192.168.1.10   state UP  ports 22,80     [lab template]"),
        TerminalLine("host 192.168.1.20   state UP  ports 80,443     [lab template]"),
        TerminalLine("Note: use the Network Scanner screen for a device-local sweep."),
    )

    private fun checkPorts(): List<TerminalLine> = buildList {
        add(TerminalLine("Common TCP ports for spot-checks: ${openPorts.joinToString()}"))
        add(TerminalLine("Example (nmap style, simulated):"))
        add(TerminalLine("PORT   STATE  SERVICE"))
        add(TerminalLine("21/tcp open   ftp"))
        add(TerminalLine("22/tcp open   ssh"))
        add(TerminalLine("80/tcp open   http"))
        add(TerminalLine("443/tcp open  https"))
    }

    @Suppress("DEPRECATION", "InlinedApi")
    private fun analyzeWifi(hasLoc: Boolean, hasWifi: Boolean): List<TerminalLine> {
        val info = try {
            wifiReader.readOrSimulate(
                hasLocationPermission = hasLoc,
                hasWifiStatePermission = hasWifi,
            )
        } catch (e: Exception) {
            return listOf(
                TerminalLine("Wi-Fi read error: ${e.message}", isError = true),
            )
        }
        return listOf(
            TerminalLine("SSID: ${info.ssid} | IP: ${info.ipAddress} | GW: ${info.gateway}"),
            TerminalLine("RSSI: ${info.signalDbm} dBm | sim=${info.isSimulated}"),
            TerminalLine("Hint: ${info.hint.title} — ${info.hint.detail}"),
        )
    }
}

data class TerminalLine(
    val text: String,
    val isError: Boolean = false,
    val isMeta: Boolean = false,
)
