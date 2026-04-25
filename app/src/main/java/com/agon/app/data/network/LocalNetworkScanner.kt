package com.agon.app.data.network

import com.agon.app.domain.model.NetworkHost
import com.agon.app.domain.model.NetworkScanSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.withContext
import java.net.Inet4Address
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.NetworkInterface
import java.net.Socket
import java.util.Collections
import java.util.concurrent.atomic.AtomicInteger
import kotlin.random.Random

/**
 * Scans the local /24 IPv4 range for live hosts, then checks common ports (21, 22, 80, 443).
 * Falls back to [simulateScan] on failure or if no WLAN IPv4 is found.
 */
class LocalNetworkScanner(
    private val scanPorts: IntArray = intArrayOf(21, 22, 80, 443),
) {
    private val openSemaphore = Semaphore(32)

    suspend fun scanLocalSubnet(): NetworkScanSummary = withContext(Dispatchers.IO) {
        val myIp = findPrimaryLanIpv4() ?: return@withContext fallback("No private IPv4 found")
        val parts = myIp.split('.')
        if (parts.size != 4) return@withContext fallback("Invalid local IP: $myIp")
        val prefix = "${parts[0]}.${parts[1]}.${parts[2]}"
        try {
            val found = scanSubnet(prefix)
            if (found.isEmpty()) {
                return@withContext NetworkScanSummary(
                    subnet = "$prefix.0/24",
                    hosts = simulateHosts(prefix),
                    usedSimulation = true,
                    errorMessage = "No live hosts detected (common on Android if ICMP is blocked). Showing example data.",
                )
            }
            NetworkScanSummary(
                subnet = "$prefix.0/24",
                hosts = found,
                usedSimulation = false,
            )
        } catch (e: Exception) {
            fallback("Scan failed: ${e.message}", prefix)
        }
    }

    private fun fallback(msg: String, threeOctetPrefix: String? = null): NetworkScanSummary {
        val s = if (threeOctetPrefix != null) {
            "$threeOctetPrefix.0/24"
        } else {
            "192.168.1.0/24"
        }
        val p3 = threeOctetPrefix ?: "192.168.1"
        return NetworkScanSummary(
            subnet = s,
            hosts = simulateHosts(p3),
            usedSimulation = true,
            errorMessage = msg,
        )
    }

    private fun findPrimaryLanIpv4(): String? {
        return try {
            val interfaces: List<NetworkInterface> = Collections.list(NetworkInterface.getNetworkInterfaces())
            for (nif in interfaces) {
                if (!nif.isUp || nif.isLoopback) continue
                for (addr in Collections.list(nif.inetAddresses)) {
                    if (addr is Inet4Address && !addr.isLoopbackAddress) {
                        val host = hostAddressString(addr)
                        if (isPrivateIpv4(host)) return host
                    }
                }
            }
            null
        } catch (_: Exception) {
            null
        }
    }

    private fun hostAddressString(addr: Inet4Address): String {
        val b = addr.address
        return (0 until b.size).joinToString(".") { (b[it].toInt() and 0xFF).toString() }
    }

    private fun isPrivateIpv4(ip: String): Boolean {
        return ip.startsWith("192.168.") ||
            ip.startsWith("10.") ||
            (ip.startsWith("172.") && run {
                val seg = ip.split('.').getOrNull(1)?.toIntOrNull() ?: -1
                seg in 16..31
            })
    }

    private suspend fun scanSubnet(prefix: String): List<NetworkHost> = coroutineScope {
        val lastOctets = (1..254).toList()
        val responsive = lastOctets.map { octet ->
            async(Dispatchers.IO) {
                openSemaphore.acquire()
                try {
                    val host = "$prefix.$octet"
                    if (isHostReachable(host)) host else null
                } finally {
                    openSemaphore.release()
                }
            }
        }.awaitAll().filterNotNull()

        responsive.map { ip ->
            async(Dispatchers.IO) {
                val ports = scanPortsForHost(ip)
                val mac = syntheticMacFor(ip)
                NetworkHost(
                    ip = ip,
                    mac = mac,
                    status = NetworkHost.HostStatus.Up,
                    openPorts = ports,
                    simulated = false,
                )
            }
        }.awaitAll()
    }

    private fun isHostReachable(host: String, timeoutMs: Int = 400): Boolean {
        return try {
            val addr: InetAddress = InetAddress.getByName(host)
            addr.isReachable(timeoutMs)
        } catch (_: Exception) {
            false
        }
    }

    private fun scanPortsForHost(host: String, connectTimeoutMs: Int = 600): List<Int> {
        val out = ArrayList<Int>(4)
        for (p in scanPorts) {
            try {
                Socket().use { s ->
                    s.connect(InetSocketAddress(host, p), connectTimeoutMs)
                }
                out.add(p)
            } catch (_: Exception) { /* port closed or filtered */ }
        }
        return out
    }

    private fun syntheticMacFor(ip: String): String {
        val seed = ip.hashCode().toLong() and 0xFFFFFFFFL
        val r = Random(seed)
        return (0 until 6).joinToString(":") { "%02X".format(r.nextInt(256)) }
    }

    private fun simulateHosts(oct3Prefix: String): List<NetworkHost> {
        return listOf(
            NetworkHost(
                ip = "$oct3Prefix.1",
                mac = "00:1A:2B:3C:4D:5E",
                status = NetworkHost.HostStatus.Up,
                openPorts = listOf(22, 80, 443),
                simulated = true,
            ),
            NetworkHost(
                ip = "$oct3Prefix.12",
                mac = "11:22:33:44:55:66",
                status = NetworkHost.HostStatus.Up,
                openPorts = listOf(21, 22, 80),
                simulated = true,
            ),
            NetworkHost(
                ip = "$oct3Prefix.50",
                mac = "AA:BB:CC:DD:EE:FF",
                status = NetworkHost.HostStatus.Up,
                openPorts = listOf(80, 443),
                simulated = true,
            ),
        )
    }
}
