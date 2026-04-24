package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Screen for displaying detailed information about a selected/connected BLE device.
 * Shows device properties, connection status, and provides options to connect or disconnect.
 */
@Composable
fun DeviceInfoScreen(
    onNavigateToServices: () -> Unit = {},
    onNavigateToLogs: () -> Unit = {},
    onNavigateBack: () -> Unit = {}
) {
    Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
        ) {
            Text(
                text = "Device Information",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            // Device info content
            Text(
                text = "Device Name: ",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "Device Address: ",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            Text(
                text = "Connection Status: Disconnected",
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            Button(
                onClick = { /* TODO: Connect device */ },
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Connect")
            }
            
            Button(
                onClick = { /* TODO: Disconnect device */ },
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Text("Disconnect")
            }
            
            Button(
                onClick = onNavigateToServices,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("Explore Services")
            }
            
            Button(
                onClick = onNavigateToLogs,
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                Text("View Logs")
            }
            
            Button(
                onClick = onNavigateBack
            ) {
                Text("Back")
            }
        }
    }
}
