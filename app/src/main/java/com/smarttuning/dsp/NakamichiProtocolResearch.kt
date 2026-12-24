package com.smarttuning.dsp

import java.util.UUID

/**
 * Static DEX findings from the user-supplied Nakamichi-K.apk.
 *
 * Confirmed in BTService:
 * - GATT service AE00; characteristics AE01 and AE02; CCCD UUID 2902.
 * - onCharacteristicChanged reads characteristic.getValue() and passes the
 *   received byte array to an internal parser/dispatcher.
 * - onCharacteristicWrite handles completion and logs GATT write failures
 *   including "Gatt Write Fail!" and "Gatt Write Not Permitted!".
 * - onServicesDiscovered calls internal characteristic initialization.
 * - A separate write helper obtains characteristics from the discovered
 *   services and logs both read and write characteristic UUIDs.
 * - The app enables notifications using setCharacteristicNotification and
 *   writes a descriptor; the descriptor UUID is 2902.
 * - An outgoing worker thread processes queued writes and logs "WriteThread Over!".
 * - An outgoing helper logs three cmdBase bytes before dispatching the send.
 *
 * Not yet decoded:
 * - Exact AE01/AE02 read/write/notify role mapping.
 * - Exact CCCD value and which characteristic receives the descriptor write.
 * - Internal parser and outgoing buffer field layout.
 * - Command IDs, payload lengths, offsets, byte order, scaling and checksum.
 * - ACK/sequence rules and model/firmware compatibility.
 *
 * No guessed packets are transmitted by this project.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val APK_PACKAGE_NAMESPACE = "com.tigerapp.nakamichi_application"
    const val STATUS = "GATT_CALLBACK_AND_CCCD_FOUND_PACKET_SCHEMA_UNDECODED"

    val serviceUuid: UUID =
        UUID.fromString("0000ae00-0000-1000-8000-00805f9b34fb")

    val characteristicUuids: Set<UUID> = setOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb")
    )

    val cccdUuid: UUID =
        UUID.fromString("00002902-0000-1000-8000-00805f9b34fb")

    val confirmedEvidence: List<String> = listOf(
        "BTService DEX class and BluetoothGattCallback subclass",
        "GATT service UUID AE00 and characteristic UUIDs AE01/AE02",
        "CCCD descriptor UUID 2902",
        "onCharacteristicChanged obtains the byte[] value and forwards it to an internal handler",
        "onCharacteristicWrite handles callback status and logs write failures",
        "onServicesDiscovered invokes internal characteristic initialization",
        "Service helper resolves characteristics and logs read/write UUIDs",
        "Notification activation uses setCharacteristicNotification and descriptor write",
        "Queued outgoing writes are processed by a worker thread",
        "Outgoing command logger records three cmdBase bytes"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 direction and notification mapping",
        "CCCD target characteristic and descriptor value",
        "Incoming byte-array parser and message dispatch schema",
        "Outgoing queue/buffer offsets and packet framing",
        "Command identifiers and EQ/mixer/delay/crossover payload encoding",
        "Byte order, scaling, checksum/CRC and ACK/sequence behaviour",
        "Supported Nakamichi models and firmware compatibility"
    )

    /** Fail closed until the full wire protocol is decoded and validated. */
    fun isControlWriteVerified(): Boolean = false
}
