package com.smarttuning.dsp

import android.content.Context
import android.content.pm.PackageManager
import android.hardware.usb.UsbManager
import android.bluetooth.BluetoothManager
import android.os.Build

/**
 * Read-only transport capability inventory.
 * Detecting a transport does not establish the Stellar command protocol.
 */
data class TransportStatus(
    val name: String,
    val available: Boolean,
    val detail: String,
    val safeMode: String = "Discovery only"
)

class ProtocolCapabilityManager(private val context: Context) {
    fun inspect(): List<TransportStatus> {
        val pm = context.packageManager
        val btManager = context.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager
        val adapter = btManager?.adapter
        val bluetoothEnabled = try {
            adapter?.isEnabled == true
        } catch (_: SecurityException) {
            false
        }
        val bleFeature = pm.hasSystemFeature(PackageManager.FEATURE_BLUETOOTH_LE)
        val usbManager = context.getSystemService(Context.USB_SERVICE) as? UsbManager
        val usbDevices = try {
            usbManager?.deviceList?.size ?: 0
        } catch (_: SecurityException) {
            0
        }
        val usbHost = pm.hasSystemFeature(PackageManager.FEATURE_USB_HOST)

        return listOf(
            TransportStatus(
                "Bluetooth LE / GATT",
                bleFeature && adapter != null,
                if (bluetoothEnabled) "BLE tersedia; Bluetooth aktif." else "BLE tersedia; aktifkan Bluetooth untuk scan."
            ),
            TransportStatus(
                "Bluetooth Classic / SPP",
                adapter != null,
                if (adapter != null) "Adapter Bluetooth tersedia. SPP belum diuji dan memerlukan UUID/protokol Stellar." else "Adapter Bluetooth tidak tersedia."
            ),
            TransportStatus(
                "USB Host",
                usbHost,
                if (usbHost) "$usbDevices peranti USB dikesan. Tiada arahan dihantar." else "Telefon tidak melaporkan sokongan USB Host."
            ),
            TransportStatus(
                "UART / Serial",
                false,
                "Memerlukan antara muka fizikal/USB-serial dan konfigurasi pin atau driver yang disahkan."
            ),
            TransportStatus(
                "Protokol arahan Stellar",
                false,
                "Belum disahkan. UUID, frame format, checksum dan command map perlu dokumentasi atau trafik rujukan yang sah."
            )
        )
    }

    fun androidApiLevel(): Int = Build.VERSION.SDK_INT
}
