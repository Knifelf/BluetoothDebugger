package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier

/**
 * Main application screen that serves as the container for all other screens.
 * Handles navigation between different screens (Scan, DeviceList, DeviceInfo, etc.).
 */
@Composable
fun MainScreen() {
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "BLE Bluetooth Debugger",
                style = MaterialTheme.typography.headlineLarge
            )
        }
    }
}
