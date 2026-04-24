package club.knifelf.bluetooth.debuger.util

/**
 * Utility functions for BLE operations.
 */

/**
 * Converts an RSSI (Received Signal Strength Indicator) value to a signal level (0-4).
 * 
 * @param rssi The RSSI value in dBm
 * @return A signal level from 0 (no signal) to 4 (excellent signal)
 */
fun rssiToLevel(rssi: Int): Int {
    return when {
        rssi >= -50 -> 4
        rssi >= -60 -> 3
        rssi >= -70 -> 2
        rssi >= -80 -> 1
        else -> 0
    }
}

/**
 * Validates if a string is a valid UUID format.
 * Supports both standard and short UUID formats.
 * 
 * @param uuid The UUID string to validate
 * @return True if the UUID is valid, false otherwise
 */
fun isValidUuid(uuid: String): Boolean {
    return uuid.matches(
        Regex("^[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$|^[0-9a-f]{4}$", 
            RegexOption.IGNORE_CASE)
    )
}

/**
 * Converts a ByteArray to a hexadecimal string.
 * 
 * @param separator The separator to use between bytes (default: no separator)
 * @return The hexadecimal representation
 */
fun ByteArray.toHexString(separator: String = ""): String {
    return joinToString(separator) { "%02x".format(it) }
}

/**
 * Converts a hexadecimal string to a ByteArray.
 * 
 * @return The ByteArray representation
 */
fun String.hexStringToByteArray(): ByteArray {
    return ByteArray(length / 2) { i ->
        ((this[i * 2].digitToInt(16) shl 4) + this[i * 2 + 1].digitToInt(16)).toByte()
    }
}

/**
 * Formats a UUID to a readable string.
 * 
 * @param uuid The UUID to format
 * @return The formatted UUID string
 */
fun formatUuid(uuid: String): String {
    return uuid.uppercase()
}

/**
 * Extracts the 16-bit short UUID from a standard 128-bit UUID.
 * 
 * @return The 16-bit short UUID or null if not a Bluetooth SIG UUID
 */
fun String.extractShortUuid(): String? {
    // Standard Bluetooth UUID format: 0000XXXX-0000-1000-8000-00805F9B34FB
    if (this.matches(
            Regex("0000[0-9a-f]{4}-0000-1000-8000-00805f9b34fb", RegexOption.IGNORE_CASE)
        )
    ) {
        return substring(4, 8)
    }
    return null
}
