package com.smarttuning.dsp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import java.util.UUID

/**
 * BLE discovery only. No characteristic writes are performed.
 * UUIDs were found in the reference APK; their role on Stellar hardware is unverified.
 */
class BleDiscoveryManager(
    private val context: Context,
    private val onLog: (String) -> Unit,
    private val onDeviceFound: (String, String, Int) -> Unit
) {
    private val adapter: BluetoothAdapter? =
        (context.getSystemService(Context.BLUETOOTH_SERVICE) as BluetoothManager).adapter
    private val scanner get() = adapter?.bluetoothLeScanner
    private var gatt: BluetoothGatt? = null

    private val observedUuids = listOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae30-0000-1000-8000-00805f9b34fb")
    )

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val name = result.device.name ?: result.scanRecord?.deviceName ?: "Unknown BLE device"
            onLog("Dikesan: $name • ${result.device.address} • RSSI ${result.rssi} dBm")
            onDeviceFound(name, result.device.address, result.rssi)
        }
        override fun onScanFailed(errorCode: Int) { onLog("Imbasan gagal: kod $errorCode") }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            onLog("GATT status=$status state=$newState")
            if (newState == BluetoothProfile.STATE_CONNECTED) g.discoverServices()
            if (newState == BluetoothProfile.STATE_DISCONNECTED) {
                onLog("Peranti terputus")
                g.close()
                if (gatt === g) gatt = null
            }
        }
        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            onLog("Penemuan servis selesai, status=$status")
            g.services.forEach { service ->
                onLog("SERVICE ${service.uuid}")
                service.characteristics.forEach { characteristic ->
                    val p = characteristic.properties
                    val flags = buildList {
                        if (p and BluetoothGattCharacteristic.PROPERTY_READ != 0) add("READ")
                        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE != 0) add("WRITE")
                        if (p and BluetoothGattCharacteristic.PROPERTY_WRITE_NO_RESPONSE != 0) add("WRITE_NO_RESPONSE")
                        if (p and BluetoothGattCharacteristic.PROPERTY_NOTIFY != 0) add("NOTIFY")
                        if (p and BluetoothGattCharacteristic.PROPERTY_INDICATE != 0) add("INDICATE")
                    }.joinToString(",")
                    onLog("CHAR ${characteristic.uuid} [$flags]")
                    if (characteristic.uuid in observedUuids) onLog("UUID ini turut ditemui dalam APK rujukan")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        val s = scanner ?: run { onLog("Bluetooth LE tidak tersedia atau Bluetooth belum diaktifkan"); return }
        onLog("Imbasan BLE bermula…")
        s.startScan(null, ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(), scanCallback)
    }
    @SuppressLint("MissingPermission")
    fun stopScan() { scanner?.stopScan(scanCallback); onLog("Imbasan dihentikan") }
    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        val device = adapter?.getRemoteDevice(address) ?: run { onLog("Alamat peranti tidak sah"); return }
        gatt?.close()
        gatt = device.connectGatt(context, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
        onLog("Menyambung ke $address…")
    }
    @SuppressLint("MissingPermission")
    fun close() { scanner?.stopScan(scanCallback); gatt?.disconnect(); gatt?.close(); gatt = null }
}
