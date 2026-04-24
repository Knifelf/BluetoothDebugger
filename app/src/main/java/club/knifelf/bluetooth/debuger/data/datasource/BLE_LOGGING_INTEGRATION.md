# BLE Logging System Integration Guide

## Overview
The BLE Logging System provides comprehensive logging infrastructure for all Bluetooth Low Energy operations in the debugger. It includes:

- Real-time operation tracking (scan, connect, read, write, notify)
- Multi-level severity (DEBUG, INFO, WARNING, ERROR)
- Device and characteristic context tracking
- Performance metrics (operation duration)
- Error details and timestamps
- Export to JSON and CSV formats
- Flow-based real-time updates for UI

## File Location
`/club/knifelf/bluetooth/debuger/data/datasource/BleLogging.kt`

## Components

### 1. Enums

#### BleLogLevel
```kotlin
enum class BleLogLevel {
    DEBUG,      // Detailed debugging information
    INFO,       // General information (default)
    WARNING,    // Warning messages
    ERROR       // Error messages
}
```

#### BleLogType
Enum covering all BLE operations:
- **Scan**: SCAN_START, SCAN_STOP, SCAN_FOUND, SCAN_ERROR
- **Connection**: CONNECT_START, CONNECT_SUCCESS, CONNECT_FAILED, CONNECT_TIMEOUT, DISCONNECT
- **Read**: READ_START, READ_SUCCESS, READ_FAILED, READ_TIMEOUT
- **Write**: WRITE_START, WRITE_SUCCESS, WRITE_FAILED, WRITE_TIMEOUT
- **Notify**: NOTIFY_SUBSCRIBE, NOTIFY_UNSUBSCRIBE, NOTIFY_RECEIVED
- **Discovery**: SERVICE_FOUND, CHARACTERISTIC_FOUND
- **System**: PERMISSION_DENIED, BLE_DISABLED, CUSTOM

### 2. Data Classes

#### BleLogEntry
Immutable data class representing a single log entry:

```kotlin
data class BleLogEntry(
    val id: String,                    // Unique entry ID (auto-generated)
    val timestamp: Long,               // Milliseconds since epoch (auto-generated)
    val level: BleLogLevel,            // Severity level
    val type: BleLogType,              // Operation type
    val message: String,               // Human-readable description
    val deviceAddress: String?,        // Device MAC address (optional)
    val serviceUuid: String?,          // GATT service UUID (optional)
    val characteristicUuid: String?,   // GATT characteristic UUID (optional)
    val value: String?,                // Data value (hex for binary, text for strings)
    val error: String?,                // Error message if operation failed
    val duration: Long?                // Operation duration in milliseconds
)
```

**Helper Methods:**
- `formattedTime()` - Returns "HH:mm:ss.SSS" format
- `formattedDuration()` - Returns duration as "123ms" or "N/A"
- `toCsvLine()` - Formats entry as CSV row

### 3. Interfaces

#### BleLoggingDataSource
Main interface for logging operations:

```kotlin
interface BleLoggingDataSource {
    suspend fun addLog(entry: BleLogEntry)
    suspend fun getLogs(limit: Int = 100, offset: Int = 0): List<BleLogEntry>
    suspend fun getLogsByType(type: BleLogType, limit: Int = 100): List<BleLogEntry>
    suspend fun getLogsByDevice(address: String, limit: Int = 100): List<BleLogEntry>
    suspend fun getLogsByTimeRange(startTime: Long, endTime: Long): List<BleLogEntry>
    suspend fun searchLogs(query: String, limit: Int = 100): List<BleLogEntry>
    suspend fun clearLogs()
    fun observeLogs(): Flow<List<BleLogEntry>>
    suspend fun exportLogsAsJson(): String
    suspend fun exportLogsAsCsv(): String
}
```

### 4. Implementation

#### InMemoryBleLoggingDataSource
In-memory implementation with circular buffer:

