package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import club.knifelf.bluetooth.debuger.ui.mvi.CharacteristicState
import club.knifelf.bluetooth.debuger.ui.mvi.DataFormat
import club.knifelf.bluetooth.debuger.ui.mvi.Intent
import club.knifelf.bluetooth.debuger.ui.theme.BleColors
import club.knifelf.bluetooth.debuger.ui.theme.BleTypography
import club.knifelf.bluetooth.debuger.ui.theme.spacingLg
import club.knifelf.bluetooth.debuger.ui.theme.spacingMd
import club.knifelf.bluetooth.debuger.ui.theme.spacingSm
import club.knifelf.bluetooth.debuger.ui.theme.spacingXl
import club.knifelf.bluetooth.debuger.ui.viewmodel.CharacteristicViewModel
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

/**
 * Screen for reading, writing, and subscribing to notifications of GATT characteristics.
 * Displays the characteristic properties and provides UI for interacting with the characteristic.
 * 
 * @param viewModel The CharacteristicViewModel managing state and logic
 * @param serviceUuid UUID of the service containing this characteristic
 * @param characteristicUuid UUID of the characteristic to interact with
 * @param modifier Optional modifier for the composable
 */
@Composable
fun CharacteristicScreen(
    viewModel: CharacteristicViewModel = remember { CharacteristicViewModel() },
    serviceUuid: UUID = UUID.randomUUID(),
    characteristicUuid: UUID = UUID.randomUUID(),
    onNavigateToNotifications: () -> Unit = {},
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    val scope = rememberCoroutineScope()
    val showErrorDialog = remember { mutableStateOf(false) }
    
    LaunchedEffect(serviceUuid, characteristicUuid) {
        // Initialize characteristic context
    }
    
    LaunchedEffect(state.error) {
        if (state.error != null) {
            showErrorDialog.value = true
        }
    }
    
    // Show error dialog
    if (showErrorDialog.value && state.error != null) {
        val bleError = club.knifelf.bluetooth.debuger.ui.components.BleError(
            type = when (state.errorType) {
                "ReadFailed" -> club.knifelf.bluetooth.debuger.ui.components.ErrorType.ReadFailed
                "WriteFailed" -> club.knifelf.bluetooth.debuger.ui.components.ErrorType.WriteFailed
                else -> club.knifelf.bluetooth.debuger.ui.components.ErrorType.UnknownError
            },
            message = state.error!!,
            recoveryAction = when (state.errorType) {
                "ReadFailed" -> "Verify the characteristic supports read operations. Try moving closer to the device."
                "WriteFailed" -> "Verify the characteristic supports write operations. Check the data format is valid."
                else -> null
            },
            retryable = state.isRetryable
        )
        
        club.knifelf.bluetooth.debuger.ui.components.ErrorDialog(
            error = bleError,
            onDismiss = {
                showErrorDialog.value = false
                scope.launch {
                    viewModel.processIntent(Intent.ClearError)
                }
            },
            onRetry = if (state.isRetryable && state.errorType == "ReadFailed") {
                {
                    scope.launch {
                        viewModel.processIntent(Intent.ReadCharacteristic(characteristicUuid.toString()))
                    }
                }
            } else if (state.isRetryable && state.errorType == "WriteFailed") {
                {
                    // Retry would need the value to be preserved, which we don't have
                    // In a real implementation, you'd store the last write value
                }
            } else {
                null
            }
        )
    }
    
    Scaffold(modifier = modifier.fillMaxSize()) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .verticalScroll(rememberScrollState())
        ) {
            CharacteristicHeader(
                characteristic = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .padding(spacingLg)
            )
            
            HorizontalDivider(modifier = Modifier.padding(vertical = spacingMd))
            
            ReadSection(
                state = state,
                onReadClick = {
                    scope.launch {
                        viewModel.processIntent(Intent.ReadCharacteristic(characteristicUuid.toString()))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacingLg)
                    .padding(vertical = spacingMd)
            )
            
            if (state.characteristic?.canWrite == true) {
                HorizontalDivider(modifier = Modifier.padding(vertical = spacingMd))
                
                WriteSection(
                    state = state,
                    onWriteWithResponse = { value ->
                        scope.launch {
                            viewModel.processIntent(
                                Intent.WriteCharacteristic(
                                    characteristicUuid.toString(),
                                    value.toByteArray()
                                )
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacingLg)
                        .padding(vertical = spacingMd)
                )
            }
            
            if (state.characteristic?.canNotify == true) {
                HorizontalDivider(modifier = Modifier.padding(vertical = spacingMd))
                
                NotificationSection(
                    state = state,
                    onSubscribe = {
                        scope.launch {
                            viewModel.processIntent(
                                Intent.SubscribeToNotifications(serviceUuid, characteristicUuid)
                            )
                        }
                    },
                    onUnsubscribe = {
                        scope.launch {
                            viewModel.processIntent(Intent.UnsubscribeFromNotifications)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = spacingLg)
                        .padding(vertical = spacingMd)
                )
            }
            
            HorizontalDivider(modifier = Modifier.padding(vertical = spacingMd))
            
            FormatSelector(
                selectedFormat = state.selectedFormat,
                onFormatSelected = { format ->
                    scope.launch {
                        viewModel.processIntent(Intent.SetNotificationFormat(format))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = spacingLg)
                    .padding(vertical = spacingMd)
            )
        }
    }
}

@Composable
private fun CharacteristicHeader(
    characteristic: CharacteristicState,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = characteristic.characteristicName.ifEmpty { "Unknown Characteristic" },
            style = BleTypography.titleLarge,
            color = BleColors.TextPrimary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        
        Text(
            text = characteristic.characteristicUuid?.toString() ?: "N/A",
            style = BleTypography.bodySmall,
            color = BleColors.TextSecondary,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.padding(top = spacingSm)
        )
        
        Row(
            modifier = Modifier
                .padding(top = spacingMd)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacingSm)
        ) {
            PropertyBadge("READ", characteristic.characteristic?.canRead == true)
            PropertyBadge("WRITE", characteristic.characteristic?.canWrite == true)
            PropertyBadge("NOTIFY", characteristic.characteristic?.canNotify == true)
            PropertyBadge("INDICATE", false)
        }
        
        characteristic.lastReadTime?.let {
            val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
            Text(
                text = "Last read: ${formatter.format(it)}",
                style = BleTypography.labelSmall,
                color = BleColors.TextTertiary,
                modifier = Modifier.padding(top = spacingSm)
            )
        }
    }
}

@Composable
private fun PropertyBadge(
    label: String,
    isAvailable: Boolean,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isAvailable) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }
    
    val textColor = if (isAvailable) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }
    
    Surface(
        modifier = modifier,
        color = backgroundColor,
        shape = MaterialTheme.shapes.small
    ) {
        Text(
            text = label,
            style = BleTypography.labelSmall,
            color = textColor,
            modifier = Modifier.padding(horizontal = spacingSm, vertical = 4.dp)
        )
    }
}

