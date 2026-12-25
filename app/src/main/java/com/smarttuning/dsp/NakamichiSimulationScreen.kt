package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import org.json.JSONObject
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val NkBg = Color(0xFF292C31)
private val NkPanel = Color(0xFF383B41)
private val NkTop = Color(0xFF555D63)
private val NkBlack = Color(0xFF101113)
private val NkRed = Color(0xFFF04449)
private val NkWhite = Color(0xFFF1F1F2)
private val NkMuted = Color(0xFFB7BABE)

/** Nakamichi-K inspired local interface. Hardware writes remain disabled until protocol verification. */
@Composable
fun NakamichiSimulationScreen() {
    val context = LocalContext.current
    val prefs = remember(context) { context.getSharedPreferences("nakamichi_local_profiles_v1", android.content.Context.MODE_PRIVATE) }
    val restored = remember(prefs) {
        runCatching { JSONObject(prefs.getString("screen_state", "{}") ?: "{}") }.getOrElse { JSONObject() }
    }
    fun restoredFloat(key: String, default: Float) = restored.optDouble(key, default.toDouble()).toFloat()
    fun restoredInt(key: String, default: Int) = restored.optInt(key, default)
    fun restoredString(key: String, default: String) = restored.optString(key, default)
    fun restoredBoolean(key: String, default: Boolean) = restored.optBoolean(key, default)
    fun floatMap(key: String): Map<String, Float> {
        val source = restored.optJSONObject(key) ?: return emptyMap()
        return source.keys().asSequence().mapNotNull { k ->
            val value = source.optDouble(k, Double.NaN)
            if (value.isFinite()) k to value.toFloat() else null
        }.toMap()
    }
    fun booleanMap(key: String): Map<String, Boolean> {
        val source = restored.optJSONObject(key) ?: return emptyMap()
        return source.keys().asSequence().associateWith { source.optBoolean(it, false) }
    }
    fun savedPresets(): Map<Int, Map<String, Float>> {
        val source = restored.optJSONObject("savedPresets") ?: return emptyMap()
        return source.keys().asSequence().mapNotNull { slot ->
            val values = source.optJSONObject(slot) ?: return@mapNotNull null
            val parsed = values.keys().asSequence().mapNotNull { k ->
                val value = values.optDouble(k, Double.NaN)
                if (value.isFinite()) k to value.toFloat() else null
            }.toMap()
            slot.toIntOrNull()?.let { it to parsed }
        }.toMap()
    }
    var brand by remember { mutableStateOf("NAKAMICHI") }
    var model by remember { mutableStateOf("NDSK4085AU") }
    var page by remember { mutableStateOf("HOME") }
    var presetMessage by remember { mutableStateOf("") }
    var pendingPresetDelete by remember { mutableStateOf(false) }
    var pendingPresetSave by remember { mutableStateOf(false) }
    var pendingPresetLoad by remember { mutableStateOf(false) }
    var channel by remember { mutableIntStateOf(restoredInt("channel", 1).coerceIn(1, 8)) }
    var preset by remember { mutableIntStateOf(restoredInt("preset", 1).coerceIn(1, 6)) }
    var delayUnit by remember { mutableStateOf(restoredString("delayUnit", "MS").takeIf { it in listOf("MS", "CM", "INCH") } ?: "MS") }
    var noiseGate by remember { mutableStateOf(restoredBoolean("noiseGate", false)) }
    var mainLevel by remember { mutableFloatStateOf(restoredFloat("mainLevel", 66f).coerceIn(0f, 100f)) }
    var subLevel by remember { mutableFloatStateOf(restoredFloat("subLevel", 60f).coerceIn(0f, 100f)) }
    var high by remember { mutableFloatStateOf(restoredFloat("high", 0f).coerceIn(-12f, 12f)) }
    var mid by remember { mutableFloatStateOf(restoredFloat("mid", 0f).coerceIn(-12f, 12f)) }
    var low by remember { mutableFloatStateOf(restoredFloat("low", 0f).coerceIn(-12f, 12f)) }
    var band by remember { mutableIntStateOf(restoredInt("band", 0).coerceIn(0, 30)) }
    var filterMode by remember { mutableStateOf(restoredString("filterMode", "PEQ")) }
    val levels = remember { mutableStateMapOf<Int, Float>().apply { floatMap("levels").forEach { (k,v) -> k.toIntOrNull()?.let { put(it, v.coerceIn(0f, 100f)) } } } }
    val delays = remember { mutableStateMapOf<Int, Float>().apply { floatMap("delays").forEach { (k,v) -> k.toIntOrNull()?.let { put(it, v.coerceIn(0f, 20f)) } } } }
    val phases = remember { mutableStateMapOf<Int, Boolean>().apply { booleanMap("phases").forEach { (k,v) -> k.toIntOrNull()?.let { put(it, v) } } } }
    val gains = remember { mutableStateMapOf<String, Float>().apply { floatMap("gains").forEach { (k,v) -> put(k, v.coerceIn(-20f, 20f)) } } }
    val qValues = remember { mutableStateMapOf<String, Float>().apply { floatMap("qValues").forEach { (k,v) -> put(k, v.coerceIn(0.1f, 20f)) } } }
    val highPass = remember { mutableStateMapOf<String, Float>().apply { floatMap("highPass").forEach { (k,v) -> put(k, v.coerceIn(20f, 1000f)) } } }
    val lowPass = remember { mutableStateMapOf<String, Float>().apply { floatMap("lowPass").forEach { (k,v) -> put(k, v.coerceIn(1000f, 20000f)) } } }
    val highPassSlope = remember { mutableStateMapOf<String, Float>().apply { floatMap("highPassSlope").forEach { (k,v) -> put(k, v.coerceIn(6f, 48f)) } } }
    val lowPassSlope = remember { mutableStateMapOf<String, Float>().apply { floatMap("lowPassSlope").forEach { (k,v) -> put(k, v.coerceIn(6f, 48f)) } } }
    val mixerOn = remember { mutableStateMapOf<String, Boolean>().apply { booleanMap("mixerOn").forEach { (k,v) -> put(k, v) } } }
    val mixerGain = remember { mutableStateMapOf<String, Float>().apply { floatMap("mixerGain").forEach { (k,v) -> put(k, v.coerceIn(-60f, 12f)) } } }
    val saved = remember { mutableStateMapOf<Int, Map<String, Float>>().apply { putAll(savedPresets()) } }

    // Save every local edit so the configuration survives app restarts and APK upgrades.
    LaunchedEffect(channel, preset, delayUnit, noiseGate, mainLevel, subLevel, high, mid, low, band,
        filterMode, levels.toMap(), delays.toMap(), phases.toMap(), gains.toMap(), qValues.toMap(),
        highPass.toMap(), lowPass.toMap(), highPassSlope.toMap(), lowPassSlope.toMap(),
        mixerOn.toMap(), mixerGain.toMap(), saved.toMap()) {
        val root = JSONObject()
            .put("channel", channel).put("preset", preset).put("delayUnit", delayUnit)
            .put("noiseGate", noiseGate).put("mainLevel", mainLevel).put("subLevel", subLevel)
            .put("high", high).put("mid", mid).put("low", low).put("band", band).put("filterMode", filterMode)
        fun addFloatMap(key: String, values: Map<*, Float>) {
            val obj = JSONObject()
            values.forEach { (k, v) -> obj.put(k.toString(), v.toDouble()) }
            root.put(key, obj)
        }
        fun addBooleanMap(key: String, values: Map<*, Boolean>) {
            val obj = JSONObject()
            values.forEach { (k, v) -> obj.put(k.toString(), v) }
            root.put(key, obj)
        }
        addFloatMap("levels", levels.toMap())
        addFloatMap("delays", delays.toMap())
        addBooleanMap("phases", phases.toMap())
        addFloatMap("gains", gains.toMap())
        addFloatMap("qValues", qValues.toMap())
        addFloatMap("highPass", highPass.toMap())
        addFloatMap("lowPass", lowPass.toMap())
        addFloatMap("highPassSlope", highPassSlope.toMap())
        addFloatMap("lowPassSlope", lowPassSlope.toMap())
        addBooleanMap("mixerOn", mixerOn.toMap())
        addFloatMap("mixerGain", mixerGain.toMap())
        val presetObject = JSONObject()
        saved.forEach { (slot, values) ->
            val valuesObject = JSONObject()
            values.forEach { (key, value) -> valuesObject.put(key, value.toDouble()) }
            presetObject.put(slot.toString(), valuesObject)
        }
        root.put("savedPresets", presetObject)
        prefs.edit().putString("screen_state", root.toString()).apply()
    }

    Column(Modifier.fillMaxSize().background(NkBg)) {
        Row(Modifier.fillMaxWidth().background(NkPanel).padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            if (page != "HOME") NkButton("‹", false, Modifier.width(42.dp)) { page = "HOME" }
            Text("◢", color = NkRed, fontSize = 28.sp, fontWeight = FontWeight.Black)
            Text(if (brand == "NAKAMICHI") "Nakamichi" else "STELLAR", color = NkWhite, fontSize = 22.sp)
            Spacer(Modifier.width(10.dp))
            Text(model, color = NkMuted, fontSize = 12.sp)
            Spacer(Modifier.weight(1f))
            Text("⌁", color = NkBlack, fontSize = 28.sp)
        }

        if (page == "HOME") {
            Row(Modifier.fillMaxWidth().padding(3.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                Column(Modifier.weight(3f)) {
                    Row(Modifier.fillMaxWidth()) { (1..3).forEach { p -> NkButton("PR" + p, preset == p, Modifier.weight(1f).height(48.dp)) { preset = p } } }
                    Row(Modifier.fillMaxWidth()) { (4..6).forEach { p -> NkButton("PR" + p, preset == p, Modifier.weight(1f).height(48.dp)) { preset = p } } }
                }
                NkButton("BT", false, Modifier.weight(0.85f).height(96.dp)) { }
            }
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    NkDial("MAIN", mainLevel, 0f..100f) { mainLevel = it }
                    NkDial("SUBWOOFER", subLevel, 0f..100f) { subLevel = it }
                }
                Spacer(Modifier.height(25.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                    NkSmallDial("High", high) { high = it }
                    NkSmallDial("Mid", mid) { mid = it }
                    NkSmallDial("Low", low) { low = it }
                }
            }
            Row(Modifier.fillMaxWidth().padding(7.dp), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                listOf("CHANNEL", "EQ", "MIXER", "SYSTEM", "MUSIC").forEach { item ->
                    Column(Modifier.weight(1f)) {
                        NkButton(when(item) { "CHANNEL" -> "☷"; "EQ" -> "≋"; "MIXER" -> "⇄"; "SYSTEM" -> "⚙"; else -> "♫" }, false, Modifier.fillMaxWidth().height(58.dp)) {
                            page = item
                        }
                        Text(when(item) { "CHANNEL" -> "Channel"; "MIXER" -> "Mixer"; "SYSTEM" -> "System"; "MUSIC" -> "Music"; else -> "EQ" },
                            color = NkMuted, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                    }
                }
            }
        } else {
            Column(Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                when(page) {
                    "CHANNEL" -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            (1..8).forEach { ch -> NkButton("CH" + ch, channel == ch, Modifier.weight(1f)) { channel = ch } }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                            Text("Delay unit  ", color = NkMuted)
                            listOf("MS", "CM", "INCH").forEach { u -> NkButton(u, delayUnit == u, Modifier.width(70.dp)) { delayUnit = u } }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NkChannelCard(1, "FL-Full", channel, levels[1] ?: 60f, delays[1] ?: 0f, delayUnit) { channel = it }
                            NkChannelCard(2, "FR-Full", channel, levels[2] ?: 60f, delays[2] ?: 0f, delayUnit) { channel = it }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            NkChannelCard(3, "RL-Full", channel, levels[3] ?: 60f, delays[3] ?: 0f, delayUnit) { channel = it }
                            Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("CAR", color = Color(0xFF70757B), fontSize = 35.sp)
                                Text("TIME ALIGNMENT", color = NkMuted, fontSize = 9.sp)
                            }
                            NkChannelCard(4, "RR-Full", channel, levels[4] ?: 60f, delays[4] ?: 0f, delayUnit) { channel = it }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            NkChannelCard(5, "L-Subwoofer", channel, levels[5] ?: 60f, delays[5] ?: 0f, delayUnit) { channel = it }
                            NkChannelCard(6, "R-Subwoofer", channel, levels[6] ?: 60f, delays[6] ?: 0f, delayUnit) { channel = it }
                        }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            NkChannelCard(7, "NULL", channel, levels[7] ?: 60f, delays[7] ?: 0f, delayUnit) { channel = it }
                            NkButton("LINK", false, Modifier.width(100.dp)) { }
                            NkChannelCard(8, "NULL", channel, levels[8] ?: 60f, delays[8] ?: 0f, delayUnit) { channel = it }
                        }
                        NkSlider("LEVEL CH" + channel, levels[channel] ?: 60f, "0–100", 0f..100f) { levels[channel] = it }
                        val delayUnitModel = when (delayUnit) {
                            "CM" -> DelayUnit.CENTIMETERS
                            "INCH" -> DelayUnit.INCHES
                            else -> DelayUnit.MILLISECONDS
                        }
                        val delayMs = (delays[channel] ?: 0f).coerceIn(0f, 20f)
                        val displayedDelay = NakamichiDelayConverter.fromMilliseconds(delayMs.toDouble(), delayUnitModel).toFloat()
                        val displayedMax = NakamichiDelayConverter.fromMilliseconds(20.0, delayUnitModel).toFloat()
                        NkSlider("DELAY CH" + channel, displayedDelay, delayUnit, 0f..displayedMax) { displayed ->
                            delays[channel] = NakamichiDelayConverter.toMilliseconds(displayed.toDouble(), delayUnitModel).toFloat().coerceIn(0f, 20f)
                        }
                        NkButton(if (phases[channel] == true) "PHASE 180°" else "PHASE 0°", phases[channel] == true, Modifier.fillMaxWidth()) { phases[channel] = phases[channel] != true }
                    }
                    "EQ" -> {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            (1..8).forEach { ch -> NkButton("CH" + ch, channel == ch, Modifier.weight(1f)) { channel = ch } }
                        }
                        val channelEqValues = (0 until 31).map { gains[channel.toString() + ":" + it] ?: 0f }
                        NkEqGraph(if (filterMode == "Bypass") List(31) { 0f } else channelEqValues, band) { band = it }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            NkButton("Reset", false, Modifier.weight(1f)) {
                                (0 until 31).forEach { index ->
                                    gains[channel.toString() + ":" + index] = 0f
                                    qValues[channel.toString() + ":" + index] = 8.01f
                                }
                                filterMode = "PEQ"
                            }
                            NkButton("PEQ", filterMode == "PEQ", Modifier.weight(1f)) { filterMode = "PEQ" }
                            NkButton("Bypass", filterMode == "Bypass", Modifier.weight(1f)) {
                                filterMode = if (filterMode == "Bypass") "PEQ" else "Bypass"
                            }
                        }
                        Text(
                            if (filterMode == "Bypass") "EQ BYPASS • paparan graf rata; nilai EQ disimpan"
                            else "EQ AKTIF • PEQ 31-band",
                            color = if (filterMode == "Bypass") NkRed else NkMuted,
                            fontSize = 11.sp
                        )
                        val crossoverKey = channel.toString()
                        val hp = highPass[crossoverKey] ?: 20f
                        val lp = lowPass[crossoverKey] ?: 20000f
                        val hpSlope = highPassSlope[crossoverKey] ?: 24f
                        val lpSlope = lowPassSlope[crossoverKey] ?: 24f
                        Text("CROSSOVER • CH$channel", color = NkWhite, fontWeight = FontWeight.Bold)
                        val hpfRange = 20f..(lp - 1f).coerceIn(20f, 1000f)
                        val lpfRange = (hp + 1f).coerceIn(1000f, 20000f)..20000f
                        if (hp >= lp) {
                            Text("AMARAN: HPF mesti lebih rendah daripada LPF. Laraskan frekuensi supaya HPF < LPF.", color = NkRed, fontSize = 12.sp)
                        }
                        NkSlider("HIGH-PASS FILTER", hp, "Hz", hpfRange) { highPass[crossoverKey] = it }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(6f, 12f, 18f, 24f, 36f, 48f).forEach { slope ->
                                NkButton("${slope.toInt()}dB", hpSlope == slope, Modifier.weight(1f)) { highPassSlope[crossoverKey] = slope }
                            }
                        }
                        NkSlider("LOW-PASS FILTER", lp, "Hz", lpfRange) { lowPass[crossoverKey] = it }
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf(6f, 12f, 18f, 24f, 36f, 48f).forEach { slope ->
                                NkButton("${slope.toInt()}dB", lpSlope == slope, Modifier.weight(1f)) { lowPassSlope[crossoverKey] = slope }
                            }
                        }
                        val freq = NakamichiNDSK4085AU.eqFrequenciesHz.getOrElse(band) { 1000 }
                        Text("BAND " + (band + 1) + "     " + freq + " Hz", color = NkWhite, fontWeight = FontWeight.Bold)
                        NkSlider("GAIN", gains[channel.toString() + ":" + band] ?: 0f, "dB", -20f..20f) { gains[channel.toString() + ":" + band] = it }
                        NkSlider("Q FACTOR", qValues[channel.toString() + ":" + band] ?: 8.01f, "Q", 0.1f..20f) { qValues[channel.toString() + ":" + band] = it }
                        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            (0 until 31).forEach { i ->
                                NkButton((i + 1).toString() + "\n" + NakamichiNDSK4085AU.eqFrequenciesHz.getOrElse(i) { 0 }, band == i, Modifier.width(68.dp)) { band = i }
                            }
                        }
                    }
                    "MIXER" -> {
                        Text("Mixer", color = NkWhite, fontSize = 20.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                        (0..1).forEach { r -> Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                            (1..4).forEach { c -> val ch = r * 4 + c; NkButton("CH" + ch, channel == ch, Modifier.weight(1f)) { channel = ch } }
                        } }
                        NakamichiNDSK4085AU.mixerInputs.forEachIndexed { index, input ->
                            val key = channel.toString() + ":" + index
                            Column(Modifier.fillMaxWidth().background(NkPanel).border(1.dp, Color(0xFF62666B)).padding(10.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    NkButton(if (mixerOn[key] == true) "ON" else "OFF", mixerOn[key] == true, Modifier.width(75.dp)) { mixerOn[key] = mixerOn[key] != true }
                                    Text(input, color = NkWhite, modifier = Modifier.padding(start = 10.dp))
                                    Spacer(Modifier.weight(1f))
                                    Text("%.1f".format(mixerGain[key] ?: 0f), color = NkWhite)
                                }
                                NkSlider("INPUT LEVEL", mixerGain[key] ?: 0f, "dB", -60f..12f) { mixerGain[key] = it }
                            }
                        }
                    }
                    "SYSTEM" -> {
                        NkToggle("Noise-gate", noiseGate) { noiseGate = it }
                        Column(Modifier.fillMaxWidth().background(NkPanel).border(1.dp, Color(0xFF62666B)).padding(12.dp)) {
                            Text("Preset", color = NkWhite, fontSize = 17.sp, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                (1..6).forEach { p ->
                                    NkButton("PR" + p, preset == p, Modifier.weight(1f)) {
                                        preset = p
                                        presetMessage = ""
                                        pendingPresetDelete = false
                                        pendingPresetSave = false
                                        pendingPresetLoad = false
                                    }
                                }
                            }
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                NkButton("SAVE", false, Modifier.weight(1f)) {
                                    pendingPresetDelete = false
                                    pendingPresetLoad = false
                                    if (saved.containsKey(preset)) {
                                        pendingPresetSave = true
                                        presetMessage = "PR$preset sudah ada. Sahkan untuk gantikan."
                                    } else {
                                        pendingPresetSave = false
                                        saved[preset] = buildMap {
                                        levels.forEach { (k,v) -> put("L" + k, v) }
                                        delays.forEach { (k,v) -> put("D" + k, v) }
                                        phases.forEach { (k,v) -> put("P" + k, if (v) 1f else 0f) }
                                        gains.forEach { (k,v) -> put("G" + k, v) }
                                        qValues.forEach { (k,v) -> put("Q" + k, v) }
                                        highPass.forEach { (k,v) -> put("HP" + k, v) }
                                        lowPass.forEach { (k,v) -> put("LP" + k, v) }
                                        highPassSlope.forEach { (k,v) -> put("HPS" + k, v) }
                                        lowPassSlope.forEach { (k,v) -> put("LPS" + k, v) }
                                        mixerOn.forEach { (k,v) -> put("MO" + k, if (v) 1f else 0f) }
                                        mixerGain.forEach { (k,v) -> put("M" + k, v) }
                                        put("S_MAIN", mainLevel); put("S_SUB", subLevel)
                                        put("S_HIGH", high); put("S_MID", mid); put("S_LOW", low)
                                        put("S_NOISE", if (noiseGate) 1f else 0f)
                                        put("S_BAND", band.toFloat())
                                        put("S_FILTER", if (filterMode == "Bypass") 1f else 0f)
                                        put("S_DELAYUNIT", when (delayUnit) { "CM" -> 1f; "INCH" -> 2f; else -> 0f })
                                    }
                                        presetMessage = "PR$preset berjaya disimpan pada telefon"
                                    }
                                }
                                NkButton("LOAD", false, Modifier.weight(1f), onClick = {
                                    pendingPresetDelete = false
                                    pendingPresetSave = false
                                    if (saved[preset] == null) {
                                        pendingPresetLoad = false
                                        presetMessage = "PR$preset masih kosong"
                                    } else {
                                        pendingPresetLoad = true
                                        presetMessage = "Muat PR$preset akan menggantikan tetapan semasa. Sahkan."
                                    }
                                })
                                NkButton("DELETE", false, Modifier.weight(1f)) {
                                    pendingPresetSave = false
                                    pendingPresetLoad = false
                                    if (saved.containsKey(preset)) {
                                        pendingPresetDelete = true
                                        presetMessage = "Sahkan pemadaman PR$preset"
                                    } else {
                                        presetMessage = "Tiada preset untuk dipadam"
                                    }
                                }
                            }
                            if (pendingPresetLoad) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NkButton("CONFIRM LOAD", false, Modifier.weight(1f)) {
                                        pendingPresetSave = false
                                        pendingPresetDelete = false
                                        val selectedPreset = saved[preset]
                                        if (selectedPreset != null) {
                                            levels.clear()
                                            delays.clear()
                                            phases.clear()
                                            gains.clear()
                                            qValues.clear()
                                            highPass.clear()
                                            lowPass.clear()
                                            highPassSlope.clear()
                                            lowPassSlope.clear()
                                            mixerOn.clear()
                                            mixerGain.clear()
                                            selectedPreset.forEach { (key, value) ->
                                                when {
                                                    key.startsWith("HPS") -> highPassSlope[key.removePrefix("HPS")] = value.coerceIn(6f, 48f)
                                                    key.startsWith("LPS") -> lowPassSlope[key.removePrefix("LPS")] = value.coerceIn(6f, 48f)
                                                    key.startsWith("HP") -> highPass[key.removePrefix("HP")] = value.coerceIn(20f, 1000f)
                                                    key.startsWith("LP") -> lowPass[key.removePrefix("LP")] = value.coerceIn(1000f, 20000f)
                                                    key.startsWith("L") -> key.removePrefix("L").toIntOrNull()?.let { levels[it] = value.coerceIn(0f, 100f) }
                                                    key.startsWith("D") -> key.removePrefix("D").toIntOrNull()?.let { delays[it] = value.coerceIn(0f, 20f) }
                                                    key.startsWith("G") -> gains[key.removePrefix("G")] = value.coerceIn(-20f, 20f)
                                                    key.startsWith("Q") -> qValues[key.removePrefix("Q")] = value.coerceIn(0.1f, 20f)
                                                    key.startsWith("MO") -> mixerOn[key.removePrefix("MO")] = value >= 0.5f
                                                    key.startsWith("M") -> mixerGain[key.removePrefix("M")] = value.coerceIn(-60f, 12f)
                                                    key.startsWith("P") -> key.removePrefix("P").toIntOrNull()?.let { phases[it] = value >= 0.5f }
                                                    key == "S_MAIN" -> mainLevel = value.coerceIn(0f, 100f)
                                                    key == "S_SUB" -> subLevel = value.coerceIn(0f, 100f)
                                                    key == "S_HIGH" -> high = value.coerceIn(-12f, 12f)
                                                    key == "S_MID" -> mid = value.coerceIn(-12f, 12f)
                                                    key == "S_LOW" -> low = value.coerceIn(-12f, 12f)
                                                    key == "S_NOISE" -> noiseGate = value >= 0.5f
                                                    key == "S_BAND" -> band = value.toInt().coerceIn(0, 30)
                                                    key == "S_FILTER" -> filterMode = if (value >= 0.5f) "Bypass" else "PEQ"
                                                    key == "S_DELAYUNIT" -> delayUnit = when (value.toInt()) { 1 -> "CM"; 2 -> "INCH"; else -> "MS" }
                                                }
                                            }
                                            presetMessage = "PR$preset berjaya dimuatkan"
                                        } else {
                                            presetMessage = "Preset tidak lagi tersedia"
                                        }
                                        pendingPresetLoad = false
                                    }
                                    NkButton("CANCEL", false, Modifier.weight(1f)) {
                                        pendingPresetLoad = false
                                        presetMessage = "Muat preset dibatalkan"
                                    }
                                }
                            }
                            if (pendingPresetSave) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NkButton("CONFIRM OVERWRITE", false, Modifier.weight(1f)) {
                                        pendingPresetLoad = false
                                        pendingPresetDelete = false
                                        saved[preset] = buildMap {
                                            levels.forEach { (k,v) -> put("L" + k, v) }
                                            delays.forEach { (k,v) -> put("D" + k, v) }
                                            phases.forEach { (k,v) -> put("P" + k, if (v) 1f else 0f) }
                                            gains.forEach { (k,v) -> put("G" + k, v) }
                                            qValues.forEach { (k,v) -> put("Q" + k, v) }
                                            highPass.forEach { (k,v) -> put("HP" + k, v) }
                                            lowPass.forEach { (k,v) -> put("LP" + k, v) }
                                            highPassSlope.forEach { (k,v) -> put("HPS" + k, v) }
                                            lowPassSlope.forEach { (k,v) -> put("LPS" + k, v) }
                                            mixerOn.forEach { (k,v) -> put("MO" + k, if (v) 1f else 0f) }
                                            mixerGain.forEach { (k,v) -> put("M" + k, v) }
                                            put("S_MAIN", mainLevel); put("S_SUB", subLevel)
                                            put("S_HIGH", high); put("S_MID", mid); put("S_LOW", low)
                                            put("S_NOISE", if (noiseGate) 1f else 0f)
                                            put("S_BAND", band.toFloat())
                                            put("S_FILTER", if (filterMode == "Bypass") 1f else 0f)
                                            put("S_DELAYUNIT", when (delayUnit) { "CM" -> 1f; "INCH" -> 2f; else -> 0f })
                                        }
                                        pendingPresetSave = false
                                        presetMessage = "PR$preset berjaya digantikan"
                                    }
                                    NkButton("CANCEL", false, Modifier.weight(1f)) {
                                        pendingPresetSave = false
                                        presetMessage = "Simpan semula dibatalkan"
                                    }
                                }
                            }
                            if (pendingPresetDelete) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NkButton("CONFIRM DELETE", false, Modifier.weight(1f)) {
                                        pendingPresetLoad = false
                                        pendingPresetSave = false
                                        saved.remove(preset)
                                        pendingPresetDelete = false
                                        presetMessage = "PR$preset berjaya dipadam"
                                    }
                                    NkButton("CANCEL", false, Modifier.weight(1f)) {
                                        pendingPresetDelete = false
                                        presetMessage = "Pemadaman dibatalkan"
                                    }
                                }
                            }
                            Text("Name     PR" + preset, color = NkWhite, modifier = Modifier.padding(top = 10.dp))
                            Text(
                                "Preset tersimpan: ${saved.size}/6  •  Slot dipilih: " + if (saved.containsKey(preset)) "SAVED" else "EMPTY",
                                color = NkMuted,
                                fontSize = 11.sp,
                                modifier = Modifier.padding(top = 4.dp)
                            )
                            Text(
                                presetMessage.ifBlank { if (saved.containsKey(preset)) "Saved locally" else "Empty preset" },
                                color = if (presetMessage.contains("kosong") || presetMessage.contains("Tiada")) NkRed else NkMuted,
                                fontSize = 11.sp
                            )
                        }
                        NkButton("Local effect: Flat", false, Modifier.fillMaxWidth()) { }
                        NkSlider("USB", 0f, "0", 0f..100f) { }
                        NkSlider("Bluetooth", 0f, "0", 0f..100f) { }
                        NkButton("Resume factory setting", false, Modifier.fillMaxWidth()) { }
                        Column(Modifier.fillMaxWidth().border(1.dp, Color(0xFF62666B)).padding(12.dp)) {
                            Text("Device: " + model, color = NkWhite)
                            Text("DSP SMART TUNING PRO", color = NkMuted, modifier = Modifier.padding(top = 8.dp))
                            Text("Universal interface • Protocol not verified", color = NkMuted, fontSize = 10.sp)
                        }
                    }
                    else -> {
                        Text("MUSIC", color = NkWhite, fontSize = 22.sp)
                        Text("Kawalan audio bergantung pada sumber telefon. Integrasi audio DSP belum disahkan.", color = NkMuted)
                    }
                }
                Text("SIMULATION MODE • Tiada arahan Bluetooth / USB dihantar ke DSP.", color = NkMuted, fontSize = 10.sp)
            }
        }
    }
}

