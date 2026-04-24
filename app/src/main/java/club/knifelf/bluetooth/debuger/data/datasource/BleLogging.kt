package club.knifelf.bluetooth.debuger.data.datasource

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

/**
 * Severity levels for BLE log entries
 */
enum class BleLogLevel {
    DEBUG, INFO, WARNING, ERROR
}

/**
 * Types of BLE operations that can be logged
 */
enum class BleLogType {
    SCAN_START, SCAN_STOP, SCAN_FOUND, SCAN_ERROR,
    CONNECT_START, CONNECT_SUCCESS, CONNECT_FAILED, CONNECT_TIMEOUT,
    DISCONNECT,
    READ_START, READ_SUCCESS, READ_FAILED, READ_TIMEOUT,
    WRITE_START, WRITE_SUCCESS, WRITE_FAILED, WRITE_TIMEOUT,
    NOTIFY_SUBSCRIBE, NOTIFY_UNSUBSCRIBE, NOTIFY_RECEIVED,
    CHARACTERISTIC_FOUND, SERVICE_FOUND,
    PERMISSION_DENIED, BLE_DISABLED,
    CUSTOM
}

/**
 * Represents a single BLE operation log entry
 *
 * @param id Unique identifier for the log entry
 * @param timestamp Unix timestamp in milliseconds when the event occurred
 * @param level Severity level of the log
 * @param type Type of BLE operation
 * @param message Human-readable message describing the event
 * @param deviceAddress MAC address of the BLE device involved (if applicable)
 * @param serviceUuid UUID of the GATT service (if applicable)
 * @param characteristicUuid UUID of the GATT characteristic (if applicable)
 * @param value Data value for read/write/notify operations (as hex string for binary data)
 * @param error Error message if the operation failed
 * @param duration Duration in milliseconds for timed operations (read/write)
 */
@Serializable
data class BleLogEntry(
    val id: String = UUID.randomUUID().toString(),
    val timestamp: Long = System.currentTimeMillis(),
    val level: BleLogLevel = BleLogLevel.INFO,
    val type: BleLogType = BleLogType.CUSTOM,
    val message: String,
    val deviceAddress: String? = null,
    val serviceUuid: String? = null,
    val characteristicUuid: String? = null,
    val value: String? = null,
    val error: String? = null,
    val duration: Long? = null
) {
    /**
     * Returns a formatted timestamp string in "HH:mm:ss.SSS" format
     */
    fun formattedTime(): String {
        return try {
            val formatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)
            formatter.format(timestamp)
        } catch (e: Exception) {
            timestamp.toString()
        }
    }

    /**
     * Returns a formatted duration string (e.g., "123ms")
     */
    fun formattedDuration(): String {
        return duration?.let { "${it}ms" } ?: "N/A"
    }

    /**
     * Returns a CSV-compatible representation of this log entry
     */
    fun toCsvLine(): String {
        val parts = listOf(
            formattedTime(),
            type.name,
            deviceAddress ?: "",
            serviceUuid ?: "",
            characteristicUuid ?: "",
            message.replace(",", "\\,"),
            error?.replace(",", "\\,") ?: "",
            formattedDuration()
        )
        return parts.joinToString(",")
    }
}

/**
 * Interface for BLE logging data source operations
 */
interface BleLoggingDataSource {
    /**
     * Adds a new log entry to the logging system
     */
    suspend fun addLog(entry: BleLogEntry)

    /**
     * Retrieves all logs with optional pagination
     *
     * @param limit Maximum number of entries to return
     * @param offset Number of entries to skip
     * @return List of log entries
     */
    suspend fun getLogs(limit: Int = 100, offset: Int = 0): List<BleLogEntry>

    /**
     * Retrieves logs filtered by operation type
     *
     * @param type The BLE operation type to filter by
     * @param limit Maximum number of entries to return
     * @return List of log entries matching the type
     */
    suspend fun getLogsByType(type: BleLogType, limit: Int = 100): List<BleLogEntry>

    /**
     * Retrieves logs for a specific device
     *
     * @param address MAC address of the device
     * @param limit Maximum number of entries to return
     * @return List of log entries for the device
     */
    suspend fun getLogsByDevice(address: String, limit: Int = 100): List<BleLogEntry>

    /**
     * Retrieves logs within a time range
     *
     * @param startTime Start timestamp in milliseconds
     * @param endTime End timestamp in milliseconds
     * @return List of log entries within the time range
     */
    suspend fun getLogsByTimeRange(startTime: Long, endTime: Long): List<BleLogEntry>

