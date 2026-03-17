package com.arya.smartnetworkscanner.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.wifi.WifiManager
import android.os.Build
import com.arya.smartnetworkscanner.domain.NetworkEnvironment
import java.io.BufferedReader
import java.io.File
import java.io.FileReader
import java.net.Inet4Address
import java.net.NetworkInterface
import java.util.Collections
import java.util.Locale

object NetworkUtils {

    fun getNetworkEnvironment(context: Context): NetworkEnvironment {
        val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val activeNetwork = connectivityManager.activeNetwork
        val linkProperties = connectivityManager.getLinkProperties(activeNetwork)

        val localIp = getLocalIpv4Address() ?: "192.168.1.100"
        val gateway = linkProperties?.routes?.firstOrNull { it.gateway is Inet4Address }?.gateway?.hostAddress ?: guessGateway(localIp)
        val subnetPrefix = localIp.substringBeforeLast('.')

        val ssid = try {
            when {
                Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU -> wifiManager.connectionInfo?.ssid?.trim('"') ?: "Unknown Wi‑Fi"
                else -> wifiManager.connectionInfo?.ssid?.trim('"') ?: "Unknown Wi‑Fi"
            }
        } catch (_: SecurityException) {
            "Permission required"
        }

        val note = buildString {
            append("Scanning local subnet only. ")
            append("MAC discovery depends on ARP availability on the device.")
        }

        return NetworkEnvironment(
            ssid = ssid,
            localIp = localIp,
            gateway = gateway,
            subnetPrefix = subnetPrefix,
            note = note
        )
    }

    private fun guessGateway(localIp: String): String = localIp.substringBeforeLast('.') + ".1"

    private fun getLocalIpv4Address(): String? {
        val interfaces = Collections.list(NetworkInterface.getNetworkInterfaces())
        return interfaces
            .flatMap { Collections.list(it.inetAddresses) }
            .firstOrNull { !it.isLoopbackAddress && it is Inet4Address }
            ?.hostAddress
    }

    fun readArpTable(): Map<String, String> {
        val arpFile = File("/proc/net/arp")
        if (!arpFile.exists()) return emptyMap()

        return runCatching {
            BufferedReader(FileReader(arpFile)).useLines { lines ->
                lines.drop(1)
                    .mapNotNull { line ->
                        val parts = line.split(Regex("\\s+"))
                        if (parts.size >= 4) {
                            val ip = parts[0]
                            val mac = parts[3].uppercase(Locale.US)
                            if (mac != "00:00:00:00:00:00") ip to mac else null
                        } else null
                    }
                    .toMap()
            }
        }.getOrElse { emptyMap() }
    }
}
