package com.smarttuning.dsp

import java.util.UUID

/**
 * Static DEX findings from the user-supplied Nakamichi-K.apk.
 *
 * Confirmed:
 * - GATT service AE00; characteristics AE01 and AE02; CCCD UUID 2902.
 * - BTService callback onCharacteristicChanged obtains characteristic.getValue()
 *   and forwards the byte array to BTService.h(byte[]).
 * - BTService.h(byte[]) delegates to BTService.o0(byte[]), the receive-side
 *   parser/dispatcher entry point. Its internal packet schema is not decoded yet.
 * - BTService callback onCharacteristicWrite handles completion and logs
 *   GATT write failures.
 * - BTService.e0() obtains discovered GATT services and characteristics and
 *   logs separate "writeCharacteristic UUID" and "readCharacteristic UUID".
 * - BTService.h0(...) formats three values from an internal command object
 *   into the "cmdBase[%d] send - %02X, %02X, %02X" log, then calls an internal
 *   send/queue helper. This establishes a three-value command-base log, not
 *   the complete packet format.
 * - A worker thread drains outgoing work and logs "WriteThread Over!".
 * - Notification setup uses setCharacteristicNotification and descriptor
 *   UUID 2902.
 *
 * Not decoded:
 * - Which UUID is the write characteristic and which is the notify/read characteristic.
 * - Exact CCCD value and target characteristic.
 * - Internal receive parser and outgoing queue/buffer field layout.
 * - Meaning of the three cmdBase values, command IDs, payload lengths/offsets.
 * - Byte order, scaling, checksum/CRC, ACK/sequence and firmware compatibility.
 *
 * No guessed packets are transmitted by this project.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val APK_PACKAGE_NAMESPACE = "com.tigerapp.nakamichi_application"
    const val STATUS = "RECEIVE_DISPATCH_AND_COMMAND_BASE_LOG_IDENTIFIED_SCHEMA_UNDECODED"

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
        "GATT service AE00, characteristics AE01/AE02 and CCCD descriptor 2902",
        "onCharacteristicChanged reads byte[] and forwards it to BTService.h(byte[])",
        "BTService.h(byte[]) delegates to BTService.o0(byte[]) receive handler",
        "onCharacteristicWrite handles GATT write completion and failures",
        "BTService.e0() resolves separate read and write characteristics",
        "BTService.h0(...) logs three command-base values and invokes an internal send helper",
        "Outgoing worker thread drains queued writes",
        "Notification activation uses setCharacteristicNotification and descriptor write"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 write and notification role mapping",
        "CCCD target characteristic and descriptor value",
        "Receive parser o0(byte[]) packet structure",
        "Outgoing queue and buffer layout",
        "Meaning of cmdBase values and command identifiers",
        "EQ, mixer, delay and crossover payload encoding/scaling",
        "Byte order, checksum/CRC, ACK/sequence and model/firmware compatibility"
    )

    /** Fail closed until the wire protocol is fully decoded and validated. */
    fun isControlWriteVerified(): Boolean = false
}
