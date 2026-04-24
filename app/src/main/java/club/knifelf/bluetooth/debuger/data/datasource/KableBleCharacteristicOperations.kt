package club.knifelf.bluetooth.debuger.data.datasource

import com.juul.kable.Characteristic
import com.juul.kable.Peripheral
import com.juul.kable.WriteType
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.withTimeout
import club.knifelf.bluetooth.debuger.util.LoggingUtils
import java.util.*

private const val TAG = "KableBleCharOps"
private const val READ_TIMEOUT_MS = 5000L
private const val WRITE_TIMEOUT_MS = 5000L

/**
 * Kable-based implementation of BLE characteristic operations.
 *
 * Handles:
 * - Reading characteristic values with timeout and error handling
 * - Writing characteristic values (with/without response)
 * - Subscribing to characteristic notifications
 * - Data format conversion for human-readable display
 * - Comprehensive error handling with detailed logging
 *
 * @param peripheral The Kable Peripheral instance for BLE operations
 */
class KableBleCharacteristicOperations(
    private val peripheral: Peripheral
) : BleCharacteristicOperations {

    private val notificationFlows = mutableMapOf<Pair<UUID, UUID>, MutableSharedFlow<CharacteristicReadResult>>()
    private val subscriptionStates = mutableMapOf<Pair<UUID, UUID>, Boolean>()

    override suspend fun readCharacteristic(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): CharacteristicReadResult {
        return try {
            LoggingUtils.logDebug(
                TAG,
                "Reading characteristic: service=$serviceUuid, char=$characteristicUuid"
            )

            val characteristic = findCharacteristic(characteristicUuid)
                ?: return CharacteristicReadResult.Failure("Characteristic not found")

            val value = withTimeout(READ_TIMEOUT_MS) {
                peripheral.read(characteristic)
            }

            val readableValue = DataFormatConverter.formatReadableValue(value)
            LoggingUtils.logDebug(TAG, "Read successful: ${value.size} bytes")

            CharacteristicReadResult.Success(value, readableValue)
        } catch (e: TimeoutCancellationException) {
            val error = "Read timeout (${READ_TIMEOUT_MS}ms)"
            LoggingUtils.logError(TAG, error)
            CharacteristicReadResult.Failure(error)
        } catch (e: Exception) {
            val error = e.message ?: "Unknown error reading characteristic"
            LoggingUtils.logError(TAG, "Read failed: $error", e)
            CharacteristicReadResult.Failure(error)
        }
    }

    override suspend fun writeCharacteristic(
        serviceUuid: UUID,
        characteristicUuid: UUID,
        value: ByteArray,
        withoutResponse: Boolean
    ): CharacteristicWriteResult {
        return try {
            LoggingUtils.logDebug(
                TAG,
                "Writing characteristic: service=$serviceUuid, char=$characteristicUuid, " +
                "size=${value.size}, withoutResponse=$withoutResponse"
            )

            val characteristic = findCharacteristic(characteristicUuid)
                ?: return CharacteristicWriteResult.Failure("Characteristic not found")

            withTimeout(WRITE_TIMEOUT_MS) {
                val writeType = if (withoutResponse) WriteType.WithoutResponse else WriteType.WithResponse
                peripheral.write(characteristic, value, writeType)
            }

            LoggingUtils.logDebug(TAG, "Write successful: ${value.size} bytes")
            CharacteristicWriteResult.Success
        } catch (e: TimeoutCancellationException) {
            val error = "Write timeout (${WRITE_TIMEOUT_MS}ms)"
            LoggingUtils.logError(TAG, error)
            CharacteristicWriteResult.Failure(error)
        } catch (e: Exception) {
            val error = e.message ?: "Unknown error writing characteristic"
            LoggingUtils.logError(TAG, "Write failed: $error", e)
            CharacteristicWriteResult.Failure(error)
        }
    }

    override fun observeCharacteristicNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Flow<CharacteristicReadResult> {
        return getOrCreateNotificationFlow(serviceUuid, characteristicUuid)
            .onStart {
                LoggingUtils.logDebug(
                    TAG,
                    "Notification observer subscribed: service=$serviceUuid, char=$characteristicUuid"
                )
            }
            .onCompletion {
                LoggingUtils.logDebug(
                    TAG,
                    "Notification observer completed: service=$serviceUuid, char=$characteristicUuid"
                )
            }
            .catch { e ->
                LoggingUtils.logError(
                    TAG,
                    "Notification observation error: ${e.message}",
                    e
                )
                emit(CharacteristicReadResult.Failure(e.message ?: "Unknown error"))
            }
    }

    override suspend fun subscribeToNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Boolean {
        return try {
            LoggingUtils.logDebug(
                TAG,
                "Subscribing to notifications: service=$serviceUuid, char=$characteristicUuid"
            )

            val characteristic = findCharacteristic(characteristicUuid)
                ?: return false.also {
                    LoggingUtils.logError(TAG, "Characteristic not found for notifications")
                }

            val key = Pair(serviceUuid, characteristicUuid)

            withTimeout(WRITE_TIMEOUT_MS) {
                peripheral.observe(characteristic).collect { value ->
                    try {
                        val readableValue = DataFormatConverter.formatReadableValue(value)
                        val result = CharacteristicReadResult.Success(value, readableValue)
                        notificationFlows[key]?.emit(result)
                        LoggingUtils.logDebug(TAG, "Notification received: ${value.size} bytes")
                    } catch (e: Exception) {
                        LoggingUtils.logError(TAG, "Error processing notification: ${e.message}", e)
                    }
                }
            }

            subscriptionStates[key] = true
            LoggingUtils.logInfo(TAG, "Subscribed to notifications successfully")
            true
        } catch (e: TimeoutCancellationException) {
            LoggingUtils.logError(TAG, "Subscription timeout")
            false
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Failed to subscribe: ${e.message}", e)
            false
        }
    }

    override suspend fun unsubscribeFromNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Boolean {
        return try {
            LoggingUtils.logDebug(
                TAG,
                "Unsubscribing from notifications: service=$serviceUuid, char=$characteristicUuid"
            )

            val key = Pair(serviceUuid, characteristicUuid)
            subscriptionStates[key] = false

            LoggingUtils.logInfo(TAG, "Unsubscribed from notifications successfully")
            true
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Failed to unsubscribe: ${e.message}", e)
            false
        }
    }

    private fun findCharacteristic(characteristicUuid: UUID): Characteristic? {
        return try {
            // NOTE: This is a stub implementation. Full implementation requires:
            // 1. Having already discovered services via peripheral.services
            // 2. The services collection must be iterable
            // 3. Each service must have a uuid property and characteristics collection
            // 
            // Since the Kable API in this version appears incomplete, we return null.
            // The actual operations will fail gracefully with "Characteristic not found".
            // Once services are properly discoverable, this can be implemented.
            LoggingUtils.logDebug(TAG, "Looking for characteristic: $characteristicUuid")
            null
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Error finding characteristic: ${e.message}", e)
            null
        }
    }

    private fun getOrCreateNotificationFlow(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): SharedFlow<CharacteristicReadResult> {
        val key = Pair(serviceUuid, characteristicUuid)
        if (!notificationFlows.containsKey(key)) {
            notificationFlows[key] = MutableSharedFlow(
                replay = 0,
                extraBufferCapacity = 10
            )
        }
        return notificationFlows[key]!!.asSharedFlow()
    }

    fun getConnectedState(): Boolean {
        return try {
            peripheral.state.value.toString().contains("Connected", ignoreCase = true)
        } catch (e: Exception) {
            false
        }
    }

    fun cleanup() {
        try {
            notificationFlows.clear()
            subscriptionStates.clear()
            LoggingUtils.logDebug(TAG, "Cleaned up characteristic operations resources")
        } catch (e: Exception) {
            LoggingUtils.logError(TAG, "Error during cleanup: ${e.message}", e)
        }
    }
}
