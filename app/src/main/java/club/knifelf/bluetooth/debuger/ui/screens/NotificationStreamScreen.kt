package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewModelScope
import club.knifelf.bluetooth.debuger.domain.usecase.NotificationStreamUseCase
import club.knifelf.bluetooth.debuger.ui.mvi.*
import club.knifelf.bluetooth.debuger.ui.theme.*
import club.knifelf.bluetooth.debuger.ui.viewmodel.NotificationViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * Screen for displaying real-time BLE characteristic notification stream.
 * Shows live updates with configurable formatting and controls.
 */
@Composable
fun NotificationStreamScreen(
    viewModel: NotificationViewModel? = null,
    notificationStreamUseCase: NotificationStreamUseCase? = null,
    serviceUuid: UUID? = null,
    characteristicUuid: UUID? = null,
    characteristicName: String = "",
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val vm = viewModel ?: (notificationStreamUseCase?.let { NotificationViewModel(it) }
        ?: return)
    val state by vm.state.collectAsState()
    val showErrorDialog = remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(serviceUuid, characteristicUuid) {
        if (serviceUuid != null && characteristicUuid != null) {
            vm.processIntent(
                Intent.SubscribeToNotifications(serviceUuid, characteristicUuid)
            )
        }
    }

    LaunchedEffect(state.error) {
        if (state.error != null) {
            showErrorDialog.value = true
        }
    }

    // Show error dialog
    if (showErrorDialog.value && state.error != null) {
        val bleError = club.knifelf.bluetooth.debuger.ui.components.BleError(
            type = club.knifelf.bluetooth.debuger.ui.components.ErrorType.UnknownError,
            message = state.error!!,
            recoveryAction = "Check device connection and notification configuration. Try subscribing again.",
            retryable = state.isRetryable
        )
        
        club.knifelf.bluetooth.debuger.ui.components.ErrorDialog(
            error = bleError,
            onDismiss = {
                showErrorDialog.value = false
                scope.launch {
                    vm.processIntent(Intent.ClearError)
                }
            },
            onRetry = if (state.isRetryable && serviceUuid != null && characteristicUuid != null) {
                {
                    scope.launch {
                        vm.processIntent(Intent.SubscribeToNotifications(serviceUuid, characteristicUuid))
                    }
                }
            } else {
                null
            }
        )
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BleColors.BgPrimary)
    ) {
        NotificationStreamHeader(
            characteristicName = characteristicName,
            isSubscribed = state.isSubscribed,
            isPaused = state.isPaused,
            notificationCount = state.notifications.size,
            onPause = {
                vm.viewModelScope.launch {
                    vm.processIntent(Intent.PauseNotificationStream)
                }
            },
            onResume = {
                vm.viewModelScope.launch {
                    vm.processIntent(Intent.ResumeNotificationStream)
                }
            },
            onClear = {
                vm.viewModelScope.launch {
                    vm.processIntent(Intent.ClearNotificationsStream)
                }
            },
            onExport = {
                vm.viewModelScope.launch {
                    vm.processIntent(Intent.ExportNotificationData)
                }
            }
        )

        NotificationList(
            notifications = state.notifications,
            format = state.formatMode,
            modifier = Modifier.weight(1f)
        )

        NotificationFormatSelector(
            selectedFormat = state.formatMode,
            onFormatSelected = { format ->
                vm.viewModelScope.launch {
                    vm.processIntent(Intent.SetNotificationFormat(format))
                }
            }
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            vm.viewModelScope.launch {
                vm.processIntent(Intent.UnsubscribeFromNotifications)
            }
        }
    }
}

