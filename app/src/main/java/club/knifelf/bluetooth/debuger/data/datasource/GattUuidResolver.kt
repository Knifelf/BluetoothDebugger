package club.knifelf.bluetooth.debuger.data.datasource

import java.util.UUID

/**
 * Resolver for mapping standard GATT UUIDs to human-readable names.
 * Supports both 16-bit and 128-bit UUIDs.
 * Reference: https://www.bluetooth.org/en-us/specification/assigned-numbers
 */
object GattUuidResolver {
    
    // Standard GATT Services (16-bit UUIDs)
    private val serviceUuidMap = mapOf(
        // Core Services
        UUID.fromString("00001800-0000-1000-8000-00805f9b34fb") to "Generic Access",
        UUID.fromString("00001801-0000-1000-8000-00805f9b34fb") to "Generic Attribute",
        
        // Health & Fitness Services
        UUID.fromString("0000180a-0000-1000-8000-00805f9b34fb") to "Device Information",
        UUID.fromString("0000180d-0000-1000-8000-00805f9b34fb") to "Heart Rate",
        UUID.fromString("0000180f-0000-1000-8000-00805f9b34fb") to "Battery Service",
        UUID.fromString("00001810-0000-1000-8000-00805f9b34fb") to "Blood Pressure",
        UUID.fromString("00001811-0000-1000-8000-00805f9b34fb") to "Alert Notification",
        UUID.fromString("0000181b-0000-1000-8000-00805f9b34fb") to "Glucose",
        UUID.fromString("0000181c-0000-1000-8000-00805f9b34fb") to "Running Speed and Cadence",
        UUID.fromString("0000181d-0000-1000-8000-00805f9b34fb") to "Cycling Speed and Cadence",
        UUID.fromString("0000181e-0000-1000-8000-00805f9b34fb") to "Cycling Power",
        UUID.fromString("0000181f-0000-1000-8000-00805f9b34fb") to "Location and Navigation",
        UUID.fromString("00001820-0000-1000-8000-00805f9b34fb") to "Environmental Sensing",
        UUID.fromString("00001821-0000-1000-8000-00805f9b34fb") to "Body Composition",
        UUID.fromString("00001822-0000-1000-8000-00805f9b34fb") to "User Data",
        UUID.fromString("00001823-0000-1000-8000-00805f9b34fb") to "Weight Scale",
        
        // Device Services
        UUID.fromString("00001805-0000-1000-8000-00805f9b34fb") to "Current Time Service",
        UUID.fromString("00001806-0000-1000-8000-00805f9b34fb") to "Cycling Power",
        UUID.fromString("00001807-0000-1000-8000-00805f9b34fb") to "Location and Navigation",
        UUID.fromString("00001808-0000-1000-8000-00805f9b34fb") to "Environmental Sensing",
        UUID.fromString("00001809-0000-1000-8000-00805f9b34fb") to "Body Composition",
        
        // Internet Protocols and Common Services
        UUID.fromString("00001824-0000-1000-8000-00805f9b34fb") to "Bond Management",
        UUID.fromString("00001825-0000-1000-8000-00805f9b34fb") to "Continuous Glucose Monitoring",
        UUID.fromString("00001826-0000-1000-8000-00805f9b34fb") to "Internet Protocol Support",
        UUID.fromString("00001827-0000-1000-8000-00805f9b34fb") to "Insulin Delivery",
        UUID.fromString("00001828-0000-1000-8000-00805f9b34fb") to "Fitness Machine",
        UUID.fromString("00001829-0000-1000-8000-00805f9b34fb") to "Mesh Provisioning",
        UUID.fromString("0000182a-0000-1000-8000-00805f9b34fb") to "Mesh Proxy",
        UUID.fromString("0000182b-0000-1000-8000-00805f9b34fb") to "Reconnection Configuration",
        UUID.fromString("0000182c-0000-1000-8000-00805f9b34fb") to "Insulin Delivery",
        UUID.fromString("0000182d-0000-1000-8000-00805f9b34fb") to "Object Transfer",
        UUID.fromString("0000182e-0000-1000-8000-00805f9b34fb") to "Fitness Machine",
        
        // Audio/Video Services
        UUID.fromString("0000183a-0000-1000-8000-00805f9b34fb") to "GMAP",
        UUID.fromString("0000183b-0000-1000-8000-00805f9b34fb") to "Hearing Aid Audio Stream",
        UUID.fromString("0000183c-0000-1000-8000-00805f9b34fb") to "Published Audio Capabilities",
        UUID.fromString("0000183d-0000-1000-8000-00805f9b34fb") to "Basic Audio Announcement",
        UUID.fromString("0000183e-0000-1000-8000-00805f9b34fb") to "Broadcast Audio Announcement",
        UUID.fromString("0000183f-0000-1000-8000-00805f9b34fb") to "Common Audio",
        UUID.fromString("00001840-0000-1000-8000-00805f9b34fb") to "Hearing Access",
        UUID.fromString("00001841-0000-1000-8000-00805f9b34fb") to "Telephone Bearer",
        UUID.fromString("00001842-0000-1000-8000-00805f9b34fb") to "Generic Telephone Bearer",
        UUID.fromString("00001843-0000-1000-8000-00805f9b34fb") to "Microphone Control",
        UUID.fromString("00001844-0000-1000-8000-00805f9b34fb") to "Audio Input Control",
        UUID.fromString("00001845-0000-1000-8000-00805f9b34fb") to "Volume Control",
        UUID.fromString("00001846-0000-1000-8000-00805f9b34fb") to "Volume Offset Control"
    )
    
