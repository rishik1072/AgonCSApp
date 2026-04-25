package com.agon.app.domain.model

/**
 * Simulated frame for the packet monitor (educational display only; no real capture).
 */
data class SimulatedPacket(
    val time: String,
    val sourceIp: String,
    val destIp: String,
    val direction: Direction,
    val protocol: String,
    val length: Int,
    val info: String,
) {
    enum class Direction { In, Out }
}
