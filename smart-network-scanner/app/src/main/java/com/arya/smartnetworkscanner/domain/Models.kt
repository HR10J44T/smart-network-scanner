package com.arya.smartnetworkscanner.domain

import androidx.compose.runtime.Immutable

@Immutable
data class DeviceInfo(
    val ipAddress: String,
    val hostName: String,
    val macAddress: String?,
    val vendor: String?,
    val openPorts: List<Int>,
    val deviceType: DeviceType,
    val riskLevel: RiskLevel,
    val suspiciousReason: String?,
    val latencyMs: Long?,
    val isGateway: Boolean = false,
    val isKnown: Boolean = false,
)

@Immutable
data class NetworkEnvironment(
    val ssid: String = "Unknown",
    val localIp: String = "-",
    val subnetPrefix: String = "192.168.1",
    val gateway: String = "-",
    val note: String = "Ready"
)

enum class DeviceType {
    ROUTER,
    PHONE,
    LAPTOP,
    IOT,
    CAMERA,
    SERVER,
    UNKNOWN
}

enum class RiskLevel {
    SAFE,
    LOW,
    MEDIUM,
    HIGH
}

data class ScanMetrics(
    val scannedHosts: Int = 0,
    val activeHosts: Int = 0,
    val suspiciousHosts: Int = 0,
    val openServices: Int = 0,
)