    // Standard GATT Characteristics (16-bit UUIDs)
    private val characteristicUuidMap = mapOf(
        // Device Information Characteristics
        UUID.fromString("00002a29-0000-1000-8000-00805f9b34fb") to "Manufacturer Name String",
        UUID.fromString("00002a24-0000-1000-8000-00805f9b34fb") to "Model Number String",
        UUID.fromString("00002a25-0000-1000-8000-00805f9b34fb") to "Serial Number String",
        UUID.fromString("00002a27-0000-1000-8000-00805f9b34fb") to "Hardware Revision String",
        UUID.fromString("00002a26-0000-1000-8000-00805f9b34fb") to "Firmware Revision String",
        UUID.fromString("00002a28-0000-1000-8000-00805f9b34fb") to "Software Revision String",
        UUID.fromString("00002a23-0000-1000-8000-00805f9b34fb") to "System ID",
        UUID.fromString("00002a2a-0000-1000-8000-00805f9b34fb") to "IEEE 11073-20601 Regulatory Certification Data List",
        UUID.fromString("00002a50-0000-1000-8000-00805f9b34fb") to "PnP ID",
        
        // Battery Service
        UUID.fromString("00002a19-0000-1000-8000-00805f9b34fb") to "Battery Level",
        UUID.fromString("00002a1c-0000-1000-8000-00805f9b34fb") to "Battery Power State",
        UUID.fromString("00002a1b-0000-1000-8000-00805f9b34fb") to "Battery Level Status",
        
        // Heart Rate Service
        UUID.fromString("00002a37-0000-1000-8000-00805f9b34fb") to "Heart Rate Measurement",
        UUID.fromString("00002a3c-0000-1000-8000-00805f9b34fb") to "Heart Rate Control Point",
        
        // Generic Access Characteristics
        UUID.fromString("00002a00-0000-1000-8000-00805f9b34fb") to "Device Name",
        UUID.fromString("00002a01-0000-1000-8000-00805f9b34fb") to "Appearance",
        UUID.fromString("00002a02-0000-1000-8000-00805f9b34fb") to "Peripheral Privacy Flag",
        UUID.fromString("00002a03-0000-1000-8000-00805f9b34fb") to "Reconnection Address",
        UUID.fromString("00002a04-0000-1000-8000-00805f9b34fb") to "Peripheral Preferred Connection Parameters",
        UUID.fromString("00002a05-0000-1000-8000-00805f9b34fb") to "Service Changed",
        
        // Generic Attribute Characteristics
        UUID.fromString("00002a05-0000-1000-8000-00805f9b34fb") to "Service Changed",
        
        // Current Time Service
        UUID.fromString("00002a2b-0000-1000-8000-00805f9b34fb") to "Current Time",
        UUID.fromString("00002a0f-0000-1000-8000-00805f9b34fb") to "Local Time Information",
        UUID.fromString("00002a14-0000-1000-8000-00805f9b34fb") to "Time Zone",
        UUID.fromString("00002a12-0000-1000-8000-00805f9b34fb") to "Time Accuracy",
        UUID.fromString("00002a13-0000-1000-8000-00805f9b34fb") to "Time Source",
        UUID.fromString("00002a16-0000-1000-8000-00805f9b34fb") to "Time Update Control Point",
        UUID.fromString("00002a17-0000-1000-8000-00805f9b34fb") to "Time Update State",
        
        // Blood Pressure Service
        UUID.fromString("00002a35-0000-1000-8000-00805f9b34fb") to "Blood Pressure Measurement",
        UUID.fromString("00002a49-0000-1000-8000-00805f9b34fb") to "Blood Pressure Feature",
        
        // Glucose Service
        UUID.fromString("00002a18-0000-1000-8000-00805f9b34fb") to "Glucose Measurement",
        UUID.fromString("00002a34-0000-1000-8000-00805f9b34fb") to "Glucose Measurement Context",
        UUID.fromString("00002a51-0000-1000-8000-00805f9b34fb") to "Glucose Feature",
        UUID.fromString("00002a52-0000-1000-8000-00805f9b34fb") to "Record Access Control Point",
        
        // Environmental Sensing
        UUID.fromString("00002a6f-0000-1000-8000-00805f9b34fb") to "Humidity",
        UUID.fromString("00002a6d-0000-1000-8000-00805f9b34fb") to "Pressure",
        UUID.fromString("00002a6e-0000-1000-8000-00805f9b34fb") to "Temperature",
        UUID.fromString("00002a76-0000-1000-8000-00805f9b34fb") to "UV Index",
        UUID.fromString("00002a77-0000-1000-8000-00805f9b34fb") to "Irradiance",
        
        // Descriptors
        UUID.fromString("00002902-0000-1000-8000-00805f9b34fb") to "Client Characteristic Configuration",
        UUID.fromString("00002903-0000-1000-8000-00805f9b34fb") to "Server Characteristic Configuration",
        UUID.fromString("00002904-0000-1000-8000-00805f9b34fb") to "Characteristic Presentation Format",
        UUID.fromString("00002905-0000-1000-8000-00805f9b34fb") to "Characteristic Aggregate Format",
        UUID.fromString("00002900-0000-1000-8000-00805f9b34fb") to "Characteristic Extended Properties"
    )
    
