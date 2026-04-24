package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.animation.core.EaseInOutQuad
import androidx.compose.animation.core.InfiniteRepeatableSpec
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import club.knifelf.bluetooth.debuger.ui.mvi.ScannedDevice
import club.knifelf.bluetooth.debuger.ui.mvi.ScanState
import club.knifelf.bluetooth.debuger.ui.theme.BleColors
import club.knifelf.bluetooth.debuger.ui.theme.BleShapes
import club.knifelf.bluetooth.debuger.ui.theme.BleDimensions
import club.knifelf.bluetooth.debuger.ui.theme.spacingLg
import club.knifelf.bluetooth.debuger.ui.theme.spacingSm
import club.knifelf.bluetooth.debuger.ui.theme.spacingMd
import club.knifelf.bluetooth.debuger.ui.theme.spacingXl

/**
 * Screen for scanning and discovering BLE devices.
 * Displays a list of discovered devices during the scan operation with animations.
 *
 * @param scanState Current scanning state (devices, scanning status, etc.)
 * @param onStartScan Callback when user clicks start scan
 * @param onStopScan Callback when user clicks stop scan
 * @param onClearDevices Callback when user clicks clear
 * @param onDeviceSelected Callback when user selects a device
 */
@Composable
fun ScanScreen(
    scanState: ScanState,
    onStartScan: () -> Unit = {},
    onStopScan: () -> Unit = {},
    onClearDevices: () -> Unit = {},
    onDeviceSelected: (ScannedDevice) -> Unit = {},
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = BleColors.BgPrimary
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(BleColors.BgPrimary)
        ) {
            ScanScreenHeader(
                isScanning = scanState.isScanning,
                deviceCount = scanState.discoveredDevices.size,
                onStartScan = onStartScan,
                onStopScan = onStopScan,
                onClear = onClearDevices,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(BleColors.BgSecondary)
            )

            if (scanState.isScanning) {
                AnimatedScanningIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }

            DeviceListSection(
                devices = scanState.discoveredDevices,
                onDeviceSelected = onDeviceSelected,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
            )

            if (scanState.error != null) {
                ErrorBanner(
                    message = scanState.error,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

/**
 * Header section with title, status, and control buttons
 */
@Composable
private fun ScanScreenHeader(
    isScanning: Boolean,
    deviceCount: Int,
    onStartScan: () -> Unit,
    onStopScan: () -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(spacingLg)
    ) {
        Text(
            "BLE Scan Studio",
            style = MaterialTheme.typography.headlineMedium,
            color = BleColors.TextPrimary
        )

        Spacer(modifier = Modifier.height(spacingSm))

        Text(
            when {
                isScanning -> "Scanning for devices..."
                deviceCount > 0 -> "Found $deviceCount device${if (deviceCount == 1) "" else "s"}"
                else -> "Ready to scan"
            },
            style = MaterialTheme.typography.bodyMedium,
            color = BleColors.TextSecondary
        )

        Spacer(modifier = Modifier.height(spacingLg))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(spacingMd)
        ) {
            Button(
                onClick = if (isScanning) onStopScan else onStartScan,
                modifier = Modifier
                    .weight(1f)
                    .height(BleDimensions.Height.Button),
                colors = ButtonDefaults.buttonColors(
                    containerColor = BleColors.Primary
                ),
                shape = BleShapes.Button.Default
            ) {
                Text(if (isScanning) "Stop Scan" else "Start Scan")
            }

            if (deviceCount > 0) {
                OutlinedButton(
                    onClick = onClear,
                    modifier = Modifier
                        .weight(1f)
                        .height(BleDimensions.Height.Button),
                    shape = BleShapes.Button.Default
                ) {
                    Text("Clear")
                }
            }
        }
    }
}

/**
 * Animated scanning indicator with pulsing effect
 */
@Composable
private fun AnimatedScanningIndicator(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "scan_animation")

    val scale = infiniteTransition.animateFloat(
        initialValue = 0.8f,
        targetValue = 1.2f,
        animationSpec = InfiniteRepeatableSpec(
            animation = tween(1500, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val alpha = infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = InfiniteRepeatableSpec(
            animation = tween(1500, easing = EaseInOutQuad),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    Column(
        modifier = modifier.padding(spacingXl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(80.dp)
                .scale(scale.value)
                .alpha(alpha.value)
                .background(
                    color = BleColors.Primary.copy(alpha = 0.2f),
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Search,
                contentDescription = "Scanning",
                tint = BleColors.Primary,
                modifier = Modifier.size(40.dp)
            )
        }

        Spacer(modifier = Modifier.height(spacingMd))

        Text(
            "Scanning for devices...",
            style = MaterialTheme.typography.bodyMedium,
            color = BleColors.TextSecondary
        )
    }
}

/**
 * Device list section showing discovered devices
 */
@Composable
private fun DeviceListSection(
    devices: List<ScannedDevice>,
    onDeviceSelected: (ScannedDevice) -> Unit,
    modifier: Modifier = Modifier
) {
    if (devices.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(spacingXl),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "No devices found.\nTap 'Start Scan' to begin.",
                style = MaterialTheme.typography.bodyMedium,
                color = BleColors.TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = modifier
                .fillMaxWidth()
                .padding(spacingMd),
            verticalArrangement = Arrangement.spacedBy(spacingSm)
        ) {
            items(devices, key = { it.address }) { device ->
                DeviceCard(
                    device = device,
                    onClick = { onDeviceSelected(device) }
                )
            }
        }
    }
}

/**
 * Individual device card in the list
 */
@Composable
private fun DeviceCard(
    device: ScannedDevice,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = BleColors.BgSecondary
        ),
        shape = BleShapes.Card.Default
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(spacingMd)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = device.name ?: "Unknown Device",
                        style = MaterialTheme.typography.bodyLarge,
                        color = BleColors.TextPrimary,
                        maxLines = 1
                    )

                    Spacer(modifier = Modifier.height(spacingSm))

                    Text(
                        text = device.address,
                        style = MaterialTheme.typography.bodySmall,
                        color = BleColors.TextSecondary,
                        maxLines = 1
                    )
                }

                Box(
                    modifier = Modifier
                        .background(
                            color = BleColors.Primary.copy(alpha = 0.15f),
                            shape = BleShapes.Button.Pill
                        )
                        .padding(
                            horizontal = spacingMd,
                            vertical = spacingSm
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "${device.rssi} dBm",
                        style = MaterialTheme.typography.labelSmall,
                        color = BleColors.Primary
                    )
                }
            }

            if (device.advertisedServices.isNotEmpty()) {
                Spacer(modifier = Modifier.height(spacingSm))
                Text(
                    text = "Services: ${device.advertisedServices.size}",
                    style = MaterialTheme.typography.labelSmall,
                    color = BleColors.TextTertiary
                )
            }
        }
    }
}

