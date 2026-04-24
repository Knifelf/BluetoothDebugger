package club.knifelf.bluetooth.debuger.ui.navigation

import androidx.navigation.NavType
import androidx.navigation.navArgument

sealed class BleRoute(val route: String) {
    object Scan : BleRoute("scan")
    
    object DeviceInfo : BleRoute("device_info/{address}") {
        fun createRoute(address: String) = "device_info/$address"
    }
    
    object Services : BleRoute("services/{address}") {
        fun createRoute(address: String) = "services/$address"
    }
    
    object Characteristic : BleRoute("characteristic/{serviceUuid}/{charUuid}") {
        fun createRoute(serviceUuid: String, charUuid: String) = 
            "characteristic/$serviceUuid/$charUuid"
    }
    
    object Notifications : BleRoute("notifications/{serviceUuid}/{charUuid}") {
        fun createRoute(serviceUuid: String, charUuid: String) = 
            "notifications/$serviceUuid/$charUuid"
    }
    
    object Logs : BleRoute("logs")
}

fun getNavArguments(route: BleRoute) = when (route) {
    is BleRoute.Scan -> emptyList()
    is BleRoute.DeviceInfo -> listOf(
        navArgument("address") { type = NavType.StringType }
    )
    is BleRoute.Services -> listOf(
        navArgument("address") { type = NavType.StringType }
    )
    is BleRoute.Characteristic -> listOf(
        navArgument("serviceUuid") { type = NavType.StringType },
        navArgument("charUuid") { type = NavType.StringType }
    )
    is BleRoute.Notifications -> listOf(
        navArgument("serviceUuid") { type = NavType.StringType },
        navArgument("charUuid") { type = NavType.StringType }
    )
    is BleRoute.Logs -> emptyList()
}
