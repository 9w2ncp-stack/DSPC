package com.smarttuning.dsp

import java.util.UUID

/**
 * Nakamichi-K BLE profile derived from Nakamichi-K.apk.
 *
 * The APK exposes AE00 as a GATT service and AE01/AE02 as characteristic
 * identifiers. Their TX/RX roles must be learned from the APK callback flow
 * or a real connection trace; UUID order alone is not sufficient.
 */
object NakamichiGattProfile {
    val SERVICE: UUID =
        UUID.fromString("0000ae00-0000-1000-8000-00805f9b34fb")

    val CHARACTERISTIC_AE01: UUID =
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb")

    val CHARACTERISTIC_AE02: UUID =
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb")

    val CHARACTERISTICS: Set<UUID> =
        setOf(CHARACTERISTIC_AE01, CHARACTERISTIC_AE02)

    fun isNakamichiService(uuid: UUID): Boolean = uuid == SERVICE

    fun isNakamichiCharacteristic(uuid: UUID): Boolean =
        uuid in CHARACTERISTICS

    /**
     * Returns a human-readable property inventory only.
     * It deliberately does not infer TX/RX roles from READ/WRITE flags.
     */
    fun describeProperties(properties: Int): List<String> = buildList {
        if (properties and android.bluetooth.BluetoothGattCharacteristic.PROPERTY_READ != 0) add("READ")
        if (properties and android.bluetooth.BluetoothGattCharacteristic.PROPERTY_WRITE != 0) add("WRITE")
        if (properties and android.bluetooth.BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) add("WRITE_NO_RESPONSE")
        if (properties and android.bluetooth.BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0) add("NOTIFY")
        if (properties and android.bluetooth.BluetoothGattCharacteristic.PROPERTY_INDICATE != 0) add("INDICATE")
    }

    const val TX_RX_MAPPING_VERIFIED = false
    const val PACKET_FORMAT_VERIFIED = false
    const val CONTROL_WRITE_ENABLED = false
}
