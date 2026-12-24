package com.smarttuning.dsp

import java.util.UUID

/**
 * Static DEX findings from Nakamichi-K.apk.
 *
 * Confirmed BTService flow:
 * - GATT service AE00; characteristics AE01/AE02; CCCD 2902.
 * - onCharacteristicChanged -> BTService.h(byte[]) -> BTService.o0(byte[]).
 * - o0(byte[]) copies incoming bytes into a service buffer and calls t0().
 * - t0() invokes service.c.a(byte[], int) before continuing into u0().
 *   This identifies a separate byte-array parser/helper, but its exact
 *   field extraction and packet grammar still require decoding.
 * - e0() resolves two characteristic objects from the discovered service,
 *   logs one as writeCharacteristic and one as readCharacteristic, then
 *   passes one characteristic to C0(...).
 * - C0(characteristic, boolean) enables/disables notifications, retrieves
 *   descriptor 2902, sets a byte-array descriptor value and writes it.
 * - h0() logs three cmdBase values and queues/sends the associated work.
 * - A worker thread drains queued outgoing writes.
 *
 * Evidence boundary:
 * - The static call graph establishes receive, parser-helper, notify and
 *   outgoing queue paths.
 * - It does not yet establish AE01/AE02 roles, descriptor value, parser
 *   offsets, command IDs, packet framing, payload encoding, checksum or ACK.
 *
 * No guessed packets are transmitted by this project.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val APK_PACKAGE_NAMESPACE = "com.tigerapp.nakamichi_application"
    const val STATUS = "RECEIVE_PARSER_HELPER_IDENTIFIED_PACKET_GRAMMAR_UNDECODED"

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
        "GATT service AE00, characteristics AE01/AE02 and CCCD 2902",
        "Receive callback forwards byte[] through BTService.h(byte[]) to o0(byte[])",
        "o0(byte[]) copies received data into an internal buffer and calls t0()",
        "t0() delegates byte-array processing to service.c.a(byte[], int)",
        "e0() resolves distinct read/write characteristic objects and calls C0(...)",
        "C0(...) configures characteristic notification and writes CCCD descriptor",
        "h0() logs three cmdBase values and queues outgoing work",
        "A worker thread processes queued outgoing writes"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 read/write/notification direction mapping",
        "CCCD target characteristic and descriptor value",
        "service.c.a(byte[], int) parser offsets and field extraction",
        "Receive packet framing, length and command dispatch",
        "Outgoing queue and buffer layout",
        "Meaning of cmdBase values and command identifiers",
        "EQ, mixer, delay and crossover payload encoding/scaling",
        "Byte order, checksum/CRC, ACK/sequence and model/firmware compatibility"
    )

    /** Fail closed until the complete model-specific wire protocol is verified. */
    fun isControlWriteVerified(): Boolean = false
}
