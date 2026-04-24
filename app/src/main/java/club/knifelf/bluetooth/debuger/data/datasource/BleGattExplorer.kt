package club.knifelf.bluetooth.debuger.data.datasource

import kotlinx.coroutines.flow.Flow
import java.util.UUID

/**
 * Enumeration of GATT characteristic properties.
 * These define what operations can be performed on a characteristic.
 */
enum class CharacteristicProperty {
    BROADCAST,
    READ,
    WRITE_WITHOUT_RESPONSE,
    WRITE,
    NOTIFY,
    INDICATE,
    AUTHENTICATED_SIGNED_WRITES,
    EXTENDED_PROPERTIES,
    RELIABLE_WRITE,
    WRITABLE_AUXILIARIES
}

/**
 * Data class representing a GATT characteristic with enhanced properties.
 * Includes UUID, properties, value, and metadata about the characteristic.
 */
data class GattCharacteristicData(
    val uuid: UUID,
    val descriptorName: String?,
    val properties: Set<CharacteristicProperty>,
    val value: ByteArray? = null,
    val readableValue: String? = null,
    val lastUpdated: Long? = null,
    val descriptors: List<GattDescriptorData> = emptyList()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GattCharacteristicData) return false
        return uuid == other.uuid &&
                descriptorName == other.descriptorName &&
                properties == other.properties &&
                value?.contentEquals(other.value) == true &&
                readableValue == other.readableValue &&
                lastUpdated == other.lastUpdated &&
                descriptors == other.descriptors
    }

    override fun hashCode(): Int {
        var result = uuid.hashCode()
        result = 31 * result + (descriptorName?.hashCode() ?: 0)
        result = 31 * result + properties.hashCode()
        result = 31 * result + (value?.contentHashCode() ?: 0)
        result = 31 * result + (readableValue?.hashCode() ?: 0)
        result = 31 * result + (lastUpdated?.hashCode() ?: 0)
        result = 31 * result + descriptors.hashCode()
        return result
    }
}

/**
 * Data class representing a GATT descriptor.
 * Descriptors provide metadata about characteristics.
 */
data class GattDescriptorData(
    val uuid: UUID,
    val descriptorName: String?,
    val value: ByteArray? = null
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is GattDescriptorData) return false
        return uuid == other.uuid &&
                descriptorName == other.descriptorName &&
                value?.contentEquals(other.value) == true
    }

    override fun hashCode(): Int {
        var result = uuid.hashCode()
        result = 31 * result + (descriptorName?.hashCode() ?: 0)
        result = 31 * result + (value?.contentHashCode() ?: 0)
        return result
    }
}

/**
 * Data class representing a GATT service with enhanced properties.
 * Includes UUID, primary/secondary status, characteristics, and included services.
 */
data class GattServiceData(
    val uuid: UUID,
    val descriptorName: String?,
    val isPrimary: Boolean,
    val characteristics: List<GattCharacteristicData> = emptyList(),
    val includedServices: List<UUID> = emptyList()
)

/**
 * Interface for discovering and managing GATT services and characteristics
 * of a connected BLE device.
 */
interface BleGattExplorer {
    
    /**
     * Discovers all GATT services from the connected device.
     * This is a one-shot discovery operation.
     * 
     * @return List of discovered services with their characteristics and descriptors
     * @throws Exception if discovery fails or device is disconnected
     */
    suspend fun discoverServices(): List<GattServiceData>
    
    /**
     * Returns a Flow of discovered services.
     * Emits updated service list whenever discovery completes or cache is updated.
     * 
     * @return Flow emitting list of services
     */
    fun getServices(): Flow<List<GattServiceData>>
    
    /**
     * Retrieves all characteristics for a specific service UUID.
     * 
     * @param serviceUuid UUID of the service
     * @return List of characteristics, or empty list if service not found
     */
    suspend fun getCharacteristics(serviceUuid: UUID): List<GattCharacteristicData>
    
    /**
     * Retrieves all descriptors for a specific characteristic.
     * 
     * @param serviceUuid UUID of the service containing the characteristic
     * @param characteristicUuid UUID of the characteristic
     * @return List of descriptors, or empty list if not found
     */
    suspend fun getDescriptors(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): List<GattDescriptorData>
    
    /**
     * Clears the cached service discovery data.
     * Forces fresh discovery on next call to discoverServices().
     */
    suspend fun clearCache()
}
