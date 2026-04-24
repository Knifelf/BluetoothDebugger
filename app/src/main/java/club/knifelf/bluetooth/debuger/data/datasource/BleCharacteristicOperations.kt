package club.knifelf.bluetooth.debuger.data.datasource

import kotlinx.coroutines.flow.Flow
import java.util.*

sealed class CharacteristicReadResult {
    data class Success(val value: ByteArray, val readableValue: String) : CharacteristicReadResult() {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Success) return false
            return value.contentEquals(other.value) && readableValue == other.readableValue
        }

        override fun hashCode(): Int {
            var result = value.contentHashCode()
            result = 31 * result + readableValue.hashCode()
            return result
        }
    }

    data class Failure(val error: String) : CharacteristicReadResult()
}

sealed class CharacteristicWriteResult {
    object Success : CharacteristicWriteResult()
    data class Failure(val error: String) : CharacteristicWriteResult()
}

interface BleCharacteristicOperations {
    suspend fun readCharacteristic(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): CharacteristicReadResult

    suspend fun writeCharacteristic(
        serviceUuid: UUID,
        characteristicUuid: UUID,
        value: ByteArray,
        withoutResponse: Boolean = false
    ): CharacteristicWriteResult

    fun observeCharacteristicNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Flow<CharacteristicReadResult>

    suspend fun subscribeToNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Boolean

    suspend fun unsubscribeFromNotifications(
        serviceUuid: UUID,
        characteristicUuid: UUID
    ): Boolean
}

object DataFormatConverter {
    fun toHexString(data: ByteArray): String {
        return data.joinToString(" ") { byte ->
            "%02X".format(byte)
        }
    }

    fun fromHexString(hex: String): ByteArray {
        val cleanHex = hex.replace(" ", "").replace("-", "")
        require(cleanHex.length % 2 == 0) { "Invalid hex string" }
        return ByteArray(cleanHex.length / 2) { i ->
            cleanHex.substring(i * 2, i * 2 + 2).toInt(16).toByte()
        }
    }

    fun toAsciiString(data: ByteArray): String {
        return data.map { byte ->
            val char = byte.toInt().toChar()
            if (char.code in 32..126) char else '.'
        }.joinToString("")
    }

    fun fromAsciiString(str: String): ByteArray {
        return str.toByteArray(Charsets.US_ASCII)
    }

    fun formatReadableValue(data: ByteArray): String {
        if (data.isEmpty()) return "(empty)"

        return try {
            val asciiRepresentation = toAsciiString(data)
            val hexRepresentation = toHexString(data)
            val intValues = tryParseAsIntegers(data)

            when {
                isValidUuid(data) -> {
                    val uuid = bytesToUuid(data)
                    "UUID: $uuid\nHex: $hexRepresentation"
                }
                isMacAddress(data) -> {
                    val mac = bytesToMacAddress(data)
                    "MAC: $mac\nHex: $hexRepresentation"
                }
                isValidAscii(data) -> {
                    "$asciiRepresentation\nHex: $hexRepresentation"
                }
                intValues.isNotEmpty() -> {
                    val intStr = intValues.joinToString(", ")
                    "Values: [$intStr]\nHex: $hexRepresentation"
                }
                else -> {
                    hexRepresentation
                }
            }
        } catch (e: Exception) {
            toHexString(data)
        }
    }

    private fun isValidUuid(data: ByteArray): Boolean {
        return data.size == 16
    }

    private fun bytesToUuid(data: ByteArray): UUID {
        require(data.size == 16) { "UUID must be 16 bytes" }
        var mostSignificantBits = 0L
        var leastSignificantBits = 0L

        for (i in 0..7) {
            mostSignificantBits = (mostSignificantBits shl 8) or (data[i].toLong() and 0xFFL)
        }
        for (i in 8..15) {
            leastSignificantBits = (leastSignificantBits shl 8) or (data[i].toLong() and 0xFFL)
        }

        return UUID(mostSignificantBits, leastSignificantBits)
    }

    private fun isMacAddress(data: ByteArray): Boolean {
        return data.size == 6
    }

    private fun bytesToMacAddress(data: ByteArray): String {
        require(data.size == 6) { "MAC address must be 6 bytes" }
        return data.joinToString(":") { byte -> "%02X".format(byte) }
    }

