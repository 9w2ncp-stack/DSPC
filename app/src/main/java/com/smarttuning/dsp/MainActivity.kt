package com.smarttuning.dsp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.pow
import kotlin.math.sqrt

class MainActivity : ComponentActivity() {
    private val logs = mutableStateListOf<String>()
    private val devices = mutableStateListOf<Triple<String, String, Int>>()
    private val spectrum = mutableStateListOf<Float>().apply { repeat(64) { add(0f) } }
    private val rtaPeakHold = mutableStateListOf<Float>().apply { repeat(64) { add(0f) } }
    private var rtaSmoothingRadius by mutableIntStateOf(1)
    private var rtaPeakEnabled by mutableStateOf(true)
    private var rtaFrozen by mutableStateOf(false)
    private var rtaFrozenSpectrum by mutableStateOf<List<Float>>(emptyList())
    private var rtaAverageStrength by mutableFloatStateOf(0.35f)
    private var rtaAverageValues by mutableStateOf(List(64) { 0f })
    private var rtaRunning by mutableStateOf(false)
    private var rtaError by mutableStateOf("")
    private var autoEq by mutableStateOf(List(31) { 0f })
    private var autoEqReady by mutableStateOf(false)
    private var selectedChannel by mutableIntStateOf(1)
    private var autoEqTarget by mutableStateOf("Flat")
    private var autoEqSensitivity by mutableFloatStateOf(1.0f)
    private var autoEqByChannel by mutableStateOf<Map<Int, List<Float>>>(emptyMap())
    private var autoEqPrevious by mutableStateOf<List<Float>>(emptyList())
    private var eqCopyTargetChannel by mutableIntStateOf(2)
    private var eqSnapshotA by mutableStateOf<List<Float>>(emptyList())
    private var eqSnapshotB by mutableStateOf<List<Float>>(emptyList())
    private var eqUndoStack by mutableStateOf<List<List<Float>>>(emptyList())
    private var eqRedoStack by mutableStateOf<List<List<Float>>>(emptyList())
    private var eqCompareMessage by mutableStateOf("")
    private var autoEqExport by mutableStateOf("")
    private var autoEqMessage by mutableStateOf("")
    private val speakerDistances = mutableStateListOf<String>().apply { repeat(8) { add("0") } }
    private var alignmentResults by mutableStateOf<List<Float>>(emptyList())
    private val speakerMapPositions = mutableStateListOf<Offset>().apply {
        addAll(listOf(
            Offset(0.25f, 0.20f), Offset(0.75f, 0.20f),
            Offset(0.25f, 0.34f), Offset(0.75f, 0.34f),
            Offset(0.20f, 0.73f), Offset(0.80f, 0.73f),
            Offset(0.35f, 0.88f), Offset(0.65f, 0.88f)
        ))
    }
    private var listenerMapPosition by mutableStateOf(Offset(0.5f, 0.48f))
    private var alignmentCarWidthCm by mutableStateOf("160")
    private var alignmentCarLengthCm by mutableStateOf("400")
    private var crossoverProfile by mutableStateOf("Midbass")
    private var hpfText by mutableStateOf("80")
    private var lpfText by mutableStateOf("250")
    private var crossoverSlope by mutableIntStateOf(24)
    private var crossoverSummary by mutableStateOf<CrossoverResult?>(null)
    private var threeWaySubLpf by mutableStateOf("80")
    private var threeWayMidbassHpf by mutableStateOf("80")
    private var threeWayMidbassLpf by mutableStateOf("300")
    private var threeWayMidrangeHpf by mutableStateOf("300")
    private var threeWayMidrangeLpf by mutableStateOf("3500")
    private var threeWayTweeterHpf by mutableStateOf("3500")
    private var threeWaySummary by mutableStateOf<ThreeWayCrossoverResult?>(null)
    private val polarityStates = mutableStateListOf<String>().apply { repeat(8) { add("Belum diuji") } }
    private val polarityChoices = mutableStateListOf<Boolean>().apply { repeat(8) { add(false) } }
    private var polarityNotes by mutableStateOf("")
    private var polaritySelectedChannel by mutableIntStateOf(1)
    private val channelRoles = mutableStateListOf<String>().apply { repeat(8) { add("Tidak ditetapkan") } }
    private val channelPositions = mutableStateListOf<String>().apply { repeat(8) { add("Belum ditetapkan") } }
    private var channelSetupSaved by mutableStateOf(false)
    private var profileName by mutableStateOf("My Tuning")
    private var selectedProfile by mutableStateOf("")
    private var profileMessage by mutableStateOf("")
    private var profileTransferText by mutableStateOf("")
    private var profileNames by mutableStateOf<List<String>>(emptyList())
    private var measurementA by mutableStateOf<List<Float>>(emptyList())
    private var measurementB by mutableStateOf<List<Float>>(emptyList())
    private var measurementLabelA by mutableStateOf("Ukuran A")
    private var measurementLabelB by mutableStateOf("Ukuran B")
    private var measurementMessage by mutableStateOf("")
    private var measurementExport by mutableStateOf("")
    private var masterTuningReport by mutableStateOf("")
    private var peqGain by mutableFloatStateOf(0f)
    private var peqQ by mutableFloatStateOf(1.0f)
    private var peqFc by mutableFloatStateOf(1000f)
    private var peqFilterIndex by mutableIntStateOf(0)
    private var peqMessage by mutableStateOf("")
    private var peqChannelSettings by mutableStateOf<Map<Int, List<Triple<Float, Float, Float>>>>(emptyMap())
    private var eqEditorMode by mutableStateOf("31-Band Graphic EQ")
    private var homeTreble by mutableFloatStateOf(0.5f)
    private var homeMiddle by mutableFloatStateOf(0.5f)
    private var homeBass by mutableFloatStateOf(0.5f)
    private var homeSub by mutableFloatStateOf(0.5f)
    private var homeVolume by mutableFloatStateOf(0.82f)
    private var homeMainSource by mutableStateOf("HiLevel")
    private var homeMixSource by mutableStateOf("OFF")
    private var selectedDevicePreset by mutableIntStateOf(1)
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
        loadChannelSetup()
        loadAlignmentLayout()
        loadMeasurementSnapshots()
        loadAutoEqChannels()
        loadPeqChannels()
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
            val dspColors = lightColorScheme(
                primary = Color(0xFF19A9DF),
                onPrimary = Color.White,
                secondary = Color(0xFF168FBF),
                background = Color.White,
                surface = Color.White,
                surfaceVariant = Color(0xFFF2F4F6),
                onSurface = Color(0xFF20252A),
                onSurfaceVariant = Color(0xFF777F86),
                outline = Color(0xFF42484D)
            )
            MaterialTheme(colorScheme = dspColors) {
                var advanced by remember { mutableStateOf(false) }
                var nav by remember { mutableStateOf("CHANNEL") }
                var mixerTool by remember { mutableStateOf("RTA") }
                var systemTool by remember { mutableStateOf("PROFILES") }
                var workflowStep by remember { mutableIntStateOf(1) }
                Surface(Modifier.fillMaxSize(), color = Color.White) {
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        Row(Modifier.fillMaxWidth().height(62.dp).padding(horizontal = 16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                            Text(if (advanced) navTitle(nav) else "Home",
                                style = MaterialTheme.typography.titleLarge, color = Color(0xFF555B60))
                            if (advanced) TextButton(onClick = { advanced = false }) { Text("⌂ HOME") }
                            else Text("ⓘ", style = MaterialTheme.typography.titleLarge, color = Color.Gray)
                        }
                        HorizontalDivider(color = Color(0xFFE0E3E6))
                        if (!advanced) {
                            HomeScreen(
                                onAdvanced = { advanced = true },
                                onPresetSave = { slot -> selectedDevicePreset = slot; saveProfile("Device Preset $slot") },
                                onPresetLoad = { slot -> selectedDevicePreset = slot; loadProfile("Device Preset $slot") }
                            )
                        } else {
                            Surface(Modifier.fillMaxWidth().weight(1f), color = Color.White) {
                                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                                    .padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text("PANDUAN TUNING • LANGKAH ${workflowStep}/10",
                                        style = MaterialTheme.typography.labelLarge, color = Color(0xFF168FBF))
                                    Spacer(Modifier.height(6.dp))
                                    Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        val workflow = listOf(
                                            "Sambung DSP", "Channel", "Crossover", "Delay", "Phase",
                                            "RTA", "EQ", "Mixer", "Analisis", "Simpan"
                                        )
                                        workflow.forEachIndexed { index, label ->
                                            FilterChip(
                                                selected = workflowStep == index + 1,
                                                onClick = {
                                                    workflowStep = index + 1
                                                    when (index + 1) {
                                                        1 -> { nav = "MIX"; mixerTool = "BLE" }
                                                        2, 3 -> nav = "CHANNEL"
                                                        4 -> nav = "DELAY"
                                                        5 -> { nav = "MIX"; mixerTool = "PHASE" }
                                                        6 -> { nav = "MIX"; mixerTool = "RTA" }
                                                        7 -> nav = "EQ"
                                                        8 -> { nav = "MIX"; mixerTool = "MASTER" }
                                                        9 -> { nav = "MIX"; mixerTool = "MEASURE" }
                                                        10 -> { nav = "PRESETS"; systemTool = "PROFILES" }
                                                    }
                                                },
                                                label = { Text("${index + 1}. $label", fontSize = 11.sp) }
                                            )
                                        }
                                    }
                                    Text(
                                        when (workflowStep) {
                                            1 -> "Sambungkan dan semak peranti DSP."
                                            2 -> "Tetapkan peranan dan kedudukan lapan output."
                                            3 -> "Semak tetapan HPF, LPF dan cerun crossover."
                                            4 -> "Masukkan jarak speaker untuk kiraan time alignment."
                                            5 -> "Semak polariti setiap saluran."
                                            6 -> "Jalankan RTA menggunakan mikrofon telefon."
                                            7 -> "Laraskan Graphic EQ, Parametric EQ atau cadangan Auto EQ."
                                            8 -> "Semak kawalan mixer dan laporan master."
                                            9 -> "Bandingkan bacaan sebelum dan selepas."
                                            else -> "Simpan profil tuning setempat dan buat semakan akhir."
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Color(0xFF777F86)
                                    )
                                    Spacer(Modifier.height(10.dp))
                                    when (nav) {
                                        "CHANNEL" -> {
                                            Text("CHANNEL • 8 OUTPUT", style = MaterialTheme.typography.titleLarge)
                                            ChannelSetupScreen()
                                            CrossoverScreen()
                                        }
                                        "EQ" -> AutoEqScreen()
                                        "DELAY" -> TimeAlignmentScreen()
                                        "MIX" -> {
                                            Text("MIX", style = MaterialTheme.typography.titleLarge)
                                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                                listOf("RTA" to "RTA", "XOVER" to "Crossover", "PHASE" to "Phase",
                                                    "MEASURE" to "Measure", "MASTER" to "Master", "BLE" to "Bluetooth").forEach { item ->
                                                    FilterChip(selected = mixerTool == item.first, onClick = { mixerTool = item.first },
                                                        label = { Text(item.second, fontSize = 11.sp) })
                                                }
                                            }
                                            when (mixerTool) {
                                                "XOVER" -> CrossoverScreen()
                                                "PHASE" -> PolarityScreen()
                                                "MEASURE" -> MeasurementLabScreen()
                                                "MASTER" -> MasterTuningScreen()
                                                "BLE" -> DspScreen()
                                                else -> RtaScreen()
                                            }
                                        }
                                        "PRESETS" -> {
                                            Text("PRESETS", style = MaterialTheme.typography.titleLarge)
                                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                                                FilterChip(selected = systemTool == "PROFILES",
                                                    onClick = { systemTool = "PROFILES" }, label = { Text("Local Preset") })
                                                FilterChip(selected = systemTool == "SETUP",
                                                    onClick = { systemTool = "SETUP" }, label = { Text("Channel Setup") })
                                            }
                                            if (systemTool == "SETUP") ChannelSetupScreen() else ProfileManagerScreen()
                                        }
                                    }
                                }
                            }
                            NavigationBar(Modifier.fillMaxWidth().height(76.dp),
                                containerColor = Color(0xFF292929), contentColor = Color.White, tonalElevation = 0.dp) {
                                val destinations = listOf(
                                    Triple("CHANNEL", "Channel", Icons.Filled.Tune),
                                    Triple("EQ", "EQ", Icons.Filled.Equalizer),
                                    Triple("DELAY", "Delay", Icons.Filled.Settings),
                                    Triple("MIX", "Mix", Icons.Filled.SettingsInputComponent),
                                    Triple("PRESETS", "Presets", Icons.Filled.Settings)
                                )
                                destinations.forEach { item ->
                                    NavigationBarItem(selected = nav == item.first, onClick = { nav = item.first },
                                        icon = { Icon(item.third, contentDescription = item.second, modifier = Modifier.size(23.dp)) },
                                        label = { Text(item.second, fontSize = 11.sp, maxLines = 1) },
                                        alwaysShowLabel = true,
                                        colors = NavigationBarItemDefaults.colors(
                                            selectedIconColor = Color(0xFF19B5E5), selectedTextColor = Color.White,
                                            unselectedIconColor = Color.White, unselectedTextColor = Color.White,
                                            indicatorColor = Color(0xFF3A3A3A)))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    private fun navTitle(nav: String): String = when (nav) {
        "CHANNEL" -> "Channel"
        "EQ" -> "EQ"
        "DELAY" -> "Delay"
        "MIX" -> "Mix"
        else -> "Presets"
    }

    @Composable
    private fun HomeScreen(onAdvanced: () -> Unit, onPresetSave: (Int) -> Unit, onPresetLoad: (Int) -> Unit) {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp, vertical = 12.dp),
            horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text("Device Preset", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF62676B))
            Spacer(Modifier.height(12.dp))
            (1..6).toList().chunked(3).forEach { slots ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    slots.forEach { slot ->
                        OutlinedButton(onClick = { selectedDevicePreset = slot }, modifier = Modifier.weight(1f).height(48.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selectedDevicePreset == slot) Color(0xFF19A9DF) else Color.White,
                                contentColor = if (selectedDevicePreset == slot) Color.White else Color.Gray)) {
                            Text(slot.toString(), style = MaterialTheme.typography.titleMedium)
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(onClick = { onPresetSave(selectedDevicePreset) }, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("Save", color = Color(0xFF19A9DF))
                }
                OutlinedButton(onClick = { onPresetLoad(selectedDevicePreset) }, modifier = Modifier.weight(1f).height(48.dp)) {
                    Text("Load", color = Color(0xFF19A9DF))
                }
            }
            HorizontalDivider(Modifier.padding(vertical = 16.dp), color = Color(0xFFE0E3E6))
            Text("Tone Control", style = MaterialTheme.typography.headlineSmall, color = Color(0xFF62676B))
            HomeLevel("Treble", homeTreble) { homeTreble = it }
            HomeLevel("Middle", homeMiddle) { homeMiddle = it }
            HomeLevel("Bass", homeBass) { homeBass = it }
            HomeLevel("SW", homeSub) { homeSub = it }
            HorizontalDivider(Modifier.padding(vertical = 10.dp), color = Color(0xFFE0E3E6))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    Text("Main source", color = Color.Gray)
                    OutlinedButton(onClick = { homeMainSource = if (homeMainSource == "HiLevel") "AUX" else "HiLevel" },
                        modifier = Modifier.fillMaxWidth()) { Text(homeMainSource, color = Color(0xFF19A9DF)) }
                }
                Column(Modifier.weight(1f)) {
                    Text("Mix source", color = Color.Gray)
                    OutlinedButton(onClick = { homeMixSource = if (homeMixSource == "OFF") "Bluetooth" else "OFF" },
                        modifier = Modifier.fillMaxWidth()) { Text(homeMixSource, color = Color(0xFF19A9DF)) }
                }
            }
            Spacer(Modifier.height(8.dp))
            Text("Main Volume • ${(homeVolume * 100).toInt()}", modifier = Modifier.fillMaxWidth(), color = Color.Gray)
            Slider(value = homeVolume, onValueChange = { homeVolume = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                TextButton(onClick = { homeVolume = (homeVolume - 0.02f).coerceAtLeast(0f) }) { Text("−") }
                Text("◖))", color = Color(0xFF19A9DF), style = MaterialTheme.typography.titleLarge)
                TextButton(onClick = { homeVolume = (homeVolume + 0.02f).coerceAtMost(1f) }) { Text("+") }
            }
            Spacer(Modifier.height(8.dp))
            Button(onClick = onAdvanced, modifier = Modifier.fillMaxWidth().height(62.dp)) {
                Icon(Icons.Filled.Settings, contentDescription = null)
                Spacer(Modifier.width(10.dp))
                Text("Advanced Settings", style = MaterialTheme.typography.titleMedium)
            }
            Text("Kawalan Home ini ialah simulasi setempat sehingga protokol Stellar DSP disahkan.",
                style = MaterialTheme.typography.bodySmall, color = Color.Gray)
        }
    }

