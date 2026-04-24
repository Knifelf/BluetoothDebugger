package club.knifelf.bluetooth.debuger.domain.usecase

import club.knifelf.bluetooth.debuger.data.datasource.BleCharacteristicOperations
import club.knifelf.bluetooth.debuger.data.datasource.CharacteristicReadResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import java.util.*

/**
 * Use case for subscribing to BLE characteristic notifications and streaming updates.
 * Provides a real-time flow of characteristic notification values.
 */
class NotificationStreamUseCase(
    private val characteristicOps: BleCharacteristicOperations
) {
    suspend operator fun invoke(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Flow<CharacteristicReadResult> {
        return characteristicOps.observeCharacteristicNotifications(
            serviceUuid,
            characteristicUuid
        ).flowOn(Dispatchers.IO)
    }
}
