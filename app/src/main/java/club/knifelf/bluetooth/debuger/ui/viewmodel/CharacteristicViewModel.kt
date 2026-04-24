package club.knifelf.bluetooth.debuger.ui.viewmodel

import androidx.lifecycle.viewModelScope
import club.knifelf.bluetooth.debuger.ui.mvi.CharacteristicState
import club.knifelf.bluetooth.debuger.ui.mvi.DataFormat
import club.knifelf.bluetooth.debuger.ui.mvi.Effect
import club.knifelf.bluetooth.debuger.ui.mvi.Intent
import club.knifelf.bluetooth.debuger.ui.mvi.MviViewModel
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * ViewModel for managing characteristic read/write state and operations.
 * Handles reading values, writing data, subscribing to notifications,
 * and managing data format conversions.
 */
class CharacteristicViewModel : MviViewModel<CharacteristicState, Effect>() {

    override fun initialState(): CharacteristicState {
        return CharacteristicState()
    }

    override suspend fun handleIntent(intent: Intent) {
        when (intent) {
            is Intent.ReadCharacteristic -> readCharacteristic(intent.uuid)
            is Intent.WriteCharacteristic -> writeCharacteristic(intent.uuid, intent.value)
            is Intent.SubscribeToNotifications -> subscribeToNotifications(intent.serviceUuid, intent.charUuid)
            Intent.UnsubscribeFromNotifications -> unsubscribeFromNotifications()
            is Intent.SetNotificationFormat -> updateFormat(intent.format)
            is Intent.SetError -> setError(intent.error, intent.retryable)
            Intent.ClearError -> clearError()
            else -> {}
        }
    }

    private fun setError(error: String, retryable: Boolean) {
        updateState {
            it.copy(
                error = error,
                isRetryable = retryable
            )
        }
    }

    private fun clearError() {
        updateState {
            it.copy(
                error = null,
                errorType = null,
                isRetryable = false
            )
        }
    }

    private fun readCharacteristic(uuid: String) {
        viewModelScope.launch {
            updateState { it.copy(isReading = true, error = null, errorType = null) }
            
            try {
                val mockValue = "00 01 02 03 04"
                val timestamp = System.currentTimeMillis()
                
                updateState {
                    it.copy(
                        lastValue = mockValue,
                        lastReadTime = timestamp,
                        isReading = false
                    )
                }
            } catch (e: Exception) {
                updateState {
                    it.copy(
                        isReading = false,
                        error = "Failed to read characteristic: ${e.message}",
                        errorType = "ReadFailed",
                        isRetryable = true
                    )
                }
            }
        }
    }

    private fun writeCharacteristic(uuid: String, value: ByteArray) {
        viewModelScope.launch {
            updateState { it.copy(isWriting = true, error = null, errorType = null) }
            
            try {
                val mockValue = value.joinToString(" ") { "%02x".format(it) }
                
                updateState {
                    it.copy(
                        lastValue = mockValue,
                        isWriting = false
                    )
                }
            } catch (e: Exception) {
                updateState {
                    it.copy(
                        isWriting = false,
                        error = "Failed to write characteristic: ${e.message}",
                        errorType = "WriteFailed",
                        isRetryable = true
                    )
                }
            }
        }
    }

    private fun subscribeToNotifications(serviceUuid: UUID, charUuid: UUID) {
        updateState {
            it.copy(
                isSubscribed = true,
                characteristicUuid = charUuid,
                serviceUuid = serviceUuid,
                error = null,
                errorType = null
            )
        }
    }

    private fun unsubscribeFromNotifications() {
        updateState {
            it.copy(
                isSubscribed = false,
                notifications = emptyList()
            )
        }
    }

    private fun updateFormat(format: DataFormat) {
        updateState { it.copy(selectedFormat = format) }
    }
}
