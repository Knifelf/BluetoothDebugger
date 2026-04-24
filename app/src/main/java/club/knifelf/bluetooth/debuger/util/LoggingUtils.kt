package club.knifelf.bluetooth.debuger.util

import android.util.Log

/**
 * Utility object for logging operations across the application.
 */
object LoggingUtils {
    
    private const val APP_TAG = "BLE_Debugger"
    
    fun logVerbose(tag: String, message: String) {
        Log.v(APP_TAG, "[$tag] $message")
    }
    
    fun logDebug(tag: String, message: String) {
        Log.d(APP_TAG, "[$tag] $message")
    }
    
    fun logInfo(tag: String, message: String) {
        Log.i(APP_TAG, "[$tag] $message")
    }
    
    fun logWarning(tag: String, message: String) {
        Log.w(APP_TAG, "[$tag] $message")
    }
    
    fun logError(tag: String, message: String, throwable: Throwable? = null) {
        if (throwable != null) {
            Log.e(APP_TAG, "[$tag] $message", throwable)
        } else {
            Log.e(APP_TAG, "[$tag] $message")
        }
    }
    
    fun logAssert(tag: String, message: String) {
        Log.wtf(APP_TAG, "[$tag] $message")
    }
}
