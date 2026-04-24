package club.knifelf.bluetooth.debuger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import club.knifelf.bluetooth.debuger.data.datasource.AdvertisementData
import club.knifelf.bluetooth.debuger.ui.mvi.ScannedDevice
import club.knifelf.bluetooth.debuger.ui.mvi.ServiceInfo
import club.knifelf.bluetooth.debuger.ui.mvi.CharacteristicInfo
import club.knifelf.bluetooth.debuger.ui.mvi.LogEntry
import club.knifelf.bluetooth.debuger.ui.theme.BleColors
import club.knifelf.bluetooth.debuger.ui.theme.BleShapes
import club.knifelf.bluetooth.debuger.ui.theme.BleTypography
import club.knifelf.bluetooth.debuger.ui.theme.DimensionValues
import club.knifelf.bluetooth.debuger.ui.theme.heightDeviceItem
import club.knifelf.bluetooth.debuger.ui.theme.spacingLg
import club.knifelf.bluetooth.debuger.ui.theme.spacingMd
import club.knifelf.bluetooth.debuger.ui.theme.spacingXl

/**
 * Composable for displaying a discovered BLE device in a list.
 */
@Composable
fun DeviceItem(
    device: ScannedDevice,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = device.name ?: "Unknown Device",
                style = MaterialTheme.typography.bodyLarge,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            
            Text(
                text = device.address,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Row(
                modifier = Modifier.padding(top = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RSSI: ${device.rssi} dBm",
                    style = MaterialTheme.typography.labelSmall
                )
            }
        }
    }
}

/**
 * Composable for displaying a GATT service.
 */
@Composable
fun ServiceItem(
    service: ServiceInfo,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "Service",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = service.uuid,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
            )
            
            Text(
                text = "Type: ${if (service.isPrimary) "Primary" else "Secondary"}",
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(top = 4.dp)
            )
            
            Text(
                text = "Characteristics: ${service.characteristics.size}",
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

/**
 * Composable for displaying a GATT characteristic.
 */
@Composable
fun CharacteristicItem(
    characteristic: CharacteristicInfo,
    isSelected: Boolean = false,
    onClick: () -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Text(
                text = "Characteristic",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 4.dp)
            )
            
            Text(
                text = characteristic.uuid,
                style = MaterialTheme.typography.bodyMedium,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Row(modifier = Modifier.padding(top = 4.dp)) {
                if (characteristic.canRead) {
                    Text(
                        text = "R",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.tertiary)
                            .padding(4.dp)
                    )
                }
                if (characteristic.canWrite) {
                    Text(
                        text = "W",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.secondary)
                            .padding(4.dp)
                    )
                }
                if (characteristic.canNotify) {
                    Text(
                        text = "N",
                        style = MaterialTheme.typography.labelSmall,
                        modifier = Modifier
                            .background(MaterialTheme.colorScheme.primary)
                            .padding(4.dp)
                    )
                }
            }
        }
    }
}

/**
 * Composable for displaying a log entry.
 */
@Composable
fun LogItem(
    entry: LogEntry
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp, horizontal = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = entry.tag,
                style = MaterialTheme.typography.labelSmall,
                modifier = Modifier.padding(end = 8.dp)
            )
            
            Text(
                text = entry.level.name,
                style = MaterialTheme.typography.labelSmall
            )
        }
        
        Text(
            text = entry.message,
            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
            modifier = Modifier.padding(vertical = 2.dp),
            overflow = TextOverflow.Ellipsis,
            maxLines = 2
        )
    }
}

// ========== Device List Components (AdvertisementData based) ==========

/**
 * Displays a single BLE device item with signal strength visualization.
 * Shows device name, MAC address, and RSSI indicator.
 * 
 * @param device The BLE advertisement data to display
 * @param isConnected Whether the device is currently connected
 * @param onDeviceClick Callback when the device item is clicked
 * @param modifier Optional modifier for the composable
 */
