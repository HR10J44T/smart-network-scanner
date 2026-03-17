package com.arya.smartnetworkscanner.util

object PortProfiles {
    val defaultPorts = listOf(21, 22, 23, 53, 80, 81, 135, 139, 443, 445, 554, 8080, 8443)

    private val cameraPorts = setOf(554, 81, 8080)
    private val adminPorts = setOf(21, 22, 23, 80, 443, 8080, 8443)
    private val smbPorts = setOf(139, 445)

    fun isCameraLike(ports: List<Int>): Boolean = cameraPorts.any { it in ports }
    fun hasAdminSurface(ports: List<Int>): Boolean = adminPorts.any { it in ports }
    fun isFileShareExposed(ports: List<Int>): Boolean = smbPorts.any { it in ports }
}
