package com.agon.app.domain.model

/**
 * A host discovered on the local subnet with optional open TCP ports.
 */
data class NetworkHost(
    val ip: String,
    val mac: String,
    val status: HostStatus,
    val openPorts: List<Int> = emptyList(),
    val simulated: Boolean = false,
) {
    enum class HostStatus { Up, Down }
}

/**
 * Result of a full network + port scan for reporting.
 */
data class NetworkScanSummary(
    val subnet: String,
    val hosts: List<NetworkHost>,
    val usedSimulation: Boolean,
    val errorMessage: String? = null,
)