@Composable
fun DeviceListItem(
    device: AdvertisementData,
    isConnected: Boolean = false,
    onDeviceClick: (String, String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val backgroundColor = if (isConnected) {
        BleColors.Primary.copy(alpha = 0.08f)
    } else {
        BleColors.BgSecondary
    }
    
    val borderModifier = if (isConnected) {
        Modifier.border(
            width = 3.dp,
            color = BleColors.Primary,
            shape = BleShapes.Card.Default
        )
    } else {
        Modifier
    }
    
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDeviceItem)
            .then(borderModifier)
            .clickable { onDeviceClick(device.address, device.name) },
        shape = BleShapes.Card.Default,
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(spacingMd),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Device Info Column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(start = spacingMd)
            ) {
                Text(
                    text = device.name ?: "Unknown Device",
                    style = BleTypography.titleMedium,
                    color = BleColors.TextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                
                Text(
                    text = formatMacAddress(device.address),
                    style = BleTypography.bodySmall,
                    color = BleColors.TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            
            // RSSI Indicator
            RssiIndicator(
                rssi = device.rssi,
                modifier = Modifier.padding(start = spacingMd)
            )
        }
    }
}

/**
 * Displays RSSI (signal strength) as a bar indicator with numeric value.
 * Shows 1-5 bars with color coding from red (weak) to green (strong).
 * 
 * @param rssi The RSSI value in dBm
 * @param showValue Whether to display the numeric dBm value
 * @param modifier Optional modifier for the composable
 */
@Composable
fun RssiIndicator(
    rssi: Int,
    showValue: Boolean = true,
    modifier: Modifier = Modifier
) {
    val bars = rssiToBars(rssi)
    val barColor = rssiToColor(rssi)
    
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(2.dp),
            modifier = Modifier.height(24.dp)
        ) {
            repeat(5) { index ->
                Box(
                    modifier = Modifier
                        .width(3.dp)
                        .fillMaxHeight()
                        .background(
                            color = if (index < bars) barColor else BleColors.Border,
                            shape = RoundedCornerShape(1.dp)
                        )
                )
            }
        }
        
        if (showValue) {
            Text(
                text = "$rssi dBm",
                style = BleTypography.labelSmall,
                color = BleColors.TextTertiary,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

/**
 * Container for displaying a list of BLE devices.
 * Shows discovered devices in a scrollable list with empty state support.
 * 
 * @param devices List of discovered BLE advertisement data
 * @param connectedDeviceAddress MAC address of the currently connected device (if any)
 * @param onDeviceSelected Callback when a device is selected
 * @param modifier Optional modifier for the composable
 * @param emptyStateText Text to display when device list is empty
 */
@Composable
fun DeviceList(
    devices: List<AdvertisementData>,
    connectedDeviceAddress: String? = null,
    onDeviceSelected: (String, String?) -> Unit,
    modifier: Modifier = Modifier,
    emptyStateText: String = "No devices found"
) {
    if (devices.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(spacingXl),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = emptyStateText,
                style = BleTypography.bodyMedium,
                color = BleColors.TextTertiary,
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(spacingMd),
            contentPadding = PaddingValues(spacingLg)
        ) {
            items(
                items = devices,
                key = { it.address }
            ) { device ->
                DeviceListItem(
                    device = device,
                    isConnected = device.address == connectedDeviceAddress,
                    onDeviceClick = onDeviceSelected
                )
            }
        }
    }
}

// ========== Utility Functions ==========

/**
 * Formats a MAC address from "AABBCCDDEEFF" to "AA:BB:CC:DD:EE:FF" format.
 */
private fun formatMacAddress(address: String): String {
    return address.chunked(2).joinToString(":")
}

/**
 * Converts RSSI value to number of bars (1-5).
 * Based on BLE signal strength standards:
 * - > -50 dBm: 5 bars (Excellent)
 * - -50 to -60 dBm: 4 bars (Very Good)
 * - -60 to -70 dBm: 3 bars (Good)
 * - -70 to -80 dBm: 2 bars (Fair)
 * - < -80 dBm: 1 bar (Poor)
 */
private fun rssiToBars(rssi: Int): Int = when {
    rssi > -50 -> 5
    rssi > -60 -> 4
    rssi > -70 -> 3
    rssi > -80 -> 2
    else -> 1
}

/**
 * Maps RSSI value to color for signal strength visualization.
 * Color gradient from red (weak signal) to green (strong signal).
 */
private fun rssiToColor(rssi: Int): Color = when {
    rssi > -50 -> Color(0xFF2ED573)      // Green - Excellent
    rssi > -60 -> Color(0xFFFFD700)      // Yellow - Good
    rssi > -70 -> Color(0xFFFFA502)      // Orange - Fair
    rssi > -80 -> Color(0xFFFF4757)      // Red - Poor
    else -> BleColors.Error              // Dark Red - Very Poor
}