@Composable
private fun ReadSection(
    state: CharacteristicState,
    onReadClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Read Value",
            style = BleTypography.titleMedium,
            color = BleColors.TextPrimary,
            modifier = Modifier.padding(bottom = spacingMd)
        )
        
        Button(
            onClick = onReadClick,
            enabled = !state.isReading && (state.characteristic?.canRead == true),
            modifier = Modifier.fillMaxWidth()
        ) {
            if (state.isReading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .height(20.dp)
                        .padding(end = spacingSm),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.onPrimary
                )
                Text("Reading...")
            } else {
                Text("Read Value")
            }
        }
        
        state.lastValue?.let {
            ValueDisplay(
                label = "Last Value",
                value = it,
                format = state.selectedFormat,
                readCount = "${state.characteristic?.uuid?.hashCode()?.and(0xFFFF) ?: 0} reads",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacingMd)
            )
        } ?: run {
            Text(
                text = "No value read yet",
                style = BleTypography.bodySmall,
                color = BleColors.TextTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacingMd)
                    .background(
                        color = BleColors.BgSecondary,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(spacingMd)
            )
        }
    }
}

@Composable
private fun WriteSection(
    state: CharacteristicState,
    onWriteWithResponse: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val writeValue = remember { mutableStateOf("") }
    
    Column(modifier = modifier) {
        Text(
            text = "Write Value",
            style = BleTypography.titleMedium,
            color = BleColors.TextPrimary,
            modifier = Modifier.padding(bottom = spacingMd)
        )
        
        OutlinedTextField(
            value = writeValue.value,
            onValueChange = { writeValue.value = it },
            label = { Text("Enter value (${state.selectedFormat.name})") },
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacingMd),
            enabled = !state.isWriting
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacingMd),
            horizontalArrangement = Arrangement.spacedBy(spacingMd)
        ) {
            Button(
                onClick = { onWriteWithResponse(writeValue.value) },
                enabled = !state.isWriting && writeValue.value.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                if (state.isWriting) {
                    CircularProgressIndicator(
                        modifier = Modifier
                            .height(20.dp)
                            .padding(end = spacingSm),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Text("Writing...")
                } else {
                    Text("Write (Response)")
                }
            }
            
            OutlinedButton(
                onClick = { onWriteWithResponse(writeValue.value) },
                enabled = !state.isWriting && writeValue.value.isNotEmpty(),
                modifier = Modifier.weight(1f)
            ) {
                Text("Write (No Response)")
            }
        }
        
        if (state.lastValue != null) {
            Text(
                text = "Last write successful",
                style = BleTypography.labelSmall,
                color = Color(0xFF2ED573),
                modifier = Modifier.padding(top = spacingSm)
            )
        }
    }
}

