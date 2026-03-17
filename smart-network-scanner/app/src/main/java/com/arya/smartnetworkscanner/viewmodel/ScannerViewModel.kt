package com.arya.smartnetworkscanner.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.arya.smartnetworkscanner.data.NetworkScannerRepository
import com.arya.smartnetworkscanner.domain.DeviceInfo
import com.arya.smartnetworkscanner.domain.NetworkEnvironment
import com.arya.smartnetworkscanner.domain.ScanMetrics
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ScannerUiState(
    val environment: NetworkEnvironment = NetworkEnvironment(),
    val devices: List<DeviceInfo> = emptyList(),
    val metrics: ScanMetrics = ScanMetrics(),
    val isScanning: Boolean = false,
    val progressText: String = "Idle",
    val statusMessage: String = "Connect to Wi‑Fi and start a scan.",
)

class ScannerViewModel(
    private val repository: NetworkScannerRepository = NetworkScannerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState.asStateFlow()

    private var scanJob: Job? = null

    fun refreshEnvironment(context: Context) {
        viewModelScope.launch {
            val env = repository.environment(context)
            _uiState.update {
                it.copy(environment = env, statusMessage = env.note)
            }
        }
    }

    fun startScan(context: Context) {
        if (scanJob?.isActive == true) return

        scanJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isScanning = true,
                    devices = emptyList(),
                    metrics = ScanMetrics(),
                    progressText = "0 / 254 hosts",
                    statusMessage = "Recon in progress..."
                )
            }

            runCatching {
                repository.scan(context) { current, total ->
                    _uiState.update { state ->
                        state.copy(progressText = "$current / $total hosts")
                    }
                }
            }.onSuccess { (devices, metrics) ->
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        devices = devices,
                        metrics = metrics,
                        statusMessage = if (devices.isEmpty()) {
                            "No active hosts discovered. Make sure you are on Wi‑Fi."
                        } else {
                            "Scan completed. ${metrics.suspiciousHosts} suspicious devices flagged."
                        }
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(
                        isScanning = false,
                        statusMessage = error.message ?: "Scan failed."
                    )
                }
            }
        }
    }

    fun stopScan() {
        scanJob?.cancel()
        _uiState.update {
            it.copy(isScanning = false, statusMessage = "Scan stopped by user.")
        }
    }
}
