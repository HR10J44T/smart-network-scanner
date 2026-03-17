package com.arya.smartnetworkscanner.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.arya.smartnetworkscanner.ui.components.DeviceRow
import com.arya.smartnetworkscanner.ui.components.SectionCard
import com.arya.smartnetworkscanner.ui.components.StatPill
import com.arya.smartnetworkscanner.ui.theme.MatrixGreen
import com.arya.smartnetworkscanner.ui.theme.PanelBlack
import com.arya.smartnetworkscanner.ui.theme.TerminalBlack
import com.arya.smartnetworkscanner.viewmodel.ScannerUiState

@Composable
fun ScannerScreen(
    state: ScannerUiState,
    onScan: () -> Unit,
    onStop: () -> Unit,
    onRefresh: () -> Unit,
) {
    Scaffold(containerColor = TerminalBlack) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(TerminalBlack)
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("SMART NETWORK SCANNER", style = MaterialTheme.typography.headlineLarge)
                    Text(
                        "Wi‑Fi recon, port exposure checks, and AI suspicious-device detection from your Android device.",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            item {
                SectionCard(title = "NETWORK ENVIRONMENT") {
                    Text("SSID: ${state.environment.ssid}")
                    Text("Local IP: ${state.environment.localIp}")
                    Text("Gateway: ${state.environment.gateway}")
                    Text("Subnet: ${state.environment.subnetPrefix}.0/24")
                    Text("Status: ${state.statusMessage}")
                }
            }

            item {
                SectionCard(title = "CONTROL PANEL") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        Button(
                            onClick = onScan,
                            enabled = !state.isScanning,
                            colors = ButtonDefaults.buttonColors(containerColor = MatrixGreen)
                        ) {
                            Icon(Icons.Outlined.PlayArrow, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Start Scan")
                        }
                        OutlinedButton(onClick = onRefresh) {
                            Icon(Icons.Outlined.Refresh, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Refresh")
                        }
                        OutlinedButton(onClick = onStop, enabled = state.isScanning) {
                            Icon(Icons.Outlined.Stop, contentDescription = null)
                            Spacer(Modifier.width(8.dp))
                            Text("Stop")
                        }
                    }
                    if (state.isScanning) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            CircularProgressIndicator(strokeWidth = 2.dp)
                            Text(state.progressText)
                        }
                    } else {
                        Text("Progress: ${state.progressText}")
                    }
                }
            }

            item {
                SectionCard(title = "TELEMETRY") {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatPill("Scanned", state.metrics.scannedHosts.toString())
                        StatPill("Active", state.metrics.activeHosts.toString())
                        StatPill("Suspicious", state.metrics.suspiciousHosts.toString())
                        StatPill("Open Services", state.metrics.openServices.toString())
                    }
                }
            }

            item {
                Text("DISCOVERED DEVICES", style = MaterialTheme.typography.headlineMedium)
            }

            if (state.devices.isEmpty()) {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .background(PanelBlack, shape = androidx.compose.foundation.shape.RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("No devices listed yet. Run a scan on your current Wi‑Fi network.")
                    }
                }
            } else {
                items(state.devices, key = { it.ipAddress }) { device ->
                    DeviceRow(device = device)
                }
            }
        }
    }
}
