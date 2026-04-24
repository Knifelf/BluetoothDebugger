package club.knifelf.bluetooth.debuger.data.datasource

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Interface for BLE device scanner.
 * Handles scanning for available BLE devices and emitting advertisement data.
 */
interface BleScanner {
    /**
     * Emits discovered advertisement data for each device found during scanning.
     * The flow continues to emit updates as long as scanning is active.
     */
    fun advertisements(): Flow<AdvertisementData>

    /**
     * Starts scanning for BLE devices.
     * Multiple calls to startScan without calling stopScan in between are safe (idempotent).
     */
    suspend fun startScan()

    /**
     * Stops the ongoing BLE scan.
     * Safe to call even if scanning hasn't been started.
     */
    suspend fun stopScan()

    /**
     * Returns whether a scan is currently active.
     */
    fun isScanning(): Boolean
}

/**
 * Data class representing a complete BLE advertisement.
 * Contains all information discovered from a single BLE device advertisement.
 *
 * @param name Friendly name of the device (null if not advertised)
 * @param address The MAC address of the device
 * @param rssi Signal strength in dBm
 * @param txPower Transmitted power level (null if not advertised)
 * @param flags Advertisement flags
 * @param manufacturerData Manufacturer-specific data keyed by manufacturer ID
 * @param completeLocalName Complete local name (if advertised in full)
 * @param shortenedLocalName Shortened local name (if advertised in truncated form)
 * @param services List of advertised service UUIDs
 * @param timestamp When the advertisement was received
 */
data class AdvertisementData(
    val name: String?,
    val address: String,
    val rssi: Int,
    val txPower: Int?,
    val flags: List<String>,
    val manufacturerData: Map<Int, ByteArray>,
    val completeLocalName: String?,
    val shortenedLocalName: String?,
    val services: List<UUID>,
    val timestamp: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is AdvertisementData) return false

        return name == other.name &&
                address == other.address &&
                rssi == other.rssi &&
                txPower == other.txPower &&
                flags == other.flags &&
                manufacturerData.keys == other.manufacturerData.keys &&
                completeLocalName == other.completeLocalName &&
                shortenedLocalName == other.shortenedLocalName &&
                services == other.services
    }

    override fun hashCode(): Int {
        var result = name?.hashCode() ?: 0
        result = 31 * result + address.hashCode()
        result = 31 * result + rssi
        result = 31 * result + (txPower?.hashCode() ?: 0)
        result = 31 * result + flags.hashCode()
        result = 31 * result + manufacturerData.keys.hashCode()
        result = 31 * result + (completeLocalName?.hashCode() ?: 0)
        result = 31 * result + (shortenedLocalName?.hashCode() ?: 0)
        result = 31 * result + services.hashCode()
        return result
    }
}
