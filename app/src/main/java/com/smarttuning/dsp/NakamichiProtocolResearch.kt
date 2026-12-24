package com.smarttuning.dsp

import java.util.UUID

/**
 * Nakamichi-K protocol evidence extracted from the user-supplied Nakamichi-K.apk.
 *
 * Confirmed static APK evidence:
 * - GATT service UUID AE00; characteristic UUIDs AE01 and AE02.
 * - DEX contains BluetoothGatt readCharacteristic/writeCharacteristic paths.
 * - Debug format: "#cmdBase[%d] send - %02X, %02X, %02X".
 * - App classes include service/BTService, activity/MainActivity,
 *   view/DelayView and chart/ChartView.
 * - UI/debug strings include "EQ Control - Addr:" and "Mixer Control - Addr:".
 *
 * Static strings and class names do not prove the command byte meanings,
 * characteristic direction, packet framing or parameter encoding.
 */
object NakamichiProtocolResearch {
    const val SOURCE_APK = "Nakamichi-K.apk"
    const val APK_PACKAGE_NAMESPACE = "com.tigerapp.nakamichi_application"
    const val STATUS = "GATT_UUIDS_CONFIRMED_COMMAND_FORMAT_STILL_UNVERIFIED"

    val serviceUuid: UUID =
        UUID.fromString("0000ae00-0000-1000-8000-00805f9b34fb")

    val characteristicUuids: Set<UUID> = setOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb")
    )

    val apkClassEvidence: List<String> = listOf(
        "com.tigerapp.nakamichi_application.service.BTService",
        "com.tigerapp.nakamichi_application.activity.MainActivity",
        "com.tigerapp.nakamichi_application.view.DelayView",
        "com.tigerapp.nakamichi_application.chart.ChartView"
    )

    val confirmedEvidence: List<String> = listOf(
        "GATT service UUID AE00",
        "GATT characteristic UUIDs AE01 and AE02",
        "BluetoothGatt readCharacteristic and writeCharacteristic code paths",
        "Three-byte cmdBase debug log format",
        "EQ Control and Mixer Control address labels",
        "Dedicated Bluetooth service and delay/chart UI classes"
    )

    val unresolvedItems: List<String> = listOf(
        "AE01/AE02 TX/RX/notify role mapping",
        "Characteristic properties and CCCD configuration",
        "Meaning of cmdBase index and three logged bytes",
        "Command IDs and packet header/framing",
        "EQ, mixer, delay and crossover payload field encoding",
        "Byte order, checksum/CRC and ACK/sequence behaviour",
        "Exact supported Nakamichi model and firmware compatibility"
    )

    /** Keep control writes disabled until the wire format is independently verified. */
    fun isControlWriteVerified(): Boolean = false
}
