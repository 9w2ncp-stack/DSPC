package com.smarttuning.dsp

import java.util.UUID

/**
 * Static DEX findings from the user-supplied Nakamichi-K.apk.
 *
 * Confirmed:
 * - GATT service AE00; characteristics AE01 and AE02.
 * - BTService contains a method that calls BluetoothGatt.setCharacteristicNotification,
 *   obtains a descriptor, sets its value and calls BluetoothGatt.writeDescriptor.
 * - Another BTService method calls BluetoothGattCharacteristic.setValue(byte[])
 *   followed by BluetoothGatt.writeCharacteristic.
 * - A service-inspection method iterates GATT services and characteristics and logs
 *   their UUIDs and instance IDs.
 * - A helper copies bytes into an outgoing buffer before the GATT characteristic write.
 *
 * Not confirmed by static evidence collected so far:
 * - Which of AE01/AE02 is TX versus RX/notify.
 * - Exact descriptor UUID/value and notification setup sequence.
 * - Outgoing buffer structure, command IDs, lengths, offsets and field meanings.
 * - Checksum/CRC, ACK/sequence handling and parameter scaling.
 *
 * Do not send guessed control packets to a real DSP.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val APK_PACKAGE_NAMESPACE = "com.tigerapp.nakamichi_application"
    const val STATUS = "GATT_WRITE_PATH_CONFIRMED_PACKET_SCHEMA_UNDECODED"

    val serviceUuid: UUID =
        UUID.fromString("0000ae00-0000-1000-8000-00805f9b34fb")

    val characteristicUuids: Set<UUID> = setOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb")
    )

    val confirmedEvidence: List<String> = listOf(
        "BTService class found in classes.dex",
        "GATT service UUID AE00 and characteristic UUIDs AE01/AE02",
        "GATT service/characteristic enumeration and UUID logging",
        "Notification setup path: setCharacteristicNotification and writeDescriptor",
        "Outgoing data path: characteristic.setValue(byte[]) then gatt.writeCharacteristic",
        "Outgoing byte-buffer copy helper is called before the GATT write",
        "Debug log format records three cmdBase bytes",
        "EQ Control and Mixer Control address labels"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 TX/RX/notify role mapping",
        "Descriptor UUID and notification descriptor value",
        "Outgoing buffer offsets, header, length and command field",
        "Meaning of the three cmdBase bytes",
        "EQ, mixer, delay and crossover payload encoding and scaling",
        "Byte order, checksum/CRC and ACK/sequence behaviour",
        "Exact supported Nakamichi model and firmware compatibility"
    )

    /** Fail closed until the command and payload schema is decoded and validated. */
    fun isControlWriteVerified(): Boolean = false
}
