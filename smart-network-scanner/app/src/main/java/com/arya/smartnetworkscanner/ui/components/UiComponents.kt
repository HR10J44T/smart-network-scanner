package com.arya.smartnetworkscanner.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Router
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.arya.smartnetworkscanner.domain.DeviceInfo
import com.arya.smartnetworkscanner.domain.DeviceType
import com.arya.smartnetworkscanner.domain.RiskLevel
import com.arya.smartnetworkscanner.ui.theme.PanelBlack
import com.arya.smartnetworkscanner.ui.theme.PanelStroke
import com.arya.smartnetworkscanner.ui.theme.RiskHigh
import com.arya.smartnetworkscanner.ui.theme.RiskLow
import com.arya.smartnetworkscanner.ui.theme.RiskMedium
import com.arya.smartnetworkscanner.ui.theme.RiskSafe
import com.arya.smartnetworkscanner.ui.theme.TextMuted
import com.arya.smartnetworkscanner.util.ThreatAnalyzer

@Composable
fun SectionCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = PanelBlack),
        border = BorderStroke(1.dp, PanelStroke),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            content()
        }
    }
}

@Composable
fun StatPill(label: String, value: String) {
    Column(
        modifier = Modifier
            .border(1.dp, PanelStroke, RoundedCornerShape(16.dp))
            .background(Color.Transparent, RoundedCornerShape(16.dp))
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Text(value, style = MaterialTheme.typography.titleMedium)
        Text(label, style = MaterialTheme.typography.labelMedium, color = TextMuted)
    }
}

@Composable
fun DeviceRow(device: DeviceInfo) {
    val riskColor = when (device.riskLevel) {
        RiskLevel.SAFE -> RiskSafe
        RiskLevel.LOW -> RiskLow
        RiskLevel.MEDIUM -> RiskMedium
        RiskLevel.HIGH -> RiskHigh
    }

    val icon = when (device.deviceType) {
        DeviceType.ROUTER -> Icons.Outlined.Router
        DeviceType.PHONE -> Icons.Outlined.Smartphone
        DeviceType.LAPTOP, DeviceType.SERVER -> Icons.Outlined.Storage
        DeviceType.IOT, DeviceType.CAMERA -> Icons.Outlined.Videocam
        DeviceType.UNKNOWN -> Icons.Outlined.Security
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = PanelBlack),
        border = BorderStroke(1.dp, PanelStroke),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(22.dp), tint = riskColor)
                Column(modifier = Modifier.weight(1f)) {
                    Text(device.hostName, style = MaterialTheme.typography.titleMedium)
                    Text(device.ipAddress, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                }
                AssistChip(
                    onClick = { },
                    enabled = false,
                    label = { Text(device.riskLevel.name) },
                    colors = AssistChipDefaults.assistChipColors(disabledContainerColor = riskColor.copy(alpha = 0.15f), disabledLabelColor = riskColor)
                )
            }
            Text(
                "Type: ${device.deviceType.name} • Vendor: ${device.vendor ?: "Unknown"} • MAC: ${device.macAddress ?: "Unavailable"}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
            Text(
                "Ports: ${device.openPorts.ifEmpty { listOf() }.joinToString().ifBlank { "None of the default probe set were open" }}",
                style = MaterialTheme.typography.bodyMedium
            )
            Text(
                ThreatAnalyzer.headline(device),
                style = MaterialTheme.typography.bodyMedium,
                color = riskColor
            )
        }
    }
}