/**
 * Error banner displayed at the bottom of the screen
 */
@Composable
private fun ErrorBanner(
    message: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(BleColors.Error.copy(alpha = 0.1f))
            .padding(spacingMd)
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = BleColors.Error
        )
    }
}

// Preview functions for testing
@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScanScreenIdlePreview() {
    val idleState = ScanState(
        isScanning = false,
        discoveredDevices = emptyList(),
        error = null
    )
    ScanScreen(
        scanState = idleState,
        onStartScan = {},
        onStopScan = {},
        onClearDevices = {},
        onDeviceSelected = {}
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScanScreenWithDevicesPreview() {
    val devicesState = ScanState(
        isScanning = false,
        discoveredDevices = listOf(
            ScannedDevice("AA:BB:CC:DD:EE:01", "Device 1", -45, null, emptyList()),
            ScannedDevice("AA:BB:CC:DD:EE:02", "Device 2", -67, null, listOf("180D")),
            ScannedDevice("AA:BB:CC:DD:EE:03", null, -78, null, listOf("180D", "180A")),
        ),
        error = null
    )
    ScanScreen(
        scanState = devicesState,
        onStartScan = {},
        onStopScan = {},
        onClearDevices = {},
        onDeviceSelected = {}
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScanScreenScanningPreview() {
    val scanningState = ScanState(
        isScanning = true,
        discoveredDevices = listOf(
            ScannedDevice("AA:BB:CC:DD:EE:01", "Device 1", -45, null, emptyList()),
            ScannedDevice("AA:BB:CC:DD:EE:02", "Device 2", -67, null, listOf("180D")),
        ),
        error = null
    )
    ScanScreen(
        scanState = scanningState,
        onStartScan = {},
        onStopScan = {},
        onClearDevices = {},
        onDeviceSelected = {}
    )
}

@androidx.compose.ui.tooling.preview.Preview(showBackground = true)
@Composable
private fun ScanScreenWithErrorPreview() {
    val errorState = ScanState(
        isScanning = false,
        discoveredDevices = emptyList(),
        error = "Bluetooth is not enabled"
    )
    ScanScreen(
        scanState = errorState,
        onStartScan = {},
        onStopScan = {},
        onClearDevices = {},
        onDeviceSelected = {}
    )
}