```kotlin
class InMemoryBleLoggingDataSource(
    private val maxEntries: Int = 1000
) : BleLoggingDataSource {
    // Features:
    // - MutableStateFlow for real-time updates
    // - Automatic circular buffer cleanup
    // - Non-blocking IO operations
    // - JSON/CSV export
}
```

**Features:**
- Stores up to 1000 entries (configurable)
- Automatic cleanup of old entries
- Real-time Flow-based updates
- Efficient pagination support
- Full-text search support

### 5. Helper Object

#### BleLogger
Singleton utility object with convenient helper methods:

```kotlin
object BleLogger {
    fun init(source: BleLoggingDataSource)
    
    // Scan operations
    fun logScanStart(message: String): BleLogEntry
    fun logScanStop(message: String): BleLogEntry
    fun logScanFound(address: String, deviceName: String?, rssi: Int?): BleLogEntry
    fun logScanError(message: String, error: Exception?): BleLogEntry
    
    // Connection operations
    fun logConnectStart(address: String, deviceName: String?): BleLogEntry
    fun logConnectSuccess(address: String, deviceName: String?, duration: Long?): BleLogEntry
    fun logConnectFailed(address: String, error: String?, duration: Long?): BleLogEntry
    fun logConnectTimeout(address: String): BleLogEntry
    fun logDisconnect(address: String, deviceName: String?, reason: String?): BleLogEntry
    
    // Read operations
    fun logReadStart(address: String, characteristicUuid: String): BleLogEntry
    fun logReadSuccess(address: String, characteristicUuid: String, value: String?, duration: Long?): BleLogEntry
    fun logReadFailed(address: String, characteristicUuid: String, error: String?, duration: Long?): BleLogEntry
    fun logReadTimeout(address: String, characteristicUuid: String): BleLogEntry
    
    // Write operations
    fun logWriteStart(address: String, characteristicUuid: String, value: String?): BleLogEntry
    fun logWriteSuccess(address: String, characteristicUuid: String, value: String?, duration: Long?): BleLogEntry
    fun logWriteFailed(address: String, characteristicUuid: String, error: String?, duration: Long?): BleLogEntry
    fun logWriteTimeout(address: String, characteristicUuid: String): BleLogEntry
    
    // Notification operations
    fun logNotifySubscribe(address: String, characteristicUuid: String): BleLogEntry
    fun logNotifyUnsubscribe(address: String, characteristicUuid: String): BleLogEntry
    fun logNotifyReceived(address: String, characteristicUuid: String, value: String?): BleLogEntry
    
    // Discovery operations
    fun logServiceFound(address: String, serviceUuid: String, serviceName: String?): BleLogEntry
    fun logCharacteristicFound(address: String, serviceUuid: String, characteristicUuid: String, characteristicName: String?): BleLogEntry
    
    // Error operations
    fun logPermissionDenied(permission: String, message: String?): BleLogEntry
    fun logBleDisabled(message: String): BleLogEntry
    fun logError(message: String, error: Exception?): BleLogEntry
    fun logCustom(message: String, level: BleLogLevel, type: BleLogType): BleLogEntry
}
```

## Integration Steps

### 1. Initialize in Application or MainActivity

```kotlin
import club.knifelf.bluetooth.debuger.data.datasource.InMemoryBleLoggingDataSource
import club.knifelf.bluetooth.debuger.data.datasource.BleLogger

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Initialize the logging system
        val loggingDataSource = InMemoryBleLoggingDataSource(maxEntries = 1000)
        BleLogger.init(loggingDataSource)
        
        // Now BleLogger is ready to use throughout the app
    }
}
```

### 2. Log Scan Operations

```kotlin
// In BleScanner or KableBleScanner
suspend fun startScan() {
    BleLogger.logScanStart("Scanning for BLE devices...")
    
    try {
        // Perform scan
        scanner.advertisements.collect { advertisement ->
            BleLogger.logScanFound(
                deviceAddress = advertisement.address,
                deviceName = advertisement.name,
                rssi = advertisement.rssi
            )
        }
    } catch (e: Exception) {
        BleLogger.logScanError("Scan failed", e)
    }
}
```

