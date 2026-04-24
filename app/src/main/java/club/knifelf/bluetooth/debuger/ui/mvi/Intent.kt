package club.knifelf.bluetooth.debuger.ui.mvi

import java.util.*

/**
 * Sealed class representing all possible user intents/actions in the application.
 * Each subclass represents a specific user action or system event that drives state transitions.
 * 
 * Part of the MVI (Model-View-Intent) architecture pattern. User interactions are converted
 * to Intent objects, which are processed by the ViewModel to produce new State.
 * 
 * @see club.knifelf.bluetooth.debuger.ui.mvi.State
 * @see club.knifelf.bluetooth.debuger.ui.viewmodel.CharacteristicViewModel
 */
sealed class Intent {
    // ============ DEVICE SCANNING INTENTS ============
    
    /**
     * Initiates BLE device scanning. Starts discovering devices in range.
     * ViewModel will set state to scanning = true and begin collecting advertisements.
     * Safe to call multiple times (idempotent).
     */
    data object StartScan : Intent()
    
    /**
     * Stops the active BLE device scan. Stops advertisement collection.
     * ViewModel will set state to scanning = false.
     * Safe to call when not scanning.
     */
    data object StopScan : Intent()
    
    // ============ DEVICE LIST INTENTS ============
    
    /**
     * Selects a specific BLE device for further operations.
     * Used to track which device user is interested in.
     * 
     * @param deviceAddress MAC address of the device (format: "00:1A:7D:DA:71:13")
     */
    data class SelectDevice(val deviceAddress: String) : Intent()
    
    /**
     * Clears the discovered devices list in the scan state.
     * Useful for starting a fresh scan with a clean slate.
     */
    data object ClearDeviceList : Intent()
    
    // ============ CONNECTION INTENTS ============
    
    /**
     * Initiates connection to a specific BLE device.
     * Starts the Kable connection process. May fail with timeout or connection error.
     * 
     * @param deviceAddress MAC address to connect to
     * 
     * @throws TimeoutException if connection exceeds 10 seconds
     * @throws ConnectionLostException if device moves out of range
     * @throws GattException if GATT connection fails
     */
    data class ConnectDevice(val deviceAddress: String) : Intent()
    
    /**
     * Closes the active BLE connection to the connected device.
     * Stops all active operations (reads, writes, notifications).
     * Safe to call when not connected.
     */
    data object DisconnectDevice : Intent()
    
    // ============ GATT DISCOVERY INTENTS ============
    
    /**
     * Triggers GATT service discovery on the connected device.
     * Expensive operation - queries device for all services and characteristics.
     * Results are cached after first discovery.
     * 
     * @throws TimeoutException if discovery exceeds 10 seconds
     * @throws GattException if discovery fails
     * @throws ConnectionLostException if device disconnects during discovery
     */
    data object DiscoverServices : Intent()
    
    /**
     * Selects a GATT service for viewing its characteristics.
     * Used to navigate to the service explorer detail view.
     * 
     * @param serviceUuid The UUID of the service (e.g., "180A" for Device Information)
     */
    data class SelectService(val serviceUuid: String) : Intent()
    
    /**
     * Selects a GATT characteristic for read/write/notify operations.
     * Navigates to the characteristic detail screen.
     * 
     * @param characteristicUuid The UUID of the characteristic (e.g., "2A29" for Manufacturer Name)
     */
    data class SelectCharacteristic(val characteristicUuid: String) : Intent()
    
    // ============ CHARACTERISTIC READ/WRITE INTENTS ============
    
    /**
     * Reads the current value of a characteristic from the connected device.
     * Non-blocking - launched asynchronously, results update state.
     * 
     * @param uuid Characteristic UUID to read from
     * 
     * @throws TimeoutException if read exceeds 10 seconds
     * @throws GattException if read operation fails (error code included)
     * @throws ConnectionLostException if device disconnects during read
     */
    data class ReadCharacteristic(val uuid: String) : Intent()
    
