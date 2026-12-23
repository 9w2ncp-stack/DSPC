package com.smarttuning.dsp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val logs = mutableStateListOf<String>()
    private val devices = mutableStateListOf<Triple<String, String, Int>>()
    private lateinit var ble: BleDiscoveryManager

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.all { it }
        logs.add("Kebenaran Bluetooth: $granted")
        if (granted) ble.startScan()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        ble = BleDiscoveryManager(
            this,
            { message -> runOnUiThread { logs.add(0, message) } },
            { name, address, rssi ->
                runOnUiThread {
                    val item = Triple(name, address, rssi)
                    val index = devices.indexOfFirst { it.second == address }
                    if (index >= 0) devices[index] = item else devices.add(item)
                }
            }
        )
        setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Text("DSP SMART TUNING PRO", style = MaterialTheme.typography.headlineSmall)
                        Text("AUDIT BUILD 0.1.0 • BLE DISCOVERY ONLY", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(16.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { requestBlePermissionsAndScan() }) { Text("Imbas DSP") }
                            OutlinedButton(onClick = { ble.stopScan() }) { Text("Henti") }
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("Peranti ditemui", style = MaterialTheme.typography.titleMedium)
                        devices.forEach { d ->
                            OutlinedButton(onClick = { ble.connect(d.second) }, modifier = Modifier.fillMaxWidth()) {
                                Text("${d.first} • ${d.second} • ${d.third} dBm")
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                        Text("Log servis & ciri GATT", style = MaterialTheme.typography.titleMedium)
                        LazyColumn(Modifier.weight(1f)) {
                            items(logs) { line ->
                                Text(line, style = MaterialTheme.typography.bodySmall)
                                HorizontalDivider()
                            }
                        }
                        Text("Auto Tune belum diaktifkan sehingga protokol Stellar disahkan.", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    private fun requestBlePermissionsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = needed.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) permissionLauncher.launch(missing.toTypedArray()) else ble.startScan()
    }

    override fun onDestroy() { if (::ble.isInitialized) ble.close(); super.onDestroy() }
}
