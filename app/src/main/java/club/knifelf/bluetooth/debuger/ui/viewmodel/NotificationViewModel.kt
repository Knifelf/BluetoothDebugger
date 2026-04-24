package club.knifelf.bluetooth.debuger.ui.viewmodel

import androidx.lifecycle.viewModelScope
import club.knifelf.bluetooth.debuger.data.datasource.CharacteristicReadResult
import club.knifelf.bluetooth.debuger.domain.usecase.NotificationStreamUseCase
import club.knifelf.bluetooth.debuger.ui.mvi.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * ViewModel for managing the notification stream state and logic.
 * Handles subscription, buffering, and display of characteristic notifications.
 */
class NotificationViewModel(
    private val notificationStreamUseCase: NotificationStreamUseCase
) : MviViewModel<NotificationStreamState, Effect>() {

    private var subscriptionJob: Job? = null
    private val dateTimeFormatter = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())

    override fun initialState(): NotificationStreamState {
        return NotificationStreamState()
    }

    override suspend fun handleIntent(intent: Intent) {
        when (intent) {
            is Intent.SubscribeToNotifications -> subscribeToNotifications(intent.serviceUuid, intent.charUuid)
            Intent.UnsubscribeFromNotifications -> unsubscribeFromNotifications()
            Intent.PauseNotificationStream -> pauseStream()
            Intent.ResumeNotificationStream -> resumeStream()
            Intent.ClearNotificationsStream -> clearNotifications()
            is Intent.SetNotificationFormat -> updateFormat(intent.format)
            Intent.ExportNotificationData -> exportData()
            is Intent.SetError -> setError(intent.error, intent.retryable)
            Intent.ClearError -> clearError()
            else -> {}
        }
    }

    private fun setError(error: String, retryable: Boolean) {
        setState(
            currentState.copy(
                error = error,
                isRetryable = retryable
            )
        )
    }

    private fun clearError() {
        setState(
            currentState.copy(
                error = null,
                errorType = null,
                isRetryable = false
            )
        )
    }

    private fun subscribeToNotifications(serviceUuid: UUID, charUuid: UUID) {
        subscriptionJob?.cancel()
        subscriptionJob = viewModelScope.launch {
            setState(
                currentState.copy(
                    isSubscribed = true,
                    error = null,
                    errorType = null,
                    serviceUuid = serviceUuid,
                    characteristicUuid = charUuid
                )
            )

            try {
                notificationStreamUseCase(serviceUuid, charUuid).collect { result ->
                    if (!currentState.isPaused) {
                        when (result) {
                            is CharacteristicReadResult.Success -> {
                                val entry = NotificationEntry(
                                    value = result.readableValue,
                                    rawBytes = result.value,
                                    size = result.value.size
                                )
                                setState(
                                    currentState.copy(
                                        notifications = (listOf(entry) + currentState.notifications).take(100),
                                        notificationCount = currentState.notificationCount + 1
                                    )
                                )
                            }
                            is CharacteristicReadResult.Failure -> {
                                setState(
                                    currentState.copy(
                                        error = result.error,
                                        errorType = "NotificationStreamError",
                                        isRetryable = true
                                    )
                                )
                            }
                        }
                    }
                }
            } catch (e: Exception) {
                setState(
                    currentState.copy(
                        error = e.message ?: "Unknown error receiving notifications",
                        isSubscribed = false,
                        errorType = "NotificationStreamError",
                        isRetryable = true
                    )
                )
            }
        }
    }

    private fun unsubscribeFromNotifications() {
        subscriptionJob?.cancel()
        setState(
            currentState.copy(
                isSubscribed = false,
                notifications = emptyList(),
                notificationCount = 0
            )
        )
    }

    private fun pauseStream() {
        setState(currentState.copy(isPaused = true))
    }

    private fun resumeStream() {
        setState(currentState.copy(isPaused = false))
    }

    private fun clearNotifications() {
        setState(
            currentState.copy(
                notifications = emptyList(),
                notificationCount = 0
            )
        )
    }

    private fun updateFormat(format: DataFormat) {
        setState(currentState.copy(formatMode = format))
    }

    private suspend fun exportData() {
        val state = currentState
        val csv = buildString {
            appendLine("Timestamp,Value,Size (bytes)")
            state.notifications.reversed().forEach { entry ->
                val timestamp = dateTimeFormatter.format(Date(entry.timestamp))
                appendLine("$timestamp,${entry.value},${entry.size}")
            }
        }
        emitEffect(Effect.ShareData(csv))
    }

    override fun onCleared() {
        super.onCleared()
        subscriptionJob?.cancel()
    }
}

