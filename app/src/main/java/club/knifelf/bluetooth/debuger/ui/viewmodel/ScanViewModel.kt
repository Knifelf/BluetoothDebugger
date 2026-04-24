package club.knifelf.bluetooth.debuger.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import club.knifelf.bluetooth.debuger.ui.mvi.ScanState
import club.knifelf.bluetooth.debuger.ui.mvi.ScannedDevice
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for managing BLE device scanning state and operations.
 * Handles starting/stopping scans and managing discovered devices.
 */
class ScanViewModel : ViewModel() {
    private val _state = MutableStateFlow(ScanState())
    val state: StateFlow<ScanState> = _state.asStateFlow()

    fun startScan() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isScanning = true, error = null)
            // TODO: Implement actual BLE scan logic
        }
    }

    fun stopScan() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isScanning = false)
        }
    }

    fun clearDevices() {
        viewModelScope.launch {
            _state.value = _state.value.copy(discoveredDevices = emptyList())
        }
    }

    fun addDevice(device: ScannedDevice) {
        viewModelScope.launch {
            val currentDevices = _state.value.discoveredDevices
            val existingIndex = currentDevices.indexOfFirst { it.address == device.address }
            
            val updatedDevices = if (existingIndex >= 0) {
                currentDevices.toMutableList().apply { set(existingIndex, device) }
            } else {
                currentDevices + device
            }
            
            _state.value = _state.value.copy(discoveredDevices = updatedDevices)
        }
    }

    fun setError(error: String?, errorType: String? = null, isRetryable: Boolean = false) {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                error = error,
                errorType = errorType,
                isRetryable = isRetryable
            )
        }
    }
    
    fun clearError() {
        viewModelScope.launch {
            _state.value = _state.value.copy(
                error = null,
                errorType = null,
                isRetryable = false
            )
        }
    }
}