    /**
     * Resolves a service UUID to its human-readable name.
     * For unknown UUIDs, returns null and the caller should use the raw UUID string.
     * 
     * @param uuid The UUID to resolve
     * @return Human-readable name if found, null otherwise
     */
    fun resolveServiceName(uuid: UUID): String? {
        return serviceUuidMap[uuid] ?: checkUuid16bit(uuid, "Service")
    }
    
    /**
     * Resolves a characteristic UUID to its human-readable name.
     * For unknown UUIDs, returns null and the caller should use the raw UUID string.
     * 
     * @param uuid The UUID to resolve
     * @return Human-readable name if found, null otherwise
     */
    fun resolveCharacteristicName(uuid: UUID): String? {
        return characteristicUuidMap[uuid] ?: checkUuid16bit(uuid, "Characteristic")
    }
    
    /**
     * Resolves a descriptor UUID to its human-readable name.
     * 
     * @param uuid The UUID to resolve
     * @return Human-readable name if found, null otherwise
     */
    fun resolveDescriptorName(uuid: UUID): String? {
        return characteristicUuidMap[uuid]?.let { "$it (Descriptor)" } ?: checkUuid16bit(uuid, "Descriptor")
    }
    
    /**
     * Checks if UUID is a 16-bit standard UUID and extracts the 16-bit value.
     * Standard GATT UUIDs follow format: 0000XXXX-0000-1000-8000-00805f9b34fb
     */
    private fun checkUuid16bit(uuid: UUID, type: String): String? {
        val uuidString = uuid.toString()
        // Check if it follows the standard format
        if (uuidString.matches(Regex("0000[0-9a-f]{4}-0000-1000-8000-00805f9b34fb"))) {
            val hex = uuidString.substring(4, 8).uppercase()
            return "0x$hex ($type)"
        }
        return null
    }
    
    /**
     * Returns the complete readable description of a UUID with service name if available.
     * 
     * @param uuid The UUID
     * @param isService Whether this is a service UUID (true) or characteristic UUID (false)
     * @return Formatted string with name and UUID
     */
    fun getReadableUuid(uuid: UUID, isService: Boolean = false): String {
        val name = if (isService) {
            resolveServiceName(uuid)
        } else {
            resolveCharacteristicName(uuid)
        } ?: uuid.toString()
        
        return name
    }
}