### 3. Log Connection Operations

```kotlin
// In BleConnectionManager or KableBleConnectionManager
suspend fun connect(address: String, deviceName: String? = null) {
    val startTime = System.currentTimeMillis()
    BleLogger.logConnectStart(address, deviceName)
    
    try {
        // Perform connection
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logConnectSuccess(address, deviceName, duration)
    } catch (e: Exception) {
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logConnectFailed(address, e.message, duration)
    }
}

suspend fun disconnect(address: String, deviceName: String? = null) {
    BleLogger.logDisconnect(address, deviceName, reason = null)
}
```

### 4. Log Read/Write Operations

```kotlin
// In BleCharacteristicOperations or KableBleCharacteristicOperations
suspend fun readCharacteristic(address: String, characteristic: UUID) {
    val startTime = System.currentTimeMillis()
    BleLogger.logReadStart(address, characteristic.toString())
    
    try {
        val value = peripheral.read(characteristic)
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logReadSuccess(
            address,
            characteristic.toString(),
            value = value.toHexString(),
            duration = duration
        )
    } catch (e: Exception) {
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logReadFailed(address, characteristic.toString(), e.message, duration)
    }
}

suspend fun writeCharacteristic(address: String, characteristic: UUID, value: ByteArray) {
    val startTime = System.currentTimeMillis()
    BleLogger.logWriteStart(address, characteristic.toString(), value.toHexString())
    
    try {
        peripheral.write(characteristic, value)
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logWriteSuccess(address, characteristic.toString(), duration = duration)
    } catch (e: Exception) {
        val duration = System.currentTimeMillis() - startTime
        BleLogger.logWriteFailed(address, characteristic.toString(), e.message, duration)
    }
}
```

### 5. Log Notification Operations

```kotlin
// In characteristic observation setup
peripheral.observeCharacteristicChanges(characteristic).collect { value ->
    BleLogger.logNotifyReceived(
        address,
        characteristic.toString(),
        value = value.toHexString()
    )
}
```

### 6. Display Logs in UI

```kotlin
// In LogsScreen or similar
@Composable
fun LogsScreen(loggingDataSource: BleLoggingDataSource) {
    val logs by loggingDataSource.observeLogs().collectAsState(initial = emptyList())
    
    LazyColumn {
        items(logs) { log ->
            LogEntryItem(log)
        }
    }
}

@Composable
fun LogEntryItem(log: BleLogEntry) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Color code by level
        val color = when (log.level) {
            BleLogLevel.DEBUG -> Color.Gray
            BleLogLevel.INFO -> Color.Blue
            BleLogLevel.WARNING -> Color.Yellow
            BleLogLevel.ERROR -> Color.Red
        }
        
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text = log.formattedTime(),
            modifier = Modifier.width(80.dp),
            fontSize = 10.sp
        )
        Text(
            text = log.type.name,
            modifier = Modifier.width(100.dp),
            fontSize = 10.sp,
            color = color
        )
        Text(
            text = log.message,
            modifier = Modifier.weight(1f),
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
```

### 7. Export Logs

```kotlin
// In LogsScreen
suspend fun exportLogsAsJson() {
    val json = loggingDataSource.exportLogsAsJson()
    // Save to file or share
}

suspend fun exportLogsAsCsv() {
    val csv = loggingDataSource.exportLogsAsCsv()
    // Save to file or share
}
```

## Usage Examples

### Basic Logging
```kotlin
BleLogger.logCustom("Device scan started", BleLogLevel.INFO)
BleLogger.logError("Connection failed", exception)
```

### Scan Logging
```kotlin
BleLogger.logScanStart()
BleLogger.logScanFound("00:11:22:33:44:55", "MyDevice", -45)
BleLogger.logScanStop()
```

### Connection Logging
```kotlin
val startTime = System.currentTimeMillis()
BleLogger.logConnectStart("00:11:22:33:44:55", "MyDevice")
// ... perform connection
val duration = System.currentTimeMillis() - startTime
BleLogger.logConnectSuccess("00:11:22:33:44:55", "MyDevice", duration)
```

