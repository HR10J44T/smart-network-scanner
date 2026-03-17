package com.arya.smartnetworkscanner.util

object VendorLookup {
    private val vendorPrefixes = mapOf(
        "B8:27:EB" to "Raspberry Pi Foundation",
        "DC:A6:32" to "Raspberry Pi Trading",
        "FC:FB:FB" to "Google / Nest",
        "44:65:0D" to "Amazon Technologies",
        "3C:5A:B4" to "Google",
        "E4:F0:42" to "Samsung Electronics",
        "F4:F5:D8" to "Xiaomi",
        "00:1A:11" to "Cisco",
        "00:1F:90" to "Liteon / Router",
        "AC:84:C6" to "TP-Link",
        "C8:3A:35" to "Tenda",
        "70:4F:57" to "Hikvision",
        "00:40:8C" to "Axis Communications"
    )

    fun lookup(mac: String?): String? {
        if (mac.isNullOrBlank() || mac.length < 8) return null
        return vendorPrefixes[mac.take(8)]
    }
}
