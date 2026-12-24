package com.smarttuning.dsp

import android.annotation.SuppressLint
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothGatt
import android.bluetooth.BluetoothGattCallback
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
    private val seenDevices = mutableSetOf<String>()

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val device = result.device
            val address = device.address ?: return
            // Avoid flooding the UI with repeated advertisements from one device.
            if (seenDevices.add(address)) {
                onLog("Nakamichi BLE: ${device.name ?: "Peranti tanpa nama"} • $address • RSSI ${result.rssi}")
                onDeviceFound(device, result.rssi)
            }
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach { onScanResult(ScanSettings.CALLBACK_TYPE_ALL_MATCHES, it) }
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
                    if (status != BluetoothGatt.GATT_SUCCESS) {
                        onLog("Sambungan GATT tidak berjaya: status $status")
                        g.disconnect()
                    } else {
                        onLog("Nakamichi disambungkan; membaca senarai servis.")
                        if (!g.discoverServices()) {
                            onLog("Permintaan penemuan servis tidak dapat dimulakan.")
                        }
                    }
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
        if (scanning) return
        val scanner = adapter?.bluetoothLeScanner
        if (scanner == null) {
            onLog("Bluetooth LE tidak tersedia atau Bluetooth belum aktif.")
            return
        }
        val filter = ScanFilter.Builder()
            .setServiceUuid(ParcelUuid(NakamichiGattProfile.SERVICE))
            .build()
        val settings = ScanSettings.Builder()
            .setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY)
            .build()
        try {
            seenDevices.clear()
            scanner.startScan(listOf(filter), settings, scanCallback)
            scanning = true
            onLog("Imbasan khusus servis Nakamichi AE00 bermula.")
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada. Benarkan Nearby devices/Bluetooth dalam tetapan Android.")
        } catch (e: IllegalStateException) {
            onLog("Imbasan tidak dapat dimulakan: ${e.message ?: "keadaan Bluetooth tidak sah"}.")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        try {
            adapter?.bluetoothLeScanner?.stopScan(scanCallback)
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada untuk menghentikan imbasan.")
        } catch (e: IllegalStateException) {
            onLog("Imbasan sudah tidak aktif: ${e.message ?: "keadaan Bluetooth tidak sah"}.")
        } finally {
            scanning = false
            seenDevices.clear()
        }
        onLog("Imbasan Nakamichi dihentikan.")
    }

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice) {
        try {
            gatt?.disconnect()
            gatt?.close()
            gatt = device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            onLog("Menyambung ke peranti Nakamichi: ${device.address}")
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada. Benarkan Nearby devices/Bluetooth dalam tetapan Android.")
        } catch (e: IllegalArgumentException) {
            onLog("Peranti Bluetooth tidak sah: ${e.message ?: "alamat peranti tidak diterima"}.")
        }
    }

    @SuppressLint("MissingPermission")
    fun disconnect() {
        try {
            gatt?.disconnect()
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada untuk memutuskan sambungan.")
        }
    }

    @SuppressLint("MissingPermission")
    fun close() {
        stopScan()
        try {
            gatt?.disconnect()
            gatt?.close()
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada ketika menutup sambungan.")
        } finally {
            gatt = null
        }
    }
}
