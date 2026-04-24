package club.knifelf.bluetooth.debuger.data.repository

/**
 * Interface for the BLE repository.
 * Provides abstraction for all BLE-related operations.
 * Implementation details are hidden from the domain and UI layers.
 */
interface BleRepository {
    
    /**
     * Starts scanning for BLE devices.
     * Returns a flow of discovered devices.
     */
    suspend fun startScan()
    
    /**
     * Stops the ongoing BLE scan.
     */
    suspend fun stopScan()
    
    /**
     * Connects to a BLE device.
     * 
     * @param deviceAddress The address of the device to connect to
     * @return True if connection was successful, false otherwise
     */
    suspend fun connectDevice(deviceAddress: String): Boolean
    
    /**
     * Disconnects from the currently connected device.
     */
    suspend fun disconnectDevice()
    
    /**
     * Discovers GATT services of the connected device.
     * 
     * @return List of discovered services
     */
    suspend fun discoverServices(): List<String>
    
    /**
     * Reads the value of a characteristic.
     * 
     * @param serviceUuid The UUID of the service containing the characteristic
     * @param characteristicUuid The UUID of the characteristic to read
     * @return The value read from the characteristic
     */
    suspend fun readCharacteristic(
        serviceUuid: String,
        characteristicUuid: String
    ): ByteArray?
    
    /**
     * Writes a value to a characteristic.
     * 
     * @param serviceUuid The UUID of the service containing the characteristic
     * @param characteristicUuid The UUID of the characteristic to write to
     * @param value The value to write
     * @return True if write was successful, false otherwise
     */
    suspend fun writeCharacteristic(
        serviceUuid: String,
        characteristicUuid: String,
        value: ByteArray
    ): Boolean
    
    /**
     * Enables notifications for a characteristic.
     * 
     * @param serviceUuid The UUID of the service containing the characteristic
     * @param characteristicUuid The UUID of the characteristic
     */
    suspend fun enableNotifications(
        serviceUuid: String,
        characteristicUuid: String
    )
    
    /**
     * Disables notifications for a characteristic.
     * 
     * @param serviceUuid The UUID of the service containing the characteristic
     * @param characteristicUuid The UUID of the characteristic
     */
    suspend fun disableNotifications(
        serviceUuid: String,
        characteristicUuid: String
    )
    
    /**
     * Gets the current connection status.
     * 
     * @return True if connected, false otherwise
     */
    fun isConnected(): Boolean
    
    /**
     * Gets the address of the currently connected device.
     * 
     * @return The device address or null if not connected
     */
    fun getConnectedDeviceAddress(): String?
}
