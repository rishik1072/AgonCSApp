package com.agon.app.domain.model

import java.util.UUID

/**
 * Aggregated in-app report for export (PDF / share).
 */
data class SecurityReport(
    val id: String = UUID.randomUUID().toString(),
    val timestampMs: Long,
    val riskScore: Int,
    val networkScan: NetworkScanSummary?,
    val wifi: WifiNetworkInfo?,
    val vulnerabilities: VulnerabilityScanResult?,
    val notes: String = "",
) {
    fun riskLabel(): String = when {
        riskScore >= 70 -> "High"
        riskScore >= 40 -> "Medium"
        else -> "Low"
    }
}
