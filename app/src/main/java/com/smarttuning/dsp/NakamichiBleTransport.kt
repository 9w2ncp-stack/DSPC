package com.smarttuning.dsp

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
import android.bluetooth.BluetoothGattCharacteristic
import android.bluetooth.BluetoothManager
import android.bluetooth.BluetoothProfile
import android.bluetooth.le.ScanCallback
import android.bluetooth.le.ScanFilter
import android.bluetooth.le.ScanResult
import android.bluetooth.le.ScanSettings
import android.content.Context
import android.os.ParcelUuid

/**
 * Nakamichi-only BLE discovery/connection layer.
 *
 * Scans for the AE00 service and reports AE01/AE02 properties when present.
 * It intentionally performs no characteristic writes and does not guess
 * notification setup or command framing.
 */
class NakamichiBleTransport(
    context: Context,
    private val onLog: (String) -> Unit,
    private val onDeviceFound: (BluetoothDevice, Int) -> Unit
) {
    private val appContext = context.applicationContext
    private val adapter: BluetoothAdapter? =
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter

    private var gatt: BluetoothGatt? = null
    private var scanning = false

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            onLog("Nakamichi BLE: ${device.name ?: "Peranti tanpa nama"} • ${device.address} • RSSI ${result.rssi}")
            onDeviceFound(device, result.rssi)
        }

        override fun onScanFailed(errorCode: Int) {
            scanning = false
            onLog("Imbasan Nakamichi gagal: kod $errorCode")
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            onLog("Nakamichi GATT status=$status state=$newState")
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    onLog("Nakamichi disambungkan; membaca senarai servis.")
                    g.discoverServices()
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    onLog("Nakamichi terputus.")
                    g.close()
                    if (gatt === g) gatt = null
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                onLog("Penemuan servis gagal: $status")
                return
            }
            val service = g.getService(NakamichiGattProfile.SERVICE)
            if (service == null) {
                onLog("Servis AE00 tidak ditemui. Peranti ini belum dikenal pasti sebagai profil Nakamichi-K.")
                return
            }
            onLog("Servis Nakamichi AE00 ditemui.")
            NakamichiGattProfile.CHARACTERISTICS.forEach { uuid ->
                val characteristic = service.getCharacteristic(uuid)
                if (characteristic == null) {
                    onLog("Characteristic $uuid tiada.")
                } else {
                    val flags = NakamichiGattProfile.describeProperties(characteristic.properties)
                    onLog("Characteristic $uuid: ${flags.joinToString().ifEmpty { "Tiada property standard" }}")
                }
            }
            onLog("Sambungan berada dalam mod pemeriksaan sahaja; arahan kawalan belum diaktifkan.")
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        val scanner = adapter?.bluetoothLeScanner
        if (scanner == null) {
            onLog("Bluetooth LE tidak tersedia atau Bluetooth belum aktif.")
            return
        }
        if (scanning) return
        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(NakamichiGattProfile.SERVICE))
            .build()
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        scanner.startScan(listOf(filter), settings, scanCallback)
        scanning = true
        onLog("Imbasan khusus servis Nakamichi AE00 bermula.")
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        scanning = false
        onLog("Imbasan Nakamichi dihentikan.")
    }

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice) {
        gatt?.disconnect()
        gatt?.close()
        gatt = device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        onLog("Menyambung ke peranti Nakamichi: ${device.address}")
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        gatt?.disconnect()
    }

    @SuppressLint("MissingPermission")
    fun close() {
        stopScan()
        gatt?.disconnect()
        gatt?.close()
        gatt = null
    }
}
