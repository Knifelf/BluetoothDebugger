package club.knifelf.bluetooth.debuger.data.datasource

import club.knifelf.bluetooth.debuger.data.model.DeviceData

/**
 * Interface for local BLE data source operations.
 * Handles caching and persistence of discovered devices.
 */
interface LocalBleDataSource {
    
    /**
     * Saves a discovered device to local storage.
     */
    suspend fun saveDevice(device: DeviceData)
    
    /**
     * Retrieves a device by address.
     */
    suspend fun getDevice(address: String): DeviceData?
    
    /**
     * Gets all saved devices.
     */
    suspend fun getAllDevices(): List<DeviceData>
    
    /**
     * Clears all saved devices.
     */
    suspend fun clearDevices()
    
    /**
     * Deletes a device by address.
     */
    suspend fun deleteDevice(address: String)
}

/**
 * Interface for remote Bluetooth data source operations.
 * Handles actual BLE stack communication.
 */
interface RemoteBluetoothDataSource {
    
    /**
     * Starts scanning for BLE devices.
     */
    suspend fun startScan()
    
    /**
     * Stops the ongoing BLE scan.
     */
    suspend fun stopScan()
    
    /**
     * Connects to a BLE device.
     */
    suspend fun connectToDevice(address: String): Boolean
    
    /**
     * Disconnects from the current device.
     */
    suspend fun disconnectDevice()
    
    /**
     * Discovers services of the connected device.
     */
    suspend fun discoverServices(): List<String>
}

/**
 * Interface for log data source operations.
 */
interface LogDataSource {
    
    /**
     * Adds a log entry.
     */
    suspend fun addLog(
        tag: String,
        level: String,
        message: String
    )
    
    /**
     * Gets all log entries.
     */
    suspend fun getAllLogs(): List<String>
    
    /**
     * Filters logs by tag or message.
     */
    suspend fun filterLogs(filter: String): List<String>
    
    /**
     * Clears all logs.
     */
    suspend fun clearLogs()
}
