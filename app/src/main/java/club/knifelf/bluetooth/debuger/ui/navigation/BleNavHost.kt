package club.knifelf.bluetooth.debuger.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.compose.ui.Modifier
import club.knifelf.bluetooth.debuger.ui.screens.CharacteristicScreen
import club.knifelf.bluetooth.debuger.ui.screens.DeviceInfoScreen
import club.knifelf.bluetooth.debuger.ui.screens.LogsScreen
import club.knifelf.bluetooth.debuger.ui.screens.NotificationStreamScreen
import club.knifelf.bluetooth.debuger.ui.screens.ScanScreen
import club.knifelf.bluetooth.debuger.ui.screens.ServiceExplorerScreen
import club.knifelf.bluetooth.debuger.ui.viewmodel.CharacteristicViewModel
import club.knifelf.bluetooth.debuger.ui.viewmodel.LogsViewModel
import club.knifelf.bluetooth.debuger.ui.viewmodel.NotificationViewModel
import club.knifelf.bluetooth.debuger.ui.viewmodel.ScanViewModel
import java.util.UUID

/**
 * Navigation host composable for BLE Debugger app.
 * Manages navigation between all screens and argument passing.
 */
@Composable
fun BleNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    // Shared ViewModels
    val scanViewModel: ScanViewModel = viewModel()
    val logsViewModel: LogsViewModel = viewModel()

    NavHost(
        navController = navController,
        startDestination = BleRoute.Scan.route,
        modifier = modifier
    ) {
        // Scan Screen
        composable(BleRoute.Scan.route) {
            val scanState by scanViewModel.state.collectAsState()
            
            ScanScreen(
                scanState = scanState,
                onStartScan = {
                    scanViewModel.startScan()
                },
                onStopScan = {
                    scanViewModel.stopScan()
                },
                onClearDevices = {
                    scanViewModel.clearDevices()
                },
                onDeviceSelected = { device ->
                    navController.navigate(BleRoute.DeviceInfo.createRoute(device.address))
                }
            )
        }

        // Device Info Screen
        composable(
            route = BleRoute.DeviceInfo.route,
            arguments = getNavArguments(BleRoute.DeviceInfo)
        ) { backStackEntry ->
            val address = backStackEntry.arguments?.getString("address") ?: return@composable
            
            // Find device from scan state
            val scanState by scanViewModel.state.collectAsState()
            val device = scanState.discoveredDevices.find { it.address == address }
            
            if (device == null) {
                // Navigate back if device not found
                navController.popBackStack()
                return@composable
            }

            DeviceInfoScreen(
                onNavigateToServices = {
                    navController.navigate(BleRoute.Services.createRoute(address))
                },
                onNavigateToLogs = {
                    navController.navigate(BleRoute.Logs.route)
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Service Explorer Screen
        composable(
            route = BleRoute.Services.route,
            arguments = getNavArguments(BleRoute.Services)
        ) { backStackEntry ->
            val address = backStackEntry.arguments?.getString("address") ?: return@composable

            ServiceExplorerScreen(
                deviceAddress = address,
                onNavigateToCharacteristic = { serviceUuid, charUuid ->
                    navController.navigate(
                        BleRoute.Characteristic.createRoute(serviceUuid, charUuid)
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Characteristic Screen
        composable(
            route = BleRoute.Characteristic.route,
            arguments = getNavArguments(BleRoute.Characteristic)
        ) { backStackEntry ->
            val serviceUuid = backStackEntry.arguments?.getString("serviceUuid") ?: return@composable
            val charUuid = backStackEntry.arguments?.getString("charUuid") ?: return@composable

            CharacteristicScreen(
                serviceUuid = try { UUID.fromString(serviceUuid) } catch (e: Exception) { UUID.randomUUID() },
                characteristicUuid = try { UUID.fromString(charUuid) } catch (e: Exception) { UUID.randomUUID() },
                onNavigateToNotifications = {
                    navController.navigate(
                        BleRoute.Notifications.createRoute(serviceUuid, charUuid)
                    )
                },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Notification Stream Screen
        composable(
            route = BleRoute.Notifications.route,
            arguments = getNavArguments(BleRoute.Notifications)
        ) { backStackEntry ->
            val serviceUuid = backStackEntry.arguments?.getString("serviceUuid") ?: return@composable
            val charUuid = backStackEntry.arguments?.getString("charUuid") ?: return@composable

            NotificationStreamScreen(
                serviceUuid = try { UUID.fromString(serviceUuid) } catch (e: Exception) { UUID.randomUUID() },
                characteristicUuid = try { UUID.fromString(charUuid) } catch (e: Exception) { UUID.randomUUID() },
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }

        // Logs Screen
        composable(BleRoute.Logs.route) {
            LogsScreen(
                viewModel = logsViewModel,
                onNavigateBack = {
                    navController.popBackStack()
                }
            )
        }
    }
}
