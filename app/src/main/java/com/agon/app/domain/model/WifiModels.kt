package com.agon.app.domain.model

/**
 * Current Wi‑Fi / link details shown in the analyzer (real when permissions allow).
 */
data class WifiNetworkInfo(
    val ssid: String,
    val bssid: String,
    val ipAddress: String,
    val gateway: String,
    val signalDbm: Int,
    val linkSpeedMbps: Int?,
    val frequencyMhz: Int?,
    val securityType: String,
    val isSimulated: Boolean,
    val hint: VulnerabilityHint,
)

data class VulnerabilityHint(
    val level: RiskLevel,
    val title: String,
    val detail: String,
) {
    enum class RiskLevel { Low, Medium, High }
}
