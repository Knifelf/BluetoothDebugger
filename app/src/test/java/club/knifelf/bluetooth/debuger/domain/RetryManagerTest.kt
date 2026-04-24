package club.knifelf.bluetooth.debuger.domain

import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue

class RetryManagerTest {

    @Test
    fun calculateBackoffDelay_follows_exponential_backoff() {
        val config = RetryConfig(
            initialDelayMs = 100L,
            maxDelayMs = 5000L,
            backoffMultiplier = 2.0
        )
        
        val delay1 = RetryManager.calculateBackoffDelay(1, config)
        val delay2 = RetryManager.calculateBackoffDelay(2, config)
        val delay3 = RetryManager.calculateBackoffDelay(3, config)
        
        assertEquals(100L, delay1)
        assertEquals(200L, delay2)
        assertEquals(400L, delay3)
    }

    @Test
    fun calculateBackoffDelay_respects_max_delay() {
        val config = RetryConfig(
            initialDelayMs = 100L,
            maxDelayMs = 500L,
            backoffMultiplier = 2.0
        )
        
        val delay10 = RetryManager.calculateBackoffDelay(10, config)
        
        // Even with exponential growth, should not exceed maxDelayMs
        assertTrue(delay10 <= 500L)
    }

    @Test
    fun isRetryable_recognizes_timeout_errors() {
        val timeoutException = Exception("Connection timeout")
        assertTrue(RetryManager.isRetryable(timeoutException))
    }

    @Test
    fun isRetryable_recognizes_disconnect_errors() {
        val disconnectException = Exception("Device disconnected")
        assertTrue(RetryManager.isRetryable(disconnectException))
    }

    @Test
    fun isRetryable_recognizes_gatt_errors() {
        val gattException = Exception("GATT_ERROR 0x05")
        assertTrue(RetryManager.isRetryable(gattException))
    }

    @Test
    fun isPermanent_recognizes_permission_errors() {
        val permissionException = Exception("Permission denied")
        assertTrue(RetryManager.isPermanent(permissionException))
    }

    @Test
    fun isPermanent_recognizes_not_found_errors() {
        val notFoundException = Exception("Characteristic not found")
        assertTrue(RetryManager.isPermanent(notFoundException))
    }

    @Test
    fun describeStrategy_returns_readable_description() {
        val config = RetryConfig()
        val description = RetryManager.describeStrategy(config)
        
        assertTrue(description.contains("Exponential backoff"))
        assertTrue(description.contains("100ms"))
        assertTrue(description.contains("5000ms"))
    }

    @Test
    fun retryConfig_default_values_are_correct() {
        val config = RetryConfig()
        
        assertEquals(100L, config.initialDelayMs)
        assertEquals(5000L, config.maxDelayMs)
        assertEquals(2.0, config.backoffMultiplier, 0.01)
        assertEquals(3, config.maxAttempts)
    }

    @Test
    fun retryConfig_custom_values() {
        val config = RetryConfig(
            initialDelayMs = 50L,
            maxDelayMs = 2000L,
            backoffMultiplier = 1.5,
            maxAttempts = 5
        )
        
        assertEquals(50L, config.initialDelayMs)
        assertEquals(2000L, config.maxDelayMs)
        assertEquals(1.5, config.backoffMultiplier, 0.01)
        assertEquals(5, config.maxAttempts)
    }

    @Test
    fun calculateBackoffDelay_uses_custom_multiplier() {
        val config = RetryConfig(
            initialDelayMs = 100L,
            maxDelayMs = 5000L,
            backoffMultiplier = 3.0
        )
        
        val delay1 = RetryManager.calculateBackoffDelay(1, config)
        val delay2 = RetryManager.calculateBackoffDelay(2, config)
        val delay3 = RetryManager.calculateBackoffDelay(3, config)
        
        assertEquals(100L, delay1)
        assertEquals(300L, delay2)
        assertEquals(900L, delay3)
    }

    @Test
    fun isRetryable_with_null_message() {
        val exception = Exception("") // Empty message instead of null
        // Should not crash, returns false
        assertTrue(!RetryManager.isRetryable(exception))
    }

    @Test
    fun isPermanent_with_null_message() {
        val exception = Exception("") // Empty message instead of null
        // Should not crash, returns false
        assertTrue(!RetryManager.isPermanent(exception))
    }
}
