package com.smarttuning.dsp

import android.annotation.SuppressLint
import android.bluetooth.*
import android.bluetooth.le.*
import android.content.Context
import java.util.UUID

/**
 * BLE discovery only. No characteristic writes are performed.
 * UUIDs found in the reference APK are observations, not verified Stellar roles.
 */
class BleDiscoveryManager(
    context: Context,
    private val onLog: (String) -> Unit,
    private val onDeviceFound: (String, String, Int) -> Unit
) {
    private val appContext = context.applicationContext
    private val adapter: BluetoothAdapter? =
        (appContext.getSystemService(Context.BLUETOOTH_SERVICE) as? BluetoothManager)?.adapter
    private val scanner get() = adapter?.bluetoothLeScanner
    @Volatile private var scanning = false
    @Volatile private var gatt: BluetoothGatt? = null
    private val seenDevices = mutableSetOf<String>()

    private val observedUuids = setOf(
        UUID.fromString("0000ae01-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae02-0000-1000-8000-00805f9b34fb"),
        UUID.fromString("0000ae30-0000-1000-8000-00805f9b34fb")
    )

    private val scanCallback = object : ScanCallback() {
        override fun onScanResult(callbackType: Int, result: ScanResult) {
            val address = result.device.address ?: return
            synchronized(seenDevices) {
                if (!seenDevices.add(address)) return
            }
            val name = runCatching { result.device.name }.getOrNull()
                ?: result.scanRecord?.deviceName ?: "Unknown BLE device"
            onLog("Dikesan: $name • $address • RSSI ${result.rssi} dBm")
            onDeviceFound(name, address, result.rssi)
        }

        override fun onBatchScanResults(results: MutableList<ScanResult>) {
            results.forEach { onScanResult(ScanSettings.CALLBACK_TYPE_ALL_MATCHES, it) }
        }

        override fun onScanFailed(errorCode: Int) {
            scanning = false
            onLog("Imbasan gagal: kod $errorCode")
        }
    }

    private val gattCallback = object : BluetoothGattCallback() {
        override fun onConnectionStateChange(g: BluetoothGatt, status: Int, newState: Int) {
            onLog("GATT status=$status state=$newState")
            if (status != BluetoothGatt.GATT_SUCCESS) {
                onLog("Sambungan GATT gagal dengan status $status")
                closeGatt(g)
                return
            }
            when (newState) {
                BluetoothProfile.STATE_CONNECTED -> {
                    onLog("BLE disambungkan; mendapatkan senarai servis.")
                    if (!g.discoverServices()) onLog("Permintaan penemuan servis tidak dapat dimulakan.")
                }
                BluetoothProfile.STATE_DISCONNECTED -> {
                    onLog("Peranti terputus")
                    closeGatt(g)
                }
            }
        }

        override fun onServicesDiscovered(g: BluetoothGatt, status: Int) {
            if (status != BluetoothGatt.GATT_SUCCESS) {
                onLog("Penemuan servis gagal: status $status")
                return
            }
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
                    onLog("CHAR ${characteristic.uuid} [${flags.ifEmpty { "TIADA PROPERTY STANDARD" }}]")
                    if (characteristic.uuid in observedUuids) onLog("UUID ini turut ditemui dalam APK rujukan")
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    fun startScan() {
        if (scanning) return
        val activeScanner = scanner ?: run {
            onLog("Bluetooth LE tidak tersedia atau Bluetooth belum diaktifkan")
            return
        }
        try {
            synchronized(seenDevices) { seenDevices.clear() }
            activeScanner.startScan(
                null,
                ScanSettings.Builder().setScanMode(ScanSettings.SCAN_MODE_LOW_LATENCY).build(),
                scanCallback
            )
            scanning = true
            onLog("Imbasan BLE bermula…")
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada. Benarkan Nearby devices/Bluetooth dalam tetapan Android.")
        } catch (error: IllegalStateException) {
            onLog("Imbasan tidak dapat dimulakan: ${error.message ?: "keadaan Bluetooth tidak sah"}")
        }
    }

    @SuppressLint("MissingPermission")
    fun stopScan() {
        if (!scanning) return
        try {
            scanner?.stopScan(scanCallback)
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada untuk menghentikan imbasan.")
        } catch (error: IllegalStateException) {
            onLog("Imbasan sudah tidak aktif: ${error.message ?: "keadaan Bluetooth tidak sah"}")
        } finally {
            scanning = false
        }
        onLog("Imbasan dihentikan")
    }

    @SuppressLint("MissingPermission")
    fun connect(address: String) {
        try {
            val device = adapter?.getRemoteDevice(address) ?: run {
                onLog("Alamat peranti tidak sah")
                return
            }
            gatt?.let { old -> runCatching { old.disconnect() }; runCatching { old.close() } }
            gatt = device.connectGatt(appContext, false, gattCallback, BluetoothDevice.TRANSPORT_LE)
            onLog("Menyambung ke $address…")
        } catch (_: SecurityException) {
            onLog("Kebenaran Bluetooth tiada. Benarkan Nearby devices/Bluetooth dalam tetapan Android.")
        } catch (error: IllegalArgumentException) {
            onLog("Alamat peranti Bluetooth tidak sah: ${error.message ?: "tidak diterima"}")
        }
    }

    @SuppressLint("MissingPermission")
    private fun closeGatt(target: BluetoothGatt) {
        runCatching { target.close() }
        if (gatt === target) gatt = null
    }

    @SuppressLint("MissingPermission")
    fun close() {
        stopScan()
        gatt?.let { active ->
            runCatching { active.disconnect() }
            runCatching { active.close() }
        }
        gatt = null
    }
}
