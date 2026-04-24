package club.knifelf.bluetooth.debuger.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import club.knifelf.bluetooth.debuger.ui.mvi.ScannedDevice
import club.knifelf.bluetooth.debuger.ui.mvi.ServiceInfo
import club.knifelf.bluetooth.debuger.ui.mvi.CharacteristicInfo
import club.knifelf.bluetooth.debuger.ui.mvi.LogEntry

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