### Query Examples
```kotlin
// Get all logs
val allLogs = loggingDataSource.getLogs(limit = 100)

// Get logs by type
val scanLogs = loggingDataSource.getLogsByType(BleLogType.SCAN_FOUND)

// Get logs for a device
val deviceLogs = loggingDataSource.getLogsByDevice("00:11:22:33:44:55")

// Get logs in time range
val recentLogs = loggingDataSource.getLogsByTimeRange(
    startTime = System.currentTimeMillis() - 60000,
    endTime = System.currentTimeMillis()
)

// Search logs
val errorLogs = loggingDataSource.searchLogs("error", limit = 50)

// Observe real-time updates
loggingDataSource.observeLogs().collect { logs ->
    // UI will update automatically
}
```

## Circular Buffer Behavior

The logging system maintains a maximum of 1000 entries in memory:
- When a new entry is added and the count exceeds 1000, the oldest entry is removed
- This prevents unbounded memory growth
- The circular buffer is efficient for ring-buffer like behavior
- Configurable via the `maxEntries` parameter when creating `InMemoryBleLoggingDataSource`

## Performance Considerations

1. **Non-blocking**: All logging operations are dispatched on the IO thread
2. **Efficient**: Uses `withContext()` for coroutine switching
3. **Memory**: Circular buffer automatically cleans old entries
4. **Real-time**: Flow-based updates for minimal latency
5. **Export**: JSON and CSV export operations are also non-blocking

## CSV Export Format

```
Timestamp,Type,Device,Service,Characteristic,Message,Error,Duration
10:30:45.123,SCAN_FOUND,00:11:22:33:44:55,,,Found device: MyDevice,N/A
10:30:50.456,CONNECT_START,00:11:22:33:44:55,,,Connecting to MyDevice,N/A
10:30:52.789,CONNECT_SUCCESS,00:11:22:33:44:55,,,Connected to MyDevice,2333ms
```

## JSON Export Format

```json
[
  {
    "id": "uuid-string",
    "timestamp": 1234567890,
    "level": "INFO",
    "type": "SCAN_FOUND",
    "message": "Found device: MyDevice",
    "deviceAddress": "00:11:22:33:44:55",
    "serviceUuid": null,
    "characteristicUuid": null,
    "value": null,
    "error": null,
    "duration": null
  }
]
```

## Future Enhancements

1. **Room Database Integration**: Persist logs to SQLite for long-term storage
2. **Log Rotation**: Automatic log file rotation based on size or time
3. **Remote Logging**: Send logs to remote server for analysis
4. **Encryption**: Encrypt sensitive data in logs
5. **Log Levels**: Configurable log levels per component
6. **Filtering UI**: Advanced filtering and search in UI
7. **Statistics**: Performance metrics and analysis

## Testing

The logging system can be tested with:

```kotlin
@Test
fun testBleLogging() {
    val loggingDataSource = InMemoryBleLoggingDataSource(maxEntries = 100)
    BleLogger.init(loggingDataSource)
    
    // Test logging
    BleLogger.logScanStart()
    BleLogger.logScanFound("00:11:22:33:44:55", "Device1", -50)
    
    // Test queries
    val logs = runBlocking { loggingDataSource.getLogs(limit = 100) }
    assert(logs.size == 2)
    
    // Test filtering
    val scanLogs = runBlocking { loggingDataSource.getLogsByType(BleLogType.SCAN_FOUND) }
    assert(scanLogs.size == 1)
}
```

## Thread Safety

All operations are thread-safe:
- `MutableStateFlow` is used for thread-safe state management
- `withContext()` ensures proper coroutine context switching
- All logging operations dispatch to the IO thread
- Flow emissions are atomic

## Error Handling

The logging system handles errors gracefully:
- Exceptions during logging don't crash the app
- Errors are logged with full exception details
- Failed operations include error messages and error context
- Duration is tracked even for failed operations