    /**
     * Searches logs by message text
     *
     * @param query Search query string (case-insensitive)
     * @param limit Maximum number of entries to return
     * @return List of log entries matching the query
     */
    suspend fun searchLogs(query: String, limit: Int = 100): List<BleLogEntry>

    /**
     * Removes all log entries from the system
     */
    suspend fun clearLogs()

    /**
     * Observes all logs as a Flow for real-time updates
     *
     * @return Flow of log lists that emits whenever logs change
     */
    fun observeLogs(): Flow<List<BleLogEntry>>

    /**
     * Exports all logs as JSON
     *
     * @return JSON string representation of all logs
     */
    suspend fun exportLogsAsJson(): String

    /**
     * Exports all logs as CSV
     *
     * @return CSV string with header and log entries
     */
    suspend fun exportLogsAsCsv(): String
}

/**
 * In-memory implementation of BleLoggingDataSource
 * Uses a circular buffer to maintain a maximum number of entries
 *
 * @param maxEntries Maximum number of entries to keep in memory (default: 1000)
 */
class InMemoryBleLoggingDataSource(
    private val maxEntries: Int = 1000
) : BleLoggingDataSource {

    private val _logs = MutableStateFlow<List<BleLogEntry>>(emptyList())
    private val coroutineScope = CoroutineScope(Job() + Dispatchers.IO)

    override suspend fun addLog(entry: BleLogEntry) {
        withContext(coroutineScope.coroutineContext) {
            val currentLogs = _logs.value.toMutableList()
            currentLogs.add(entry)

            // Circular buffer: keep only the latest maxEntries entries
            if (currentLogs.size > maxEntries) {
                val startIndex = currentLogs.size - maxEntries
                _logs.value = currentLogs.subList(startIndex, currentLogs.size)
            } else {
                _logs.value = currentLogs.toList()
            }
        }
    }

    override suspend fun getLogs(limit: Int, offset: Int): List<BleLogEntry> {
        return withContext(coroutineScope.coroutineContext) {
            _logs.value
                .asReversed() // Most recent first
                .drop(offset)
                .take(limit)
        }
    }

    override suspend fun getLogsByType(type: BleLogType, limit: Int): List<BleLogEntry> {
        return withContext(coroutineScope.coroutineContext) {
            _logs.value
                .asReversed()
                .filter { it.type == type }
                .take(limit)
        }
    }

    override suspend fun getLogsByDevice(address: String, limit: Int): List<BleLogEntry> {
        return withContext(coroutineScope.coroutineContext) {
            _logs.value
                .asReversed()
                .filter { it.deviceAddress?.equals(address, ignoreCase = true) == true }
                .take(limit)
        }
    }

    override suspend fun getLogsByTimeRange(startTime: Long, endTime: Long): List<BleLogEntry> {
        return withContext(coroutineScope.coroutineContext) {
            _logs.value
                .asReversed()
                .filter { it.timestamp in startTime..endTime }
        }
    }

    override suspend fun searchLogs(query: String, limit: Int): List<BleLogEntry> {
        return withContext(coroutineScope.coroutineContext) {
            val lowerQuery = query.lowercase()
            _logs.value
                .asReversed()
                .filter {
                    it.message.lowercase().contains(lowerQuery) ||
                            it.error?.lowercase()?.contains(lowerQuery) == true ||
                            it.deviceAddress?.lowercase()?.contains(lowerQuery) == true
                }
                .take(limit)
        }
    }

    override suspend fun clearLogs() {
        withContext(coroutineScope.coroutineContext) {
            _logs.value = emptyList()
        }
    }

    override fun observeLogs(): Flow<List<BleLogEntry>> {
        return _logs.asStateFlow()
    }

    override suspend fun exportLogsAsJson(): String {
        return withContext(coroutineScope.coroutineContext) {
            val logs = _logs.value
            buildString {
                append("[\n")
                logs.forEachIndexed { index, log ->
                    append("  {")
                    append("\"id\":\"${log.id}\",")
                    append("\"timestamp\":${log.timestamp},")
                    append("\"level\":\"${log.level.name}\",")
                    append("\"type\":\"${log.type.name}\",")
                    append("\"message\":\"${escapeJsonString(log.message)}\",")
                    append("\"deviceAddress\":${log.deviceAddress?.let { "\"$it\"" } ?: "null"},")
                    append("\"serviceUuid\":${log.serviceUuid?.let { "\"$it\"" } ?: "null"},")
                    append("\"characteristicUuid\":${log.characteristicUuid?.let { "\"$it\"" } ?: "null"},")
                    append("\"value\":${log.value?.let { "\"$it\"" } ?: "null"},")
                    append("\"error\":${log.error?.let { "\"${escapeJsonString(it)}\"" } ?: "null"},")
                    append("\"duration\":${log.duration?.toString() ?: "null"}")
                    append("}")
                    if (index < logs.size - 1) append(",")
                    append("\n")
                }
                append("]")
            }
        }
    }

    override suspend fun exportLogsAsCsv(): String {
        return withContext(coroutineScope.coroutineContext) {
            val logs = _logs.value
            buildString {
                append("Timestamp,Type,Device,Service,Characteristic,Message,Error,Duration\n")
                logs.forEach { log ->
                    append(log.toCsvLine())
                    append("\n")
                }
            }
        }
    }

    private fun escapeJsonString(str: String): String {
        return str
            .replace("\\", "\\\\")
            .replace("\"", "\\\"")
            .replace("\n", "\\n")
            .replace("\r", "\\r")
            .replace("\t", "\\t")
    }
}