    private fun isValidAscii(data: ByteArray): Boolean {
        return data.all { byte ->
            val char = byte.toInt().toChar()
            char.code in 32..126 || char == '\n' || char == '\r' || char == '\t'
        }
    }

    private fun tryParseAsIntegers(data: ByteArray): List<Long> {
        return when (data.size) {
            1 -> listOf(data[0].toLong() and 0xFFL)
            2 -> listOf(
                bytesToUInt16LE(data, 0).toLong(),
                bytesToInt16LE(data, 0).toLong()
            )
            4 -> listOf(
                bytesToUInt32LE(data, 0),
                bytesToInt32LE(data, 0)
            )
            8 -> listOf(
                bytesToUInt64LE(data, 0),
                bytesToInt64LE(data, 0)
            )
            else -> emptyList()
        }
    }

    fun bytesToUInt16LE(data: ByteArray, offset: Int): Int {
        require(offset + 2 <= data.size) { "Not enough data" }
        return ((data[offset].toInt() and 0xFF) or
                ((data[offset + 1].toInt() and 0xFF) shl 8))
    }

    fun bytesToInt16LE(data: ByteArray, offset: Int): Short {
        return bytesToUInt16LE(data, offset).toShort()
    }

    fun bytesToUInt32LE(data: ByteArray, offset: Int): Long {
        require(offset + 4 <= data.size) { "Not enough data" }
        return ((data[offset].toLong() and 0xFFL) or
                ((data[offset + 1].toLong() and 0xFFL) shl 8) or
                ((data[offset + 2].toLong() and 0xFFL) shl 16) or
                ((data[offset + 3].toLong() and 0xFFL) shl 24))
    }

    fun bytesToInt32LE(data: ByteArray, offset: Int): Long {
        return bytesToUInt32LE(data, offset).toInt().toLong()
    }

    fun bytesToUInt64LE(data: ByteArray, offset: Int): Long {
        require(offset + 8 <= data.size) { "Not enough data" }
        return ((data[offset].toLong() and 0xFFL) or
                ((data[offset + 1].toLong() and 0xFFL) shl 8) or
                ((data[offset + 2].toLong() and 0xFFL) shl 16) or
                ((data[offset + 3].toLong() and 0xFFL) shl 24) or
                ((data[offset + 4].toLong() and 0xFFL) shl 32) or
                ((data[offset + 5].toLong() and 0xFFL) shl 40) or
                ((data[offset + 6].toLong() and 0xFFL) shl 48) or
                ((data[offset + 7].toLong() and 0xFFL) shl 56))
    }

    fun bytesToInt64LE(data: ByteArray, offset: Int): Long {
        return bytesToUInt64LE(data, offset)
    }

    fun uint16LEToBytes(value: Int): ByteArray {
        return byteArrayOf(
            (value and 0xFF).toByte(),
            ((value shr 8) and 0xFF).toByte()
        )
    }

    fun int16LEToBytes(value: Short): ByteArray {
        return uint16LEToBytes(value.toInt())
    }

    fun uint32LEToBytes(value: Long): ByteArray {
        return byteArrayOf(
            (value and 0xFFL).toByte(),
            ((value shr 8) and 0xFFL).toByte(),
            ((value shr 16) and 0xFFL).toByte(),
            ((value shr 24) and 0xFFL).toByte()
        )
    }

    fun int32LEToBytes(value: Int): ByteArray {
        return uint32LEToBytes(value.toLong())
    }

    fun uint64LEToBytes(value: Long): ByteArray {
        return byteArrayOf(
            (value and 0xFFL).toByte(),
            ((value shr 8) and 0xFFL).toByte(),
            ((value shr 16) and 0xFFL).toByte(),
            ((value shr 24) and 0xFFL).toByte(),
            ((value shr 32) and 0xFFL).toByte(),
            ((value shr 40) and 0xFFL).toByte(),
            ((value shr 48) and 0xFFL).toByte(),
            ((value shr 56) and 0xFFL).toByte()
        )
    }

    fun int64LEToBytes(value: Long): ByteArray {
        return uint64LEToBytes(value)
    }
}
