package club.knifelf.bluetooth.debuger.util

import club.knifelf.bluetooth.debuger.ui.components.BleError
import club.knifelf.bluetooth.debuger.ui.components.ErrorType

/**
 * Utility object for creating user-friendly and actionable error messages.
 */
object ErrorMessageGenerator {
    
    /**
     * Generate a BleError from a standard exception.
     */
    fun fromException(
        exception: Exception,
        errorType: ErrorType = ErrorType.UnknownError
    ): BleError {
        val message = exception.message ?: "An unknown error occurred"
        val technicalDetails = buildString {
            appendLine("Exception: ${exception::class.simpleName}")
            appendLine("Message: $message")
            if (exception.cause != null) {
                appendLine("Cause: ${exception.cause}")
            }
            appendLine("Stack trace:")
            exception.stackTrace.take(5).forEach { element ->
                appendLine("  at $element")
            }
        }
        
        val (recoveryAction, retryable) = getRecoveryAction(exception, errorType)
        
        return BleError(
            type = errorType,
            message = message,
            technicalDetails = technicalDetails,
            recoveryAction = recoveryAction,
            retryable = retryable
        )
    }
    
    /**
     * Create a connection error.
     */
    fun connectionError(
        deviceName: String?,
        reason: String? = null
    ): BleError {
        val displayName = deviceName ?: "Unknown Device"
        val message = reason?.let {
            "Failed to connect to $displayName: $it"
        } ?: "Failed to connect to $displayName"
        
        return BleError(
            type = ErrorType.ConnectionFailed,
            message = message,
            recoveryAction = buildString {
                appendLine("• Ensure the device is powered on")
                appendLine("• Try moving closer to the device")
                appendLine("• Check that Bluetooth is enabled on both devices")
                appendLine("• Restart the Bluetooth connection")
            },
            retryable = true
        )
    }
    
    /**
     * Create a read operation error.
     */
    fun readError(
        characteristicUuid: String?,
        reason: String? = null
    ): BleError {
        val uuid = characteristicUuid ?: "Unknown"
        val message = reason?.let {
            "Failed to read characteristic $uuid: $it"
        } ?: "Failed to read characteristic $uuid"
        
        return BleError(
            type = ErrorType.ReadFailed,
            message = message,
            recoveryAction = buildString {
                appendLine("• Verify the characteristic supports read operations")
                appendLine("• Try moving closer to the device")
                appendLine("• Check device connection status")
                appendLine("• Try reading again")
            },
            retryable = true
        )
    }
    
    /**
     * Create a write operation error.
     */
    fun writeError(
        characteristicUuid: String?,
        reason: String? = null
    ): BleError {
        val uuid = characteristicUuid ?: "Unknown"
        val message = reason?.let {
            "Failed to write to characteristic $uuid: $it"
        } ?: "Failed to write to characteristic $uuid"
        
        return BleError(
            type = ErrorType.WriteFailed,
            message = message,
            recoveryAction = buildString {
                appendLine("• Verify the characteristic supports write operations")
                appendLine("• Check the data format is valid")
                appendLine("• Ensure sufficient device memory")
                appendLine("• Try writing again")
            },
            retryable = true
        )
    }
    
    /**
     * Create a service discovery error.
     */
    fun discoveryError(
        reason: String? = null
    ): BleError {
        val message = reason?.let {
            "Failed to discover GATT services: $it"
        } ?: "Failed to discover GATT services"
        
        return BleError(
            type = ErrorType.DiscoveryFailed,
            message = message,
            recoveryAction = buildString {
                appendLine("• Check device is still connected")
                appendLine("• Try disconnecting and reconnecting")
                appendLine("• Ensure device supports GATT services")
                appendLine("• Restart the device")
            },
            retryable = true
        )
    }
    
    /**
     * Create a permission error.
     */
    fun permissionError(
        permission: String = "Bluetooth"
    ): BleError {
        return BleError(
            type = ErrorType.PermissionDenied,
            message = "$permission permission is required but not granted",
            recoveryAction = buildString {
                appendLine("• Grant the required permissions in app settings")
                appendLine("• Go to Settings > Apps > BLE Debugger > Permissions")
                appendLine("• Enable Bluetooth and Location permissions")
                appendLine("• Restart the app after granting permissions")
            },
            retryable = false
        )
    }
    
    /**
     * Create a timeout error.
     */
    fun timeoutError(
        operation: String = "Operation"
    ): BleError {
        return BleError(
            type = ErrorType.TimeoutError,
            message = "$operation timed out. The device did not respond in time.",
            recoveryAction = buildString {
                appendLine("• Move closer to the device")
                appendLine("• Check if the device is still powered on")
                appendLine("• Try restarting the connection")
                appendLine("• Check for interference from other wireless devices")
            },
            retryable = true
        )
    }
    
    /**
     * Create a scan permission error.
     */
    fun scanPermissionError(): BleError {
        return BleError(
            type = ErrorType.PermissionDenied,
            message = "Location permission is required for Bluetooth scanning",
            recoveryAction = buildString {
                appendLine("• Grant Location permission in app settings")
                appendLine("• Go to Settings > Apps > BLE Debugger > Permissions")
                appendLine("• Enable 'Nearby Devices' or 'Location' permission")
                appendLine("• Restart the scan after granting permission")
            },
            retryable = false
        )
    }
    
    /**
     * Get recovery action and retry flag based on error type.
     */
    private fun getRecoveryAction(
        exception: Exception,
        errorType: ErrorType
    ): Pair<String?, Boolean> {
        val message = exception.message?.lowercase() ?: ""
        
        return when {
            message.contains("permission") -> {
                Pair("Check app permissions in system settings", false)
            }
            message.contains("timeout") -> {
                Pair("Try moving closer to device and retry", true)
            }
            message.contains("not connected") || message.contains("disconnected") -> {
                Pair("Reconnect to the device and try again", true)
            }
            message.contains("not found") -> {
                Pair("Verify the characteristic or service exists", false)
            }
            else -> {
                Pair(null, true)
            }
        }
    }
}