@Composable
private fun NkButton(label: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Button(onClick = onClick, modifier = modifier.heightIn(min = 42.dp).border(1.dp, if (selected) NkRed else Color(0xFF55585D), RoundedCornerShape(2.dp)),
        shape = RoundedCornerShape(2.dp), colors = ButtonDefaults.buttonColors(containerColor = if (selected) NkRed else NkBlack, contentColor = NkWhite),
        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 3.dp)) {
        Text(label, fontSize = 12.sp, textAlign = TextAlign.Center, lineHeight = 15.sp)
    }
}

@Composable
private fun NkDial(label: String, value: Float, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.width(145.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(value.toInt().toString(), color = NkMuted, fontSize = 16.sp)
        Box(Modifier.size(130.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                for (i in 0 until 24) {
                    val a = Math.toRadians(i * 15.0 - 225.0)
                    val r = size.minDimension * 0.46f
                    drawCircle(if (i < value / 100f * 24f) NkRed else Color(0xFF686B70), 3.dp.toPx(),
                        Offset(center.x + kotlin.math.cos(a).toFloat() * r, center.y + kotlin.math.sin(a).toFloat() * r))
                }
                drawCircle(Color(0xFF17191C), size.minDimension * 0.35f)
                drawCircle(Color(0xFF55585D), size.minDimension * 0.32f, style = androidx.compose.ui.graphics.drawscope.Stroke(2.dp.toPx()))
            }
            Text("◢", color = NkMuted, fontSize = 35.sp)
        }
        Text(label, color = NkWhite, fontSize = 14.sp)
        Slider(value = value, onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun NkSmallDial(label: String, value: Float, onChange: (Float) -> Unit) {
    Column(Modifier.width(95.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text("%.1f dB".format(value), color = NkMuted, fontSize = 11.sp)
        Box(Modifier.size(76.dp), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                for (i in 0 until 20) {
                    val a = Math.toRadians(i * 18.0 - 225.0)
                    val r = size.minDimension * 0.46f
                    drawCircle(Color.LightGray, 2.dp.toPx(), Offset(center.x + kotlin.math.cos(a).toFloat() * r, center.y + kotlin.math.sin(a).toFloat() * r))
                }
                drawCircle(Color(0xFF17191C), size.minDimension * 0.35f)
            }
            Text("│", color = NkRed, fontSize = 22.sp)
        }
        Text(label, color = NkMuted, fontSize = 12.sp)
        Slider(value = value, onValueChange = onChange, valueRange = -12f..12f)
    }
}

@Composable
private fun NkChannelCard(ch: Int, name: String, selected: Int, level: Float, delayMs: Float, delayUnit: String, onClick: (Int) -> Unit) {
    val unit = when (delayUnit) {
        "CM" -> DelayUnit.CENTIMETERS
        "INCH" -> DelayUnit.INCHES
        else -> DelayUnit.MILLISECONDS
    }
    val displayedDelay = NakamichiDelayConverter.fromMilliseconds(delayMs.toDouble(), unit)
    val delayLabel = when (delayUnit) { "CM" -> "CM"; "INCH" -> "IN"; else -> "MS" }
    Column(Modifier.width(94.dp).background(NkBlack).border(1.dp, if (selected == ch) NkRed else Color(0xFF62666B)).padding(4.dp)) {
        NkButton("CH" + ch, selected == ch, Modifier.fillMaxWidth()) { onClick(ch) }
        Text(name, color = NkWhite, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 7.dp))
        Text("%.0f".format(level), color = NkWhite, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth())
        Text("%.2f%s".format(displayedDelay, delayLabel), color = NkWhite, fontSize = 10.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
    }
}

@Composable
private fun NkEqGraph(values: List<Float>, selected: Int, onSelect: (Int) -> Unit) {
    Column(Modifier.fillMaxWidth().background(NkPanel).padding(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(205.dp)) {
            for (i in 0..4) {
                val y = size.height * i / 4f
                drawLine(Color(0xFF62666B), Offset(0f,y), Offset(size.width,y), 1.dp.toPx())
            }
            val midY = size.height / 2f
            drawLine(NkRed, Offset(0f,midY), Offset(size.width,midY), 1.5.dp.toPx())
            val points = values.mapIndexed { i,v -> Offset(size.width * i / 30f, midY - v.coerceIn(-20f,20f) / 40f * size.height) }
            points.zipWithNext().forEach { (a,b) -> drawLine(NkRed,a,b,2.dp.toPx()) }
            points.forEachIndexed { i,p -> drawCircle(if (i == selected) NkRed else Color.LightGray, if (i == selected) 5.dp.toPx() else 3.dp.toPx(), p) }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text("20Hz", color = NkMuted, fontSize = 10.sp)
            Text("1kHz", color = NkMuted, fontSize = 10.sp)
            Text("20kHz", color = NkMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun NkFilter(title: String, value: String) {
    Column(Modifier.width(150.dp).background(NkPanel).border(1.dp, Color(0xFF62666B)).padding(9.dp)) {
        Text(title, color = NkWhite, fontWeight = FontWeight.Bold)
        Text(value, color = NkMuted, modifier = Modifier.padding(top = 6.dp))
        Text("Butter-W • 6dB/Oct", color = NkMuted, fontSize = 10.sp)
    }
}

@Composable
private fun NkSlider(title: String, value: Float, unit: String, range: ClosedFloatingPointRange<Float>, onChange: (Float) -> Unit) {
    Column(Modifier.fillMaxWidth().background(NkPanel).padding(horizontal = 10.dp, vertical = 6.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = NkWhite, fontSize = 12.sp)
            Text("%.2f %s".format(value,unit), color = NkWhite, fontSize = 12.sp)
        }
        Slider(value = value.coerceIn(range.start,range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}

@Composable
private fun NkToggle(title: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth().background(NkPanel).border(1.dp, Color(0xFF62666B)).padding(12.dp),
        horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(title, color = NkWhite)
        FilterChip(selected = checked, onClick = { onChange(!checked) }, label = { Text(if (checked) "ON" else "OFF") })
    }
}
