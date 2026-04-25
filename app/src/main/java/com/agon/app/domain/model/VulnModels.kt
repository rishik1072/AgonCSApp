package com.agon.app.domain.model

/**
 * Simulated / educational web vulnerability finding.
 */
data class VulnerabilityFinding(
    val id: String,
    val type: VulnType,
    val riskLevel: RiskLevel,
    val testPayload: String,
    val explanation: String,
    val prevention: String,
) {
    enum class VulnType { SqlInjection, Xss, Other }
    enum class RiskLevel { Low, Medium, High }
}

data class VulnerabilityScanResult(
    val targetUrl: String,
    val findings: List<VulnerabilityFinding>,
    val isSimulated: Boolean,
)
