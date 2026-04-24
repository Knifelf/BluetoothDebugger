package club.knifelf.bluetooth.debuger.data.datasource

import club.knifelf.bluetooth.debuger.ui.mvi.NotificationEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

/**
 * Interface for exporting BLE data in various formats (CSV, JSON)
 */
interface DataExporter {
    /**
     * Exports BLE log entries as formatted JSON
     *
     * @param logs List of BLE log entries to export
     * @return JSON string with metadata and formatted data
     */
    suspend fun exportLogsAsJson(logs: List<BleLogEntry>): String

    /**
     * Exports BLE log entries as formatted CSV
     *
     * @param logs List of BLE log entries to export
     * @return CSV string with header row and data
     */
    suspend fun exportLogsAsCsv(logs: List<BleLogEntry>): String

    /**
     * Exports notification entries as formatted JSON
     *
     * @param notifications List of notification entries to export
     * @return JSON string with metadata and formatted data
     */
    suspend fun exportNotificationsAsJson(notifications: List<NotificationEntry>): String

    /**
     * Exports notification entries as formatted CSV
     *
     * @param notifications List of notification entries to export
     * @return CSV string with header row and data
     */
    suspend fun exportNotificationsAsCsv(notifications: List<NotificationEntry>): String

    /**
     * Exports device information as formatted JSON
     *
     * @param deviceInfo Connected device information
     * @return JSON string with device metadata
     */
    suspend fun exportDeviceInfoAsJson(deviceInfo: ConnectedDeviceData): String
}

/**
 * Serializable model for JSON log export
 */
@Serializable
data class LogExportData(
    val exportDate: String,
    val exportCount: Int,
    val logs: List<LogExportEntry>
)

/**
 * Serializable model for individual log entry in JSON export
 */
@Serializable
data class LogExportEntry(
    val timestamp: Long,
    val type: String,
    val deviceAddress: String? = null,
    val serviceUuid: String? = null,
    val characteristicUuid: String? = null,
    val message: String,
    val value: String? = null,
    val error: String? = null,
    val duration: Long? = null
)

/**
 * Serializable model for notification entry in JSON export
 */
@Serializable
data class NotificationExportEntry(
    val timestamp: Long,
    val value: String,
    val size: Int
)

/**
 * Serializable model for JSON notification export
 */
@Serializable
data class NotificationExportData(
    val exportDate: String,
    val exportCount: Int,
    val notifications: List<NotificationExportEntry>
)

/**
 * Serializable model for device info JSON export
 */
@Serializable
data class DeviceInfoExportData(
    val device: DeviceInfoEntry,
    val exportDate: String
)

/**
 * Serializable model for device information
 */
@Serializable
data class DeviceInfoEntry(
    val address: String,
    val name: String? = null,
    val connectionTime: Long,
    val mtu: Int,
    val rssi: Int? = null
)

/**
 * Implementation of DataExporter providing CSV and JSON export functionality
 */
class DataExporterImpl : DataExporter {

    private val json = Json { prettyPrint = true }
    
    private fun createIsoFormatter(): SimpleDateFormat {
        return SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.US).apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    override suspend fun exportLogsAsJson(logs: List<BleLogEntry>): String {
        return withContext(Dispatchers.IO) {
            val exportDate = formatTimestampAsIso(System.currentTimeMillis())
            val logEntries = logs.map { log ->
                LogExportEntry(
                    timestamp = log.timestamp,
                    type = log.type.name,
                    deviceAddress = log.deviceAddress,
                    serviceUuid = log.serviceUuid,
                    characteristicUuid = log.characteristicUuid,
                    message = log.message,
                    value = log.value,
                    error = log.error,
                    duration = log.duration
                )
            }
            val exportData = LogExportData(
                exportDate = exportDate,
                exportCount = logs.size,
                logs = logEntries
            )
            json.encodeToString(exportData)
        }
    }

    override suspend fun exportLogsAsCsv(logs: List<BleLogEntry>): String {
        return withContext(Dispatchers.IO) {
            val header = "Timestamp,Type,Device,Service,Characteristic,Message,Value,Error,Duration(ms)"
            val rows = logs.map { log ->
                listOf(
                    formatTimestampAsIso(log.timestamp),
                    log.type.name,
                    log.deviceAddress ?: "",
                    log.serviceUuid ?: "",
                    log.characteristicUuid ?: "",
                    escapeCsvValue(log.message),
                    escapeCsvValue(log.value ?: ""),
                    escapeCsvValue(log.error ?: ""),
                    log.duration?.toString() ?: ""
                ).joinToString(",")
            }

            (listOf(header) + rows).joinToString("\n")
        }
    }

    override suspend fun exportNotificationsAsJson(notifications: List<NotificationEntry>): String {
        return withContext(Dispatchers.IO) {
            val exportDate = formatTimestampAsIso(System.currentTimeMillis())
            val notificationEntries = notifications.map { notification ->
                NotificationExportEntry(
                    timestamp = notification.timestamp,
                    value = notification.value,
                    size = notification.size
                )
            }
            val exportData = NotificationExportData(
                exportDate = exportDate,
                exportCount = notifications.size,
                notifications = notificationEntries
            )
            json.encodeToString(exportData)
        }
    }

    override suspend fun exportNotificationsAsCsv(notifications: List<NotificationEntry>): String {
        return withContext(Dispatchers.IO) {
            val header = "Timestamp,Value(Hex),Size(bytes)"
            val rows = notifications.map { notification ->
                listOf(
                    formatTimestampAsIso(notification.timestamp),
                    notification.value,
                    notification.size.toString()
                ).joinToString(",")
            }

            (listOf(header) + rows).joinToString("\n")
        }
    }

    override suspend fun exportDeviceInfoAsJson(deviceInfo: ConnectedDeviceData): String {
        return withContext(Dispatchers.IO) {
            val exportDate = formatTimestampAsIso(System.currentTimeMillis())
            val deviceEntry = DeviceInfoEntry(
                address = deviceInfo.address,
                name = deviceInfo.name,
                connectionTime = deviceInfo.connectionTime,
                mtu = deviceInfo.mtu,
                rssi = deviceInfo.rssi
            )
            val exportData = DeviceInfoExportData(
                device = deviceEntry,
                exportDate = exportDate
            )
            json.encodeToString(exportData)
        }
    }

    /**
     * Escapes special characters in CSV values
     * Wraps values containing commas, newlines, or quotes in double quotes
     * Escapes internal quotes by doubling them
     */
    private fun escapeCsvValue(value: String): String {
        return if (value.contains(",") || value.contains("\n") || value.contains("\"")) {
            "\"${value.replace("\"", "\"\"")}\""
        } else {
            value
        }
    }

    /**
     * Formats a timestamp as ISO 8601 string
     */
    private fun formatTimestampAsIso(timestamp: Long): String {
        return try {
            createIsoFormatter().format(timestamp)
        } catch (e: Exception) {
            timestamp.toString()
        }
    }
}
