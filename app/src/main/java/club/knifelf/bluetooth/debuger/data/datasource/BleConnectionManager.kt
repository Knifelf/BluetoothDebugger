package club.knifelf.bluetooth.debuger.data.datasource

import android.content.Context
import com.juul.kable.Peripheral
import com.juul.kable.State
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import club.knifelf.bluetooth.debuger.util.LoggingUtils
import java.util.concurrent.atomic.AtomicReference

/**
 * Enum representing the connection state of a BLE device.
 */
enum class ConnectionState {
    DISCONNECTED, CONNECTING, CONNECTED, DISCONNECTING, FAILED
}

/**
 * Data class representing a connected BLE device with its metadata.
 */
data class ConnectedDeviceData(
    val address: String,
    val name: String?,
    val rssi: Int,
    val mtu: Int = 23,
    val connectionTime: Long,
    val lastActivityTime: Long
)

/**
 * Interface for managing BLE device connections.
 * Provides lifecycle management, state tracking, and reconnection logic.
 */
interface BleConnectionManager {
    val connectionState: StateFlow<ConnectionState>
    val connected: Boolean
    
    suspend fun connect(address: String, name: String? = null): Boolean
    suspend fun disconnect()
    suspend fun reconnect()
    fun getConnectedDevice(): ConnectedDeviceData?
}

/**
 * Implementation of BleConnectionManager using Kable library.
 * Manages the lifecycle of BLE connections with reconnection and error recovery.
 * 
 * Features:
 * - StateFlow-based connection state management
 * - Configurable connection timeout (10 seconds default)
 * - Automatic state observation for peripheral lifecycle events
 * - Exponential backoff reconnection with up to 3 attempts
 * - Comprehensive error handling and logging
 */
