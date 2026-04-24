package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Screen for scanning and discovering BLE devices.
 * Displays a list of discovered devices during the scan operation.
 */
@Composable
fun ScanScreen() {
    Scaffold(modifier = Modifier.fillMaxSize()) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Scan for BLE Devices",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(bottom = 24.dp)
            )
            
            Button(onClick = { /* TODO: Start scan */ }) {
                Text("Start Scan")
            }
            
            Button(
                onClick = { /* TODO: Stop scan */ },
                modifier = Modifier.padding(top = 8.dp)
            ) {
                Text("Stop Scan")
            }
            
            // Discovered devices list will be shown here
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No devices found yet")
            }
        }
    }
}
