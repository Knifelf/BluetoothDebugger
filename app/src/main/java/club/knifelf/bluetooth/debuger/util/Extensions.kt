package club.knifelf.bluetooth.debuger.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Extension functions for common operations.
 */

/**
 * Extension function to get current timestamp as formatted string.
 */
fun Long.toDateString(): String {
    return SimpleDateFormat("HH:mm:ss", Locale.US).format(Date(this))
}

/**
 * Extension function to check if a string is a valid hex string.
 */
fun String.isValidHex(): Boolean {
    return this.matches(Regex("^[0-9a-fA-F]*$"))
}

/**
 * Extension function to convert bytes to a readable size string.
 */
fun Int.toReadableSize(): String {
    return when {
        this < 1024 -> "$this B"
        this < 1024 * 1024 -> "${this / 1024} KB"
        else -> "${this / (1024 * 1024)} MB"
    }
}

/**
 * Extension function for safe list access with default value.
 */
inline fun <reified T> List<T>.getOrDefault(index: Int, default: T): T {
    return if (index in indices) this[index] else default
}

/**
 * Extension function to safely split a string with fallback.
 */
fun String.splitSafely(delimiter: String, defaultParts: List<String> = emptyList()): List<String> {
    return if (this.isNotEmpty()) split(delimiter) else defaultParts
}
