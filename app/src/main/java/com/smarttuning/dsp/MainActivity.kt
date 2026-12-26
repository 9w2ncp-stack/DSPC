package com.smarttuning.dsp

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Done
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.text.input.KeyboardType
import androidx.core.content.ContextCompat
import androidx.compose.runtime.CompositionLocalProvider
import org.json.JSONArray
import org.json.JSONObject
import kotlin.math.pow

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
    private var alignmentTemperatureText by mutableStateOf("20")
    private val channelGainDb = mutableStateListOf<Float>().apply { repeat(8) { add(0f) } }
    private var alignmentResults by mutableStateOf<List<Float>>(emptyList())
    private var alignmentSelectedChannel by mutableIntStateOf(1)
    private var alignmentUnit by mutableStateOf("CM")
    private var alignmentLinkPairs by mutableStateOf(false)
    private var soundstageFocusPosition by mutableStateOf(Offset(0.50f, 0.50f))
    private var soundstageMapScaleCm by mutableStateOf("")
    private var channelSetupSelected by mutableIntStateOf(1)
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
    private val speakerMapPositions = mutableStateListOf<Offset>().apply {
        addAll(listOf(Offset(0.34f,0.22f), Offset(0.66f,0.22f), Offset(0.34f,0.40f), Offset(0.66f,0.40f),
            Offset(0.34f,0.66f), Offset(0.66f,0.66f), Offset(0.40f,0.84f), Offset(0.60f,0.84f)))
    }
    private var driverMapPosition by mutableStateOf(Offset(0.50f,0.52f))
    private var dragDriverMarker by mutableStateOf(false)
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
        loadChannelGains()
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
            var appLanguage by remember {
                mutableStateOf(getSharedPreferences("dsp_ui_preferences", MODE_PRIVATE).getString("language", "ms") ?: "ms")
            }
            var studioMode by remember {
                mutableStateOf(
                    if (getSharedPreferences("dsp_ui_preferences", MODE_PRIVATE).getString("studio_mode", "PRO") == "EASY")
                        StudioMode.EASY else StudioMode.PRO
                )
            }
            // Unified high-contrast dark palette: app surfaces are dark, so all default
            // Material text and controls must use light foreground colors.
            val dspColors = darkColorScheme(
                primary = Color(0xFF20B8E8),
                onPrimary = Color(0xFF061820),
                secondary = Color(0xFF65D6A3),
                onSecondary = Color(0xFF071B14),
                background = Color(0xFF101820),
                onBackground = Color(0xFFF4F7FA),
                surface = Color(0xFF202B36),
                onSurface = Color(0xFFF4F7FA),
                surfaceVariant = Color(0xFF293846),
                onSurfaceVariant = Color(0xFFB8C5D0),
                outline = Color(0xFF526575),
                error = Color(0xFFFF7B72),
                onError = Color(0xFF2A0806)
            )
            val dspShapes = Shapes(
                small = RoundedCornerShape(10.dp),
                medium = RoundedCornerShape(14.dp),
                large = RoundedCornerShape(20.dp)
            )
            CompositionLocalProvider(LocalAppLanguage provides appLanguage) {
            MaterialTheme(colorScheme = dspColors, shapes = dspShapes) {
                var route by remember { mutableStateOf("HOME") }
                var wizardCompleted by remember { mutableStateOf(setOf<Int>()) }
                var returnToWizard by remember { mutableStateOf(false) }
                BackHandler(enabled = route != "HOME") {
                    if (returnToWizard) { route = "AUTO_WIZARD"; returnToWizard = false } else route = "HOME"
                }
                Surface(Modifier.fillMaxSize(), color = Color(0xFF101820)) {
                    Column(Modifier.fillMaxSize().windowInsetsPadding(WindowInsets.safeDrawing)) {
                        StudioTopBar(
                            title = when (route) {
                                "HOME" -> "DSP SMART TUNING PRO"
                                "TOOLS" -> "STUDIO MODULES"
                                "RTA" -> "RTA ANALYZER"
                                "AUTO_EQ" -> "AUTO EQ"
                                "MASTER" -> "MASTER TUNING"
                                "GAIN" -> "LEVEL & GAIN"
                                "CROSSOVER" -> "CROSSOVER DESIGNER"
                                "ALIGNMENT" -> "TIME ALIGNMENT"
                                "PHASE" -> "PHASE / POLARITY"
                                "CHANNEL_SETUP" -> "8-CHANNEL SETUP"
                                "PROFILES" -> "PROFILE MANAGER"
                                "MEASURE" -> "MEASUREMENT LAB"
                                "DSP_CONNECT" -> "DSP CONNECTION"
                                else -> "DSP SMART TUNING PRO"
                            },
                            mode = studioMode,
                            onModeChange = { selected ->
                                studioMode = selected
                                getSharedPreferences("dsp_ui_preferences", MODE_PRIVATE).edit()
                                    .putString("studio_mode", selected.name).apply()
                            },
                            language = if (appLanguage == "ms") "BM | EN" else "EN | BM",
                            onLanguageToggle = {
                                appLanguage = if (appLanguage == "ms") "en" else "ms"
                                getSharedPreferences("dsp_ui_preferences", MODE_PRIVATE).edit()
                                    .putString("language", appLanguage).apply()
                            },
                            onBack = if (route != "HOME") ({ if (returnToWizard) { route = "AUTO_WIZARD"; returnToWizard = false } else route = "HOME" }) else null
                        )
                        when (route) {
                            "HOME" -> StudioDashboard(
                                mode = studioMode,
                                selectedPreset = selectedDevicePreset,
                                onPresetSelect = { slot -> selectedDevicePreset = slot },
                                onPresetSave = { slot -> selectedDevicePreset = slot; saveProfile("Device Preset $slot") },
                                onPresetLoad = { slot -> selectedDevicePreset = slot; loadProfile("Device Preset $slot") },
                                channelRoles = channelRoles.toList(),
                                channelPositions = channelPositions.toList(),
                                speakerDistances = speakerDistances.toList(),
                                polarityStates = polarityStates.toList(),
                                onNavigate = { selected -> route = selected }
                            )
                            "TOOLS" -> ToolHubScreen { selected ->
                                route = selected
                            }
                            "AUTO_WIZARD" -> AutoTuningWizardScreen(completed = wizardCompleted, onCompletedChange = { wizardCompleted = it }, onNavigate = { selected -> returnToWizard = true; route = selected })
                            "RTA" -> RtaScreen()
                            "AUTO_EQ" -> AutoEqScreen()
                            "MASTER" -> MasterTuningScreen()
                            "GAIN" -> GainControlScreen()
                            "CROSSOVER" -> CrossoverScreen()
                            "ALIGNMENT" -> TimeAlignmentScreen()
                            "PHASE" -> PolarityScreen()
                            "CHANNEL_SETUP" -> ChannelSetupScreen()
                            "PROFILES" -> ProfileManagerScreen()
                            "MEASURE" -> MeasurementLabScreen()
                            "DSP_CONNECT" -> DspScreen()
                            else -> ToolHubScreen { route = it }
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
    private fun ToolHubScreen(onSelect: (String) -> Unit) {
        val sections = listOf(
            "ANALISIS & AUTO TUNING" to listOf(
                Triple("AUTO TUNING WIZARD", "Aliran berperingkat: ukur → analisis → cadangan → simpan", "AUTO_WIZARD"),
                Triple("RTA • REAL TIME ANALYZER", "Spektrum mikrofon 64 band • bacaan relatif", "RTA"),
                Triple("AUTO EQ • 31 BAND", "Cadangan EQ mengikut channel", "AUTO_EQ"),
                Triple("MASTER AUTO TUNING", "Analisis gabungan semua tetapan", "MASTER")
            ),
            "REKA BENTUK SISTEM AUDIO" to listOf(
                Triple("CROSSOVER DESIGNER", "HPF / LPF dan reka bentuk 3-way", "CROSSOVER"),
                Triple("TIME ALIGNMENT", "Kiraan kelewatan berdasarkan jarak speaker", "ALIGNMENT"),
                Triple("PHASE / POLARITY", "Rekod dan semak polariti 8 channel", "PHASE"),
                Triple("8-CHANNEL SETUP", "Tetapkan peranan dan lokasi output", "CHANNEL_SETUP")
            ),
            "PROFIL & PENGUKURAN" to listOf(
                Triple("PROFILE MANAGER", "Simpan, muat, eksport dan import profil", "PROFILES"),
                Triple("MEASUREMENT LAB", "Simpan dan banding bacaan RTA A/B", "MEASURE")
            ),
            "SAMBUNGAN PERKAKASAN" to listOf(
                Triple("DSP CONNECTION", "Pilih sasaran DSP dan semak status sambungan", "DSP_CONNECT")
            )
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("PUSAT KAWALAN TUNING", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text("Semua analisis dan penyediaan profil boleh dibuat tanpa DSP disambungkan. Penulisan tetapan perkakasan kekal dikunci sehingga protokol disahkan.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
            sections.forEach { (heading, entries) ->
                Text(heading, style = MaterialTheme.typography.labelLarge, color = Color(0xFF20B8E8))
                entries.forEach { (title, description, route) ->
                    OutlinedButton(onClick = { onSelect(route) }, modifier = Modifier.fillMaxWidth().heightIn(min = 68.dp),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                        Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(title, style = MaterialTheme.typography.titleSmall)
                            Text(description, style = MaterialTheme.typography.bodySmall, color = Color(0xFF9BAAB7))
                        }
                    }
                }
            }
        }
    }

    @Composable
    private fun HomeScreen(onAdvanced: () -> Unit, onPresetSave: (Int) -> Unit, onPresetLoad: (Int) -> Unit) {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text("DSP SMART TUNING PRO", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.onSurface)
                    Text("PUSAT KAWALAN SISTEM AUDIO", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Pilih preset, sambung ke modul tuning dan urus konfigurasi sistem anda.",
                        style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("DEVICE PRESET", style = MaterialTheme.typography.titleMedium)
                        Text("SLOT ${selectedDevicePreset}", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
                    }
                    (1..6).toList().chunked(3).forEach { slots ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            slots.forEach { slot ->
                                OutlinedButton(
                                    onClick = { selectedDevicePreset = slot },
                                    modifier = Modifier.weight(1f).height(52.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        containerColor = if (selectedDevicePreset == slot) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                                        contentColor = if (selectedDevicePreset == slot) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                                    )
                                ) { Text("PRESET $slot", style = MaterialTheme.typography.labelLarge) }
                            }
                        }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = { onPresetSave(selectedDevicePreset) }, modifier = Modifier.weight(1f)) {
                            Text("SIMPAN")
                        }
                        OutlinedButton(onClick = { onPresetLoad(selectedDevicePreset) }, modifier = Modifier.weight(1f)) {
                            Text("MUAT")
                        }
                    }
                }
            }
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("MODUL TUNING", style = MaterialTheme.typography.titleMedium)
                    Text("RTA • AUTO EQ • CROSSOVER • TIME ALIGNMENT", color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onAdvanced, modifier = Modifier.fillMaxWidth().height(54.dp)) {
                        Icon(Icons.Filled.GraphicEq, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("BUKA PUSAT TUNING", style = MaterialTheme.typography.titleSmall)
                    }
                }
            }
            Text("Kawalan tulis ke DSP kekal dikunci sehingga protokol model disahkan.", color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodySmall)
        }
    }

    @Composable
    private fun HomeLevel(label: String, value: Float, onValue: (Float) -> Unit) {
        Column(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("$label:", color = Color(0xFF9BAAB7))
                Text("%+.0f dB".format((value - 0.5f) * 24f), color = Color(0xFF9BAAB7))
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
                hpfText.toIntOrNull(), lpfText.toIntOrNull(), crossoverSlope, polarityStates.toList(),
                alignmentTemperatureText.toFloatOrNull() ?: 20f
            )
        }, modifier = Modifier.fillMaxWidth()) { Text("JANA ANALISIS MASTER") }
        if (masterTuningReport.isNotBlank()) {
            Spacer(Modifier.height(8.dp))
            Text(masterTuningReport, style = MaterialTheme.typography.bodyMedium)
        }
        Text("Mikrofon telefon tidak terkalibrasi. Phase akustik memerlukan kaedah pengukuran khusus. Tiada tetapan dihantar ke Stellar DSP.", style = MaterialTheme.typography.bodySmall)
    }

    @Composable
    private fun GainControlScreen() {
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("LEVEL & GAIN • 8 CHANNEL", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text("Laraskan trim rujukan setiap channel secara kecil dan seimbang. Ini nota tetapan setempat sahaja; tiada arahan dihantar ke DSP.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
            channelGainDb.forEachIndexed { index, gain ->
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B36))) {
                    Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("CH${index + 1} • ${channelRoles[index]}", color = Color.White, style = MaterialTheme.typography.titleSmall)
                            Text("${if (gain >= 0f) "+" else ""}${"%.1f".format(gain)} dB", color = Color(0xFF20B8E8))
                        }
                        Slider(value = gain, onValueChange = { value ->
                            val safe = (kotlin.math.round(value * 10f) / 10f).coerceIn(-12f, 12f)
                            channelGainDb[index] = safe
                            getSharedPreferences("dsp_channel_gain_advisory", MODE_PRIVATE).edit().putFloat("ch_${index + 1}", safe).apply()
                        }, valueRange = -12f..12f, steps = 239)
                    }
                }
            }
            OutlinedButton(onClick = {
                for (i in 0..7) channelGainDb[i] = 0f
                getSharedPreferences("dsp_channel_gain_advisory", MODE_PRIVATE).edit().clear().apply()
            }, modifier = Modifier.fillMaxWidth()) { Text("RESET SEMUA TRIM") }
            Text("Gunakan ukuran aras dan headroom sebenar. Elakkan clipping; nilai ini bukan pengganti gain staging pada perkakasan.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFB86B))
        }
    }

    @Composable
    private fun AutoTuningWizardScreen(completed: Set<Int>, onCompletedChange: (Set<Int>) -> Unit, onNavigate: (String) -> Unit) {
        val stages = listOf(
            Triple("01 • SAMBUNGAN DSP", "Pilih sasaran DSP dan semak status protokol. Jika belum disahkan, gunakan mod analisis tanpa penghantaran tetapan.", "DSP_CONNECT"),
            Triple("02 • SPEAKER & CHANNEL SETUP", "Tetapkan peranan, lokasi dan pemetaan setiap output CH1–CH8.", "CHANNEL_SETUP"),
            Triple("03 • CROSSOVER", "Tetapkan HPF, LPF dan slope mengikut spesifikasi tweeter, midrange, midbass dan subwoofer.", "CROSSOVER"),
            Triple("04 • POLARITY CHECK", "Semak polariti setiap channel dan rekod keputusan. Fasa akustik memerlukan alat ukuran khusus.", "PHASE"),
            Triple("05 • TIME ALIGNMENT", "Masukkan jarak sebenar setiap speaker ke posisi pendengar dan suhu persekitaran.", "ALIGNMENT"),
            Triple("06 • RTA MEASUREMENT", "Letakkan mikrofon pada posisi pendengar, jalankan RTA dan tunggu bacaan stabil.", "RTA"),
            Triple("07 • AUTO EQ 31-BAND", "Jana cadangan EQ mengikut channel daripada bacaan RTA. Semak setiap band secara konservatif.", "AUTO_EQ"),
            Triple("08 • LEVEL & GAIN", "Semak trim aras setiap channel. Nilai disimpan sebagai rujukan tempatan sahaja.", "GAIN"),
            Triple("09 • FINAL TUNING REPORT", "Jalankan analisis akhir untuk menyemak EQ, crossover, delay, channel dan polarity.", "MASTER"),
            Triple("10 • SIMPAN PROFIL", "Simpan profil akhir pada telefon dan eksport salinan jika diperlukan.", "PROFILES")
        )
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("AUTO TUNING • PANDUAN MULA HINGGA SIAP", style = MaterialTheme.typography.titleLarge)
            Text("Ikut nombor 01 hingga 09 mengikut turutan. Jangan lompat ke Master Analysis sebelum semua tetapan asas disemak. Selepas setiap modul, kembali ke sini dan tandakan SELESAI.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            LinearProgressIndicator(progress = { completed.size / stages.size.toFloat() }, modifier = Modifier.fillMaxWidth())
            Text("${completed.size} / ${stages.size} langkah selesai",
                style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            stages.forEachIndexed { index, stage ->
                Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium,
                    color = if (index == completed.size && index !in completed) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.surface,
                    border = androidx.compose.foundation.BorderStroke(1.dp,
                        if (index == completed.size && index !in completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline)) {
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(stage.first, style = MaterialTheme.typography.titleSmall,
                                color = if (index == completed.size && index !in completed) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface)
                            Text(if (index in completed) "SELESAI" else if (index == completed.size) "LANGKAH SETERUSNYA" else "MENUNGGU",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (index in completed) Color(0xFF65D6A3) else MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(stage.second, style = MaterialTheme.typography.bodySmall)
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { onNavigate(stage.third) }, modifier = Modifier.weight(1f)) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (index == completed.size) "MULA LANGKAH INI" else "BUKA MODUL")
                            }
                            OutlinedButton(onClick = {
                                onCompletedChange(if (index in completed) completed - index else completed + index)
                            }) {
                                Icon(if (index in completed) Icons.Filled.CheckCircle else Icons.Filled.Done, contentDescription = null)
                                Spacer(Modifier.width(4.dp))
                                Text(if (index in completed) "BATAL" else "SELESAI")
                            }
                        }
                    }
                }
            }
            HorizontalDivider()
            Text("SELEPAS LANGKAH 10", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Text("Profil akhir disimpan sebagai tetapan cadangan. Uji bunyi dan buat pelarasan kecil secara manual. Penulisan tetapan ke DSP Stellar atau Nakamichi hanya akan dibuka selepas protokol, readback dan ujian hardware bagi model berkenaan disahkan.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text("Nota: bacaan mikrofon telefon ialah bacaan relatif, bukan SPL terkalibrasi. Auto phase memerlukan pengukuran khusus. Wizard ini belum menghantar tetapan ke hardware.",
                style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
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
            listOf("Flat", "Warm", "Bright", "Rock", "Pop", "Jazz", "Classical", "Acoustic", "Vocal", "Electronic").forEach { target ->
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
        val index = alignmentSelectedChannel - 1
        val selectedDistanceCm = speakerDistances[index].toFloatOrNull()?.coerceIn(0f, 500f) ?: 0f
        val displayDistance = when (alignmentUnit) {
            "INCH" -> selectedDistanceCm / 2.54f
            "MS" -> selectedDistanceCm / 34.3f
            else -> selectedDistanceCm
        }
        val displayMax = when (alignmentUnit) { "INCH" -> 196.85f; "MS" -> 14.58f; else -> 500f }
        val displayUnit = when (alignmentUnit) { "MS" -> "ms (jarak setara)"; "INCH" -> "inch"; else -> "cm" }
        val channelTitle = channelRoles[index].takeIf { it != "Tidak ditetapkan" } ?: listOf(
            "Tweeter", "Tweeter", "Midrange", "Midrange", "Midbass", "Midbass", "Subwoofer", "Subwoofer"
        )[index]
        val channelPosition = channelPositions[index].takeIf { it != "Belum ditetapkan" } ?: listOf(
            "Depan kiri", "Depan kanan", "Depan kiri", "Depan kanan",
            "Depan kiri", "Depan kanan", "Subwoofer / Boot", "Subwoofer / Boot"
        )[index]
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("TIME ALIGNMENT PRO", color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text("3-WAY ACTIVE • 8 CHANNEL • MANUAL MAPPING", color = Color(0xFF20B8E8), style = MaterialTheme.typography.labelLarge)
            Text("Pilih channel pada peta kabin. Masukkan jarak sebenar dari setiap speaker ke kedudukan pendengar.", color = Color(0xFFB8C5D0))
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B36))) {
                Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("UNIT PENGUKURAN", color = Color.White, style = MaterialTheme.typography.labelLarge)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("MS", "CM", "INCH").forEach { unit ->
                            FilterChip(selected = alignmentUnit == unit, onClick = { alignmentUnit = unit },
                                label = { Text(unit) })
                        }
                    }
                    Text("MS memaparkan jarak setara berdasarkan kelajuan bunyi. Pengiraan dalaman menggunakan jarak cm dan pelarasan suhu.", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(value = alignmentTemperatureText, onValueChange = { raw -> if (raw.length <= 6 && raw.all { it.isDigit() || it == '.' || it == '-' }) { alignmentTemperatureText = raw; alignmentResults = emptyList() } }, modifier = Modifier.fillMaxWidth(), label = { Text("Suhu persekitaran (°C)") }, singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                }
            }
            CarTopView(selectedChannel = alignmentSelectedChannel,
                onSelect = { alignmentSelectedChannel = it },
                labels = (1..8).map { "CH$it" },
                distanceLabels = (1..8).map { channel ->
                    val cm = speakerDistances[channel - 1].toFloatOrNull()?.coerceIn(0f, 500f) ?: 0f
                    val value = when (alignmentUnit) { "INCH" -> cm / 2.54f; "MS" -> cm / 34.3f; else -> cm }
                    "%.1f".format(value)
                },
                unitLabel = when (alignmentUnit) { "MS" -> "MS"; "INCH" -> "IN"; else -> "CM" },
                speakerPositions = speakerMapPositions.toList(),
                onSpeakerPositionChange = { channel, point ->
                    if (channel in 0..7) {
                        speakerMapPositions[channel] = point
                        saveCabinMapPositions()
                    }
                },
                driverPosition = driverMapPosition,
                onDriverPositionChange = { point ->
                    driverMapPosition = point
                    saveCabinMapPositions()
                },
                dragDriver = dragDriverMarker,
                onDragDriverChange = { dragDriverMarker = it })
            SoundstageDragControl(
                focus = soundstageFocusPosition,
                onFocusChange = { soundstageFocusPosition = it },
                onReset = {
                    soundstageFocusPosition = Offset(0.50f, 0.50f)
                }
            )
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B36))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("KALIBRASI SKALA PETA", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(
                        value = soundstageMapScaleCm,
                        onValueChange = { raw -> if (raw.length <= 10 && raw.all { it.isDigit() || it == '.' }) soundstageMapScaleCm = raw },
                        modifier = Modifier.fillMaxWidth(),
                        label = { Text("cm bagi 1.0 unit koordinat peta") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    Text("Isi hanya selepas ukuran fizikal lebar/panjang kawasan peta dibuat. Jangan masukkan anggaran.", color = Color(0xFFFFB86B), style = MaterialTheme.typography.bodySmall)
                }
            }
            val soundstageCalculation = SoundstageAlignmentEngine.calculate(
                speakerPositions = speakerMapPositions.toList(),
                focusPosition = soundstageFocusPosition,
                mapCentimetresPerUnit = soundstageMapScaleCm.toFloatOrNull() ?: 0f
            )
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B36))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("KIRAAN SOUNDSTAGE • 8 CHANNEL", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(soundstageCalculation.message, color = if (soundstageCalculation.calibrated) Color(0xFF65D6A3) else Color(0xFFFFB86B), style = MaterialTheme.typography.bodySmall)
                    if (soundstageCalculation.calibrated) {
                        soundstageCalculation.delaysMs.forEachIndexed { channel, delay ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("CH${channel + 1} • %.1f cm".format(soundstageCalculation.distancesCm[channel]), color = Color(0xFFB8C5D0))
                                Text("%.3f ms".format(delay), color = Color(0xFF65D6A3))
                            }
                        }
                    } else {
                        Text("Lengkapkan ukuran dan kalibrasi skala sebelum delay boleh dikira.", color = Color(0xFFB8C5D0))
                    }
                    Text("PENGHANTARAN DSP: DIKUNCI — protokol Stellar/Nakamichi belum disahkan.", color = Color(0xFFFFB86B), style = MaterialTheme.typography.bodySmall)
                }
            }
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF293846))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("CH$alignmentSelectedChannel • $channelTitle", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    Text(channelPosition, color = Color(0xFF20B8E8), style = MaterialTheme.typography.bodySmall)
                    OutlinedTextField(
                        value = if (speakerDistances[index].isBlank()) "" else "%.2f".format(displayDistance),
                        onValueChange = { raw ->
                            if (raw.length <= 9 && raw.all { it.isDigit() || it == '.' }) {
                                val entered = raw.toFloatOrNull()
                                if (entered != null) {
                                    val cm = when (alignmentUnit) { "INCH" -> entered * 2.54f; "MS" -> entered * 34.3f; else -> entered }
                                    speakerDistances[index] = cm.coerceIn(0f, 500f).toString()
                                    alignmentResults = emptyList()
                                    if (alignmentLinkPairs) {
                                        val paired = if (index % 2 == 0) index + 1 else index - 1
                                        if (paired in 0..7) speakerDistances[paired] = speakerDistances[index]
                                    }
                                } else if (raw.isEmpty()) {
                                    speakerDistances[index] = "0"
                                    alignmentResults = emptyList()
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth(), label = { Text("Jarak ke pendengar ($displayUnit)") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                            focusedLabelColor = Color(0xFF65D6A3), unfocusedLabelColor = Color(0xFFB8C5D0),
                            focusedBorderColor = Color(0xFF20B8E8), unfocusedBorderColor = Color(0xFF9BAAB7),
                            cursorColor = Color(0xFF65D6A3)))
                    Slider(value = displayDistance.coerceIn(0f, displayMax),
                        onValueChange = { value ->
                            val cm = when (alignmentUnit) { "INCH" -> value * 2.54f; "MS" -> value * 34.3f; else -> value }
                            speakerDistances[index] = cm.toString()
                            alignmentResults = emptyList()
                            if (alignmentLinkPairs) {
                                val paired = if (index % 2 == 0) index + 1 else index - 1
                                if (paired in 0..7) speakerDistances[paired] = cm.toString()
                            }
                        }, valueRange = 0f..displayMax)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("0", color = Color(0xFFB8C5D0))
                        Text("%.2f %s".format(displayDistance, displayUnit), color = Color(0xFF65D6A3))
                        Text("%.0f".format(displayMax), color = Color(0xFFB8C5D0))
                    }
                    Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                        Checkbox(checked = alignmentLinkPairs, onCheckedChange = { alignmentLinkPairs = it })
                        Text("LINK PASANGAN L/R", color = Color.White)
                    }
                    Text("Pemetaan speaker boleh diubah melalui 8-Channel System Setup. Nilai jarak disimpan berasingan bagi setiap channel.", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { if (alignmentSelectedChannel > 1) alignmentSelectedChannel-- }, modifier = Modifier.weight(1f)) { Text("SEBELUM") }
                        OutlinedButton(onClick = { if (alignmentSelectedChannel < 8) alignmentSelectedChannel++ }, modifier = Modifier.weight(1f)) { Text("SETERUSNYA") }
                    }
                }
            }
            Text("RINGKASAN DELAY • 8 CHANNEL", color = Color.White, style = MaterialTheme.typography.titleMedium)
            (0 until 8).chunked(2).forEach { pair ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    pair.forEach { ch ->
                        Card(Modifier.weight(1f).clickable { alignmentSelectedChannel = ch + 1 },
                            colors = CardDefaults.cardColors(containerColor = if (alignmentSelectedChannel == ch + 1) Color(0xFF16495C) else Color(0xFF293846))) {
                            Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                Text("CH${ch + 1}", color = Color(0xFF20B8E8), style = MaterialTheme.typography.labelLarge)
                                Text(channelRoles[ch].takeIf { it != "Tidak ditetapkan" } ?: listOf("Tweeter","Tweeter","Midrange","Midrange","Midbass","Midbass","Subwoofer","Subwoofer")[ch],
                                    color = Color.White, style = MaterialTheme.typography.bodySmall)
                                Text("${speakerDistances[ch]} cm", color = Color(0xFF65D6A3), style = MaterialTheme.typography.titleSmall)
                                Text(if (alignmentResults.size == 8) "%.3f ms".format(alignmentResults[ch]) else "Belum dikira",
                                    color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
            Button(onClick = {
                alignmentResults = TimeAlignmentEngine.calculate(speakerDistances.map { it.toFloatOrNull() ?: 0f }, alignmentTemperatureText.toFloatOrNull() ?: 20f)
            }, modifier = Modifier.fillMaxWidth()) { Text("KIRA DELAY 8 CHANNEL") }
            if (alignmentResults.size == 8) {
                Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF202B36))) {
                    Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("HASIL KIRAAN DELAY (ms)", color = Color.White, style = MaterialTheme.typography.titleMedium)
                        alignmentResults.forEachIndexed { ch, delay ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("CH${ch + 1}", color = Color(0xFFB8C5D0))
                                Text("%.3f ms".format(delay), color = Color(0xFF65D6A3))
                            }
                        }
                        OutlinedButton(onClick = { alignmentResults = emptyList() }) { Text("PADAM HASIL KIRAAN") }
                    }
                }
            }
            Text("Kiraan teori menggunakan kelajuan bunyi 343 m/s dan jarak relatif kepada speaker paling jauh. Sahkan melalui pengukuran dan pendengaran. Nilai belum dihantar ke DSP.", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
        }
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
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("8-CHANNEL SYSTEM SETUP", color = Color.White, style = MaterialTheme.typography.titleLarge)
            Text("Pilih kedudukan speaker pada gambaran kabin kereta. Tetapkan fungsi dan lokasinya.", color = Color(0xFFB8C5D0))
            CarTopView(selectedChannel = channelSetupSelected,
                onSelect = { channelSetupSelected = it },
                labels = (1..8).map { "CH$it" },
                distanceLabels = List(8) { "0.0" },
                unitLabel = "CM",
                speakerPositions = speakerMapPositions.toList(),
                onSpeakerPositionChange = { channel, point ->
                    if (channel in 0..7) {
                        speakerMapPositions[channel] = point
                        saveCabinMapPositions()
                    }
                },
                driverPosition = driverMapPosition,
                onDriverPositionChange = { point ->
                    driverMapPosition = point
                    saveCabinMapPositions()
                },
                dragDriver = dragDriverMarker,
                onDragDriverChange = { dragDriverMarker = it })
            Card(colors = CardDefaults.cardColors(containerColor = Color(0xFF293846))) {
                Column(Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    val index = channelSetupSelected - 1
                    Text("SALURAN DIPILIH • CH$channelSetupSelected", color = Color.White, style = MaterialTheme.typography.titleMedium)
                    OutlinedTextField(value = channelRoles[index], onValueChange = { if (it.length <= 28) channelRoles[index] = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Jenis speaker / fungsi") }, singleLine = true)
                    Text("PILIH FUNGSI", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.labelLarge)
                    listOf("Tweeter", "Midrange", "Midbass", "Subwoofer", "Full Range").chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { role -> FilterChip(selected = channelRoles[index].equals(role, true), onClick = { channelRoles[index] = role }, label = { Text(role) }) } }
                    }
                    OutlinedTextField(value = channelPositions[index], onValueChange = { if (it.length <= 36) channelPositions[index] = it }, modifier = Modifier.fillMaxWidth(), label = { Text("Lokasi speaker") }, singleLine = true)
                    Text("PILIH LOKASI", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.labelLarge)
                    listOf("Depan kiri", "Depan kanan", "Belakang kiri", "Belakang kanan", "Tengah / Dashboard", "Subwoofer / Boot").chunked(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { row.forEach { location -> FilterChip(selected = channelPositions[index].equals(location, true), onClick = { channelPositions[index] = location }, label = { Text(location) }) } }
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        OutlinedButton(onClick = { if (channelSetupSelected > 1) channelSetupSelected-- }) { Text("SEBELUM") }
                        OutlinedButton(onClick = { if (channelSetupSelected < 8) channelSetupSelected++ }) { Text("SETERUSNYA") }
                    }
                }
            }
            Text("RINGKASAN PEMETAAN", color = Color.White, style = MaterialTheme.typography.titleMedium)
            (0 until 8).forEach { index ->
                Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = if (channelSetupSelected == index + 1) Color(0xFF16495C) else Color(0xFF293846))) {
                    Row(Modifier.fillMaxWidth().clickable { channelSetupSelected = index + 1 }.padding(12.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text("CH${index + 1} • ${channelRoles[index]}", color = Color.White)
                            Text(channelPositions[index], color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
                        }
                        Text("EDIT", color = Color(0xFF65D6A3))
                    }
                }
            }
            Button(onClick = { saveChannelSetup() }, modifier = Modifier.fillMaxWidth()) { Text("SIMPAN KONFIGURASI 8 CHANNEL") }
            if (channelSetupSaved) Text("Konfigurasi berjaya disimpan pada telefon ini.", color = Color(0xFF65D6A3))
            OutlinedButton(onClick = {
                for (i in 0 until 8) { channelRoles[i] = "Tidak ditetapkan"; channelPositions[i] = "Belum ditetapkan" }
                channelSetupSaved = false
            }, modifier = Modifier.fillMaxWidth()) { Text("RESET SEMUA CHANNEL") }
            Text("Konfigurasi ini ialah peta rujukan untuk tuning. Ia tidak mengubah routing atau tetapan DSP secara automatik.", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
        }
    }

    private fun loadChannelSetup() {
        val prefs = getSharedPreferences("dsp_channel_setup", MODE_PRIVATE)
        val defaultRoles = listOf("Tweeter", "Tweeter", "Midrange", "Midrange", "Midbass", "Midbass", "Subwoofer", "Subwoofer")
        val defaultPositions = listOf("Depan kiri", "Depan kanan", "Depan kiri", "Depan kanan",
            "Depan kiri", "Depan kanan", "Subwoofer / Boot", "Subwoofer / Boot")
        for (i in 0 until 8) {
            channelRoles[i] = prefs.getString("role_$i", defaultRoles[i]) ?: defaultRoles[i]
            channelPositions[i] = prefs.getString("position_$i", defaultPositions[i]) ?: defaultPositions[i]
        }
        val mapJson = prefs.getString("speaker_map_positions", null)
        if (mapJson != null) try {
            val array = JSONArray(mapJson)
            if (array.length() == 8) for (i in 0 until 8) {
                val item = array.optJSONObject(i) ?: continue
                speakerMapPositions[i] = Offset(item.optDouble("x", 0.5).toFloat().coerceIn(0.04f,0.96f),
                    item.optDouble("y", 0.5).toFloat().coerceIn(0.03f,0.97f))
            }
        } catch (_: Exception) { }
        val driverJson = prefs.getString("driver_map_position", null)
        if (driverJson != null) try {
            val item = JSONObject(driverJson)
            driverMapPosition = Offset(item.optDouble("x",0.5).toFloat().coerceIn(0.04f,0.96f),
                item.optDouble("y",0.52).toFloat().coerceIn(0.03f,0.97f))
        } catch (_: Exception) { }
    }

    private fun saveCabinMapPositions() {
        val editor = getSharedPreferences("dsp_channel_setup", MODE_PRIVATE).edit()
        editor.putString("speaker_map_positions", JSONArray().apply {
            speakerMapPositions.forEach { point ->
                put(JSONObject().put("x",point.x.toDouble()).put("y",point.y.toDouble()))
            }
        }.toString())
        editor.putString("driver_map_position", JSONObject().put("x",driverMapPosition.x.toDouble())
            .put("y",driverMapPosition.y.toDouble()).toString())
        editor.apply()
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

    private fun loadChannelGains() {
        val prefs = getSharedPreferences("dsp_channel_gain_advisory", MODE_PRIVATE)
        for (index in 0..7) channelGainDb[index] = prefs.getFloat("ch_${index + 1}", 0f).coerceIn(-12f, 12f)
    }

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
        val peqChannels = JSONObject()
        peqChannelSettings.forEach { (ch, filters) ->
            peqChannels.put("CH$ch", JSONArray().apply {
                filters.forEach { (fc, gain, q) ->
                    put(JSONObject().put("fc", fc.toDouble()).put("gain", gain.toDouble()).put("q", q.toDouble()))
                }
            })
        }
        json.put("peqByChannel", peqChannels)
        json.put("distances", JSONArray(speakerDistances))
        json.put("channelGainDb", JSONArray(channelGainDb))
        json.put("alignmentTemperatureC", alignmentTemperatureText)
        json.put("crossoverProfile", crossoverProfile)
        json.put("hpf", hpfText)
        json.put("lpf", lpfText)
        json.put("slope", crossoverSlope)
        json.put("polarityStates", JSONArray(polarityStates))
        json.put("polarityChoices", JSONArray(polarityChoices))
        json.put("polarityNotes", polarityNotes)
        json.put("roles", JSONArray(channelRoles))
        json.put("positions", JSONArray(channelPositions))
        json.put("speakerMapPositions", JSONArray().apply {
            speakerMapPositions.forEach { point ->
                put(JSONObject().put("x",point.x.toDouble()).put("y",point.y.toDouble()))
            }
        })
        json.put("driverMapPosition", JSONObject().put("x",driverMapPosition.x.toDouble())
            .put("y",driverMapPosition.y.toDouble()))
        // Three-way crossover values are stored independently from the single-channel crossover.
        json.put("threeWaySubLpf", threeWaySubLpf)
        json.put("threeWayMidbassHpf", threeWayMidbassHpf)
        json.put("threeWayMidbassLpf", threeWayMidbassLpf)
        json.put("threeWayMidrangeHpf", threeWayMidrangeHpf)
        json.put("threeWayMidrangeLpf", threeWayMidrangeLpf)
        json.put("threeWayTweeterHpf", threeWayTweeterHpf)
        // Home controls are local simulation state; persist them without implying hardware writes.
        json.put("homeTreble", homeTreble.toDouble())
        json.put("homeMiddle", homeMiddle.toDouble())
        json.put("homeBass", homeBass.toDouble())
        json.put("homeSub", homeSub.toDouble())
        json.put("homeVolume", homeVolume.toDouble())
        json.put("homeMainSource", homeMainSource)
        json.put("homeMixSource", homeMixSource)
        return json
    }

    private fun refreshProfileNames() {
        profileNames = profilePrefs().getStringSet("names", emptySet())?.toList()?.sorted() ?: emptyList()
    }

    private fun saveProfile(name: String): Boolean {
        val clean = name.trim()
        if (clean.isBlank()) { profileMessage = "Masukkan nama profil."; return false }
        if (clean.length > 40) { profileMessage = "Nama profil maksimum 40 aksara."; return false }
        val snapshot = currentProfileJson()
        val validationError = validateProfileJson(snapshot)
        if (validationError != null) {
            profileMessage = "Profil tidak disimpan: $validationError"
            return false
        }
        val prefs = profilePrefs()
        val names = prefs.getStringSet("names", emptySet())?.toMutableSet() ?: mutableSetOf()
        val saved = prefs.edit()
            .putString("profile_$clean", snapshot.toString())
            .putStringSet("names", names.apply { add(clean) })
            .commit()
        if (!saved) {
            profileMessage = "Profil gagal disimpan ke storan telefon."
            return false
        }
        selectedProfile = clean
        refreshProfileNames()
        profileMessage = "Profil '$clean' berjaya disimpan."
        return true
    }

    private fun loadProfile(name: String) {
        try {
            val raw = profilePrefs().getString("profile_$name", null) ?: run {
                profileMessage = "Profil '$name' tidak ditemui."
                return
            }
            val json = JSONObject(raw)
            val validationError = validateProfileJson(json)
            if (validationError != null) {
                profileMessage = "Profil '$name' tidak dimuatkan: $validationError"
                return
            }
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
            json.optJSONObject("peqByChannel")?.let { channels ->
                val restoredPeq = mutableMapOf<Int, List<Triple<Float, Float, Float>>>()
                val peqEditor = getSharedPreferences("dsp_parametric_eq", MODE_PRIVATE).edit()
                for (ch in 1..8) {
                    val arr = channels.optJSONArray("CH$ch") ?: continue
                    if (arr.length() == 8) {
                        val filters = List(8) { index ->
                            val item = arr.optJSONObject(index) ?: JSONObject()
                            Triple(
                                item.optDouble("fc", 1000.0).toFloat().coerceIn(20f, 20000f),
                                item.optDouble("gain", 0.0).toFloat().coerceIn(-12f, 12f),
                                item.optDouble("q", 1.0).toFloat().coerceIn(0.1f, 10f)
                            )
                        }
                        restoredPeq[ch] = filters
                        peqEditor.putString("channel_$ch", JSONArray().apply {
                            filters.forEach { (fc, gain, q) ->
                                put(JSONObject().put("fc", fc.toDouble()).put("gain", gain.toDouble()).put("q", q.toDouble()))
                            }
                        }.toString())
                    }
                }
                peqChannelSettings = restoredPeq
                peqEditor.apply()
                val selectedPeq = restoredPeq[selectedChannel]?.getOrNull(peqFilterIndex)
                peqFc = selectedPeq?.first ?: 1000f
                peqGain = selectedPeq?.second ?: 0f
                peqQ = selectedPeq?.third ?: 1f
            }
            json.optJSONArray("distances")?.let { a -> if (a.length() == 8) for (i in 0 until 8) speakerDistances[i] = a.optString(i, "0") }
            json.optJSONArray("channelGainDb")?.let { a -> if (a.length() == 8) for (i in 0 until 8) channelGainDb[i] = a.optDouble(i, 0.0).toFloat().coerceIn(-12f, 12f) }
            alignmentTemperatureText = json.optString("alignmentTemperatureC", "20").take(6)
            crossoverProfile = json.optString("crossoverProfile", "Midbass")
            hpfText = json.optString("hpf", "80")
            lpfText = json.optString("lpf", "250")
            crossoverSlope = json.optInt("slope", 24)
            json.optJSONArray("polarityStates")?.let { a -> if (a.length() == 8) for (i in 0 until 8) polarityStates[i] = a.optString(i, "Belum diuji") }
            json.optJSONArray("polarityChoices")?.let { a -> if (a.length() == 8) for (i in 0 until 8) polarityChoices[i] = a.optBoolean(i, false) }
            polarityNotes = json.optString("polarityNotes", "")
            json.optJSONArray("roles")?.let { a -> if (a.length() == 8) for (i in 0 until 8) channelRoles[i] = a.optString(i, "Tidak ditetapkan") }
            json.optJSONArray("positions")?.let { a -> if (a.length() == 8) for (i in 0 until 8) channelPositions[i] = a.optString(i, "Belum ditetapkan") }
            json.optJSONArray("speakerMapPositions")?.let { a ->
                if (a.length() == 8) for (i in 0 until 8) {
                    val item = a.optJSONObject(i) ?: continue
                    speakerMapPositions[i] = Offset(item.optDouble("x",0.5).toFloat().coerceIn(0.04f,0.96f),
                        item.optDouble("y",0.5).toFloat().coerceIn(0.03f,0.97f))
                }
            }
            json.optJSONObject("driverMapPosition")?.let { item ->
                driverMapPosition = Offset(item.optDouble("x",0.5).toFloat().coerceIn(0.04f,0.96f),
                    item.optDouble("y",0.52).toFloat().coerceIn(0.03f,0.97f))
            }
            saveCabinMapPositions()
            // Older profiles remain valid; missing three-way fields keep the app defaults.
            fun restoreFrequency(key: String, fallback: String): String {
                val value = json.optString(key, fallback).toIntOrNull() ?: return fallback
                return value.coerceIn(0, 20000).toString()
            }
            threeWaySubLpf = restoreFrequency("threeWaySubLpf", "80")
            threeWayMidbassHpf = restoreFrequency("threeWayMidbassHpf", "80")
            threeWayMidbassLpf = restoreFrequency("threeWayMidbassLpf", "300")
            threeWayMidrangeHpf = restoreFrequency("threeWayMidrangeHpf", "300")
            threeWayMidrangeLpf = restoreFrequency("threeWayMidrangeLpf", "3500")
            threeWayTweeterHpf = restoreFrequency("threeWayTweeterHpf", "3500")
            homeTreble = json.optDouble("homeTreble", 0.5).toFloat().coerceIn(0f, 1f)
            homeMiddle = json.optDouble("homeMiddle", 0.5).toFloat().coerceIn(0f, 1f)
            homeBass = json.optDouble("homeBass", 0.5).toFloat().coerceIn(0f, 1f)
            homeSub = json.optDouble("homeSub", 0.5).toFloat().coerceIn(0f, 1f)
            homeVolume = json.optDouble("homeVolume", 0.82).toFloat().coerceIn(0f, 1f)
            homeMainSource = json.optString("homeMainSource", "HiLevel")
                .takeIf { it in listOf("HiLevel", "AUX") } ?: "HiLevel"
            homeMixSource = json.optString("homeMixSource", "OFF")
                .takeIf { it in listOf("OFF", "Bluetooth") } ?: "OFF"
            crossoverSummary = null
            threeWaySummary = null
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

    /**
     * Validate imported profiles before writing them to SharedPreferences.
     * Optional fields remain optional for backwards compatibility with older exports.
     */
    private fun validateProfileJson(json: JSONObject): String? {
        if (json.optInt("version", -1) != 1) return "Versi profil tidak disokong."
        val eq = json.optJSONArray("eq") ?: return "Data EQ 31-band tiada."
        if (eq.length() != 31) return "Data EQ mesti mengandungi 31 band."
        for (i in 0 until eq.length()) {
            val value = eq.optDouble(i, Double.NaN)
            if (!value.isFinite() || value !in -3.0..3.0) return "Nilai EQ tidak sah pada band ${i + 1}."
        }
        if (json.has("eqReady") && json.opt("eqReady") !is Boolean) return "Status EQ tidak sah."
        if (json.has("selectedChannel")) {
            val channel = json.optInt("selectedChannel", -1)
            if (channel !in 1..8) return "Channel pilihan mesti antara 1 hingga 8."
        }
        if (json.has("autoEqTarget") && json.optString("autoEqTarget") !in listOf("Flat", "Warm", "Bright")) {
            return "Target curve Auto EQ tidak disokong."
        }
        if (json.has("autoEqSensitivity")) {
            val sensitivity = json.optDouble("autoEqSensitivity", Double.NaN)
            if (!sensitivity.isFinite() || sensitivity !in 0.5..1.5) return "Sensitiviti Auto EQ tidak sah."
        }
        if (json.has("autoEqByChannel") && json.optJSONObject("autoEqByChannel") == null) {
            return "Struktur Auto EQ channel tidak sah."
        }
        json.optJSONObject("autoEqByChannel")?.let { channels ->
            for (ch in 1..8) channels.optJSONArray("CH$ch")?.let { values ->
                if (values.length() != 31) return "Data Auto EQ CH$ch mesti mempunyai 31 band."
                for (i in 0 until values.length()) {
                    val value = values.optDouble(i, Double.NaN)
                    if (!value.isFinite() || value !in -3.0..3.0) return "Nilai Auto EQ CH$ch tidak sah."
                }
            }
        }
        if (json.has("peqByChannel") && json.optJSONObject("peqByChannel") == null) {
            return "Struktur Parametric EQ channel tidak sah."
        }
        json.optJSONObject("peqByChannel")?.let { channels ->
            for (ch in 1..8) channels.optJSONArray("CH$ch")?.let { filters ->
                if (filters.length() != 8) return "Data PEQ CH$ch mesti mempunyai 8 filter."
                for (i in 0 until filters.length()) {
                    val filter = filters.optJSONObject(i) ?: return "Filter PEQ CH$ch tidak sah."
                    val fc = filter.optDouble("fc", Double.NaN)
                    val gain = filter.optDouble("gain", Double.NaN)
                    val q = filter.optDouble("q", Double.NaN)
                    if (!fc.isFinite() || fc !in 20.0..20000.0 ||
                        !gain.isFinite() || gain !in -12.0..12.0 ||
                        !q.isFinite() || q !in 0.1..10.0) return "Parameter PEQ CH$ch tidak sah."
                }
            }
        }
        listOf("distances", "polarityStates", "polarityChoices", "roles", "positions").forEach { key ->
            if (json.has(key)) {
                val array = json.optJSONArray(key) ?: return "Medan $key bukan senarai yang sah."
                if (array.length() != 8) return "Medan $key mesti mempunyai 8 item."
                for (i in 0 until array.length()) {
                    when (key) {
                        "distances" -> {
                            val distance = array.optString(i).toFloatOrNull()
                            if (distance == null || !distance.isFinite() || distance !in 0f..1000f) {
                                return "Jarak speaker pada channel ${i + 1} mesti antara 0 hingga 1000 cm."
                            }
                        }
                        "polarityChoices" -> if (array.opt(i) !is Boolean) return "Pilihan polariti mesti bernilai boolean."
                        else -> if (array.opt(i) !is String) return "Item $key mesti berbentuk teks."
                    }
                }
            }
        }
        if (json.has("slope") && json.optInt("slope", -1) !in listOf(12, 18, 24, 36, 48)) {
            return "Crossover slope tidak disokong."
        }
        listOf("hpf", "lpf", "threeWaySubLpf", "threeWayMidbassHpf", "threeWayMidbassLpf",
            "threeWayMidrangeHpf", "threeWayMidrangeLpf", "threeWayTweeterHpf").forEach { key ->
            if (json.has(key)) {
                val value = json.optString(key).toIntOrNull()
                if (value == null || value !in 0..20000) return "Frekuensi $key mesti antara 0 hingga 20000 Hz."
            }
        }
        listOf("homeTreble", "homeMiddle", "homeBass", "homeSub", "homeVolume").forEach { key ->
            if (json.has(key)) {
                val value = json.optDouble(key, Double.NaN)
                if (!value.isFinite() || value !in 0.0..1.0) return "Nilai $key tidak sah."
            }
        }
        if (json.has("homeMainSource") && json.optString("homeMainSource") !in listOf("HiLevel", "AUX")) {
            return "Sumber audio utama tidak disokong."
        }
        if (json.has("homeMixSource") && json.optString("homeMixSource") !in listOf("OFF", "Bluetooth")) {
            return "Sumber audio campuran tidak disokong."
        }
        return null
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
                val validationError = validateProfileJson(json)
                require(validationError == null) { validationError ?: "Profil tidak sah." }
                val tempName = profileName.trim().ifBlank { "Imported Profile" }
                val prefs = profilePrefs()
                val names = prefs.getStringSet("names", emptySet())?.toMutableSet() ?: mutableSetOf()
                val saved = prefs.edit().putString("profile_$tempName", json.toString())
                    .putStringSet("names", names.apply { add(tempName) }).commit()
                check(saved) { "Profil tidak dapat disimpan." }
                refreshProfileNames()
                loadProfile(tempName)
                check(selectedProfile == tempName) { "Profil gagal dipulihkan." }
                profileMessage = "Profil JSON berjaya disahkan dan diimport sebagai '$tempName'."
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
        var selectedTarget by remember { mutableStateOf(DspTarget.STELLAR_8_CHANNEL) }
        var showStellarEvidence by remember { mutableStateOf(false) }
        var showNakamichiEvidence by remember { mutableStateOf(false) }
        var showCommandCatalog by remember { mutableStateOf(false) }
        val readiness = HardwareIntegrationReadiness.forTarget(selectedTarget)
        val targetName = when (selectedTarget) {
            DspTarget.STELLAR_8_CHANNEL -> "STELLAR 8-CHANNEL"
            DspTarget.NAKAMICHI_NDSK4085AU -> "NAKAMICHI NDSK4085AU"
        }
        val evidence = when (selectedTarget) {
            DspTarget.STELLAR_8_CHANNEL -> StellarProtocolResearch.evidence
            DspTarget.NAKAMICHI_NDSK4085AU -> emptyList()
        }
        val blockers = readiness.blockers

        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("PUSAT INTEGRASI DSP", style = MaterialTheme.typography.titleLarge, color = Color.White)
            Text(
                "Pilih model sasaran untuk melihat bukti dan halangan protokol. Pengesanan Bluetooth bukan bukti protokol telah disahkan.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0)
            )
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = selectedTarget == DspTarget.STELLAR_8_CHANNEL,
                    onClick = { selectedTarget = DspTarget.STELLAR_8_CHANNEL },
                    shape = SegmentedButtonDefaults.itemShape(0, 2)
                ) { Text("STELLAR") }
                SegmentedButton(
                    selected = selectedTarget == DspTarget.NAKAMICHI_NDSK4085AU,
                    onClick = { selectedTarget = DspTarget.NAKAMICHI_NDSK4085AU },
                    shape = SegmentedButtonDefaults.itemShape(1, 2)
                ) { Text("NAKAMICHI") }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                color = Color(0xFF293846),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFF526575))
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(targetName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("STATUS PROTOKOL", color = Color(0xFFB8C5D0), style = MaterialTheme.typography.labelMedium)
                        Text("BELUM DISAHKAN", color = Color(0xFFFFB86B), style = MaterialTheme.typography.labelLarge)
                    }
                    HorizontalDivider(color = Color(0xFF526575))
                    ReadinessRow("Pengesanan", readiness.discoveryAvailable, if (readiness.discoveryAvailable) "Asas discovery tersedia" else "Belum tersedia / belum diuji")
                    ReadinessRow("Protokol", readiness.protocolVerified, "Pemetaan komunikasi disahkan")
                    ReadinessRow("Bacaan tetapan", readiness.readPathVerified, "Read path disahkan")
                    ReadinessRow("Keserasian model", readiness.modelCompatibilityVerified, "Model dan firmware disahkan")
                    ReadinessRow("Penulisan tetapan", readiness.writePathVerified, "Write path disahkan")
                    HorizontalDivider(color = Color(0xFF526575))
                    Text(
                        "BACA: ${if (readiness.canReadSettings) "DIBENARKAN" else "DIKUNCI"}     TULIS: ${if (readiness.canWriteSettings) "DIBENARKAN" else "DIKUNCI"}",
                        color = Color(0xFFFFB86B), style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        "Kunci keselamatan dikekalkan sehingga bukti protokol, model dan ujian perkakasan lengkap.",
                        style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0)
                    )
                }
            }

            if (selectedTarget == DspTarget.NAKAMICHI_NDSK4085AU) {
                OutlinedButton(onClick = { showNakamichiEvidence = !showNakamichiEvidence }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showNakamichiEvidence) "SEMBUNYIKAN BUKTI NAKAMICHI" else "LIHAT BUKTI NAKAMICHI")
                }
                if (showNakamichiEvidence) {
                    Text("BLE GATT • SERVICE AE00", style = MaterialTheme.typography.titleSmall, color = Color.White)
                    Text("Characteristic AE01 dan AE02 dikenal pasti daripada APK rujukan. Peranan TX/RX belum disahkan; UUID sahaja tidak membuktikan protokol.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                    Text("TX/RX mapping: BELUM DISAHKAN", color = Color(0xFFFFB86B))
                    Text("Format paket: BELUM DISAHKAN", color = Color(0xFFFFB86B))
                    Text("Write: DINYAHKAN", color = Color(0xFFFFB86B))
                    NakamichiProtocolResearch.unresolvedItems.forEach {
                        Text("• $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                    }
                }
            } else {
                OutlinedButton(onClick = { showStellarEvidence = !showStellarEvidence }, modifier = Modifier.fillMaxWidth()) {
                    Text(if (showStellarEvidence) "SEMBUNYIKAN BUKTI STELLAR" else "LIHAT BUKTI STELLAR")
                }
                if (showStellarEvidence) {
                    Text("UUID DIPERHATIKAN", style = MaterialTheme.typography.labelLarge, color = Color.White)
                    StellarProtocolResearch.observedUuids.forEach {
                        Text(it, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                    }
                    evidence.forEach { item ->
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            Text(item.feature, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            Text("READ: ${item.readCommand ?: "—"}   WRITE: ${item.writeCommand ?: "—"}", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                            Text(item.verification, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                        }
                        HorizontalDivider(color = Color(0xFF526575))
                    }
                    blockers.forEach { Text("• $it", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0)) }
                }
            }

            HorizontalDivider(color = Color(0xFF526575))
            Text("PENGESANAN PERANTI", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(
                if (selectedTarget == DspTarget.NAKAMICHI_NDSK4085AU)
                    "Imbas BLE untuk mencari peranti. Sambungan hanya discovery; tiada arahan konfigurasi dihantar."
                else
                    "Imbasan BLE ialah inventori peranti sahaja dan tidak mengesahkan sambungan protokol Stellar.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { requestBlePermissionsAndScan() }) { Text("IMBAS BLE") }
                OutlinedButton(onClick = { ble.stopScan() }) { Text("HENTI") }
            }
            if (devices.isEmpty()) {
                Text("Belum ada peranti ditemui.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
            } else {
                devices.forEach { device ->
                    OutlinedButton(onClick = { ble.connect(device.second) }, modifier = Modifier.fillMaxWidth()) {
                        Text("${device.first} • ${device.second} • ${device.third} dBm")
                    }
                }
            }

            OutlinedButton(onClick = { showCommandCatalog = !showCommandCatalog }, modifier = Modifier.fillMaxWidth()) {
                Text(if (showCommandCatalog) "TUTUP KATALOG ARAHAN RUJUKAN" else "BUKA KATALOG ARAHAN RUJUKAN • ${ReferenceProtocolCatalog.commandCount}")
            }
            if (showCommandCatalog) {
                Text("Katalog ini ialah bahan kajian sahaja. Ia bukan protokol disahkan dan tiada arahan dihantar.", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                ReferenceProtocolCatalog.groups.forEach { group ->
                    Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                        Text(group.name, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        group.commands.forEach { command ->
                            Text("• $command", style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                        }
                        Text(group.status, style = MaterialTheme.typography.labelSmall, color = Color(0xFF9BAAB7))
                    }
                    HorizontalDivider(color = Color(0xFF526575))
                }
            }
            Text("Log servis & ciri GATT", style = MaterialTheme.typography.titleMedium, color = Color.White)
            Column(Modifier.fillMaxWidth().heightIn(max = 220.dp).verticalScroll(rememberScrollState())) {
                logs.forEach { line ->
                    Text(line, style = MaterialTheme.typography.bodySmall, color = Color(0xFFB8C5D0))
                    HorizontalDivider(color = Color(0xFF526575))
                }
            }
            Text(
                "Mod selamat aktif: tiada penulisan tetapan perkakasan dibenarkan.",
                style = MaterialTheme.typography.bodySmall, color = Color(0xFFFFB86B)
            )
        }
    }

    @Composable
    private fun ReadinessRow(label: String, verified: Boolean, detail: String) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Column(Modifier.weight(1f)) {
                Text(label, color = Color.White, style = MaterialTheme.typography.bodyMedium)
                Text(detail, color = Color(0xFFB8C5D0), style = MaterialTheme.typography.bodySmall)
            }
            Text(
                if (verified) "SAH" else "BELUM",
                color = if (verified) Color(0xFF65D6A3) else Color(0xFFFFB86B),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }

    private fun requestMicAndStart() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) startRta()
        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
    }

    private fun startRta() {
        if (rta?.isActive() == true) {
            rtaError = "Analisis RTA sebelumnya masih ditutup. Cuba semula sebentar lagi."
            return
        }
        rta = null
        rtaError = ""
        rtaAverageValues = List(64) { 0f }
        rta = RtaEngine(
            onSpectrum = { values -> runOnUiThread {
                val alpha = (0.10f + rtaAverageStrength * 0.80f).coerceIn(0.10f, 0.90f)
                val previous = rtaAverageValues
                rtaAverageValues = values.mapIndexed { index, value ->
                    if (previous[index] <= 0f) value else previous[index] * (1f - alpha) + value * alpha
                }
                rtaAverageValues.forEachIndexed { index, averaged ->
                    spectrum[index] = averaged
                    if (averaged > rtaPeakHold[index]) rtaPeakHold[index] = averaged
                }
                rtaRunning = true
            } },
            onError = { message -> runOnUiThread { rtaError = message; rtaRunning = false } }
        )
        rtaRunning = true
        rta?.start()
    }

    private fun stopRta() {
        val active = rta
        active?.stop()
        // Retain the engine reference if a device audio driver has not released
        // the read loop yet; this prevents a second AudioRecord capture racing it.
        if (active == null || !active.isActive()) rta = null
        rtaRunning = false
    }

    private fun requestBlePermissionsAndScan() {
        val needed = if (Build.VERSION.SDK_INT >= 31) arrayOf(Manifest.permission.BLUETOOTH_SCAN, Manifest.permission.BLUETOOTH_CONNECT)
            else arrayOf(Manifest.permission.ACCESS_FINE_LOCATION)
        val missing = needed.filter { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }
        if (missing.isNotEmpty()) blePermissionLauncher.launch(missing.toTypedArray()) else ble.startScan()
    }

    override fun onPause() {
        // Stop microphone capture and BLE scanning when the app leaves the foreground.
        stopRta()
        if (::ble.isInitialized) ble.stopScan()
        super.onPause()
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
            drawLine(Color(0xFF526575), Offset(0f, y), Offset(size.width, y), 1.dp.toPx())
        }
        values.forEachIndexed { index, value ->
            val height = value.coerceIn(0f, 1f) * size.height * 0.94f
            val left = index * (barWidth + gap)
            drawRect(Color(0xFF65D6A3), Offset(left, size.height - height),
                androidx.compose.ui.geometry.Size(barWidth, height))
            if (peakValues != null && index < peakValues.size) {
                val peakY = size.height - peakValues[index].coerceIn(0f, 1f) * size.height * 0.94f
                drawLine(Color(0xFFFFB86B), Offset(left, peakY), Offset(left + barWidth, peakY), 2.dp.toPx())
            }
        }
    }
}
