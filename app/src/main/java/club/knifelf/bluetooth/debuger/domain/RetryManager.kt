package club.knifelf.bluetooth.debuger.domain

import kotlinx.coroutines.delay

/**
 * Sealed class representing errors that can be retried.
 */
sealed class RetryableError {
    data class ConnectionTimeout(val message: String = "Connection timeout") : RetryableError()
    data class TemporaryDisconnect(val message: String = "Temporary disconnect") : RetryableError()
    data class ReadTimeout(val message: String = "Read timeout") : RetryableError()
    data class WriteTimeout(val message: String = "Write timeout") : RetryableError()
}

/**
 * Sealed class representing permanent errors that should not be retried.
 */
sealed class PermanentError {
    data class PermissionDenied(val message: String = "Bluetooth permissions denied") : PermanentError()
    data class InvalidUUID(val uuid: String) : PermanentError()
    data class DeviceNotSupported(val message: String = "Device not supported") : PermanentError()
    data class CharacteristicNotFound(val uuid: String) : PermanentError()
}

/**
 * Configuration for retry logic.
 *
 * @param initialDelayMs Initial delay in milliseconds before first retry
 * @param maxDelayMs Maximum delay in milliseconds between retries
 * @param backoffMultiplier Multiplier for exponential backoff (e.g., 2.0 for doubling)
 * @param maxAttempts Maximum number of retry attempts (excluding initial attempt)
 */
data class RetryConfig(
    val initialDelayMs: Long = 100L,
    val maxDelayMs: Long = 5000L,
    val backoffMultiplier: Double = 2.0,
    val maxAttempts: Int = 3
)

/**
 * Result of a retry attempt.
 */
sealed class RetryResult<T> {
    data class Success<T>(val value: T) : RetryResult<T>()
    data class Failure<T>(val error: Exception, val attempts: Int) : RetryResult<T>()
}

/**
 * Manager for handling retry logic with exponential backoff.
 * Implements standard retry strategy: exponential backoff with max delay and attempt caps.
 *
 * Usage:
 * ```kotlin
 * val result = RetryManager.executeWithRetry(RetryConfig()) {
 *     performBleOperation()
 * }
 * ```
 */
object RetryManager {
    /**
     * Execute an operation with automatic retry logic.
     *
     * @param config Retry configuration (defaults to standard BLE settings)
     * @param operation The operation to execute
     * @return RetryResult.Success if operation succeeds, RetryResult.Failure if all retries fail
     */
    suspend inline fun <T> executeWithRetry(
        config: RetryConfig = RetryConfig(),
        crossinline operation: suspend () -> T
    ): RetryResult<T> {
        var lastException: Exception? = null
        var currentDelayMs = config.initialDelayMs
        
        // Attempt initial operation
        try {
            return RetryResult.Success(operation())
        } catch (e: Exception) {
            lastException = e
        }
        
        // Retry loop
        for (attempt in 1..config.maxAttempts) {
            delay(currentDelayMs)
            
            try {
                return RetryResult.Success(operation())
            } catch (e: Exception) {
                lastException = e
                // Calculate next delay with exponential backoff
                currentDelayMs = (currentDelayMs * config.backoffMultiplier).toLong()
                    .coerceAtMost(config.maxDelayMs)
            }
        }
        
        return RetryResult.Failure(
            lastException ?: Exception("Unknown error after $config.maxAttempts retries"),
            config.maxAttempts + 1 // Total attempts including initial
        )
    }
    
    /**
     * Determine if an error is retryable.
     *
     * @param error The error/exception to check
     * @return True if the error is a transient error that can be retried
     */
    fun isRetryable(error: Throwable): Boolean {
        return when {
            error is RetryableError -> true
            error.message?.contains("timeout", ignoreCase = true) == true -> true
            error.message?.contains("disconnected", ignoreCase = true) == true -> true
            error.message?.contains("GATT_ERROR", ignoreCase = true) == true -> true
            error.cause != null -> isRetryable(error.cause!!)
            else -> false
        }
    }
    
    /**
     * Determine if an error is permanent and should not be retried.
     *
     * @param error The error/exception to check
     * @return True if the error is permanent
     */
    fun isPermanent(error: Throwable): Boolean {
        return when {
            error is PermanentError -> true
            error.message?.contains("permission", ignoreCase = true) == true -> true
            error.message?.contains("permission denied", ignoreCase = true) == true -> true
            error.message?.contains("not found", ignoreCase = true) == true -> true
            error.message?.contains("unsupported", ignoreCase = true) == true -> true
            else -> false
        }
    }
    
    /**
     * Calculate the delay before the next retry attempt using exponential backoff.
     *
     * @param attemptNumber The attempt number (1-based)
     * @param config The retry configuration
     * @return The delay in milliseconds
     */
    fun calculateBackoffDelay(
        attemptNumber: Int,
        config: RetryConfig = RetryConfig()
    ): Long {
        val delayMs = (config.initialDelayMs * Math.pow(
            config.backoffMultiplier,
            (attemptNumber - 1).toDouble()
        )).toLong()
        return delayMs.coerceAtMost(config.maxDelayMs)
    }
    
    /**
     * Get a human-readable description of the backoff strategy.
     *
     * @param config The retry configuration
     * @return A string describing the retry strategy
     */
    fun describeStrategy(config: RetryConfig = RetryConfig()): String {
        return "Exponential backoff: ${config.initialDelayMs}ms initial, " +
                "up to ${config.maxDelayMs}ms max, " +
                "multiplier ${config.backoffMultiplier}x, " +
                "max ${config.maxAttempts} retries"
    }
}

/**
 * Extension function for retrying suspendable operations.
 *
 * Usage:
 * ```kotlin
 * val result = { performBleOperation() }.retryWithExponentialBackoff()
 * ```
 */
suspend inline fun <T> (suspend () -> T).retryWithExponentialBackoff(
    config: RetryConfig = RetryConfig()
): RetryResult<T> = RetryManager.executeWithRetry(config, this)