    /**
     * Writes a value to a characteristic on the connected device.
     * Non-blocking - launched asynchronously, completion updates state.
     * 
     * @param uuid Characteristic UUID to write to
     * @param value Byte array value to write
     * 
     * @throws TimeoutException if write exceeds 10 seconds
     * @throws GattException if write operation fails
     * @throws ConnectionLostException if device disconnects during write
     */
    data class WriteCharacteristic(val uuid: String, val value: ByteArray) : Intent()
    
    /**
     * Enables notifications on a characteristic.
     * Subscribes to CCCD (Client Characteristic Configuration Descriptor) updates.
     * Device will begin sending notifications after enabling.
     * 
     * @param uuid Characteristic UUID to enable notifications on
     * 
     * @throws TimeoutException if subscription exceeds 10 seconds
     * @throws GattException if subscription fails
     */
    data class EnableNotifications(val uuid: String) : Intent()
    
    /**
     * Disables notifications on a characteristic.
     * Unsubscribes from CCCD updates. Device stops sending notifications.
     * 
     * @param uuid Characteristic UUID to disable notifications on
     */
    data class DisableNotifications(val uuid: String) : Intent()
    
    // ============ NOTIFICATION STREAM INTENTS ============
    
    /**
     * Subscribes to real-time notifications from a specific characteristic.
     * Opens the notification stream and begins buffering notifications.
     * Notifications are stored in circular buffer (1000 max).
     * 
     * @param serviceUuid UUID of the service containing characteristic
     * @param charUuid UUID of the characteristic to observe
     */
    data class SubscribeToNotifications(val serviceUuid: UUID, val charUuid: UUID) : Intent()
    
    /**
     * Unsubscribes from active notification stream.
     * Stops collecting notifications and clears buffer.
     */
    data object UnsubscribeFromNotifications : Intent()
    
    /**
     * Pauses notification collection without unsubscribing.
     * Notifications from device are discarded while paused.
     * Resume with ResumeNotificationStream.
     */
    data object PauseNotificationStream : Intent()
    
    /**
     * Resumes notification collection after pause.
     * Begins buffering notifications again.
     */
    data object ResumeNotificationStream : Intent()
    
    /**
     * Clears all buffered notifications from memory.
     * Does not affect device subscription - notifications continue to arrive.
     */
    data object ClearNotificationsStream : Intent()
    
    /**
     * Changes the display format for notification values.
     * 
     * @param format Display format (HEX, ASCII, DECIMAL, or BINARY)
     * 
     * @see club.knifelf.bluetooth.debuger.ui.mvi.DataFormat
     */
    data class SetNotificationFormat(val format: DataFormat) : Intent()
    
    /**
     * Exports current notification stream to CSV/JSON file.
     * File saved to Downloads folder with timestamp.
     * Format determined by user selection in UI.
     */
    data object ExportNotificationData : Intent()
    
    // ============ LOGGING INTENTS ============
    
    /**
     * Clears all buffered log entries.
     * Does not affect new logs - logging continues.
     */
    data object ClearLogs : Intent()
    
    /**
     * Filters logs by search text.
     * Applied to tag and message fields. Case-insensitive.
     * Empty filter shows all logs.
     * 
     * @param filter Search term to filter logs (e.g., "GATT", "ERROR")
     */
    data class FilterLogs(val filter: String) : Intent()
    
    // ============ ERROR HANDLING INTENTS ============
    
    /**
     * Sets an error message to be displayed to the user.
     * Used internally when operations fail.
     * 
     * @param error Human-readable error message
     * @param retryable true if operation can be retried, false if permanent failure
     */
    data class SetError(val error: String, val retryable: Boolean = false) : Intent()
    
    /**
     * Clears the current error message from state.
     * Used to dismiss error dialog after user acknowledges.
     */
    data object ClearError : Intent()
    
    // ============ NAVIGATION INTENTS ============
    
    /**
     * Navigates to a specific screen by name.
     * 
     * @param screenName Screen route identifier (from NavDestinations)
     * 
     * @see club.knifelf.bluetooth.debuger.ui.navigation.NavDestinations
     */
    data class NavigateToScreen(val screenName: String) : Intent()
    
    /**
     * Navigates back to the previous screen.
     * Pops current screen from back stack.
     */
    data object NavigateBack : Intent()
}

