package club.knifelf.bluetooth.debuger.util

/**
 * Logger interface for dependency injection.
 * Implementations can vary from simple Log to Firebase Crashlytics, etc.
 */
interface Logger {
    fun v(tag: String, message: String)
    fun d(tag: String, message: String)
    fun i(tag: String, message: String)
    fun w(tag: String, message: String)
    fun e(tag: String, message: String, throwable: Throwable? = null)
}

/**
 * Default implementation using Android's Log utility.
 */
class AndroidLogger : Logger {
    override fun v(tag: String, message: String) = LoggingUtils.logVerbose(tag, message)
    override fun d(tag: String, message: String) = LoggingUtils.logDebug(tag, message)
    override fun i(tag: String, message: String) = LoggingUtils.logInfo(tag, message)
    override fun w(tag: String, message: String) = LoggingUtils.logWarning(tag, message)
    override fun e(tag: String, message: String, throwable: Throwable?) = 
        LoggingUtils.logError(tag, message, throwable)
}

/**
 * No-op logger for testing or when logging is disabled.
 */
class NoOpLogger : Logger {
    override fun v(tag: String, message: String) {}
    override fun d(tag: String, message: String) {}
    override fun i(tag: String, message: String) {}
    override fun w(tag: String, message: String) {}
    override fun e(tag: String, message: String, throwable: Throwable?) {}
}
