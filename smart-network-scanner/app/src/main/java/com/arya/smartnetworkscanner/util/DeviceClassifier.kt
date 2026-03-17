package com.arya.smartnetworkscanner.util

import com.arya.smartnetworkscanner.domain.DeviceType

object DeviceClassifier {
    fun classify(hostName: String, vendor: String?, ports: List<Int>, isGateway: Boolean): DeviceType {
        val name = hostName.lowercase()
        val vendorText = vendor.orEmpty().lowercase()

        return when {
            isGateway -> DeviceType.ROUTER
            PortProfiles.isCameraLike(ports) || vendorText.contains("hikvision") || vendorText.contains("axis") -> DeviceType.CAMERA
            vendorText.contains("nest") || vendorText.contains("amazon") || vendorText.contains("xiaomi") || ports.contains(554) -> DeviceType.IOT
            name.contains("iphone") || name.contains("android") || name.contains("pixel") || name.contains("galaxy") -> DeviceType.PHONE
            name.contains("macbook") || name.contains("laptop") || name.contains("pc") || ports.contains(445) -> DeviceType.LAPTOP
            ports.contains(22) || ports.contains(443) && ports.contains(80) -> DeviceType.SERVER
            else -> DeviceType.UNKNOWN
        }
    }
}