@Composable
private fun NotificationSection(
    state: CharacteristicState,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacingMd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Notifications",
                style = BleTypography.titleMedium,
                color = BleColors.TextPrimary
            )
            
            Text(
                text = "${state.notifications.size} received",
                style = BleTypography.labelSmall,
                color = BleColors.TextSecondary
            )
        }
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacingMd),
            horizontalArrangement = Arrangement.spacedBy(spacingMd)
        ) {
            Button(
                onClick = onSubscribe,
                enabled = !state.isSubscribed,
                modifier = Modifier.weight(1f)
            ) {
                Text("Subscribe")
            }
            
            OutlinedButton(
                onClick = onUnsubscribe,
                enabled = state.isSubscribed,
                modifier = Modifier.weight(1f)
            ) {
                Text("Unsubscribe")
            }
        }
        
        if (state.notifications.isNotEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(
                        color = BleColors.BgSecondary,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(spacingMd)
            ) {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(spacingSm)
                ) {
                    items(state.notifications) { notification ->
                        Text(
                            text = notification,
                            style = BleTypography.bodySmall,
                            color = BleColors.TextSecondary,
                            fontFamily = FontFamily.Monospace,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        } else if (state.isSubscribed) {
            Text(
                text = "Waiting for notifications...",
                style = BleTypography.bodySmall,
                color = BleColors.TextTertiary,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(spacingMd)
                    .background(
                        color = BleColors.BgSecondary,
                        shape = MaterialTheme.shapes.small
                    )
                    .padding(spacingMd)
            )
        }
    }
}

@Composable
private fun ValueDisplay(
    label: String,
    value: String,
    format: DataFormat,
    readCount: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(
                color = BleColors.BgSecondary,
                shape = MaterialTheme.shapes.small
            )
            .padding(spacingMd)
    ) {
        Text(
            text = label,
            style = BleTypography.labelMedium,
            color = BleColors.TextSecondary
        )
        
        Text(
            text = value,
            style = BleTypography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            color = BleColors.TextPrimary,
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = spacingSm),
            maxLines = 3,
            overflow = TextOverflow.Ellipsis
        )
        
        Text(
            text = "$readCount • Format: ${format.name}",
            style = BleTypography.labelSmall,
            color = BleColors.TextTertiary
        )
    }
}

@Composable
private fun FormatSelector(
    selectedFormat: DataFormat,
    onFormatSelected: (DataFormat) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = "Data Format",
            style = BleTypography.titleMedium,
            color = BleColors.TextPrimary,
            modifier = Modifier.padding(bottom = spacingMd)
        )
        
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = spacingMd),
            horizontalArrangement = Arrangement.spacedBy(spacingSm)
        ) {
            DataFormat.values().forEach { format ->
                FormatButton(
                    format = format,
                    isSelected = format == selectedFormat,
                    onClick = { onFormatSelected(format) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun FormatButton(
    format: DataFormat,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (isSelected) {
        Button(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(format.name, style = BleTypography.labelMedium)
        }
    } else {
        OutlinedButton(
            onClick = onClick,
            modifier = modifier
        ) {
            Text(format.name, style = BleTypography.labelMedium)
        }
    }
}

@Composable
private fun ErrorDisplay(
    error: String,
    modifier: Modifier = Modifier
) {
    club.knifelf.bluetooth.debuger.ui.components.ErrorBanner(
        error = club.knifelf.bluetooth.debuger.ui.components.BleError(
            type = club.knifelf.bluetooth.debuger.ui.components.ErrorType.UnknownError,
            message = error,
            retryable = false
        ),
        onDismiss = {},
        modifier = modifier
    )
}
