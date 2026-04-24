package club.knifelf.bluetooth.debuger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import club.knifelf.bluetooth.debuger.ui.theme.BleColors
import club.knifelf.bluetooth.debuger.ui.theme.BleTypography
import club.knifelf.bluetooth.debuger.ui.theme.spacingLg
import club.knifelf.bluetooth.debuger.ui.theme.spacingMd
import club.knifelf.bluetooth.debuger.ui.theme.spacingSm

/**
 * Enum representing different types of BLE errors.
 */
enum class ErrorType {
    ConnectionFailed,
    ReadFailed,
    WriteFailed,
    DiscoveryFailed,
    PermissionDenied,
    TimeoutError,
    UnknownError
}

/**
 * Data class representing a BLE error with comprehensive information.
 */
data class BleError(
    val type: ErrorType,
    val message: String,
    val errorCode: Int? = null,
    val technicalDetails: String? = null,
    val recoveryAction: String? = null,
    val retryable: Boolean = false
)

/**
 * Composable for displaying BLE operation errors in a dialog.
 * Shows error message, technical details (expandable), and recovery suggestions.
 *
 * @param error The error to display
 * @param onDismiss Callback when user dismisses the dialog
 * @param onRetry Optional callback for retry button (only shown if retryable)
 * @param modifier The modifier to apply to the dialog
 */
@Composable
fun ErrorDialog(
    error: BleError,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val expandDetails = remember { mutableStateOf(false) }
    
    AlertDialog(
        modifier = modifier,
        onDismissRequest = onDismiss,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Start
            ) {
                Icon(
                    imageVector = getErrorIcon(error.type),
                    contentDescription = "Error Icon",
                    tint = BleColors.Error,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(spacingMd))
                Text(
                    text = getErrorTitle(error.type),
                    style = BleTypography.titleMedium,
                    color = BleColors.TextPrimary,
                    modifier = Modifier.weight(1f)
                )
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            ) {
                // Main error message
                Text(
                    text = error.message,
                    style = BleTypography.bodyMedium,
                    color = BleColors.TextPrimary,
                    modifier = Modifier.padding(bottom = spacingMd)
                )
                
                // Error code if available
                if (error.errorCode != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = spacingMd),
                        shape = RoundedCornerShape(4.dp),
                        color = BleColors.BgTertiary
                    ) {
                        Text(
                            text = "Error Code: ${error.errorCode}",
                            style = BleTypography.CodeStyle,
                            color = BleColors.TextSecondary,
                            modifier = Modifier.padding(spacingSm)
                        )
                    }
                }
                
                // Recovery suggestions
                if (error.recoveryAction != null) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = spacingMd),
                        shape = RoundedCornerShape(4.dp),
                        color = BleColors.BgTertiary
                    ) {
                        Column(
                            modifier = Modifier.padding(spacingMd)
                        ) {
                            Text(
                                text = "Suggested Actions:",
                                style = BleTypography.labelMedium,
                                color = BleColors.Warning
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = error.recoveryAction,
                                style = BleTypography.bodySmall,
                                color = BleColors.TextSecondary
                            )
                        }
                    }
                }
                
                // Technical details (expandable)
                if (error.technicalDetails != null) {
                    if (expandDetails.value) {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = spacingMd),
                            shape = RoundedCornerShape(4.dp),
                            color = BleColors.BgTertiary
                        ) {
                            Column(
                                modifier = Modifier.padding(spacingMd)
                            ) {
                                Text(
                                    text = "Technical Details:",
                                    style = BleTypography.labelMedium,
                                    color = BleColors.TextSecondary
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = error.technicalDetails,
                                    style = BleTypography.CodeStyle,
                                    color = BleColors.TextTertiary,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .verticalScroll(rememberScrollState())
                                )
                            }
                        }
                    }
                    
                    OutlinedButton(
                        onClick = { expandDetails.value = !expandDetails.value },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = spacingMd),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = BleColors.TextSecondary
                        )
                    ) {
                        Text(
                            text = if (expandDetails.value) "Hide Details" else "Show Details",
                            style = BleTypography.labelMedium
                        )
                    }
                }
            }
        },
        confirmButton = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = spacingMd),
                horizontalArrangement = Arrangement.End
            ) {
                // Retry button (if available and error is retryable)
                if (error.retryable && onRetry != null) {
                    Button(
                        onClick = {
                            onRetry()
                            onDismiss()
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = BleColors.Warning
                        ),
                        modifier = Modifier.padding(end = spacingSm)
                    ) {
                        Text(
                            text = "Retry",
                            style = BleTypography.labelMedium,
                            color = BleColors.TextPrimary
                        )
                    }
                }
                
                // Dismiss button
                Button(
                    onClick = onDismiss,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = BleColors.Error
                    )
                ) {
                    Text(
                        text = "Dismiss",
                        style = BleTypography.labelMedium,
                        color = BleColors.TextPrimary
                    )
                }
            }
        },
        containerColor = BleColors.BgSecondary,
        textContentColor = BleColors.TextPrimary,
        titleContentColor = BleColors.TextPrimary
    )
}

/**
 * Composable that displays error state with recovery options.
 * Used when error state should be shown inline instead of in a dialog.
 *
 * @param error The error to display
 * @param onDismiss Callback when user dismisses the error
 * @param onRetry Optional callback for retry button
 * @param modifier The modifier to apply
 */
@Composable
fun ErrorBanner(
    error: BleError,
    onDismiss: () -> Unit,
    onRetry: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(spacingMd),
        shape = RoundedCornerShape(8.dp),
        color = BleColors.BgTertiary
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacingMd)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = spacingMd),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = getErrorIcon(error.type),
                        contentDescription = "Error Icon",
                        tint = BleColors.Error,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(spacingMd))
                    Text(
                        text = error.message,
                        style = BleTypography.bodyMedium,
                        color = BleColors.TextPrimary
                    )
                }
                
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Error",
                        tint = BleColors.TextSecondary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // Recovery suggestions
            if (error.recoveryAction != null) {
                Text(
                    text = error.recoveryAction,
                    style = BleTypography.bodySmall,
                    color = BleColors.TextSecondary,
                    modifier = Modifier.padding(bottom = spacingMd)
                )
            }
            
            // Action buttons
            if (error.retryable || onRetry != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (error.retryable && onRetry != null) {
                        OutlinedButton(
                            onClick = {
                                onRetry()
                                onDismiss()
                            },
                            modifier = Modifier.padding(end = spacingSm),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = BleColors.Warning
                            )
                        ) {
                            Text("Retry")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Get the appropriate icon for an error type.
 */
private fun getErrorIcon(type: ErrorType) = when (type) {
    ErrorType.PermissionDenied -> Icons.Default.Warning
    else -> Icons.Default.Error
}

/**
 * Get a user-friendly title for an error type.
 */
private fun getErrorTitle(type: ErrorType): String = when (type) {
    ErrorType.ConnectionFailed -> "Connection Failed"
    ErrorType.ReadFailed -> "Read Failed"
    ErrorType.WriteFailed -> "Write Failed"
    ErrorType.DiscoveryFailed -> "Discovery Failed"
    ErrorType.PermissionDenied -> "Permission Denied"
    ErrorType.TimeoutError -> "Operation Timeout"
    ErrorType.UnknownError -> "Unknown Error"
}
