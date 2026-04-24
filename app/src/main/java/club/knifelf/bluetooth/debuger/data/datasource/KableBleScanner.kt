package club.knifelf.bluetooth.debuger.data.datasource

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import club.knifelf.bluetooth.debuger.util.LoggingUtils
import com.juul.kable.Advertisement
import com.juul.kable.Scanner
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.launch
import java.util.UUID

private const val TAG = "KableBleScanner"
private const val SCAN_DEBOUNCE_MS = 100L

/**
 * Kable-based implementation of BLE device scanner.
 *
 * Handles BLE device discovery with:
 * - Proper permission checking for Android API levels
 * - Device deduplication based on address
 * - Graceful error handling and recovery
 * - Coroutine-based async scanning
 *
 * Permissions required:
 * - Android 12+ (API 31): BLUETOOTH_SCAN, BLUETOOTH
 * - Android < 12: BLUETOOTH, BLUETOOTH_ADMIN, ACCESS_FINE_LOCATION
 *
 * @param context Android context for permission checks
 */
@Suppress("UNCHECKED_CAST")
class KableBleScanner(
    private val context: Context
) : BleScanner {

    private val scope = CoroutineScope(Job() + Dispatchers.Main.immediate)
    private var scanner: Scanner<Advertisement>? = null
    private var scanJob: Job? = null
    private var isScanning = false

    private val _advertisements = MutableSharedFlow<AdvertisementData>(
        replay = 0,
        extraBufferCapacity = 10
    )
    private val advertisementsFlow = _advertisements.asSharedFlow()

    @Suppress("UNCHECKED_CAST")
    @OptIn(kotlinx.coroutines.FlowPreview::class)
    override fun advertisements(): Flow<AdvertisementData> =
        advertisementsFlow
            .debounce(SCAN_DEBOUNCE_MS)
            .distinctUntilChangedBy { it.address }

    override suspend fun startScan() {
        if (isScanning) {
            LoggingUtils.logDebug(TAG, "Scan already in progress, ignoring duplicate startScan")
            return
        }

        if (!hasRequiredPermissions()) {
            val error = "Missing required Bluetooth permissions"
            LoggingUtils.logError(TAG, error)
            return
        }

        try {
            LoggingUtils.logInfo(TAG, "Starting BLE scan")
            isScanning = true
            scanner = Scanner()
            performScan()
        } catch (e: Exception) {
            isScanning = false
            LoggingUtils.logError(TAG, "Failed to start scan", e)
        }
    }

    override suspend fun stopScan() {
        if (!isScanning) {
            LoggingUtils.logDebug(TAG, "Scan not active, ignoring stopScan")
            return
        }

        try {
            LoggingUtils.logInfo(TAG, "Stopping BLE scan")
            scanJob?.cancel()
            scanner = null
            isScanning = false
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Error stopping scan", e)
        }
    }

    override fun isScanning(): Boolean = isScanning

    /**
     * Performs the actual scanning using Kable Scanner.
     * Converts Kable Advertisement objects to AdvertisementData and emits them.
     */
    private fun performScan() {
        scanJob = scope.launch {
            try {
                scanner?.advertisements?.collect { advertisement ->
                    try {
                        val advertisementData = convertKableAdvertisement(advertisement)
                        _advertisements.emit(advertisementData)
                    } catch (e: Exception) {
                        LoggingUtils.logWarning(
                            TAG,
                            "Failed to process advertisement: ${e.message}"
                        )
                    }
                }
            } catch (e: Exception) {
                LoggingUtils.logError(TAG, "Scan error occurred", e)
                isScanning = false
            }
        }
    }

    /**
     * Converts Kable Advertisement to internal AdvertisementData model.
     *
     * Safely extracts all available information from the Kable Advertisement object.
     * Uses try-catch blocks for optional properties that may not always be present.
     *
     * Extracts:
     * - Device address and signal strength
     * - Complete/shortened names
     * - Advertised service UUIDs
     * - Manufacturer-specific data
     * - TX power level
     * - Advertisement flags
     */
    private fun convertKableAdvertisement(advertisement: Advertisement): AdvertisementData {
        // Extract required properties
        val address = safeGetProperty(advertisement, "address") { it as String } ?: ""
        val rssi = safeGetProperty(advertisement, "rssi") { it as Int } ?: 0

        // Extract optional name properties
        val completeLocalName = safeGetProperty(advertisement, "completeLocalName") { it as String }
        val shortenedLocalName = safeGetProperty(advertisement, "shortenedLocalName") { it as String }
        val name = completeLocalName ?: shortenedLocalName

        // Extract optional TX Power
        val txPower = safeGetProperty(advertisement, "txPower") { it as Int }

        // Extract service UUIDs
        val services = try {
            safeGetProperty(advertisement, "serviceUuids") { uuids ->
                when (uuids) {
                    is List<*> -> (uuids as? List<UUID>)?.toList() ?: emptyList()
                    else -> emptyList()
                }
            } ?: emptyList()
        } catch (e: Exception) {
            emptyList()
        }

        // Extract manufacturer data
        val manufacturerData = try {
            safeGetProperty(advertisement, "manufacturerData") { mfgData ->
                when (mfgData) {
                    is Map<*, *> -> (mfgData as? Map<Int, ByteArray>)?.toMutableMap() ?: mutableMapOf()
                    else -> mutableMapOf()
                }
            } ?: mutableMapOf()
        } catch (e: Exception) {
            mutableMapOf()
        }

        val flags = parseAdvertisementFlags(advertisement)

        return AdvertisementData(
            name = name,
            address = address,
            rssi = rssi,
            txPower = txPower,
            flags = flags,
            manufacturerData = manufacturerData,
            completeLocalName = completeLocalName,
            shortenedLocalName = shortenedLocalName,
            services = services,
            timestamp = System.currentTimeMillis()
        )
    }

    /**
     * Safely accesses a property from the Advertisement object.
     * Uses reflection with proper error handling.
     */
    private inline fun <T> safeGetProperty(
        obj: Any,
        propertyName: String,
        transform: (Any) -> T = { it as T }
    ): T? {
        return try {
            val property = obj.javaClass.getDeclaredField(propertyName)
            property.isAccessible = true
            val value = property.get(obj)
            if (value != null) transform(value) else null
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Parses advertisement flags into human-readable strings.
     *
     * AD Flags indicate device capabilities:
     * - Bit 0: LE Limited Discoverable Mode
     * - Bit 1: LE General Discoverable Mode
     * - Bit 2: BR/EDR Not Supported
     * - Bit 3: Simultaneous LE and BR/EDR Controller
     * - Bit 4: Simultaneous LE and BR/EDR Host
     */
    private fun parseAdvertisementFlags(advertisement: Advertisement): List<String> {
        val flags = mutableListOf<String>()

        return try {
            val flagValue = safeGetProperty<Any>(advertisement, "flags")
            if (flagValue != null) {
                val flagInt = when (flagValue) {
                    is Byte -> flagValue.toInt()
                    is Number -> flagValue.toInt()
                    else -> 0
                }

                if ((flagInt and 0x01) != 0) flags.add("LE_LIMITED_DISCOVERABLE")
                if ((flagInt and 0x02) != 0) flags.add("LE_GENERAL_DISCOVERABLE")
                if ((flagInt and 0x04) != 0) flags.add("BR_EDR_NOT_SUPPORTED")
                if ((flagInt and 0x08) != 0) flags.add("LE_BR_EDR_CONTROLLER")
                if ((flagInt and 0x10) != 0) flags.add("LE_BR_EDR_HOST")
            }
            flags
        } catch (e: Exception) {
            LoggingUtils.logWarning(TAG, "Failed to parse advertisement flags: ${e.message}")
            flags
        }
    }

    /**
     * Checks if the app has all required Bluetooth permissions.
     *
     * Android 12+ (API 31): Requires BLUETOOTH_SCAN and BLUETOOTH
     * Android < 12: Requires BLUETOOTH, BLUETOOTH_ADMIN, and ACCESS_FINE_LOCATION
     */
    private fun hasRequiredPermissions(): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+
            hasPermission("android.permission.BLUETOOTH_SCAN") &&
                    hasPermission("android.permission.BLUETOOTH")
        } else {
            // Android < 12
            hasPermission("android.permission.BLUETOOTH") &&
                    hasPermission("android.permission.BLUETOOTH_ADMIN") &&
                    hasPermission("android.permission.ACCESS_FINE_LOCATION")
        }
    }

    /**
     * Utility to check a single permission.
     */
    private fun hasPermission(permission: String): Boolean {
        return ContextCompat.checkSelfPermission(
            context,
            permission
        ) == PackageManager.PERMISSION_GRANTED
    }
}
