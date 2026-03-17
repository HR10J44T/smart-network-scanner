package com.arya.smartnetworkscanner.util

import com.arya.smartnetworkscanner.domain.DeviceInfo
import com.arya.smartnetworkscanner.domain.DeviceType
import com.arya.smartnetworkscanner.domain.RiskLevel

object ThreatAnalyzer {
    fun analyze(
        hostName: String,
        openPorts: List<Int>,
        deviceType: DeviceType,
        isGateway: Boolean,
        isKnown: Boolean
    ): Pair<RiskLevel, String?> {
        val reasons = mutableListOf<String>()
        var score = 0

        if (!isKnown && deviceType in listOf(DeviceType.IOT, DeviceType.CAMERA, DeviceType.UNKNOWN)) {
            score += 2
            reasons += "Unknown ${deviceType.name.lowercase()} device pattern"
        }
        if (PortProfiles.isCameraLike(openPorts) && !isGateway) {
            score += 2
            reasons += "Camera/streaming ports detected (${openPorts.filter { it in listOf(554, 81, 8080) }})"
        }
        if (PortProfiles.hasAdminSurface(openPorts) && openPorts.size >= 3) {
            score += 2
            reasons += "Multiple admin-facing ports exposed"
        }
        if (PortProfiles.isFileShareExposed(openPorts)) {
            score += 1
            reasons += "SMB/file sharing ports are open"
        }
        if (openPorts.contains(23)) {
            score += 3
            reasons += "Telnet detected"
        }

        val risk = when {
            score >= 5 -> RiskLevel.HIGH
            score >= 3 -> RiskLevel.MEDIUM
            score >= 1 -> RiskLevel.LOW
            else -> RiskLevel.SAFE
        }

        return risk to reasons.takeIf { it.isNotEmpty() }?.joinToString(" • ")
    }

    fun headline(device: DeviceInfo): String {
        return device.suspiciousReason?.let {
            "AI signal: ${it}."
        } ?: "AI signal: no strong anomaly detected."
    }
}
