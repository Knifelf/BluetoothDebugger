package club.knifelf.bluetooth.debuger.domain.usecase

import club.knifelf.bluetooth.debuger.data.repository.BleRepository

/**
 * Use case for scanning BLE devices.
 */
class ScanDevicesUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke() {
        bleRepository.startScan()
    }
}

/**
 * Use case for stopping BLE device scan.
 */
class StopScanUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke() {
        bleRepository.stopScan()
    }
}

/**
 * Use case for connecting to a BLE device.
 */
class ConnectDeviceUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(deviceAddress: String): Boolean {
        return bleRepository.connectDevice(deviceAddress)
    }
}

/**
 * Use case for disconnecting from the current device.
 */
class DisconnectDeviceUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke() {
        bleRepository.disconnectDevice()
    }
}

/**
 * Use case for discovering GATT services.
 */
class DiscoverServicesUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(): List<String> {
        return bleRepository.discoverServices()
    }
}

/**
 * Use case for reading a characteristic value.
 */
class ReadCharacteristicUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(
        serviceUuid: String,
        characteristicUuid: String
    ): ByteArray? {
        return bleRepository.readCharacteristic(serviceUuid, characteristicUuid)
    }
}

/**
 * Use case for writing to a characteristic.
 */
class WriteCharacteristicUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(
        serviceUuid: String,
        characteristicUuid: String,
        value: ByteArray
    ): Boolean {
        return bleRepository.writeCharacteristic(serviceUuid, characteristicUuid, value)
    }
}

/**
 * Use case for enabling notifications on a characteristic.
 */
class EnableNotificationsUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(
        serviceUuid: String,
        characteristicUuid: String
    ) {
        bleRepository.enableNotifications(serviceUuid, characteristicUuid)
    }
}

/**
 * Use case for disabling notifications on a characteristic.
 */
class DisableNotificationsUseCase(private val bleRepository: BleRepository) {
    suspend operator fun invoke(
        serviceUuid: String,
        characteristicUuid: String
    ) {
        bleRepository.disableNotifications(serviceUuid, characteristicUuid)
    }
}

/**
 * Use case for getting logs.
 */
class GetLogsUseCase {
    suspend operator fun invoke(): List<String> {
        // TODO: Implement in Phase 2
        return emptyList()
    }
}
