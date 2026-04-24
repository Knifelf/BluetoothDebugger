package club.knifelf.bluetooth.debuger.ui.mvi

import java.util.*

/**
 * Sealed class representing all possible user intents/actions in the application.
 * Each subclass represents a specific user action or system event.
 */
sealed class Intent {
    // Scan Screen Intents
    data object StartScan : Intent()
    data object StopScan : Intent()
    
    // Device List Intents
    data class SelectDevice(val deviceAddress: String) : Intent()
    data object ClearDeviceList : Intent()
    
    // Connection Intents
    data class ConnectDevice(val deviceAddress: String) : Intent()
    data object DisconnectDevice : Intent()
    
    // GATT Intents
    data object DiscoverServices : Intent()
    data class SelectService(val serviceUuid: String) : Intent()
    data class SelectCharacteristic(val characteristicUuid: String) : Intent()
    
    // Read/Write Intents
    data class ReadCharacteristic(val uuid: String) : Intent()
    data class WriteCharacteristic(val uuid: String, val value: ByteArray) : Intent()
    data class EnableNotifications(val uuid: String) : Intent()
    data class DisableNotifications(val uuid: String) : Intent()
    
    // Notification Stream Intents
    data class SubscribeToNotifications(val serviceUuid: UUID, val charUuid: UUID) : Intent()
    data object UnsubscribeFromNotifications : Intent()
    data object PauseNotificationStream : Intent()
    data object ResumeNotificationStream : Intent()
    data object ClearNotificationsStream : Intent()
    data class SetNotificationFormat(val format: DataFormat) : Intent()
    data object ExportNotificationData : Intent()
    
    // Log Intents
    data object ClearLogs : Intent()
    data class FilterLogs(val filter: String) : Intent()
    
    // Navigation Intents
    data class NavigateToScreen(val screenName: String) : Intent()
    data object NavigateBack : Intent()
}

