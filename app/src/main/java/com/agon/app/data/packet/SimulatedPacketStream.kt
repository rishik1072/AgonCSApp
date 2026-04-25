package com.agon.app.data.packet

import com.agon.app.domain.model.SimulatedPacket
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.random.Random

object SimulatedPacketStream {
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    private val protocols = listOf("HTTP", "TCP", "UDP", "TLSv1.3", "DNS")
    private val rng = Random(System.currentTimeMillis())

    fun next(): SimulatedPacket {
        val protocol = protocols.random(rng)
        val src = "192.168.1.${rng.nextInt(2, 255)}"
        val dst = if (protocol == "DNS") "8.8.8.8" else "104.21.44.${rng.nextInt(1, 254)}"
        val dir = if (rng.nextBoolean()) SimulatedPacket.Direction.In else SimulatedPacket.Direction.Out
        val len = rng.nextInt(64, 1500)
        val info = when (protocol) {
            "HTTP" -> if (dir == SimulatedPacket.Direction.Out) "GET /index.html HTTP/1.1" else "200 OK 12KB"
            "TCP" -> "ACK Seq=${rng.nextInt(1000, 9000)}"
            "UDP" -> "Src=${rng.nextInt(1024, 65535)} → Dst=53"
            "TLSv1.3" -> "Application data"
            "DNS" -> "A example.com"
            else -> "frame"
        }
        return SimulatedPacket(
            time = timeFormat.format(Date()),
            sourceIp = src,
            destIp = dst,
            direction = dir,
            protocol = protocol,
            length = len,
            info = info,
        )
    }
}