    @Composable
    private fun HomeLevel(label: String, value: Float, onValue: (Float) -> Unit) {
        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$label:", color = Color.Gray)
                Text("%+.0f dB".format((value - 0.5f) * 24f), color = Color.Gray)
            }
            Slider(value = value, onValueChange = onValue)
        }
    }

    @Composable
    private fun MasterTuningScreen() {
        Text("MASTER AUTO TUNING • 8 CHANNEL", style = MaterialTheme.typography.titleLarge)
        Text("Gabungan analisis EQ, crossover, jarak dan konfigurasi speaker. Semua hasil ialah cadangan manual.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Button(onClick = {
            masterTuningReport = MasterTuningEngine.analyze(
                spectrum.toList(), speakerDistances.map { it.toFloatOrNull() ?: 0f },
                channelRoles.toList(), channelPositions.toList(), crossoverProfile,
                hpfText.toIntOrNull(), lpfText.toIntOrNull(), crossoverSlope, polarityStates.toList()
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("JANA ANALISIS MASTER") }
        if (masterTuningReport.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(masterTuningReport, style = MaterialTheme.typography.bodyMedium)
        }
        Text("Mikrofon telefon tidak terkalibrasi. Phase akustik memerlukan kaedah pengukuran khusus. Tiada tetapan dihantar ke Stellar DSP.", style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun RtaScreen() {
        Text("REAL TIME ANALYZER", style = MaterialTheme.typography.titleLarge)
        Text("Mikrofon telefon • 25 Hz – 18 kHz • 64 jalur spektrum", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(12.dp))
        val liveValues = if (rtaFrozen && rtaFrozenSpectrum.size == 64) rtaFrozenSpectrum else spectrum.toList()
        val displayValues = smoothRta(liveValues, rtaSmoothingRadius)
        val peakIndex = displayValues.indices.maxByOrNull { displayValues[it] } ?: 0
        val peakFrequency = 25.0 * Math.pow(18000.0 / 25.0, (peakIndex + 0.5) / 64.0)
        val peakLevel = displayValues.getOrElse(peakIndex) { 0f }
        Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
            color = MaterialTheme.colorScheme.surfaceVariant) {
            Row(Modifier.fillMaxWidth().padding(10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                Column {
                    Text("PEAK FREQUENCY", style = MaterialTheme.typography.labelSmall)
                    Text(if (peakLevel > 0.001f) "%.0f Hz".format(peakFrequency) else "--",
                        style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                }
                Column {
                    Text("RELATIVE LEVEL", style = MaterialTheme.typography.labelSmall)
                    Text(if (peakLevel > 0.001f) "%.0f%%".format(peakLevel * 100f) else "--",
                        style = MaterialTheme.typography.titleLarge)
                }
            }
        }
        Spacer(Modifier.height(8.dp))
        RtaGraph(displayValues, Modifier.fillMaxWidth().height(190.dp), if (rtaPeakEnabled) rtaPeakHold.toList() else null)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("25 Hz", style = MaterialTheme.typography.labelSmall)
            Text("1 kHz", style = MaterialTheme.typography.labelSmall)
            Text("18 kHz", style = MaterialTheme.typography.labelSmall)
        }
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { requestMicAndStart() }, enabled = !rtaRunning) { Text("MULA ANALISIS") }
            OutlinedButton(onClick = { stopRta() }, enabled = rtaRunning) { Text("HENTI") }
        }
        Spacer(Modifier.height(8.dp))
        Text("SMOOTHING RTA", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(0, 1, 2).forEach { radius ->
                FilterChip(selected = rtaSmoothingRadius == radius, onClick = { rtaSmoothingRadius = radius },
                    label = { Text(listOf("OFF", "3 BAND", "5 BAND")[radius]) })
            }
        }
        Text("TEMPORAL AVERAGING • %.0f%%".format(rtaAverageStrength * 100f),
            style = MaterialTheme.typography.labelSmall)
        Slider(value = rtaAverageStrength, onValueChange = { rtaAverageStrength = it },
            valueRange = 0.1f..0.9f)
        Text("Nilai rendah lebih stabil; nilai tinggi lebih responsif.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            FilterChip(selected = rtaPeakEnabled, onClick = { rtaPeakEnabled = !rtaPeakEnabled },
                label = { Text(if (rtaPeakEnabled) "PEAK HOLD ON" else "PEAK HOLD OFF") })
            OutlinedButton(onClick = { for (i in rtaPeakHold.indices) rtaPeakHold[i] = 0f }) {
                Text("RESET PEAK")
            }
            OutlinedButton(onClick = {
                if (rtaFrozen) { rtaFrozen = false; rtaFrozenSpectrum = emptyList() }
                else { rtaFrozenSpectrum = spectrum.toList(); rtaFrozen = true }
            }) { Text(if (rtaFrozen) "LIVE" else "FREEZE") }
        }
        if (rtaFrozen) Text("Paparan dibekukan • mikrofon boleh terus berjalan", color = Color(0xFFFFB86B), style = MaterialTheme.typography.bodySmall)
        if (rtaRunning) Text("Analisis sedang berjalan", color = Color(0xFF65D6A3))
        if (rtaError.isNotBlank()) Text(rtaError, color = MaterialTheme.colorScheme.error)
        Spacer(Modifier.height(8.dp))
        Text("Amplitud relatif sahaja, bukan dB SPL terkalibrasi.", style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun AutoEqScreen() {
        val frequencies = listOf(20,25,31,40,50,63,80,100,125,160,200,250,315,400,500,630,800,1000,1250,1600,2000,2500,3150,4000,5000,6300,8000,10000,12500,16000,20000)
        Text("AUTO EQ ADVANCED • 31 BAND", style = MaterialTheme.typography.titleLarge)
        Text("Target curve, cadangan setiap channel, sejarah dan eksport JSON", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            (1..8).forEach { channel ->
                FilterChip(selected = selectedChannel == channel, onClick = {
                    selectedChannel = channel
                    autoEq = autoEqByChannel[channel] ?: List(31) { 0f }
                    autoEqReady = true
                    autoEqPrevious = emptyList()
                    eqUndoStack = emptyList()
                    eqRedoStack = emptyList()
                    val savedPeq = peqChannelSettings[channel]?.getOrNull(peqFilterIndex)
                    peqFc = savedPeq?.first ?: 1000f
                    peqGain = savedPeq?.second ?: 0f
                    peqQ = savedPeq?.third ?: 1f
                }, label = { Text("CH$channel") })
            }
        }
        Spacer(Modifier.height(8.dp))
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            listOf("31-Band Graphic EQ", "Parametric EQ").forEachIndexed { index, mode ->
                SegmentedButton(
                    selected = eqEditorMode == mode,
                    onClick = { eqEditorMode = mode },
                    shape = SegmentedButtonDefaults.itemShape(index, 2)
                ) { Text(if (index == 0) "31-Band" else "Parametric") }
            }
        }

        if (eqEditorMode == "Parametric EQ") {
        Text("PARAMETRIC EQ • MANUAL", style = MaterialTheme.typography.titleMedium)
        Text("CH$selectedChannel • FC minimum 20 Hz • Gain dan Q boleh dilaras manual.",
            style = MaterialTheme.typography.bodySmall)
        Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            (0..7).forEach { filter ->
                FilterChip(selected = peqFilterIndex == filter, onClick = {
                    peqFilterIndex = filter
                    val saved = peqChannelSettings[selectedChannel]?.getOrNull(filter)
                    peqFc = saved?.first ?: 1000f
                    peqGain = saved?.second ?: 0f
                    peqQ = saved?.third ?: 1f
                    peqMessage = ""
                }, label = { Text("PEQ ${filter + 1}") })
            }
        }
        Text("FC • ${if (peqFc >= 1000f) "%.2f kHz".format(peqFc / 1000f) else "%.1f Hz".format(peqFc)}",
            style = MaterialTheme.typography.labelLarge)
        Slider(
            value = kotlin.math.log10(peqFc.coerceIn(20f, 20000f)),
            onValueChange = { peqFc = 10.0.pow(it.toDouble()).toFloat().coerceIn(20f, 20000f) },
            valueRange = kotlin.math.log10(20f)..kotlin.math.log10(20000f),
            steps = 99
        )
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("20 Hz", style = MaterialTheme.typography.labelSmall)
            Text("20 kHz", style = MaterialTheme.typography.labelSmall)
        }
        Text("GAIN • ${if (peqGain >= 0) "+" else ""}${"%.1f".format(peqGain)} dB",
            style = MaterialTheme.typography.labelLarge)
        Slider(value = peqGain, onValueChange = { peqGain = kotlin.math.round(it * 10f) / 10f },
            valueRange = -12f..12f, steps = 239)
        Text("Q • ${"%.2f".format(peqQ)}", style = MaterialTheme.typography.labelLarge)
        Slider(value = peqQ, onValueChange = { peqQ = kotlin.math.round(it * 100f) / 100f },
            valueRange = 0.1f..10f, steps = 989)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(onClick = {
                peqFc = 1000f; peqGain = 0f; peqQ = 1f
            }, modifier = Modifier.weight(1f)) { Text("RESET FILTER") }
            Button(onClick = {
                val current = peqChannelSettings[selectedChannel]?.toMutableList()
                    ?: MutableList(8) { Triple(1000f, 0f, 1f) }
                current[peqFilterIndex] = Triple(peqFc, peqGain, peqQ)
                peqChannelSettings = peqChannelSettings + (selectedChannel to current.toList())
                peqFc = current[peqFilterIndex].first
                peqGain = current[peqFilterIndex].second
                peqQ = current[peqFilterIndex].third
                getSharedPreferences("dsp_parametric_eq", MODE_PRIVATE).edit()
                    .putString("channel_$selectedChannel", JSONArray().apply {
                        current.forEach { (fc, gain, q) ->
                            put(JSONObject().put("fc", fc.toDouble()).put("gain", gain.toDouble()).put("q", q.toDouble()))
                        }
                    }.toString()).apply()
                peqMessage = "PEQ ${peqFilterIndex + 1} CH$selectedChannel disimpan pada telefon."
            }, modifier = Modifier.weight(1f)) { Text("SAVE PEQ") }
        }
        peqChannelSettings[selectedChannel]?.getOrNull(peqFilterIndex)?.let { saved ->
            Text("Tersimpan: FC ${saved.first.toInt()} Hz • Gain ${"%+.1f".format(saved.second)} dB • Q ${"%.2f".format(saved.third)}",
                style = MaterialTheme.typography.bodySmall)
        }
        if (peqMessage.isNotBlank()) Text(peqMessage, color = Color(0xFF65D6A3), style = MaterialTheme.typography.bodySmall)
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        }
        if (eqEditorMode == "31-Band Graphic EQ") {
        Text("TARGET CURVE", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf("Flat", "Warm", "Bright").forEach { target ->
                FilterChip(selected = autoEqTarget == target, onClick = { autoEqTarget = target },
                    label = { Text(target) })
            }
        }
        Text("Kekuatan cadangan: %.1fx".format(autoEqSensitivity), style = MaterialTheme.typography.bodySmall)
        Slider(value = autoEqSensitivity, onValueChange = { autoEqSensitivity = it }, valueRange = 0.5f..1.5f)
        Button(onClick = {
            if (spectrum.any { it > 0f }) {
                autoEqPrevious = autoEqByChannel[selectedChannel] ?: emptyList()
                pushEqHistory()
                autoEq = AutoEqEngine.suggest(spectrum.toList(), autoEqTarget, autoEqSensitivity)
                autoEqReady = true
                autoEqByChannel = autoEqByChannel + (selectedChannel to autoEq)
                getSharedPreferences("dsp_auto_eq_advanced", MODE_PRIVATE).edit()
                    .putString("channel_$selectedChannel", JSONArray(autoEq).toString()).apply()
                autoEqMessage = "Cadangan CH$selectedChannel disimpan pada telefon."
            } else {
                autoEqMessage = "Tiada bacaan RTA. Jalankan RTA sebelum menjana EQ."
            }
        }, modifier = Modifier.fillMaxWidth()) { Text("JANA & SIMPAN CADANGAN") }
        if (autoEqMessage.isNotBlank()) Text(autoEqMessage, color = Color(0xFF65D6A3), style = MaterialTheme.typography.bodySmall)
        if (!autoEqReady) {
            Text("Pilih channel, jalankan RTA, kemudian jana cadangan.", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Cadangan CH$selectedChannel • $autoEqTarget", style = MaterialTheme.typography.titleMedium)
            Text("Had setiap band ±3 dB. Nilai ialah titik mula, bukan ukuran terkalibrasi.", style = MaterialTheme.typography.bodySmall)
            LazyColumn(Modifier.fillMaxWidth().height(230.dp)) {
                items(autoEq.indices.toList()) { index ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                        Text("${frequencies[index]} Hz", modifier = Modifier.width(64.dp), style = MaterialTheme.typography.bodySmall)
                        OutlinedButton(onClick = {
                            applyEqEdit(autoEq.toMutableList().also { it[index] = (it[index] - 0.1f).coerceIn(-3f, 3f) })
                        }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("−") }
                        Text("%+.1f".format(autoEq[index]), modifier = Modifier.width(42.dp),
                            color = if (autoEq[index] < 0) Color(0xFFFFB86B) else Color(0xFF65D6A3))
                        OutlinedButton(onClick = {
                            applyEqEdit(autoEq.toMutableList().also { it[index] = (it[index] + 0.1f).coerceIn(-3f, 3f) })
                        }, contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)) { Text("+") }
                        if (autoEqPrevious.size == 31) {
                            Text("Δ %+.1f".format(autoEq[index] - autoEqPrevious[index]), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    HorizontalDivider()
                }
            }
            if (autoEqPrevious.size == 31) Text("Perbandingan Δ menunjukkan perubahan berbanding cadangan sebelumnya.", style = MaterialTheme.typography.bodySmall)
            Text("EQ CHANNEL TOOLS", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (1..8).filter { it != selectedChannel }.forEach { channel ->
                    FilterChip(selected = eqCopyTargetChannel == channel, onClick = { eqCopyTargetChannel = channel },
                        label = { Text("CH$channel") })
                }
            }
            OutlinedButton(onClick = {
                autoEqByChannel = autoEqByChannel + (eqCopyTargetChannel to autoEq.toList())
                getSharedPreferences("dsp_auto_eq_advanced", MODE_PRIVATE).edit()
                    .putString("channel_$eqCopyTargetChannel", JSONArray(autoEq).toString()).apply()
                eqCompareMessage = "EQ CH$selectedChannel disalin ke CH$eqCopyTargetChannel."
            }, modifier = Modifier.fillMaxWidth()) { Text("COPY EQ KE CH$eqCopyTargetChannel") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { eqSnapshotA = autoEq.toList(); eqCompareMessage = "Snapshot A disimpan." }) { Text("SIMPAN A") }
                OutlinedButton(onClick = { eqSnapshotB = autoEq.toList(); eqCompareMessage = "Snapshot B disimpan." }) { Text("SIMPAN B") }
            }
            if (eqSnapshotA.size == 31 && eqSnapshotB.size == 31) {
                val meanDelta = eqSnapshotA.indices.map { kotlin.math.abs(eqSnapshotB[it] - eqSnapshotA[it]) }.average()
                Text("A/B Compare • purata beza %.2f dB".format(meanDelta), style = MaterialTheme.typography.bodySmall)
                OutlinedButton(onClick = { applyEqEdit(eqSnapshotA.toList()) }) {
                    Text("PULIHKAN SNAPSHOT A")
                }
            }
            if (eqCompareMessage.isNotBlank()) Text(eqCompareMessage, color = Color(0xFF65D6A3), style = MaterialTheme.typography.bodySmall)
            Text("PELARASAN MANUAL • langkah 0.1 dB • had ±3 dB", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { undoEq() }, enabled = eqUndoStack.isNotEmpty()) { Text("UNDO") }
                OutlinedButton(onClick = { redoEq() }, enabled = eqRedoStack.isNotEmpty()) { Text("REDO") }
            }
            OutlinedButton(onClick = {
                autoEqByChannel = autoEqByChannel + (selectedChannel to autoEq)
                getSharedPreferences("dsp_auto_eq_advanced", MODE_PRIVATE).edit()
                    .putString("channel_$selectedChannel", JSONArray(autoEq).toString()).apply()
                autoEqMessage = "Pelarasan manual CH$selectedChannel disimpan."
            }, modifier = Modifier.fillMaxWidth()) { Text("SIMPAN PELARASAN MANUAL") }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = {
                    applyEqEdit(List(31) { 0f })
                    autoEqReady = false
                    getSharedPreferences("dsp_auto_eq_advanced", MODE_PRIVATE).edit()
                        .putString("channel_$selectedChannel", JSONArray(autoEq).toString()).apply()
                }) { Text("RESET CH") }
                OutlinedButton(onClick = {
                    val json = JSONObject()
                    json.put("format", "DSP-SMART-TUNING-AUTO-EQ")
                    json.put("version", 2)
                    json.put("target", autoEqTarget)
                    json.put("sensitivity", autoEqSensitivity.toDouble())
                    val channels = JSONObject()
                    autoEqByChannel.toSortedMap().forEach { (ch, values) -> channels.put("CH$ch", JSONArray(values)) }
                    json.put("channels", channels)
                    autoEqExport = json.toString(2)
                    autoEqMessage = "Eksport JSON tersedia di ruangan teks."
                }) { Text("EXPORT JSON") }
            }
            if (autoEqExport.isNotBlank()) {
                OutlinedTextField(value = autoEqExport, onValueChange = { autoEqExport = it },
                    modifier = Modifier.fillMaxWidth(), label = { Text("JSON Auto EQ") }, minLines = 3, maxLines = 6)
            }
        }
        Text("Cadangan disimpan secara setempat mengikut channel. Warm/Bright ialah bentuk sasaran pilihan pengguna, bukan penilaian kualiti bunyi. Mikrofon telefon tidak terkalibrasi; EQ tidak dihantar ke DSP.", style = MaterialTheme.typography.bodySmall)
        }
    }

    @Composable
    private fun TimeAlignmentScreen() {
        Text("TIME ALIGNMENT PRO • VISUAL STAGE", style = MaterialTheme.typography.titleLarge)
        Text("Tarik ikon CH1–CH8 ke kedudukan speaker. Tarik ikon pendengar untuk mengubah titik fokus bunyi.",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedTextField(value = alignmentCarWidthCm, onValueChange = {
                if (it.length <= 5 && it.all(Char::isDigit)) alignmentCarWidthCm = it
            }, modifier = Modifier.weight(1f), label = { Text("Lebar kabin (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
            OutlinedTextField(value = alignmentCarLengthCm, onValueChange = {
                if (it.length <= 5 && it.all(Char::isDigit)) alignmentCarLengthCm = it
            }, modifier = Modifier.weight(1f), label = { Text("Panjang kabin (cm)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        }
        Spacer(Modifier.height(8.dp))
        BoxWithConstraints(
            Modifier.fillMaxWidth().height(420.dp)
                .background(Color(0xFF101820), RoundedCornerShape(20.dp))
                .padding(12.dp)
        ) {
            val mapWidth = maxWidth
            val mapHeight = maxHeight
            Canvas(Modifier.fillMaxSize()) {
                val carLeft = size.width * 0.12f
                val carTop = size.height * 0.025f
                val carWidth = size.width * 0.76f
                val carHeight = size.height * 0.95f
                drawRoundRect(Color(0xFF263746), Offset(carLeft, carTop),
                    Size(carWidth, carHeight), cornerRadius = CornerRadius(46f, 46f))
                drawRoundRect(Color(0xFF17232D), Offset(size.width * 0.20f, size.height * 0.16f),
                    Size(size.width * 0.60f, size.height * 0.67f), cornerRadius = CornerRadius(34f, 34f))
                drawRoundRect(Color(0xFF354B5C), Offset(size.width * 0.25f, size.height * 0.18f),
                    Size(size.width * 0.50f, size.height * 0.20f), cornerRadius = CornerRadius(24f, 24f))
                drawRoundRect(Color(0xFF354B5C), Offset(size.width * 0.25f, size.height * 0.61f),
                    Size(size.width * 0.50f, size.height * 0.17f), cornerRadius = CornerRadius(20f, 20f))
                drawRoundRect(Color(0xFF536A79), Offset(size.width * 0.18f, size.height * 0.04f),
                    Size(size.width * 0.64f, size.height * 0.08f), cornerRadius = CornerRadius(20f, 20f))
                drawRoundRect(Color(0xFF536A79), Offset(size.width * 0.18f, size.height * 0.86f),
                    Size(size.width * 0.64f, size.height * 0.08f), cornerRadius = CornerRadius(20f, 20f))
                drawLine(Color(0xFF607D8B), Offset(size.width * 0.5f, size.height * 0.15f),
                    Offset(size.width * 0.5f, size.height * 0.84f), 2f)
            }
            Text("DEPAN / CERMIN HADAPAN", modifier = Modifier.align(androidx.compose.ui.Alignment.TopCenter),
                color = Color.White, fontSize = 10.sp)
            Text("BELAKANG", modifier = Modifier.align(androidx.compose.ui.Alignment.BottomCenter),
                color = Color.White, fontSize = 10.sp)
            speakerMapPositions.forEachIndexed { index, point ->
                Box(
                    Modifier.offset(x = mapWidth * point.x - 19.dp, y = mapHeight * point.y - 19.dp)
                        .size(38.dp).background(Color(0xFF00A8E8), CircleShape)
                        .pointerInput(index, point) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val current = speakerMapPositions[index]
                                speakerMapPositions[index] = Offset(
                                    (current.x + dragAmount.x / size.width).coerceIn(0.08f, 0.92f),
                                    (current.y + dragAmount.y / size.height).coerceIn(0.08f, 0.92f)
                                )
                                alignmentResults = emptyList()
                                saveAlignmentLayout()
                            }
                        },
                    contentAlignment = androidx.compose.ui.Alignment.Center
                ) {
                    Text("CH${index + 1}", color = Color.White, fontSize = 10.sp,
                        style = MaterialTheme.typography.labelSmall)
                }
            }
            Box(
                Modifier.offset(x = mapWidth * listenerMapPosition.x - 21.dp,
                    y = mapHeight * listenerMapPosition.y - 21.dp)
                    .size(42.dp).background(Color(0xFFFF9F43), CircleShape)
                    .pointerInput(listenerMapPosition) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            listenerMapPosition = Offset(
                                (listenerMapPosition.x + dragAmount.x / size.width).coerceIn(0.10f, 0.90f),
                                (listenerMapPosition.y + dragAmount.y / size.height).coerceIn(0.10f, 0.90f)
                            )
                            alignmentResults = emptyList()
                            saveAlignmentLayout()
                        }
                    },
                contentAlignment = androidx.compose.ui.Alignment.Center
            ) {
                Text("D", color = Color(0xFF17232D), style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(6.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("● CH1–CH8: Speaker", color = Color(0xFF168FBF), style = MaterialTheme.typography.labelSmall)
            Text("● D: Pendengar", color = Color(0xFFE28A32), style = MaterialTheme.typography.labelSmall)
        }
        Text("Skala kabin ialah anggaran. Masukkan ukuran kabin sebenar untuk kiraan lebih hampir; kedudukan ikon ialah peta relatif, bukan ukuran fizikal automatik.",
            style = MaterialTheme.typography.bodySmall)
        Button(onClick = { calculateMapAlignment() }, modifier = Modifier.fillMaxWidth()) {
            Text("KIRA DELAY DARIPADA PETA")
        }
        OutlinedButton(onClick = {
            for (i in speakerMapPositions.indices) {
                speakerMapPositions[i] = listOf(
                    Offset(0.25f, 0.20f), Offset(0.75f, 0.20f),
                    Offset(0.25f, 0.34f), Offset(0.75f, 0.34f),
                    Offset(0.20f, 0.73f), Offset(0.80f, 0.73f),
                    Offset(0.35f, 0.88f), Offset(0.65f, 0.88f)
                )[i]
            }
            listenerMapPosition = Offset(0.5f, 0.48f)
            alignmentResults = emptyList()
            saveAlignmentLayout()
        }, modifier = Modifier.fillMaxWidth()) { Text("RESET KEDUDUKAN PETA") }

        if (alignmentResults.isNotEmpty()) {
            Text("CADANGAN DELAY • 8 CHANNEL", style = MaterialTheme.typography.titleMedium)
            alignmentResults.forEachIndexed { index, delay ->
                Row(Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("CH${index + 1} • ${"%.1f".format(speakerDistances[index].toFloatOrNull() ?: 0f)} cm")
                    Text("${"%.2f".format(delay)} ms", color = Color(0xFF168FBF))
                }
            }
            OutlinedButton(onClick = { alignmentResults = emptyList() }, modifier = Modifier.fillMaxWidth()) {
                Text("PADAM HASIL KIRAAN")
            }
        }

        HorizontalDivider(Modifier.padding(vertical = 10.dp))
        Text("LARASAN JARAK MANUAL", style = MaterialTheme.typography.titleMedium)
        Text("Pilihan jika jarak diukur menggunakan pita ukur atau alat pengukuran.", style = MaterialTheme.typography.bodySmall)
        (0 until 8).forEach { index ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("CH${index + 1}", modifier = Modifier.width(48.dp))
                OutlinedTextField(
                    value = speakerDistances[index],
                    onValueChange = { value ->
                        if (value.length <= 7 && value.all { it.isDigit() || it == '.' }) {
                            speakerDistances[index] = value
                            alignmentResults = emptyList()
                        }
                    },
                    modifier = Modifier.weight(1f), label = { Text("Jarak (cm)") },
                    singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            }
        }
        OutlinedButton(onClick = {
            val values = speakerDistances.map { it.toFloatOrNull() ?: 0f }
            alignmentResults = TimeAlignmentEngine.calculate(values)
        }, modifier = Modifier.fillMaxWidth()) { Text("KIRA DELAY DARIPADA JARAK MANUAL") }
        Text("Formula: speaker paling jauh menjadi rujukan 0 ms; speaker lain menerima kelewatan relatif berdasarkan perbezaan jarak dan kelajuan bunyi anggaran 343 m/s. Hasil ini cadangan sahaja dan belum dihantar ke DSP.",
            style = MaterialTheme.typography.bodySmall)
    }

    private fun calculateMapAlignment() {
        val width = alignmentCarWidthCm.toFloatOrNull()
        val length = alignmentCarLengthCm.toFloatOrNull()
        if (width == null || length == null || width <= 0f || length <= 0f) {
            alignmentResults = emptyList()
            logs.add(0, "Masukkan lebar dan panjang kabin yang sah.")
            return
        }
        val distances = speakerMapPositions.map { point ->
            val dx = (point.x - listenerMapPosition.x) * width
            val dy = (point.y - listenerMapPosition.y) * length
            sqrt(dx * dx + dy * dy)
        }
        distances.forEachIndexed { index, distance -> speakerDistances[index] = "%.1f".format(distance) }
        alignmentResults = TimeAlignmentEngine.calculate(distances)
        saveAlignmentLayout()
    }

    private fun saveAlignmentLayout() {
        val prefs = getSharedPreferences("dsp_time_alignment_layout", MODE_PRIVATE)
        val speakers = JSONArray()
        speakerMapPositions.forEach { point ->
            speakers.put(JSONObject().put("x", point.x.toDouble()).put("y", point.y.toDouble()))
        }
        prefs.edit().putString("speakers", speakers.toString())
            .putFloat("listener_x", listenerMapPosition.x).putFloat("listener_y", listenerMapPosition.y)
            .putString("car_width", alignmentCarWidthCm).putString("car_length", alignmentCarLengthCm).apply()
    }

    private fun loadAlignmentLayout() {
        val prefs = getSharedPreferences("dsp_time_alignment_layout", MODE_PRIVATE)
        val raw = prefs.getString("speakers", null)
        if (!raw.isNullOrBlank()) {
            try {
                val array = JSONArray(raw)
                if (array.length() == 8) for (i in 0 until 8) {
                    val item = array.getJSONObject(i)
                    speakerMapPositions[i] = Offset(
                        item.optDouble("x", speakerMapPositions[i].x.toDouble()).toFloat().coerceIn(0.08f, 0.92f),
                        item.optDouble("y", speakerMapPositions[i].y.toDouble()).toFloat().coerceIn(0.08f, 0.92f)
                    )
                }
            } catch (_: Exception) { }
        }
        listenerMapPosition = Offset(
            prefs.getFloat("listener_x", 0.5f).coerceIn(0.10f, 0.90f),
            prefs.getFloat("listener_y", 0.48f).coerceIn(0.10f, 0.90f)
        )
        alignmentCarWidthCm = prefs.getString("car_width", "160") ?: "160"
        alignmentCarLengthCm = prefs.getString("car_length", "400") ?: "400"
    }


    @Composable
    private fun CrossoverScreen() {
        Text("CROSSOVER DESIGNER PRO", style = MaterialTheme.typography.titleLarge)
        Text("Kalkulator HPF / LPF untuk sistem speaker aktif", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("Tweeter", "Midrange", "Midbass", "Subwoofer").forEach { profile ->
                FilterChip(selected = crossoverProfile == profile, onClick = {
                    crossoverProfile = profile
                    val preset = CrossoverEngine.preset(profile)
                    hpfText = preset.first.toString()
                    lpfText = preset.second.toString()
                    crossoverSummary = null
                }, label = { Text(profile) })
            }
        }
        OutlinedTextField(value = hpfText, onValueChange = {
            if (it.length <= 6 && it.all(Char::isDigit)) hpfText = it
        }, modifier = Modifier.fillMaxWidth(), label = { Text("HPF (Hz), 0 = OFF") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        OutlinedTextField(value = lpfText, onValueChange = {
            if (it.length <= 6 && it.all(Char::isDigit)) lpfText = it
        }, modifier = Modifier.fillMaxWidth(), label = { Text("LPF (Hz), 0 = OFF") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        Text("Slope", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(12, 18, 24, 36, 48).forEach { slope ->
                FilterChip(selected = crossoverSlope == slope, onClick = {
                    crossoverSlope = slope
                    crossoverSummary = null
                }, label = { Text("$slope dB") })
            }
        }
        Button(onClick = {
            crossoverSummary = CrossoverEngine.calculate(
                hpfText.toIntOrNull(), lpfText.toIntOrNull(), crossoverSlope
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("SEMAK CROSSOVER") }
        crossoverSummary?.let { result ->
            if (result.valid) {
                Text("TETAPAN SAH", color = Color(0xFF65D6A3), style = MaterialTheme.typography.titleMedium)
                Text("Profil: $crossoverProfile")
                Text("HPF: ${if (result.hpf == 0) "OFF" else "${result.hpf} Hz"}")
                Text("LPF: ${if (result.lpf == 0) "OFF" else "${result.lpf} Hz"}")
                Text("Slope: $crossoverSlope dB/oct")
            } else Text(result.message, color = MaterialTheme.colorScheme.error)
        }
        Spacer(Modifier.height(18.dp))
        HorizontalDivider()
        Spacer(Modifier.height(10.dp))
        Text("CROSSOVER 3-WAY PRO", style = MaterialTheme.typography.titleLarge)
        Text("Susun titik potong Subwoofer, Midbass, Midrange dan Tweeter untuk sistem aktif 3-way.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        @Composable
        fun frequencyField(label: String, value: String, update: (String) -> Unit) {
            OutlinedTextField(value = value, onValueChange = {
                if (it.length <= 5 && it.all(Char::isDigit)) { update(it); threeWaySummary = null }
            }, modifier = Modifier.fillMaxWidth(), label = { Text(label) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true)
        }
        frequencyField("Subwoofer LPF (Hz)", threeWaySubLpf) { threeWaySubLpf = it }
        frequencyField("Midbass HPF (Hz)", threeWayMidbassHpf) { threeWayMidbassHpf = it }
        frequencyField("Midbass LPF (Hz)", threeWayMidbassLpf) { threeWayMidbassLpf = it }
        frequencyField("Midrange HPF (Hz)", threeWayMidrangeHpf) { threeWayMidrangeHpf = it }
        frequencyField("Midrange LPF (Hz)", threeWayMidrangeLpf) { threeWayMidrangeLpf = it }
        frequencyField("Tweeter HPF (Hz)", threeWayTweeterHpf) { threeWayTweeterHpf = it }
        Button(onClick = {
            threeWaySummary = CrossoverEngine.calculateThreeWay(
                threeWaySubLpf.toIntOrNull(), threeWayMidbassHpf.toIntOrNull(),
                threeWayMidbassLpf.toIntOrNull(), threeWayMidrangeHpf.toIntOrNull(),
                threeWayMidrangeLpf.toIntOrNull(), threeWayTweeterHpf.toIntOrNull(), crossoverSlope
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("ANALISIS 3-WAY") }
        threeWaySummary?.let { result ->
            Text(if (result.valid) "ANALISIS SELESAI" else "PERLU SEMAK",
                color = if (result.valid) Color(0xFF65D6A3) else MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.titleMedium)
            result.messages.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
        }
        Text("Nilai ini titik mula untuk perancangan sahaja. Sahkan julat operasi dan kuasa setiap speaker melalui spesifikasi pengeluar serta pengukuran pada aras selamat. Tiada nilai dihantar ke DSP.", style = MaterialTheme.typography.bodySmall)
        Text("Preset ialah titik mula umum sahaja. Semak spesifikasi speaker dan respons sebenar. Tetapan tidak dihantar ke DSP.", style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun PolarityScreen() {
        Text("PHASE ANALYZER PRO • 8 CHANNEL", style = MaterialTheme.typography.titleLarge)
        Text("Rekod polariti, audit status dan panduan semakan. Tiada arahan dihantar ke DSP.",
            style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        Text("Pilih channel untuk direkodkan", style = MaterialTheme.typography.labelLarge)
        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            (1..8).forEach { ch ->
                FilterChip(selected = polaritySelectedChannel == ch,
                    onClick = { polaritySelectedChannel = ch },
                    label = { Text("CH$ch") })
            }
        }
        val idx = polaritySelectedChannel - 1
        Text("Tetapan semasa CH$polaritySelectedChannel: ${if (polarityChoices[idx]) "180° (terbalik)" else "0° (normal)"}",
            style = MaterialTheme.typography.titleMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = !polarityChoices[idx], onClick = { polarityChoices[idx] = false },
                label = { Text("0° NORMAL") })
            FilterChip(selected = polarityChoices[idx], onClick = { polarityChoices[idx] = true },
                label = { Text("180° REVERSE") })
        }
        Spacer(Modifier.height(8.dp))
        Text("Selepas ujian mono dan semakan bunyi, rekod keputusan channel ini:")
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Button(onClick = { polarityStates[idx] = "Lulus • 0°" }) { Text("SAHKAN 0°") }
            OutlinedButton(onClick = { polarityStates[idx] = "Lulus • 180°" }) { Text("SAHKAN 180°") }
        }
        OutlinedButton(onClick = { polarityStates[idx] = "Belum diuji"; polarityChoices[idx] = false }) {
            Text("RESET CHANNEL")
        }
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = polarityNotes, onValueChange = { polarityNotes = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("Catatan ujian (pilihan)") },
            minLines = 2)
        val phaseSummary = PhaseAnalyzerEngine.summarize(polarityStates.toList())
        Spacer(Modifier.height(8.dp))
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(12.dp)) {
                Text("PHASE ANALYZER PRO • SEMAKAN 8 CHANNEL", style = MaterialTheme.typography.titleMedium)
                Text("Disahkan: ${phaseSummary.confirmed}/8  •  Normal: ${phaseSummary.normal}  •  Reverse: ${phaseSummary.reversed}  •  Belum diuji: ${phaseSummary.pending}")
                Spacer(Modifier.height(4.dp))
                Text(phaseSummary.advice, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary)
                Text("Nota: ini analisis rekod manual, bukan pengukuran fasa akustik. Mikrofon mono telefon tidak boleh menentukan polariti/fasa setiap channel secara berasingan.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }
        Text("RINGKASAN 8 CHANNEL", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.fillMaxWidth().height(190.dp)) {
            items((0 until 8).toList()) { channel ->
                Row(Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("CH${channel + 1}")
                    Text(polarityStates[channel],
                        color = if (polarityStates[channel].startsWith("Lulus")) Color(0xFF65D6A3)
                        else MaterialTheme.colorScheme.onSurface)
                }
                HorizontalDivider()
            }
        }
        Text("Panduan: uji satu speaker pada satu masa menggunakan isyarat ujian yang sesuai dan aras rendah. Pastikan sambungan serta polariti fizikal diperiksa. Gunakan rakaman mikrofon/alat ukur untuk pengesahan fasa; bunyi kuat atau tetapan 180° bukan bukti automatik. Keputusan di sini direkod secara manual dan tidak mengubah DSP.",
            style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun ChannelSetupScreen() {
        Text("8-CHANNEL SYSTEM SETUP", style = MaterialTheme.typography.titleLarge)
        Text("Tetapkan fungsi dan lokasi speaker bagi setiap output DSP.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        LazyColumn(Modifier.fillMaxWidth().height(390.dp)) {
            items((0 until 8).toList()) { index ->
                Text("CHANNEL ${index + 1}", style = MaterialTheme.typography.labelLarge)
                OutlinedTextField(
                    value = channelRoles[index],
                    onValueChange = { value -> if (value.length <= 28) channelRoles[index] = value },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Jenis speaker / fungsi") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = channelPositions[index],
                    onValueChange = { value -> if (value.length <= 36) channelPositions[index] = value },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text("Lokasi speaker") },
                    singleLine = true
                )
                Spacer(Modifier.height(10.dp))
                HorizontalDivider()
            }
        }
        Button(onClick = { saveChannelSetup() }, modifier = Modifier.fillMaxWidth()) {
            Text("SIMPAN KONFIGURASI 8 CHANNEL")
        }
        if (channelSetupSaved) Text("Konfigurasi berjaya disimpan pada telefon ini.", color = Color(0xFF65D6A3))
        OutlinedButton(onClick = {
            for (i in 0 until 8) {
                channelRoles[i] = "Tidak ditetapkan"
                channelPositions[i] = "Belum ditetapkan"
            }
            channelSetupSaved = false
        }, modifier = Modifier.fillMaxWidth()) { Text("RESET SEMUA CHANNEL") }
        Text("Konfigurasi ini ialah peta rujukan untuk tuning. Ia tidak mengubah routing atau tetapan DSP secara automatik.",
            style = MaterialTheme.typography.bodySmall)
    }

    private fun loadChannelSetup() {
        val prefs = getSharedPreferences("dsp_channel_setup", MODE_PRIVATE)
        for (i in 0 until 8) {
            channelRoles[i] = prefs.getString("role_$i", "Tidak ditetapkan") ?: "Tidak ditetapkan"
            channelPositions[i] = prefs.getString("position_$i", "Belum ditetapkan") ?: "Belum ditetapkan"
        }
    }

    private fun saveChannelSetup() {
        val editor = getSharedPreferences("dsp_channel_setup", MODE_PRIVATE).edit()
        for (i in 0 until 8) {
            editor.putString("role_$i", channelRoles[i])
            editor.putString("position_$i", channelPositions[i])
        }
        editor.apply()
        channelSetupSaved = true
    }

    private fun profilePrefs() = getSharedPreferences("dsp_tuning_profiles", MODE_PRIVATE)

    private fun currentProfileJson(): JSONObject {
        val json = JSONObject()
        json.put("version", 1)
        json.put("eq", JSONArray(autoEq))
        json.put("eqReady", autoEqReady)
        json.put("selectedChannel", selectedChannel)
        json.put("autoEqTarget", autoEqTarget)
        json.put("autoEqSensitivity", autoEqSensitivity.toDouble())
        val eqChannels = JSONObject()
        autoEqByChannel.forEach { (ch, values) -> eqChannels.put("CH$ch", JSONArray(values)) }
        json.put("autoEqByChannel", eqChannels)
        json.put("distances", JSONArray(speakerDistances))
        val alignmentMap = JSONArray()
        speakerMapPositions.forEach { point ->
            alignmentMap.put(JSONObject().put("x", point.x.toDouble()).put("y", point.y.toDouble()))
        }
        json.put("alignmentMap", alignmentMap)
        json.put("listenerMap", JSONObject().put("x", listenerMapPosition.x.toDouble())
            .put("y", listenerMapPosition.y.toDouble()))
        json.put("alignmentCarWidthCm", alignmentCarWidthCm)
        json.put("alignmentCarLengthCm", alignmentCarLengthCm)
        json.put("crossoverProfile", crossoverProfile)
        json.put("hpf", hpfText)
        json.put("lpf", lpfText)
        json.put("slope", crossoverSlope)
        json.put("polarityStates", JSONArray(polarityStates))
        json.put("polarityChoices", JSONArray(polarityChoices))
        json.put("polarityNotes", polarityNotes)
        json.put("roles", JSONArray(channelRoles))
        json.put("positions", JSONArray(channelPositions))
        return json
    }

    private fun refreshProfileNames() {
        profileNames = profilePrefs().getStringSet("names", emptySet())?.toList()?.sorted() ?: emptyList()
    }

    private fun saveProfile(name: String): Boolean {
        val clean = name.trim()
        if (clean.isBlank()) { profileMessage = "Masukkan nama profil."; return false }
        val prefs = profilePrefs()
        val names = prefs.getStringSet("names", emptySet())?.toMutableSet() ?: mutableSetOf()
        prefs.edit().putString("profile_$clean", currentProfileJson().toString())
            .putStringSet("names", names.apply { add(clean) }).apply()
        selectedProfile = clean
        refreshProfileNames()
        profileMessage = "Profil '$clean' berjaya disimpan."
        return true
    }

    private fun loadProfile(name: String) {
        try {
            val json = JSONObject(profilePrefs().getString("profile_$name", null) ?: return)
            val eq = json.optJSONArray("eq")
            if (eq != null && eq.length() == 31) autoEq = List(31) { eq.optDouble(it, 0.0).toFloat() }
            autoEqReady = json.optBoolean("eqReady", false)
            selectedChannel = json.optInt("selectedChannel", 1).coerceIn(1, 8)
            autoEqTarget = json.optString("autoEqTarget", "Flat").takeIf { it in listOf("Flat", "Warm", "Bright") } ?: "Flat"
            autoEqSensitivity = json.optDouble("autoEqSensitivity", 1.0).toFloat().coerceIn(0.5f, 1.5f)
            json.optJSONObject("autoEqByChannel")?.let { channels ->
                val restored = mutableMapOf<Int, List<Float>>()
                for (ch in 1..8) {
                    val arr = channels.optJSONArray("CH$ch")
                    if (arr != null && arr.length() == 31) restored[ch] = List(31) { arr.optDouble(it, 0.0).toFloat().coerceIn(-3f, 3f) }
                }
                autoEqByChannel = restored
            }
            json.optJSONArray("distances")?.let { a -> if (a.length() == 8) for (i in 0 until 8) speakerDistances[i] = a.optString(i, "0") }
            json.optJSONArray("alignmentMap")?.let { a -> if (a.length() == 8) for (i in 0 until 8) {
                val item = a.getJSONObject(i)
                speakerMapPositions[i] = Offset(item.optDouble("x", 0.5).toFloat().coerceIn(0.08f, 0.92f),
                    item.optDouble("y", 0.5).toFloat().coerceIn(0.08f, 0.92f))
            } }
            json.optJSONObject("listenerMap")?.let { item ->
                listenerMapPosition = Offset(item.optDouble("x", 0.5).toFloat().coerceIn(0.10f, 0.90f),
                    item.optDouble("y", 0.48).toFloat().coerceIn(0.10f, 0.90f))
            }
            alignmentCarWidthCm = json.optString("alignmentCarWidthCm", alignmentCarWidthCm)
            alignmentCarLengthCm = json.optString("alignmentCarLengthCm", alignmentCarLengthCm)
            saveAlignmentLayout()
            crossoverProfile = json.optString("crossoverProfile", "Midbass")
            hpfText = json.optString("hpf", "80")
            lpfText = json.optString("lpf", "250")
            crossoverSlope = json.optInt("slope", 24)
            json.optJSONArray("polarityStates")?.let { a -> if (a.length() == 8) for (i in 0 until 8) polarityStates[i] = a.optString(i, "Belum diuji") }
            json.optJSONArray("polarityChoices")?.let { a -> if (a.length() == 8) for (i in 0 until 8) polarityChoices[i] = a.optBoolean(i, false) }
            polarityNotes = json.optString("polarityNotes", "")
            json.optJSONArray("roles")?.let { a -> if (a.length() == 8) for (i in 0 until 8) channelRoles[i] = a.optString(i, "Tidak ditetapkan") }
            json.optJSONArray("positions")?.let { a -> if (a.length() == 8) for (i in 0 until 8) channelPositions[i] = a.optString(i, "Belum ditetapkan") }
            crossoverSummary = null
            alignmentResults = emptyList()
            selectedProfile = name
            profileMessage = "Profil '$name' dimuatkan."
        } catch (_: Exception) { profileMessage = "Profil gagal dibaca. Data mungkin rosak." }
    }

    private fun deleteProfile(name: String) {
        val prefs = profilePrefs()
        val names = prefs.getStringSet("names", emptySet())?.toMutableSet() ?: mutableSetOf()
        names.remove(name)
        prefs.edit().remove("profile_$name").putStringSet("names", names).apply()
        if (selectedProfile == name) selectedProfile = ""
        refreshProfileNames()
        profileMessage = "Profil '$name' dipadam."
    }

    @Composable
    private fun ProfileManagerScreen() {
        LaunchedEffect(Unit) { refreshProfileNames() }
        Text("DSP TUNING PROFILE MANAGER", style = MaterialTheme.typography.titleLarge)
        Text("Simpan semua tetapan tuning sebagai profil berasingan pada telefon.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = profileName, onValueChange = { profileName = it.take(40) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Nama profil") }, singleLine = true)
        Button(onClick = { saveProfile(profileName) }, modifier = Modifier.fillMaxWidth()) { Text("SIMPAN PROFIL SEMASA") }
        if (profileMessage.isNotBlank()) Text(profileMessage, color = Color(0xFF65D6A3))
        Text("PROFIL TERSIMPAN (${profileNames.size})", style = MaterialTheme.typography.titleMedium)
        LazyColumn(Modifier.fillMaxWidth().height(190.dp)) {
            items(profileNames) { name ->
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Text(name, style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Button(onClick = { loadProfile(name) }) { Text("LOAD") }
                        OutlinedButton(onClick = {
                            profileName = "${name} Copy"
                            saveProfile(profileName)
                        }) { Text("DUPLICATE") }
                        OutlinedButton(onClick = { deleteProfile(name) }) { Text("DELETE") }
                    }
                    HorizontalDivider()
                }
            }
        }
        Text("EXPORT / IMPORT JSON", style = MaterialTheme.typography.titleMedium)
        OutlinedButton(onClick = { profileTransferText = currentProfileJson().toString(2); profileMessage = "JSON eksport tersedia di ruang teks." },
            modifier = Modifier.fillMaxWidth()) { Text("EXPORT PROFIL SEMASA") }
        OutlinedTextField(value = profileTransferText, onValueChange = { profileTransferText = it },
            modifier = Modifier.fillMaxWidth(), label = { Text("JSON profil untuk import / salin") }, minLines = 4, maxLines = 8)
        OutlinedButton(onClick = {
            try {
                val json = JSONObject(profileTransferText)
                val tempName = profileName.trim().ifBlank { "Imported Profile" }
                val prefs = profilePrefs()
                val names = prefs.getStringSet("names", emptySet())?.toMutableSet() ?: mutableSetOf()
                prefs.edit().putString("profile_$tempName", json.toString())
                    .putStringSet("names", names.apply { add(tempName) }).apply()
                refreshProfileNames()
                loadProfile(tempName)
                profileMessage = "Profil JSON berjaya diimport sebagai '$tempName'."
            } catch (_: Exception) { profileMessage = "JSON tidak sah atau tidak lengkap." }
        }, modifier = Modifier.fillMaxWidth()) { Text("IMPORT JSON") }
        Text("Profil disimpan secara setempat. Eksport JSON boleh disalin secara manual. Import hanya memulihkan medan profil yang disokong. Tiada tetapan dihantar ke DSP.",
            style = MaterialTheme.typography.bodySmall)
    }

    private fun pushEqHistory() {
        if (autoEq.size != 31) return
        eqUndoStack = (eqUndoStack + listOf(autoEq.toList())).takeLast(50)
        eqRedoStack = emptyList()
    }

    private fun applyEqEdit(values: List<Float>) {
        if (values.size != 31) return
        pushEqHistory()
        autoEq = values.map { if (it.isFinite()) (kotlin.math.round(it.coerceIn(-3f, 3f) * 10f) / 10f) else 0f }
        autoEqReady = true
        autoEqByChannel = autoEqByChannel + (selectedChannel to autoEq)
    }

    private fun undoEq() {
        val previous = eqUndoStack.lastOrNull() ?: return
        eqRedoStack = (eqRedoStack + listOf(autoEq.toList())).takeLast(50)
        eqUndoStack = eqUndoStack.dropLast(1)
        autoEq = previous
        autoEqByChannel = autoEqByChannel + (selectedChannel to autoEq)
        autoEqReady = true
    }

    private fun redoEq() {
        val next = eqRedoStack.lastOrNull() ?: return
        eqUndoStack = (eqUndoStack + listOf(autoEq.toList())).takeLast(50)
        eqRedoStack = eqRedoStack.dropLast(1)
        autoEq = next
        autoEqByChannel = autoEqByChannel + (selectedChannel to autoEq)
        autoEqReady = true
    }

    private fun loadAutoEqChannels() {
        val prefs = getSharedPreferences("dsp_auto_eq_advanced", MODE_PRIVATE)
        val restored = mutableMapOf<Int, List<Float>>()
        for (ch in 1..8) {
            val raw = prefs.getString("channel_$ch", null) ?: continue
            try {
                val array = JSONArray(raw)
                if (array.length() == 31) restored[ch] = List(31) {
                    array.optDouble(it, 0.0).toFloat().coerceIn(-3f, 3f)
                }
            } catch (_: Exception) { }
        }
        autoEqByChannel = restored
        autoEq = restored[selectedChannel] ?: List(31) { 0f }
        autoEqReady = true
    }

    private fun loadPeqChannels() {
        val prefs = getSharedPreferences("dsp_parametric_eq", MODE_PRIVATE)
        val restored = mutableMapOf<Int, List<Triple<Float, Float, Float>>>()
        for (ch in 1..8) {
            val raw = prefs.getString("channel_$ch", null) ?: continue
            try {
                val array = JSONArray(raw)
                if (array.length() == 8) {
                    restored[ch] = List(8) { index ->
                        val item = array.getJSONObject(index)
                        Triple(
                            item.optDouble("fc", 1000.0).toFloat().coerceIn(20f, 20000f),
                            item.optDouble("gain", 0.0).toFloat().coerceIn(-12f, 12f),
                            item.optDouble("q", 1.0).toFloat().coerceIn(0.1f, 10f)
                        )
                    }
                }
            } catch (_: Exception) { }
        }
        peqChannelSettings = restored
        restored[selectedChannel]?.getOrNull(peqFilterIndex)?.let { saved ->
            peqFc = saved.first
            peqGain = saved.second
            peqQ = saved.third
        }
    }

    private fun measurementPrefs() = getSharedPreferences("dsp_measurement_snapshots", MODE_PRIVATE)

    private fun loadMeasurementSnapshots() {
        val prefs = measurementPrefs()
        measurementLabelA = prefs.getString("labelA", "Ukuran A") ?: "Ukuran A"
        measurementLabelB = prefs.getString("labelB", "Ukuran B") ?: "Ukuran B"
        measurementA = readSnapshot(prefs.getString("snapshotA", null))
        measurementB = readSnapshot(prefs.getString("snapshotB", null))
    }

    private fun readSnapshot(raw: String?): List<Float> {
        if (raw.isNullOrBlank()) return emptyList()
        return try {
            val array = JSONArray(raw)
            if (array.length() != 64) emptyList()
            else List(64) { array.optDouble(it, 0.0).toFloat().coerceIn(0f, 1f) }
        } catch (_: Exception) { emptyList() }
    }

    private fun saveMeasurementSnapshot(which: String) {
        if (spectrum.none { it > 0f }) {
            measurementMessage = "Tiada bacaan RTA. Jalankan analisis dahulu."
            return
        }
        val values = spectrum.toList()
        val prefs = measurementPrefs()
        val edit = prefs.edit()
        if (which == "A") {
            measurementA = values
            edit.putString("snapshotA", JSONArray(values).toString())
                .putString("labelA", measurementLabelA)
        } else {
            measurementB = values
            edit.putString("snapshotB", JSONArray(values).toString())
                .putString("labelB", measurementLabelB)
        }
        edit.apply()
        measurementMessage = "Ukuran $which disimpan pada telefon."
    }

    private fun exportMeasurementJson(): String {
        val json = JSONObject()
        json.put("format", "DSP-SMART-TUNING-MEASUREMENT")
        json.put("version", 1)
        json.put("labelA", measurementLabelA)
        json.put("labelB", measurementLabelB)
        json.put("snapshotA", JSONArray(measurementA))
        json.put("snapshotB", JSONArray(measurementB))
        return json.toString(2)
    }

    @Composable
    private fun MeasurementLabScreen() {
        val comparison = SoundMeasurementEngine.compare(measurementA, measurementB)
        Text("SOUND MEASUREMENT PRO", style = MaterialTheme.typography.titleLarge)
        Text("Analisis 64 band, perbezaan A/B dan laporan perubahan relatif.", style = MaterialTheme.typography.bodySmall)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(value = measurementLabelA, onValueChange = { measurementLabelA = it.take(24) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Nama ukuran A") }, singleLine = true)
        Button(onClick = { saveMeasurementSnapshot("A") }, modifier = Modifier.fillMaxWidth()) {
            Text("SIMPAN SNAPSHOT A")
        }
        OutlinedTextField(value = measurementLabelB, onValueChange = { measurementLabelB = it.take(24) },
            modifier = Modifier.fillMaxWidth(), label = { Text("Nama ukuran B") }, singleLine = true)
        Button(onClick = { saveMeasurementSnapshot("B") }, modifier = Modifier.fillMaxWidth()) {
            Text("SIMPAN SNAPSHOT B")
        }
        if (measurementMessage.isNotBlank()) Text(measurementMessage, color = Color(0xFF65D6A3))
        if (measurementA.size == 64) {
            Text("$measurementLabelA • SNAPSHOT A", style = MaterialTheme.typography.labelLarge)
            RtaGraph(measurementA, Modifier.fillMaxWidth().height(100.dp))
        }
        if (measurementB.size == 64) {
            Text("$measurementLabelB • SNAPSHOT B", style = MaterialTheme.typography.labelLarge)
            RtaGraph(measurementB, Modifier.fillMaxWidth().height(100.dp))
        }
        if (comparison != null) {
            Spacer(Modifier.height(8.dp))
            Text("ANALISIS PERBANDINGAN", style = MaterialTheme.typography.titleMedium)
            Text("Purata |Δ|: %.3f • Maksimum |Δ|: %.3f".format(comparison.meanAbsoluteDelta, comparison.maxAbsoluteDelta))
            Text("Band meningkat: ${comparison.increased} • Menurun: ${comparison.decreased} • Kekal: ${comparison.unchanged}")
            Text("Perubahan paling ketara", style = MaterialTheme.typography.labelLarge)
            comparison.topChanges.forEach { item ->
                Text("Band ${item.band} • ${item.frequencyLabel}: ${if (item.delta >= 0f) "+" else ""}%.3f".format(item.delta))
            }
            Text("Ringkasan: ${comparison.summary}", style = MaterialTheme.typography.bodyMedium)
        } else {
            Text("Simpan snapshot A dan B untuk membuka analisis perbandingan.", style = MaterialTheme.typography.bodySmall)
        }
        OutlinedButton(onClick = {
            measurementExport = exportMeasurementJson()
            measurementMessage = "Data JSON sedia untuk disalin."
        }, modifier = Modifier.fillMaxWidth()) { Text("EXPORT DATA JSON") }
        if (measurementExport.isNotBlank()) {
            OutlinedTextField(value = measurementExport, onValueChange = { measurementExport = it },
                modifier = Modifier.fillMaxWidth(), label = { Text("JSON eksport") }, minLines = 3, maxLines = 8)
        }
        OutlinedButton(onClick = {
            measurementPrefs().edit().remove("snapshotA").remove("snapshotB").apply()
            measurementA = emptyList()
            measurementB = emptyList()
            measurementExport = ""
            measurementMessage = "Snapshot A dan B dipadam."
        }, modifier = Modifier.fillMaxWidth()) { Text("PADAM SNAPSHOT") }
        Text("Gunakan kedudukan mikrofon, aras bunyi dan sumber audio yang sama. Bacaan telefon ialah amplitud relatif mono, bukan SPL terkalibrasi atau ukuran fasa.",
            style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun DspScreen() {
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
        LazyColumn(Modifier.fillMaxWidth().height(220.dp)) {
            items(logs) { line -> Text(line, style = MaterialTheme.typography.bodySmall); HorizontalDivider() }
        }
        HorizontalDivider(Modifier.padding(vertical = 10.dp))
        Text("PROTOCOL RESEARCH • APK 9W2NCP", style = MaterialTheme.typography.titleMedium)
        Text("Bukti arahan yang ditemui dalam APK. Ini belum disahkan sebagai protokol Stellar dan tidak dihantar ke DSP.",
            style = MaterialTheme.typography.bodySmall)
        Text("UUID diperhatikan", style = MaterialTheme.typography.labelLarge)
        StellarProtocolResearch.observedUuids.forEach { uuid ->
            Text(uuid, style = MaterialTheme.typography.bodySmall)
        }
        StellarProtocolResearch.evidence.forEach { item ->
            Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                Text(item.feature, style = MaterialTheme.typography.labelLarge)
                Text("READ: ${item.readCommand ?: "—"}   WRITE: ${item.writeCommand ?: "—"}",
                    style = MaterialTheme.typography.bodySmall)
                Text(item.verification, style = MaterialTheme.typography.bodySmall)
            }
            HorizontalDivider()
        }
        Spacer(Modifier.height(8.dp))
        Text("EXTENDED COMMAND CATALOG • ${ReferenceProtocolCatalog.commandCount} COMMANDS",
            style = MaterialTheme.typography.titleMedium)
        Text("Senarai arahan tambahan daripada APK rujukan. Paparan katalog sahaja; tiada arahan dihantar ke DSP.",
            style = MaterialTheme.typography.bodySmall)
        ReferenceProtocolCatalog.groups.forEach { group ->
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Text(group.name, style = MaterialTheme.typography.labelLarge)
                group.commands.forEach { command ->
                    Text("• $command", style = MaterialTheme.typography.bodySmall)
                }
                Text(group.status, style = MaterialTheme.typography.labelSmall, color = Color(0xFF777F86))
            }
            HorizontalDivider()
        }
        Text("Perkara belum disahkan", style = MaterialTheme.typography.titleSmall)
        StellarProtocolResearch.unresolvedItems.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall) }
        Text("Mod selamat: tiada paket arahan tulis dihantar. Kawalan DSP kekal dikunci sehingga model dan format protokol disahkan.",
            style = MaterialTheme.typography.bodySmall)
    }

    private fun requestMicAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startRta()
        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startRta() {
        rtaError = ""
        rta = RtaEngine(
            onSpectrum = { values -> runOnUiThread {
                values.forEachIndexed { index, value ->
                    spectrum[index] = value
                    if (value > rtaPeakHold[index]) rtaPeakHold[index] = value
                }
                rtaRunning = true
            } },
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
        val needed = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
            else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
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
private fun smoothRta(values: List<Float>, radius: Int): List<Float> {
    if (values.isEmpty() || radius <= 0) return values
    return values.indices.map { index ->
        val from = (index - radius).coerceAtLeast(0)
        val to = (index + radius).coerceAtMost(values.lastIndex)
        values.subList(from, to + 1).average().toFloat()
    }
}

@Composable
private fun RtaGraph(values: List<Float>, modifier: Modifier = Modifier, peakValues: List<Float>? = null) {
    Canvas(modifier) {
        val count = values.size.coerceAtLeast(1)
        val gap = 2.dp.toPx()
        val barWidth = (size.width - gap * (count - 1)) / count
        for (line in 1..4) {
            val y = size.height * line / 5f
            drawLine(Color.DarkGray, Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        values.forEachIndexed { index, value ->
            val height = value.coerceIn(0f, 1f) * size.height * 0.94f
            val left = index * (barWidth + gap)
            drawRect(Color(0xFF42D6A4), Offset(left, size.height - height),
                androidx.compose.ui.geometry.Size(barWidth, height))
            if (peakValues != null && index < peakValues.size) {
                val peakY = size.height - peakValues[index].coerceIn(0f, 1f) * size.height * 0.94f
                drawLine(Color(0xFFFFB86B), Offset(left, peakY), Offset(left + barWidth, peakY), 2.dp.toPx())
            }
        }
    }
}
