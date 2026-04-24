package club.knifelf.bluetooth.debuger.data.model

/**
 * Data class representing a BLE device in the data layer.
 */
data class DeviceData(
    val address: String,
    val name: String?,
    val rssi: Int,
    val uuids: List<String> = emptyList(),
    val lastSeen: Long = System.currentTimeMillis()
)

/**
 * Data class representing a GATT service in the data layer.
 */
data class ServiceData(
    val uuid: String,
    val isPrimary: Boolean,
    val characteristics: List<CharacteristicData> = emptyList()
)

/**
 * Data class representing a GATT characteristic in the data layer.
 */
data class CharacteristicData(
    val uuid: String,
    val serviceUuid: String,
    val properties: Int,
    val permissions: Int = 0,
    val currentValue: ByteArray? = null,
    val descriptors: List<DescriptorData> = emptyList()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is CharacteristicData) return false
        return uuid == other.uuid &&
                serviceUuid == other.serviceUuid &&
                properties == other.properties &&
                permissions == other.permissions &&
                currentValue?.contentEquals(other.currentValue) == true &&
                descriptors == other.descriptors
    }

    override fun hashCode(): Int {
        var result = uuid.hashCode()
        result = 31 * result + serviceUuid.hashCode()
        result = 31 * result + properties
        result = 31 * result + permissions
        result = 31 * result + (currentValue?.contentHashCode() ?: 0)
        result = 31 * result + descriptors.hashCode()
        return result
    }
}

/**
 * Data class representing a GATT descriptor in the data layer.
 */
data class DescriptorData(
    val uuid: String,
    val characteristicUuid: String,
    val permissions: Int = 0
)