class KableBleConnectionManager(
    private val context: Context
) : BleConnectionManager {
    
    companion object {
        private const val TAG = "KableBleConnectionManager"
        private const val CONNECT_TIMEOUT_MS = 10_000L
        private const val RECONNECT_MAX_ATTEMPTS = 3
        private const val DEFAULT_MTU = 23
    }
    
    private val scope = CoroutineScope(Job() + Dispatchers.Main.immediate)
    private var peripheral: Peripheral? = null
    private var stateObservationJob: Job? = null
    
    private val _connectionState = MutableStateFlow<ConnectionState>(ConnectionState.DISCONNECTED)
    override val connectionState: StateFlow<ConnectionState> = _connectionState.asStateFlow()
    
    private val _connectedDevice = AtomicReference<ConnectedDeviceData?>(null)
    
    override val connected: Boolean
        get() = _connectionState.value == ConnectionState.CONNECTED
    
    override fun getConnectedDevice(): ConnectedDeviceData? = _connectedDevice.get()
    
    /**
     * Connects to a BLE device with the given address.
     * 
     * @param address MAC address of the device to connect to
     * @param name Friendly name of the device (optional)
     * @return true if connection successful, false otherwise
     * 
     * Implements:
     * - Connection state validation to prevent duplicate attempts
     * - 10-second connection timeout
     * - State tracking for connection lifecycle
     * - Automatic state observation on successful connection
     */
    override suspend fun connect(address: String, name: String?): Boolean {
        if (connected) {
            LoggingUtils.logWarning(TAG, "Already connected")
            return false
        }
        
        if (_connectionState.value == ConnectionState.CONNECTING) {
            LoggingUtils.logWarning(TAG, "Connection already in progress")
            return false
        }
        
        return try {
            _connectionState.value = ConnectionState.CONNECTING
            LoggingUtils.logDebug(TAG, "Starting connection to $address")
            
            val connectSuccess = withTimeoutOrNull(CONNECT_TIMEOUT_MS) {
                performConnection(address)
            } ?: false
            
            if (connectSuccess && peripheral != null) {
                val currentTime = System.currentTimeMillis()
                _connectedDevice.set(
                    ConnectedDeviceData(
                        address = address,
                        name = name,
                        rssi = -50,
                        mtu = DEFAULT_MTU,
                        connectionTime = currentTime,
                        lastActivityTime = currentTime
                    )
                )
                
                _connectionState.value = ConnectionState.CONNECTED
                LoggingUtils.logInfo(TAG, "Connected to $address")
                
                observeConnectionState()
                true
            } else {
                _connectionState.value = ConnectionState.FAILED
                LoggingUtils.logError(TAG, "Connection timeout or failed for $address")
                peripheral = null
                false
            }
        } catch (e: CancellationException) {
            _connectionState.value = ConnectionState.DISCONNECTED
            peripheral = null
            throw e
        } catch (e: Exception) {
            _connectionState.value = ConnectionState.FAILED
            LoggingUtils.logError(TAG, "Unexpected error during connection", e)
            false
        }
    }
    
    /**
     * Performs the actual connection to a BLE peripheral.
     * Placeholder for Kable peripheral creation and connection.
     * This method should be customized based on actual Kable API usage.
     */
    private suspend fun performConnection(address: String): Boolean {
        return try {
            LoggingUtils.logDebug(TAG, "Creating peripheral connection for $address")
            
            // This is a placeholder implementation
            // In actual usage, you would:
            // 1. Create a Peripheral using Kable's API (e.g., from Advertisement or BluetoothDevice)
            // 2. Call peripheral.connect()
            // 3. Return true on successful connection
            
            // Example structure (requires actual Kable API):
            // peripheral = scope.peripheral(bluetoothDevice or advertisement) { ... }
            // peripheral?.connect()
            // return true
            
            LoggingUtils.logWarning(TAG, "performConnection is a placeholder - configure with actual Kable API")
            false
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Connection failed: ${e.message}", e)
            false
        }
    }
    
    /**
     * Disconnects from the currently connected device.
     * 
     * Handles:
     * - State transition to DISCONNECTING
     * - Cancellation of state observation job
     * - Graceful peripheral disconnection
     * - Cleanup of device data on successful disconnection
     */
    override suspend fun disconnect() {
        if (_connectionState.value == ConnectionState.DISCONNECTED) {
            return
        }
        
        try {
            _connectionState.value = ConnectionState.DISCONNECTING
            LoggingUtils.logDebug(TAG, "Disconnecting from device")
            
            stateObservationJob?.cancel()
            peripheral?.disconnect()
            
            _connectionState.value = ConnectionState.DISCONNECTED
            _connectedDevice.set(null)
            peripheral = null
            
            LoggingUtils.logInfo(TAG, "Disconnected successfully")
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Error during disconnection", e)
            _connectionState.value = ConnectionState.DISCONNECTED
            _connectedDevice.set(null)
            peripheral = null
        }
    }
    
    /**
     * Attempts to reconnect to the last connected device.
     * 
     * Implements exponential backoff:
     * - 1st attempt: 100ms delay
     * - 2nd attempt: 200ms delay
     * - 3rd attempt: 400ms delay
     * Maximum delay capped at 5 seconds.
     */
    override suspend fun reconnect() {
        val device = getConnectedDevice() ?: run {
            LoggingUtils.logWarning(TAG, "No device information available for reconnection")
            return
        }
        
        LoggingUtils.logDebug(TAG, "Starting reconnection attempts for ${device.address}")
        
        var attempt = 0
        var backoffMs = 100L
        
        while (attempt < RECONNECT_MAX_ATTEMPTS && !connected) {
            attempt++
            LoggingUtils.logDebug(TAG, "Reconnection attempt $attempt/$RECONNECT_MAX_ATTEMPTS")
            
            delay(backoffMs)
            
            val success = connect(device.address, device.name)
            if (success) {
                LoggingUtils.logInfo(TAG, "Reconnected successfully on attempt $attempt")
                return
            }
            
            backoffMs = (backoffMs * 2).coerceAtMost(5_000L)
        }
        
        LoggingUtils.logError(TAG, "Failed to reconnect after $RECONNECT_MAX_ATTEMPTS attempts")
    }
    
    /**
     * Observes connection state changes from Kable's Peripheral.
     * 
     * Tracks state transitions:
     * - Connected: Peripheral is fully connected
     * - Disconnected: Peripheral lost connection
     * - Connecting: Connection is in progress
     * - Disconnecting: Disconnection is in progress
     */
    private fun observeConnectionState() {
        stateObservationJob = scope.launch {
            try {
                peripheral?.state?.collectLatest { state ->
                    LoggingUtils.logDebug(TAG, "Kable state changed: $state")
                    
                    when (state) {
                        is State.Connected -> {
                            if (_connectionState.value != ConnectionState.CONNECTED) {
                                _connectionState.value = ConnectionState.CONNECTED
                            }
                        }
                        is State.Disconnected -> {
                            if (_connectionState.value != ConnectionState.DISCONNECTED) {
                                LoggingUtils.logInfo(TAG, "Device disconnected by peripheral")
                                _connectionState.value = ConnectionState.DISCONNECTED
                                _connectedDevice.set(null)
                            }
                        }
                        is State.Connecting -> {
                            if (_connectionState.value != ConnectionState.CONNECTING) {
                                _connectionState.value = ConnectionState.CONNECTING
                            }
                        }
                        is State.Disconnecting -> {
                            if (_connectionState.value != ConnectionState.DISCONNECTING) {
                                _connectionState.value = ConnectionState.DISCONNECTING
                            }
                        }
                    }
                }
            } catch (e: CancellationException) {
                LoggingUtils.logDebug(TAG, "Connection state observation cancelled")
            } catch (e: Exception) {
                LoggingUtils.logError(TAG, "Error observing connection state", e)
            }
        }
    }
    
    /**
     * Cleans up resources and cancels ongoing operations.
     * Should be called when the manager is no longer needed (e.g., in onDestroy).
     */
    fun cleanup() {
        scope.launch {
            disconnect()
            stateObservationJob?.cancel()
        }
    }
}
