BLE Scanner Implementation
==========================

## Overview

The BLE Scanner implementation provides a clean abstraction layer over the Kable library for discovering BLE devices.

### Files Created

1. **BleScanner.kt** - Interface and data models
2. **KableBleScanner.kt** - Kable-based implementation

## Features

### Core Functionality
- **Device Discovery**: Continuously scans for BLE devices and emits advertisement data via Flow
- **Debouncing**: 100ms debounce to reduce rapid duplicate updates
- **Deduplication**: Filters duplicate devices by address using Flow operators
- **Error Handling**: Graceful error handling with proper logging

### Data Models

#### BleScanner Interface
```kotlin
interface BleScanner {
    fun advertisements(): Flow<AdvertisementData>
    suspend fun startScan()
    suspend fun stopScan()
    fun isScanning(): Boolean
}
```

#### AdvertisementData
Comprehensive data class containing:
- Device address and name (complete/shortened)
- Signal strength (RSSI) and TX power
- Advertised service UUIDs
- Manufacturer-specific data
- Advertisement flags
- Timestamp

### Permissions

The implementation handles permissions differently based on Android API level:

**Android 12+ (API 31+)**
- `android.permission.BLUETOOTH_SCAN`
- `android.permission.BLUETOOTH`

**Android < 12**
- `android.permission.BLUETOOTH`
- `android.permission.BLUETOOTH_ADMIN`
- `android.permission.ACCESS_FINE_LOCATION`

Permissions are checked before starting a scan and logged if missing.

### Error Handling

1. **Missing Permissions**: Logs error and returns gracefully without crashing
2. **Bluetooth Disabled**: Handled by Kable with appropriate error logging
3. **Scan Errors**: Logged and scan stopped gracefully
4. **Property Extraction**: Safe reflection-based property access with fallbacks

### Performance Considerations

- **StateFlow/SharedFlow**: Uses SharedFlow for efficient event distribution
- **Debouncing**: 100ms debounce reduces unnecessary emissions
- **Deduplication**: distinctUntilChangedBy filters duplicates
- **Coroutine Scope**: Properly scoped to Main thread for UI updates

### Implementation Details

The KableBleScanner uses reflection to safely access Kable Advertisement properties, as the exact API structure may vary:

1. **Safe Property Access**: `safeGetProperty()` function wraps reflection with error handling
2. **Type Conversion**: Handles various numeric types for flags, RSSI, TX Power
3. **Collection Handling**: Safely converts Lists and Maps with type checking

### Integration Points

The BleScanner is designed to be used by:
- Repository layer for device discovery
- ViewModel for managing scanning state
- UI layer (screens) via State/Flow observation

### Example Usage

```kotlin
// Create scanner
val scanner = KableBleScanner(context)

// Collect advertisements
scanner.advertisements().collect { ad ->
    println("Found device: ${ad.name} (${ad.address}) - RSSI: ${ad.rssi}")
}

// Control scanning
scanner.startScan()
// ... later ...
scanner.stopScan()

// Check status
if (scanner.isScanning()) {
    // Scan is active
}
```

### Testing Considerations

For unit testing, create a mock BleScanner that emits fixed test data:

```kotlin
class MockBleScanner : BleScanner {
    private val _ads = MutableSharedFlow<AdvertisementData>()
    override fun advertisements() = _ads.asSharedFlow()
    
    // Emit test devices
    suspend fun emitTestDevice(name: String, address: String) {
        _ads.emit(AdvertisementData(
            name = name,
            address = address,
            rssi = -50,
            txPower = null,
            flags = emptyList(),
            manufacturerData = emptyMap(),
            completeLocalName = name,
            shortenedLocalName = null,
            services = emptyList()
        ))
    }
}
```

### Known Limitations

1. **Kable Version Dependency**: Implementation uses reflection to handle Kable API variations
2. **Manufacturer Data**: Raw byte arrays - parsing depends on manufacturer specifications
3. **Service UUIDs**: Only advertised services are captured, not all device services

### Future Enhancements

1. Service UUID filtering options
2. Manufacturer data parsing utilities
3. Device pairing state tracking
4. Connection hints (bonded devices)
5. Scan result caching with TTL
6. Scan timeout and restart logic

## Code Structure

The implementation follows these principles:

- **Single Responsibility**: BleScanner interface handles only discovery
- **Error Safety**: All external operations wrapped in try-catch
- **Logging**: Comprehensive logging at INFO, WARNING, and ERROR levels
- **Testability**: Interface-based design for easy mocking
- **Coroutine Safety**: Proper scope management and cancellation support
