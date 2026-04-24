package club.knifelf.bluetooth.debuger.ui.mvi

/**
 * Data class representing the state of the scan screen.
 */
data class ScanState(
    val isScanning: Boolean = false,
    val discoveredDevices: List<ScannedDevice> = emptyList(),
    val error: String? = null
)

/**
 * Data class representing a discovered BLE device during scanning.
 */
data class ScannedDevice(
    val address: String,
    val name: String?,
    val rssi: Int,
    val scanRecord: ByteArray? = null,
    val advertisedServices: List<String> = emptyList()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is ScannedDevice) return false
        return address == other.address && rssi == other.rssi
    }

    override fun hashCode(): Int = address.hashCode() + rssi.hashCode()
}

/**
 * Data class representing the state of the device list screen.
 */
data class DeviceListState(
    val devices: List<ScannedDevice> = emptyList(),
    val selectedDevice: ScannedDevice? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Data class representing the state of the device info screen.
 */
data class DeviceInfoState(
    val device: ScannedDevice? = null,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val connectionError: String? = null
)

/**
 * Data class representing the state of the service explorer screen.
 */
data class ServiceExplorerState(
    val services: List<ServiceInfo> = emptyList(),
    val selectedService: ServiceInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null
)

/**
 * Data class representing a GATT service.
 */
data class ServiceInfo(
    val uuid: String,
    val isPrimary: Boolean,
    val characteristics: List<CharacteristicInfo> = emptyList()
)

/**
 * Data class representing the state of the characteristic screen.
 */
data class CharacteristicState(
    val characteristic: CharacteristicInfo? = null,
    val currentValue: ByteArray? = null,
    val isReading: Boolean = false,
    val isWriting: Boolean = false,
    val isNotificationEnabled: Boolean = false,
    val error: String? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CharacteristicState) return false
        return characteristic == other.characteristic &&
                currentValue?.contentEquals(other.currentValue) == true &&
                isReading == other.isReading &&
                isWriting == other.isWriting &&
                isNotificationEnabled == other.isNotificationEnabled &&
                error == other.error
    }

    override fun hashCode(): Int {
        var result = characteristic?.hashCode() ?: 0
        result = 31 * result + (currentValue?.contentHashCode() ?: 0)
        result = 31 * result + isReading.hashCode()
        result = 31 * result + isWriting.hashCode()
        result = 31 * result + isNotificationEnabled.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        return result
    }
}

/**
 * Data class representing a GATT characteristic.
 */
data class CharacteristicInfo(
    val uuid: String,
    val serviceUuid: String,
    val properties: Int,
    val descriptors: List<DescriptorInfo> = emptyList(),
    val canRead: Boolean = false,
    val canWrite: Boolean = false,
    val canNotify: Boolean = false
)

/**
 * Data class representing a GATT descriptor.
 */
data class DescriptorInfo(
    val uuid: String,
    val characteristicUuid: String
)

/**
 * Data class representing the state of the logs screen.
 */
data class LogsState(
    val logs: List<LogEntry> = emptyList(),
    val filterText: String = "",
    val autoScroll: Boolean = true
)

/**
 * Data class representing a log entry for BLE operations.
 */
data class LogEntry(
    val timestamp: Long,
    val level: LogLevel,
    val tag: String,
    val message: String,
    val throwable: Throwable? = null
)

/**
 * Enum representing log levels.
 */
enum class LogLevel {
    VERBOSE, DEBUG, INFO, WARNING, ERROR, ASSERT
}

/**
 * Data class representing the state of the main screen.
 */
data class AppState(
    val currentScreen: String = "scan",
    val scanState: ScanState = ScanState(),
    val deviceListState: DeviceListState = DeviceListState(),
    val deviceInfoState: DeviceInfoState = DeviceInfoState(),
    val serviceExplorerState: ServiceExplorerState = ServiceExplorerState(),
    val characteristicState: CharacteristicState = CharacteristicState(),
    val logsState: LogsState = LogsState(),
    val isLoading: Boolean = false,
    val error: String? = null
)
