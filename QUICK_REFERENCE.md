# BLE Characteristic Operations - Quick Reference

## Files
- `data/datasource/BleCharacteristicOperations.kt` - Interface & Utilities
- `data/datasource/KableBleCharacteristicOperations.kt` - Kable Implementation

## Core Interface

```kotlin
interface BleCharacteristicOperations {
    suspend fun readCharacteristic(serviceUuid: UUID, characteristicUuid: UUID): CharacteristicReadResult
    suspend fun writeCharacteristic(serviceUuid: UUID, characteristicUuid: UUID, value: ByteArray, withoutResponse: Boolean = false): CharacteristicWriteResult
    fun observeCharacteristicNotifications(serviceUuid: UUID, characteristicUuid: UUID): Flow<CharacteristicReadResult>
    suspend fun subscribeToNotifications(serviceUuid: UUID, characteristicUuid: UUID): Boolean
    suspend fun unsubscribeFromNotifications(serviceUuid: UUID, characteristicUuid: UUID): Boolean
}
```

## Result Types

```kotlin
sealed class CharacteristicReadResult {
    data class Success(val value: ByteArray, val readableValue: String)
    data class Failure(val error: String)
}

sealed class CharacteristicWriteResult {
    object Success
    data class Failure(val error: String)
}
```

## Data Format Converter

```kotlin
object DataFormatConverter {
    fun toHexString(data: ByteArray): String           // "01 A2 FF"
    fun fromHexString(hex: String): ByteArray          // Parse hex
    fun toAsciiString(data: ByteArray): String         // Text representation
    fun fromAsciiString(str: String): ByteArray        // Convert text
    fun formatReadableValue(data: ByteArray): String   // Smart format (UUID/MAC/text/int)
    
    // Integer conversions (little-endian)
    fun bytesToUInt16LE(data: ByteArray, offset: Int): Int
    fun bytesToInt16LE(data: ByteArray, offset: Int): Short
    fun bytesToUInt32LE(data: ByteArray, offset: Int): Long
    fun bytesToInt32LE(data: ByteArray, offset: Int): Long
    fun bytesToUInt64LE(data: ByteArray, offset: Int): Long
    fun bytesToInt64LE(data: ByteArray, offset: Int): Long
    
    fun uint16LEToBytes(value: Int): ByteArray
    fun int16LEToBytes(value: Short): ByteArray
    fun uint32LEToBytes(value: Long): ByteArray
    fun int32LEToBytes(value: Int): ByteArray
    fun uint64LEToBytes(value: Long): ByteArray
    fun int64LEToBytes(value: Long): ByteArray
}
```

## Usage Examples

### Reading a Characteristic
```kotlin
val result = operations.readCharacteristic(serviceUuid, charUuid)
when (result) {
    is CharacteristicReadResult.Success -> {
        println("Value: ${result.readableValue}")
        println("Hex: ${DataFormatConverter.toHexString(result.value)}")
    }
    is CharacteristicReadResult.Failure -> {
        println("Error: ${result.error}")
    }
}
```

### Writing a Characteristic
```kotlin
val bytes = DataFormatConverter.fromHexString("01A2FF")
val result = operations.writeCharacteristic(serviceUuid, charUuid, bytes, withoutResponse = false)
when (result) {
    CharacteristicWriteResult.Success -> println("Written!")
    is CharacteristicWriteResult.Failure -> println("Error: ${result.error}")
}
```

### Observing Notifications
```kotlin
operations.observeCharacteristicNotifications(serviceUuid, charUuid)
    .collect { result ->
        when (result) {
            is CharacteristicReadResult.Success -> println("Notification: ${result.readableValue}")
            is CharacteristicReadResult.Failure -> println("Error: ${result.error}")
        }
    }
```

### Subscribe/Unsubscribe
```kotlin
val subscribed = operations.subscribeToNotifications(serviceUuid, charUuid)
// ... later ...
val unsubscribed = operations.unsubscribeFromNotifications(serviceUuid, charUuid)
```

## Timeouts
- Read: 5 seconds
- Write: 5 seconds
- Subscribe: 5 seconds

## Key Features
✓ Type-safe results (no nulls, no exceptions)
✓ Automatic format detection
✓ Comprehensive error messages
✓ Flow-based notifications
✓ Complete logging
✓ Production ready
