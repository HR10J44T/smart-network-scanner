package com.arya.smartnetworkscanner.data

import android.content.Context
import com.arya.smartnetworkscanner.domain.DeviceInfo
import com.arya.smartnetworkscanner.domain.NetworkEnvironment
import com.arya.smartnetworkscanner.domain.ScanMetrics
import com.arya.smartnetworkscanner.util.DeviceClassifier
import com.arya.smartnetworkscanner.util.DispatchersProvider
import com.arya.smartnetworkscanner.util.NetworkUtils
import com.arya.smartnetworkscanner.util.PortProfiles
import com.arya.smartnetworkscanner.util.ThreatAnalyzer
import com.arya.smartnetworkscanner.util.VendorLookup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import java.net.InetSocketAddress
import java.net.Socket
import java.util.concurrent.atomic.AtomicInteger

class NetworkScannerRepository {

    suspend fun environment(context: Context): NetworkEnvironment = withContext(DispatchersProvider.io) {
        NetworkUtils.getNetworkEnvironment(context)
    }

    suspend fun scan(
        context: Context,
        progress: suspend (Int, Int) -> Unit
    ): Pair<List<DeviceInfo>, ScanMetrics> = withContext(DispatchersProvider.io) {
        val env = NetworkUtils.getNetworkEnvironment(context)
        val arpCache = NetworkUtils.readArpTable().toMutableMap()
        val scanned = AtomicInteger(0)
        val totalHosts = 254

        val devices = coroutineScope {
            (1..254).map { host ->
                async {
                    ensureProgress(progress, scanned.incrementAndGet(), totalHosts)
                    val ip = "${env.subnetPrefix}.$host"
                    scanHost(ip, env.gateway, arpCache[ip])
                }
            }.awaitAll().filterNotNull().sortedBy { it.ipAddress }
        }

        val metrics = ScanMetrics(
            scannedHosts = totalHosts,
            activeHosts = devices.size,
            suspiciousHosts = devices.count { it.riskLevel.name == "HIGH" || it.riskLevel.name == "MEDIUM" },
            openServices = devices.sumOf { it.openPorts.size }
        )

        devices to metrics
    }

    private suspend fun ensureProgress(progress: suspend (Int, Int) -> Unit, current: Int, total: Int) {
        progress(current, total)
    }

    private fun scanHost(ip: String, gateway: String, cachedMac: String?): DeviceInfo? {
        try {
            val reachable = isHostReachable(ip)
            if (!reachable) return null

            val hostName = runCatching { java.net.InetAddress.getByName(ip).canonicalHostName }.getOrNull()
                ?.takeIf { it != ip }
                ?: "host-${ip.substringAfterLast('.')}"

            val openPorts = PortProfiles.defaultPorts.filter { isPortOpen(ip, it) }
            val vendor = VendorLookup.lookup(cachedMac)
            val isGateway = ip == gateway
            val deviceType = DeviceClassifier.classify(hostName, vendor, openPorts, isGateway)
            val (risk, reason) = ThreatAnalyzer.analyze(
                hostName = hostName,
                openPorts = openPorts,
                deviceType = deviceType,
                isGateway = isGateway,
                isKnown = isGateway || hostName.contains("android", ignoreCase = true)
            )

            return DeviceInfo(
                ipAddress = ip,
                hostName = hostName,
                macAddress = cachedMac,
                vendor = vendor,
                openPorts = openPorts,
                deviceType = deviceType,
                riskLevel = risk,
                suspiciousReason = reason,
                latencyMs = null,
                isGateway = isGateway,
                isKnown = isGateway || hostName.contains("android", ignoreCase = true)
            )
        } catch (_: CancellationException) {
            throw CancellationException()
        } catch (_: Exception) {
            return null
        }
    }

    private fun isHostReachable(ip: String): Boolean {
        return runCatching {
            val address = java.net.InetAddress.getByName(ip)
            address.isReachable(200)
        }.getOrDefault(false)
    }

    private fun isPortOpen(ip: String, port: Int): Boolean {
        return runCatching {
            Socket().use { socket ->
                socket.connect(InetSocketAddress(ip, port), 120)
                true
            }
        }.getOrDefault(false)
    }
}
