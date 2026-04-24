package club.knifelf.bluetooth.debuger.util

import club.knifelf.bluetooth.debuger.ui.components.ErrorType
import org.junit.Test
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull

class ErrorMessageGeneratorTest {

    @Test
    fun connectionError_creates_correct_error_with_device_name() {
        val error = ErrorMessageGenerator.connectionError("MyDevice")
        
        assertEquals(ErrorType.ConnectionFailed, error.type)
        assertTrue(error.message.contains("MyDevice"))
        assertNotNull(error.recoveryAction)
        assertTrue(error.retryable)
    }

    @Test
    fun connectionError_uses_unknown_when_device_name_null() {
        val error = ErrorMessageGenerator.connectionError(null)
        
        assertEquals(ErrorType.ConnectionFailed, error.type)
        assertTrue(error.message.contains("Unknown Device"))
    }

    @Test
    fun connectionError_includes_reason_when_provided() {
        val error = ErrorMessageGenerator.connectionError("Device", "Timeout")
        
        assertTrue(error.message.contains("Timeout"))
    }

    @Test
    fun readError_creates_correct_error() {
        val uuid = "00001234-0000-1000-8000-00805f9b34fb"
        val error = ErrorMessageGenerator.readError(uuid)
        
        assertEquals(ErrorType.ReadFailed, error.type)
        assertTrue(error.message.contains(uuid))
        assertTrue(error.retryable)
    }

    @Test
    fun writeError_creates_correct_error() {
        val uuid = "00001234-0000-1000-8000-00805f9b34fb"
        val error = ErrorMessageGenerator.writeError(uuid)
        
        assertEquals(ErrorType.WriteFailed, error.type)
        assertTrue(error.message.contains(uuid))
        assertTrue(error.retryable)
    }

    @Test
    fun discoveryError_creates_correct_error() {
        val error = ErrorMessageGenerator.discoveryError()
        
        assertEquals(ErrorType.DiscoveryFailed, error.type)
        assertTrue(error.message.contains("GATT services"))
        assertTrue(error.retryable)
    }

    @Test
    fun permissionError_creates_non_retryable_error() {
        val error = ErrorMessageGenerator.permissionError("Bluetooth")
        
        assertEquals(ErrorType.PermissionDenied, error.type)
        assertFalse(error.retryable)
        assertTrue(error.message.contains("Bluetooth"))
    }

    @Test
    fun timeoutError_creates_correct_error() {
        val error = ErrorMessageGenerator.timeoutError("Read")
        
        assertEquals(ErrorType.TimeoutError, error.type)
        assertTrue(error.message.contains("Read"))
        assertTrue(error.retryable)
    }

    @Test
    fun scanPermissionError_creates_correct_error() {
        val error = ErrorMessageGenerator.scanPermissionError()
        
        assertEquals(ErrorType.PermissionDenied, error.type)
        assertTrue(error.message.contains("Location"))
        assertFalse(error.retryable)
    }

    @Test
    fun fromException_generates_error_from_exception() {
        val exception = Exception("Test error message")
        val error = ErrorMessageGenerator.fromException(exception)
        
        assertTrue(error.message.contains("Test error message"))
        assertNotNull(error.technicalDetails)
        assertTrue(error.technicalDetails?.contains("Exception") == true)
    }

    @Test
    fun fromException_recognizes_timeout_error() {
        val exception = Exception("Connection timeout")
        val error = ErrorMessageGenerator.fromException(exception)
        
        assertTrue(error.retryable)
        assertNotNull(error.recoveryAction)
    }

    @Test
    fun fromException_recognizes_permission_error() {
        val exception = Exception("Permission denied")
        val error = ErrorMessageGenerator.fromException(exception)
        
        assertFalse(error.retryable)
    }

    @Test
    fun fromException_includes_stack_trace() {
        val exception = Exception("Test error")
        val error = ErrorMessageGenerator.fromException(exception, ErrorType.UnknownError)
        
        assertNotNull(error.technicalDetails)
        assertTrue(error.technicalDetails?.contains("Stack trace") == true)
    }

    @Test
    fun recoveryAction_includes_practical_suggestions() {
        val error = ErrorMessageGenerator.connectionError("Device")
        
        assertTrue(error.recoveryAction?.contains("powered on") == true)
        assertTrue(error.recoveryAction?.contains("closer") == true)
        assertTrue(error.recoveryAction?.contains("Bluetooth") == true)
    }

    @Test
    fun writeError_recovery_action_mentions_write_properties() {
        val error = ErrorMessageGenerator.writeError("uuid")
        
        assertTrue(error.recoveryAction?.contains("write operations") == true)
    }

    @Test
    fun readError_recovery_action_mentions_read_properties() {
        val error = ErrorMessageGenerator.readError("uuid")
        
        assertTrue(error.recoveryAction?.contains("read operations") == true)
    }

    @Test
    fun errorCodes_can_be_provided() {
        val error = ErrorMessageGenerator.readError("uuid")
        // The generator doesn't set error codes by default, but structure supports it
        // This test verifies the data class accepts error codes
        val errorWithCode = error.copy(errorCode = 0x05)
        assertEquals(0x05, errorWithCode.errorCode)
    }

    @Test
    fun fromException_with_nested_cause_includes_cause_info() {
        val cause = Exception("Underlying cause")
        val exception = Exception("Outer error", cause)
        val error = ErrorMessageGenerator.fromException(exception)
        
        assertNotNull(error.technicalDetails)
        assertTrue(error.technicalDetails?.contains("Cause") == true)
    }
}
