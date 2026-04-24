package club.knifelf.bluetooth.debuger.ui.mvi

import androidx.compose.runtime.Stable
import java.util.*

/**
 * Represents the immutable UI state of the scan screen.
 * 
 * @property isScanning true if device scan is active
 * @property discoveredDevices list of BLE devices found during scan
 * @property error error message from failed scan (null if no error)
 * @property errorType error category (e.g., "SCAN_ERROR", "PERMISSION_ERROR")
 * @property isRetryable true if error can be recovered by retrying operation
 * 
 * Marked with @Stable to optimize Compose recomposition.
 */
@Stable
data class ScanState(
    val isScanning: Boolean = false,
    val discoveredDevices: List<ScannedDevice> = emptyList(),
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
)

/**
 * Represents a BLE device discovered during scanning.
 * 
 * @property address MAC address of the device (format: "00:1A:7D:DA:71:13")
 * @property name Friendly name from advertisement (null if not advertised)
 * @property rssi Signal strength in dBm (typically -30 to -100, higher is stronger)
 * @property scanRecord Raw advertisement data from device
 * @property advertisedServices list of service UUIDs advertised by device
 * 
 * Equals and hashCode only consider address and rssi for deduplication.
 * Marked with @Stable for better Compose recomposition performance.
 */
@Stable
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
 * Represents the UI state of the device list screen.
 * 
 * @property devices list of discovered devices to display
 * @property selectedDevice currently selected device (used for navigation)
 * @property isLoading true while loading device data
 * @property error error message from device operations
 * @property errorType error category identifier
 * @property isRetryable true if user can retry the failed operation
 */
@Stable
data class DeviceListState(
    val devices: List<ScannedDevice> = emptyList(),
    val selectedDevice: ScannedDevice? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
)

/**
 * Data class representing the state of the device info screen.
 */
@Stable
data class DeviceInfoState(
    val device: ScannedDevice? = null,
    val isConnected: Boolean = false,
    val isConnecting: Boolean = false,
    val connectionError: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
)

/**
 * Data class representing the state of the service explorer screen.
 */
@Stable
data class ServiceExplorerState(
    val services: List<ServiceInfo> = emptyList(),
    val selectedService: ServiceInfo? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
)

/**
 * Data class representing a GATT service.
 */
@Stable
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
    val characteristicName: String = "",
    val characteristicUuid: UUID? = null,
    val serviceUuid: UUID? = null,
    val currentValue: ByteArray? = null,
    val lastValue: String? = null,
    val lastReadTime: Long? = null,
    val isReading: Boolean = false,
    val isWriting: Boolean = false,
    val isSubscribed: Boolean = false,
    val isNotificationEnabled: Boolean = false,
    val notifications: List<String> = emptyList(),
    val selectedFormat: DataFormat = DataFormat.HEX,
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CharacteristicState) return false
        return characteristic == other.characteristic &&
                characteristicName == other.characteristicName &&
                characteristicUuid == other.characteristicUuid &&
                serviceUuid == other.serviceUuid &&
                currentValue?.contentEquals(other.currentValue) == true &&
                lastValue == other.lastValue &&
                lastReadTime == other.lastReadTime &&
                isReading == other.isReading &&
                isWriting == other.isWriting &&
                isSubscribed == other.isSubscribed &&
                isNotificationEnabled == other.isNotificationEnabled &&
                notifications == other.notifications &&
                selectedFormat == other.selectedFormat &&
                error == other.error &&
                errorType == other.errorType &&
                isRetryable == other.isRetryable
    }

    override fun hashCode(): Int {
        var result = characteristic?.hashCode() ?: 0
        result = 31 * result + characteristicName.hashCode()
        result = 31 * result + (characteristicUuid?.hashCode() ?: 0)
        result = 31 * result + (serviceUuid?.hashCode() ?: 0)
        result = 31 * result + (currentValue?.contentHashCode() ?: 0)
        result = 31 * result + (lastValue?.hashCode() ?: 0)
        result = 31 * result + (lastReadTime?.hashCode() ?: 0)
        result = 31 * result + isReading.hashCode()
        result = 31 * result + isWriting.hashCode()
        result = 31 * result + isSubscribed.hashCode()
        result = 31 * result + isNotificationEnabled.hashCode()
        result = 31 * result + notifications.hashCode()
        result = 31 * result + selectedFormat.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (errorType?.hashCode() ?: 0)
        result = 31 * result + isRetryable.hashCode()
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
 * Enum for data format display options.
 */
enum class DataFormat {
    HEX, ASCII, DECIMAL, BINARY
}

/**
 * Data class representing a single notification entry.
 */
data class NotificationEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val value: String,
    val rawBytes: ByteArray,
    val size: Int
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NotificationEntry) return false
        return id == other.id && 
                timestamp == other.timestamp &&
                value == other.value &&
                rawBytes.contentEquals(other.rawBytes) &&
                size == other.size
    }

    override fun hashCode(): Int {
        var result = id.hashCode()
        result = 31 * result + timestamp.hashCode()
        result = 31 * result + value.hashCode()
        result = 31 * result + rawBytes.contentHashCode()
        result = 31 * result + size.hashCode()
        return result
    }
}

/**
 * Data class representing the state of the notification stream screen.
 */
data class NotificationStreamState(
    val isSubscribed: Boolean = false,
    val notifications: List<NotificationEntry> = emptyList(),
    val isPaused: Boolean = false,
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false,
    val formatMode: DataFormat = DataFormat.HEX,
    val characteristicName: String = "",
    val serviceUuid: UUID? = null,
    val characteristicUuid: UUID? = null,
    val notificationCount: Int = 0
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is NotificationStreamState) return false
        return isSubscribed == other.isSubscribed &&
                notifications == other.notifications &&
                isPaused == other.isPaused &&
                error == other.error &&
                errorType == other.errorType &&
                isRetryable == other.isRetryable &&
                formatMode == other.formatMode &&
                characteristicName == other.characteristicName &&
                serviceUuid == other.serviceUuid &&
                characteristicUuid == other.characteristicUuid &&
                notificationCount == other.notificationCount
    }

    override fun hashCode(): Int {
        var result = isSubscribed.hashCode()
        result = 31 * result + notifications.hashCode()
        result = 31 * result + isPaused.hashCode()
        result = 31 * result + (error?.hashCode() ?: 0)
        result = 31 * result + (errorType?.hashCode() ?: 0)
        result = 31 * result + isRetryable.hashCode()
        result = 31 * result + formatMode.hashCode()
        result = 31 * result + characteristicName.hashCode()
        result = 31 * result + (serviceUuid?.hashCode() ?: 0)
        result = 31 * result + (characteristicUuid?.hashCode() ?: 0)
        result = 31 * result + notificationCount.hashCode()
        return result
    }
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
    val error: String? = null,
    val errorType: String? = null,
    val isRetryable: Boolean = false
)