/**
 * Utility object for convenient logging of common BLE operations
 * Must be initialized with a BleLoggingDataSource before use
 */
object BleLogger {
    private var dataSource: BleLoggingDataSource? = null
    private val coroutineScope = CoroutineScope(Job() + Dispatchers.IO)

    /**
     * Initializes the logger with a data source
     */
    fun init(source: BleLoggingDataSource) {
        dataSource = source
    }

    /**
     * Logs a scan start event
     */
    fun logScanStart(message: String = "Starting BLE scan"): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.SCAN_START,
            message = message,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a scan stop event
     */
    fun logScanStop(message: String = "BLE scan stopped"): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.SCAN_STOP,
            message = message,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a discovered device during scan
     */
    fun logScanFound(
        deviceAddress: String,
        deviceName: String? = null,
        rssi: Int? = null
    ): BleLogEntry {
        val message = if (deviceName != null && rssi != null) {
            "Found device: $deviceName [$deviceAddress] RSSI: ${rssi}dBm"
        } else if (deviceName != null) {
            "Found device: $deviceName [$deviceAddress]"
        } else {
            "Found device: $deviceAddress"
        }
        val entry = BleLogEntry(
            type = BleLogType.SCAN_FOUND,
            message = message,
            deviceAddress = deviceAddress,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a scan error
     */
    fun logScanError(message: String, error: Exception? = null): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.SCAN_ERROR,
            message = message,
            error = error?.message ?: error?.toString(),
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a connection attempt start
     */
    fun logConnectStart(address: String, deviceName: String? = null): BleLogEntry {
        val message = deviceName?.let { "Connecting to $it [$address]" }
            ?: "Connecting to $address"
        val entry = BleLogEntry(
            type = BleLogType.CONNECT_START,
            message = message,
            deviceAddress = address,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a successful connection
     */
    fun logConnectSuccess(
        address: String,
        deviceName: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val message = deviceName?.let { "Connected to $it [$address]" }
            ?: "Connected to $address"
        val entry = BleLogEntry(
            type = BleLogType.CONNECT_SUCCESS,
            message = message,
            deviceAddress = address,
            level = BleLogLevel.INFO,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a failed connection
     */
    fun logConnectFailed(
        address: String,
        error: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.CONNECT_FAILED,
            message = "Failed to connect to $address",
            deviceAddress = address,
            error = error,
            level = BleLogLevel.ERROR,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a connection timeout
     */
    fun logConnectTimeout(address: String): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.CONNECT_TIMEOUT,
            message = "Connection timeout for $address",
            deviceAddress = address,
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a disconnection event
     */
    fun logDisconnect(
        address: String,
        deviceName: String? = null,
        reason: String? = null
    ): BleLogEntry {
        val message = if (reason != null) {
            "Disconnected from ${deviceName ?: address}: $reason"
        } else {
            "Disconnected from ${deviceName ?: address}"
        }
        val entry = BleLogEntry(
            type = BleLogType.DISCONNECT,
            message = message,
            deviceAddress = address,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a characteristic read operation
     */
    fun logReadStart(
        address: String,
        characteristicUuid: String
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.READ_START,
            message = "Reading characteristic $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.DEBUG
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a successful read operation
     */
    fun logReadSuccess(
        address: String,
        characteristicUuid: String,
        value: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val message = value?.let { "Read successful: $it" } ?: "Read successful"
        val entry = BleLogEntry(
            type = BleLogType.READ_SUCCESS,
            message = message,
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            value = value,
            level = BleLogLevel.DEBUG,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a failed read operation
     */
    fun logReadFailed(
        address: String,
        characteristicUuid: String,
        error: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.READ_FAILED,
            message = "Read failed for characteristic $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            error = error,
            level = BleLogLevel.ERROR,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a read timeout
     */
    fun logReadTimeout(address: String, characteristicUuid: String): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.READ_TIMEOUT,
            message = "Read timeout for characteristic $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a characteristic write operation
     */
    fun logWriteStart(
        address: String,
        characteristicUuid: String,
        value: String? = null
    ): BleLogEntry {
        val message = value?.let { "Writing characteristic $characteristicUuid: $it" }
            ?: "Writing characteristic $characteristicUuid"
        val entry = BleLogEntry(
            type = BleLogType.WRITE_START,
            message = message,
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            value = value,
            level = BleLogLevel.DEBUG
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a successful write operation
     */
    fun logWriteSuccess(
        address: String,
        characteristicUuid: String,
        value: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val message = value?.let { "Write successful: $it" } ?: "Write successful"
        val entry = BleLogEntry(
            type = BleLogType.WRITE_SUCCESS,
            message = message,
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            value = value,
            level = BleLogLevel.DEBUG,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a failed write operation
     */
    fun logWriteFailed(
        address: String,
        characteristicUuid: String,
        error: String? = null,
        duration: Long? = null
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.WRITE_FAILED,
            message = "Write failed for characteristic $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            error = error,
            level = BleLogLevel.ERROR,
            duration = duration
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a write timeout
     */
    fun logWriteTimeout(address: String, characteristicUuid: String): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.WRITE_TIMEOUT,
            message = "Write timeout for characteristic $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a notification subscription
     */
    fun logNotifySubscribe(
        address: String,
        characteristicUuid: String
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.NOTIFY_SUBSCRIBE,
            message = "Subscribed to notifications: $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a notification unsubscription
     */
    fun logNotifyUnsubscribe(
        address: String,
        characteristicUuid: String
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.NOTIFY_UNSUBSCRIBE,
            message = "Unsubscribed from notifications: $characteristicUuid",
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.INFO
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a received notification
     */
    fun logNotifyReceived(
        address: String,
        characteristicUuid: String,
        value: String? = null
    ): BleLogEntry {
        val message = value?.let { "Notification received: $it" } ?: "Notification received"
        val entry = BleLogEntry(
            type = BleLogType.NOTIFY_RECEIVED,
            message = message,
            deviceAddress = address,
            characteristicUuid = characteristicUuid,
            value = value,
            level = BleLogLevel.DEBUG
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs discovery of a service
     */
    fun logServiceFound(
        address: String,
        serviceUuid: String,
        serviceName: String? = null
    ): BleLogEntry {
        val message = serviceName?.let { "Service found: $it [$serviceUuid]" }
            ?: "Service found: $serviceUuid"
        val entry = BleLogEntry(
            type = BleLogType.SERVICE_FOUND,
            message = message,
            deviceAddress = address,
            serviceUuid = serviceUuid,
            level = BleLogLevel.DEBUG
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs discovery of a characteristic
     */
    fun logCharacteristicFound(
        address: String,
        serviceUuid: String,
        characteristicUuid: String,
        characteristicName: String? = null
    ): BleLogEntry {
        val message = characteristicName
            ?.let { "Characteristic found: $it [$characteristicUuid]" }
            ?: "Characteristic found: $characteristicUuid"
        val entry = BleLogEntry(
            type = BleLogType.CHARACTERISTIC_FOUND,
            message = message,
            deviceAddress = address,
            serviceUuid = serviceUuid,
            characteristicUuid = characteristicUuid,
            level = BleLogLevel.DEBUG
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a permission denied error
     */
    fun logPermissionDenied(permission: String, message: String? = null): BleLogEntry {
        val msg = message ?: "Permission denied: $permission"
        val entry = BleLogEntry(
            type = BleLogType.PERMISSION_DENIED,
            message = msg,
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a BLE disabled error
     */
    fun logBleDisabled(message: String = "Bluetooth is disabled"): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.BLE_DISABLED,
            message = message,
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a generic error
     */
    fun logError(message: String, error: Exception? = null): BleLogEntry {
        val entry = BleLogEntry(
            type = BleLogType.CUSTOM,
            message = message,
            error = error?.message ?: error?.toString(),
            level = BleLogLevel.ERROR
        )
        submitLog(entry)
        return entry
    }

    /**
     * Logs a custom message
     */
    fun logCustom(
        message: String,
        level: BleLogLevel = BleLogLevel.INFO,
        type: BleLogType = BleLogType.CUSTOM
    ): BleLogEntry {
        val entry = BleLogEntry(
            type = type,
            message = message,
            level = level
        )
        submitLog(entry)
        return entry
    }

    /**
     * Internal method to submit logs to the data source
     */
    private fun submitLog(entry: BleLogEntry) {
        val source = dataSource ?: return
        coroutineScope.launch {
            source.addLog(entry)
        }
    }
}
