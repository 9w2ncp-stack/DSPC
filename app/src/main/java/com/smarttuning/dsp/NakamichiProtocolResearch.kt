package com.smarttuning.dsp

import java.util.UUID

/**
 * Nakamichi-K protocol evidence extracted from the user-supplied Nakamichi-K.apk.
 *
 * Confirmed from APK strings:
 * - GATT service UUID: 0000ae00-0000-1000-8000-00805f9b34fb
 * - GATT characteristic UUIDs: AE01 and AE02 (roles not yet proven)
 * - App contains GATT readCharacteristic/writeCharacteristic paths.
 * - App logs command bytes through a three-byte cmdBase entry:
 *   "#cmdBase[%d] send - %02X, %02X, %02X"
 * - UI/debug labels include General, Main, Setting, EQ and Mixer control addresses.
 *
 * Not yet confirmed:
 * - Which characteristic is TX/RX, notify/indicate setup and CCCD sequence.
 * - Meaning of the three cmdBase bytes and complete packet framing.
 * - Command IDs, payload layouts, endianness, checksum and ACK rules.
 *
 * IMPORTANT: Do not send guessed packets to a connected DSP.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val STATUS = "TRANSPORT_IDENTIFIERS_CONFIRMED_PACKET_FORMAT_UNVERIFIED"

    val serviceUuid: UUID =
        UUID.fromString("0000ae00-0000-1000-8000-00805f9b34fb")

    val characteristicUuids: Set<UUID> = setOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb")
    )

    val confirmedEvidence: List<String> = listOf(
        "BluetoothGatt connection and service discovery",
        "readCharacteristic and writeCharacteristic code paths",
        "Three-byte cmdBase send log format",
        "General/Main/Setting/EQ/Mixer control address labels"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 TX/RX/notify role mapping",
        "Characteristic properties and CCCD configuration",
        "Command byte definitions and packet header",
        "Payload field encoding and byte order",
        "Checksum/CRC and ACK/sequence behaviour",
        "Exact model and firmware compatibility"
    )

    /**
     * Fail-closed guard for the current research stage.
     * This intentionally prevents guessed control packets from being sent.
     */
    fun isControlWriteVerified(): Boolean = false
}