@Composable
private fun NotificationStreamHeader(
    characteristicName: String,
    isSubscribed: Boolean,
    isPaused: Boolean,
    notificationCount: Int,
    onPause: () -> Unit,
    onResume: () -> Unit,
    onClear: () -> Unit,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(BleColors.BgSecondary)
            .padding(BleDimensions.Spacing.LG)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = characteristicName.ifEmpty { "Notification Stream" },
                    style = BleTypography.titleMedium,
                    color = BleColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Notifications: $notificationCount",
                    style = BleTypography.bodySmall,
                    color = BleColors.TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .size(12.dp)
                    .background(
                        color = if (isSubscribed) BleColors.Success else BleColors.Error,
                        shape = CircleShape
                    )
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BleDimensions.Spacing.MD),
            horizontalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.MD)
        ) {
            Button(
                onClick = if (isPaused) onResume else onPause,
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isPaused) BleColors.Success else BleColors.Warning
                )
            ) {
                Text(if (isPaused) "Resume" else "Pause")
            }
            OutlinedButton(
                onClick = onClear,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Clear,
                    contentDescription = "Clear",
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Clear")
            }
            OutlinedButton(
                onClick = onExport,
                modifier = Modifier.weight(1f)
            ) {
                Text("Export")
            }
        }
    }
}

@Composable
private fun ErrorBanner(message: String, modifier: Modifier = Modifier) {
    club.knifelf.bluetooth.debuger.ui.components.ErrorBanner(
        error = club.knifelf.bluetooth.debuger.ui.components.BleError(
            type = club.knifelf.bluetooth.debuger.ui.components.ErrorType.UnknownError,
            message = message,
            retryable = false
        ),
        onDismiss = {},
        modifier = modifier
    )
}

@Composable
private fun NotificationList(
    notifications: List<NotificationEntry>,
    format: DataFormat,
    modifier: Modifier = Modifier
) {
    if (notifications.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(BleDimensions.Spacing.LG),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "No notifications yet",
                style = BleTypography.bodyMedium,
                color = BleColors.TextTertiary
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .padding(BleDimensions.Spacing.MD),
            reverseLayout = true,
            verticalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.SM)
        ) {
            items(
                items = notifications,
                key = { it.id }
            ) { notification ->
                NotificationItemCard(
                    notification = notification,
                    format = format
                )
            }
        }
    }
}

@Composable
private fun NotificationItemCard(
    notification: NotificationEntry,
    format: DataFormat,
    modifier: Modifier = Modifier
) {
    val dateTimeFormatter = remember {
        SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault())
    }

    val displayValue = remember(notification.value, format) {
        when (format) {
            DataFormat.HEX -> notification.value
            DataFormat.ASCII -> {
                notification.rawBytes.map { byte ->
                    val char = byte.toInt().toChar()
                    if (char.code in 32..126) char else '.'
                }.joinToString("")
            }
            DataFormat.DECIMAL -> {
                notification.rawBytes.joinToString(", ") { byte ->
                    (byte.toInt() and 0xFF).toString()
                }
            }
            DataFormat.BINARY -> {
                notification.rawBytes.joinToString(" ") { byte ->
                    (byte.toInt() and 0xFF).toString(2).padStart(8, '0')
                }
            }
        }
    }

    Card(
        modifier = modifier
            .fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = BleColors.BgSecondary
        ),
        shape = BleShapes.CardDefault
    ) {
        Column(
            modifier = Modifier.padding(BleDimensions.Spacing.MD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = dateTimeFormatter.format(Date(notification.timestamp)),
                    style = BleTypography.labelSmall,
                    color = BleColors.TextTertiary
                )
                Text(
                    text = "${notification.size} bytes",
                    style = BleTypography.labelSmall,
                    color = BleColors.TextTertiary
                )
            }

            Text(
                text = displayValue,
                style = BleTypography.bodyMonospace,
                color = BleColors.Primary,
                modifier = Modifier
                    .padding(top = BleDimensions.Spacing.SM)
                    .fillMaxWidth(),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun NotificationFormatSelector(
    selectedFormat: DataFormat,
    onFormatSelected: (DataFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(BleColors.BgSecondary)
            .padding(BleDimensions.Spacing.MD),
        horizontalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.SM)
    ) {
        DataFormat.entries.forEach { format ->
            FilterChip(
                selected = selectedFormat == format,
                onClick = { onFormatSelected(format) },
                label = { Text(format.name, style = BleTypography.labelSmall) },
                modifier = Modifier
                    .weight(1f)
                    .height(32.dp)
            )
        }
    }
}
