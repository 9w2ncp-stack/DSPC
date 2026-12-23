package com.smarttuning.dsp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

class MainActivity : ComponentActivity() {
    private val logs = mutableStateListOf<String>()
    private val devices = mutableStateListOf<Triple<String, String, Int>>()
    private val spectrum = mutableStateListOf<Float>().apply { repeat(64) { add(0f) } }
    private var rtaRunning by mutableStateOf(false)
    private var rtaError by mutableStateOf("")
    private lateinit var ble: BleDiscoveryManager
    private var rta: RtaEngine? = null

    private val blePermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { result ->
        val granted = result.values.all { it }
        logs.add("Kebenaran Bluetooth: $granted")
        if (granted) ble.startScan()
    }
    private val micPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startRta() else rtaError = "Kebenaran mikrofon tidak diberikan."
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
                var page by remember { mutableStateOf("DSP") }
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.fillMaxSize().padding(16.dp)) {
                        Text("DSP SMART TUNING PRO", style = MaterialTheme.typography.headlineSmall)
                        Text("BUILD 0.2.0 • BLE + RTA", style = MaterialTheme.typography.labelSmall)
                        Spacer(Modifier.height(12.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(selected = page == "DSP", onClick = { page = "DSP" }, label = { Text("DSP / BLE") })
                            FilterChip(selected = page == "RTA", onClick = { page = "RTA" }, label = { Text("RTA ANALYZER") })
                        }
                        Spacer(Modifier.height(12.dp))
                        if (page == "RTA") {
                            Text("REAL TIME ANALYZER", style = MaterialTheme.typography.titleLarge)
                            Text("Mikrofon telefon • 25 Hz – 18 kHz • 64 jalur spektrum",
                                style = MaterialTheme.typography.bodySmall)
                            Spacer(Modifier.height(12.dp))
                            RtaGraph(spectrum.toList(), Modifier.fillMaxWidth().height(230.dp))
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = { requestMicAndStart() }, enabled = !rtaRunning) { Text("MULA ANALISIS") }
                                OutlinedButton(onClick = { stopRta() }, enabled = rtaRunning) { Text("HENTI") }
                            }
                            if (rtaRunning) Text("Analisis sedang berjalan", color = Color(0xFF65D6A3))
                            if (rtaError.isNotBlank()) Text(rtaError, color = MaterialTheme.colorScheme.error)
                            Spacer(Modifier.height(8.dp))
                            Text("Paparan amplitud relatif, bukan bacaan dB SPL terkalibrasi. Ketepatan dipengaruhi mikrofon dan pemprosesan telefon.",
                                style = MaterialTheme.typography.bodySmall)
                        } else {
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
                                items(logs) { line -> Text(line, style = MaterialTheme.typography.bodySmall); HorizontalDivider() }
                            }
                            Text("Kawalan tulis DSP kekal dikunci sehingga protokol Stellar disahkan.",
                                style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
            }
        }
    }

    private fun requestMicAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            startRta()
        } else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startRta() {
        rtaError = ""
        rta = RtaEngine(
            onSpectrum = { values ->
                runOnUiThread {
                    values.forEachIndexed { index, value -> spectrum[index] = value }
                    rtaRunning = true
                }
            },
            onError = { message -> runOnUiThread { rtaError = message; rtaRunning = false } }
        )
        rtaRunning = true
        rta?.start()
    }

    private fun stopRta() {
        rta?.stop()
        rta = null
        rtaRunning = false
    }

    private fun requestBlePermissionsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) {
            arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
        } else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = needed.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) blePermissionLauncher.launch(missing.toTypedArray()) else ble.startScan()
    }

    override fun onDestroy() {
        stopRta()
        if (::ble.isInitialized) ble.close()
        super.onDestroy()
    }
}

@Composable
private fun RtaGraph(values: List<Float>, modifier: Modifier = Modifier) {
    Canvas(modifier) {
        val count = values.size.coerceAtLeast(1)
        val gap = 2.dp.toPx()
        val barWidth = (size.width - gap * (count - 1)) / count
        for (line in 1..4) {
            val y = size.height * line / 5f
            drawLine(Color.DarkGray, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        values.forEachIndexed { index, value ->
            val height = (value.coerceIn(0f, 1f) * size.height * 0.94f)
            val left = index * (barWidth + gap)
            drawRect(
                color = Color(0xFF42D6A4),
                topLeft = Offset(left, size.height - height),
                size = androidx.compose.ui.geometry.Size(barWidth, height)
            )
        }
    }
}
