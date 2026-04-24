package club.knifelf.bluetooth.debuger.ui.mvi

import java.util.*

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
    val error: String? = null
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
                error == other.error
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
    val error: String? = null
)
