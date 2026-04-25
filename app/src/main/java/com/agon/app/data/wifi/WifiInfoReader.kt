package com.agon.app.data.wifi

import android.annotation.SuppressLint
import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import com.agon.app.domain.model.VulnerabilityHint
import com.agon.app.domain.model.WifiNetworkInfo

/**
 * Reads connected Wi‑Fi and IP details. SSID on Android 10+ may require location permission.
 */
class WifiInfoReader(private val appContext: Context) {

    @SuppressLint("MissingPermission", "InlinedApi")
    fun readOrSimulate(
        hasLocationPermission: Boolean,
        hasWifiStatePermission: Boolean,
    ): WifiNetworkInfo {
        if (!hasWifiStatePermission) return fallbackSim("Wi‑Fi state not granted")

        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val link = cm?.getLinkProperties(cm.activeNetwork) ?: return fallbackSim("No active link")

        val ipv4 = link.linkAddresses
            .map { it.address.hostAddress }
            .firstOrNull { it != null && it.contains('.') && !it.startsWith("127") }
            ?: "0.0.0.0"

        val gateway = link.routes
            .firstOrNull { it.gateway is java.net.Inet4Address }?.gateway?.hostAddress
            ?: "0.0.0.0"

        val wifiManager = appContext.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
        val info: WifiInfo? = wifiManager?.connectionInfo

        val ssid: String
        val bssid: String
        val rssi: Int
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && !hasLocationPermission) {
            ssid = "SSID hidden (location permission required)"
            bssid = info?.bssid ?: "unknown"
            rssi = info?.rssi ?: -60
        } else {
            var rawSsid = info?.ssid?.removeSurrounding("\"") ?: "unknown"
            if (rawSsid == "<unknown ssid>") rawSsid = "unknown"
            ssid = rawSsid
            bssid = info?.bssid ?: "unknown"
            rssi = info?.rssi ?: -60
        }

        val speed = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) info?.linkSpeed else null
        val freq = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) info?.frequency else null
        val security = "See system settings" // full scan would need SCAN permission + scan results

        val hint = buildHint(ipv4, ssid, rssi)
        return WifiNetworkInfo(
            ssid = ssid,
            bssid = bssid,
            ipAddress = ipv4,
            gateway = gateway,
            signalDbm = rssi,
            linkSpeedMbps = speed,
            frequencyMhz = freq,
            securityType = security,
            isSimulated = false,
            hint = hint,
        )
    }

    private fun buildHint(ipv4: String, ssid: String, rssi: Int): VulnerabilityHint {
        return when {
            ssid.equals("open", true) || ssid == "Cafe_Free_WiFi" -> VulnerabilityHint(
                VulnerabilityHint.RiskLevel.High,
                "Open or untrusted network",
                "Unencrypted or public SSIDs are vulnerable to eavesdropping. Prefer WPA3 and avoid sensitive logins on untrusted APs.",
            )
            rssi < -80 -> VulnerabilityHint(
                VulnerabilityHint.RiskLevel.Medium,
                "Weak signal",
                "At the edge of coverage, clients may fall back to lower rates or drop; verify you are on the intended AP.",
            )
            ipv4 == "0.0.0.0" -> VulnerabilityHint(
                VulnerabilityHint.RiskLevel.Medium,
                "No IPv4 on link",
                "Check DHCP or static configuration.",
            )
            else -> VulnerabilityHint(
                VulnerabilityHint.RiskLevel.Low,
                "Good baseline",
                "Keep firmware updated, use strong WPA2/WPA3, and disable WPS on home routers if not needed.",
            )
        }
    }

    private fun fallbackSim(reason: String): WifiNetworkInfo {
        return WifiNetworkInfo(
            ssid = "Simulated_Net",
            bssid = "00:11:22:33:44:55",
            ipAddress = "192.168.1.10",
            gateway = "192.168.1.1",
            signalDbm = -48,
            linkSpeedMbps = 866,
            frequencyMhz = 5180,
            securityType = "WPA2-PSK (simulated)",
            isSimulated = true,
            hint = VulnerabilityHint(
                VulnerabilityHint.RiskLevel.Low,
                "Simulation mode",
                "Showing sample data: $reason",
            ),
        )
    }
}
