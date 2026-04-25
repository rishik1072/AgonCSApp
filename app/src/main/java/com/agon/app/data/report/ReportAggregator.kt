package com.agon.app.data.report

import com.agon.app.domain.model.NetworkScanSummary
import com.agon.app.domain.model.SecurityReport
import com.agon.app.domain.model.VulnerabilityScanResult
import com.agon.app.domain.model.WifiNetworkInfo

/**
 * In-memory store for the latest results used when generating the PDF report.
 */
object ReportAggregator {
    @Volatile
    var lastNetwork: NetworkScanSummary? = null

    @Volatile
    var lastWifi: WifiNetworkInfo? = null

    @Volatile
    var lastVulns: VulnerabilityScanResult? = null

    fun buildCurrentReport(): SecurityReport {
        val net = lastNetwork
        val wifi = lastWifi
        val vuln = lastVulns
        val score = computeScore(net, wifi, vuln)
        return SecurityReport(
            timestampMs = System.currentTimeMillis(),
            riskScore = score,
            networkScan = net,
            wifi = wifi,
            vulnerabilities = vuln,
        )
    }

    private fun computeScore(
        n: NetworkScanSummary?,
        w: WifiNetworkInfo?,
        v: VulnerabilityScanResult?,
    ): Int {
        var s = 20
        n?.let {
            s += (it.hosts.size * 3).coerceAtMost(20)
            if (it.hosts.any { h -> h.openPorts.size >= 3 }) s += 10
        }
        w?.hint?.level?.let {
            s += when (it) {
                com.agon.app.domain.model.VulnerabilityHint.RiskLevel.Low -> 0
                com.agon.app.domain.model.VulnerabilityHint.RiskLevel.Medium -> 10
                com.agon.app.domain.model.VulnerabilityHint.RiskLevel.High -> 20
            }
        }
        v?.findings?.forEach { f ->
            s += when (f.riskLevel) {
                com.agon.app.domain.model.VulnerabilityFinding.RiskLevel.Low -> 3
                com.agon.app.domain.model.VulnerabilityFinding.RiskLevel.Medium -> 7
                com.agon.app.domain.model.VulnerabilityFinding.RiskLevel.High -> 12
            }
        }
        return s.coerceIn(0, 100)
    }
}
