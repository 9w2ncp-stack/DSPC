package com.smarttuning.dsp

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Nakamichi-inspired universal DSP UI. Local simulation only; no device writes.
 */
@Composable
fun NakamichiSimulationScreen() {
    var brand by remember { mutableStateOf("NAKAMICHI") }
    var model by remember { mutableStateOf("NDSK4085AU") }
    var tab by remember { mutableStateOf("CHANNEL") }
    var channel by remember { mutableIntStateOf(1) }
    var band by remember { mutableIntStateOf(17) }
    var unit by remember { mutableStateOf(DelayUnit.MILLISECONDS) }
    var preset by remember { mutableIntStateOf(1) }
    var noiseGate by remember { mutableStateOf(false) }
    val level = remember { mutableStateMapOf<Int, Float>() }
    val delay = remember { mutableStateMapOf<Int, Float>() }
    val invert = remember { mutableStateMapOf<Int, Boolean>() }
    val gain = remember { mutableStateMapOf<String, Float>() }
    val qValues = remember { mutableStateMapOf<String, Float>() }
    val mixEnabled = remember { mutableStateMapOf<String, Boolean>() }
    val mixLevel = remember { mutableStateMapOf<String, Float>() }
    val savedPresets = remember { mutableStateMapOf<Int, Map<String, Float>>() }
    val blue = Color(0xFF168FCB)
    val dark = Color(0xFF26343D)
    val pale = Color(0xFFEAF3F8)
    val channelName = if (brand == "NAKAMICHI" && channel <= 8)
        NakamichiNDSK4085AU.channels[channel - 1].displayedName
    else "Output $channel"
    val bandKey = "$channel:$band"
    val currentGain = gain[bandKey] ?: 0f
    val currentQ = qValues[bandKey] ?: 1f

    Column(Modifier.fillMaxWidth().background(Color(0xFFF4F6F8))) {
        // Device header and brand/model selector
        Column(Modifier.fillMaxWidth().background(dark).padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Column {
                    Text("DSP CONTROL", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("DIGITAL SOUND PROCESSOR", color = Color(0xFFB9D0DC), fontSize = 10.sp)
                }
                Text("● SIMULATION", color = Color(0xFF70D6A5), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("NAKAMICHI", "STELLAR").forEach { item ->
                    Button(onClick = {
                        brand = item
                        model = if (item == "NAKAMICHI") "NDSK4085AU" else "STELLAR 8CH"
                        channel = 1
                    }, colors = ButtonDefaults.buttonColors(
                        containerColor = if (brand == item) blue else Color(0xFF43535D),
                        contentColor = Color.White
                    ), shape = RoundedCornerShape(6.dp)) {
                        Text(item, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            Text(model, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text("Model profile • Hardware protocol not yet verified", color = Color(0xFFB9D0DC), fontSize = 10.sp)
        }

        // Main menu in the same functional order as the reference app
        Row(Modifier.fillMaxWidth().background(Color.White).horizontalScroll(rememberScrollState()).padding(horizontal = 7.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("CHANNEL", "EQ", "MIXER", "SYSTEM").forEach { item ->
                Button(onClick = { tab = item }, shape = RoundedCornerShape(5.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (tab == item) blue else Color(0xFFE7EDF1),
                        contentColor = if (tab == item) Color.White else dark
                    )) { Text(item, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
        }

        Column(Modifier.fillMaxWidth().weight(1f, fill = false).padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)) {
            when (tab) {
                "CHANNEL" -> {
                    SectionTitle("OUTPUT CHANNEL", blue)
                    ChannelTiles(channel, blue, pale, dark) { channel = it }
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(7.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Text("CH$channel  •  $channelName", color = dark, fontWeight = FontWeight.Bold)
                            ValueSlider("OUTPUT LEVEL", level[channel] ?: 60f, "0–100", 0f..100f, blue) { level[channel] = it }
                            Text("TIME ALIGNMENT", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                listOf(DelayUnit.MILLISECONDS, DelayUnit.CENTIMETERS, DelayUnit.INCHES).forEach { choice ->
                                    FilterChip(selected = unit == choice, onClick = { unit = choice },
                                        label = { Text(when(choice) {
                                            DelayUnit.MILLISECONDS -> "MS"
                                            DelayUnit.CENTIMETERS -> "CM"
                                            DelayUnit.INCHES -> "INCH"
                                        }) })
                                }
                            }
                            val d = delay[channel] ?: 0f
                            ValueSlider("DELAY", d, "%.3f %s".format(d, unit.name), 0f..100f, blue) { delay[channel] = it }
                            FilterChip(selected = invert[channel] ?: false,
                                onClick = { invert[channel] = !(invert[channel] ?: false) },
                                label = { Text(if (invert[channel] == true) "PHASE 180°" else "PHASE 0°") })
                        }
                    }
                }
                "EQ" -> {
                    SectionTitle("31-BAND GRAPHIC EQUALIZER", blue)
                    ChannelTiles(channel, blue, pale, dark) { channel = it }
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(7.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("CHANNEL CH$channel", color = dark, fontWeight = FontWeight.Bold)
                            Text("SELECT FREQUENCY BAND", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Column(Modifier.height(150.dp).verticalScroll(rememberScrollState())) {
                                NakamichiNDSK4085AU.eqFrequenciesHz.forEachIndexed { index, hz ->
                                    FilterChip(selected = band == index, onClick = { band = index },
                                        label = { Text("%02d    %d Hz".format(index + 1, hz), fontSize = 11.sp) })
                                }
                            }
                            Text("BAND ${band + 1}  •  ${NakamichiNDSK4085AU.eqFrequenciesHz[band]} Hz", color = dark, fontWeight = FontWeight.Bold)
                            ValueSlider("GAIN", currentGain, "%.1f dB".format(currentGain), -20f..20f, blue) { gain[bandKey] = it }
                            ValueSlider("Q FACTOR", currentQ, "%.2f".format(currentQ), 0.1f..20f, blue) { qValues[bandKey] = it }
                            Text("HPF  •  LPF  •  PEQ  •  BYPASS", color = blue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                            Text("Crossover controls are available in the main app. Model-specific filter limits need verification.", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
                "MIXER" -> {
                    SectionTitle("INPUT / OUTPUT MIXER", blue)
                    ChannelTiles(channel, blue, pale, dark) { channel = it }
                    NakamichiNDSK4085AU.mixerInputs.forEachIndexed { index, input ->
                        val key = "$channel:$index"
                        Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(7.dp)) {
                            Column(Modifier.padding(10.dp)) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Text(input, color = dark, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                                    FilterChip(selected = mixEnabled[key] ?: false,
                                        onClick = { mixEnabled[key] = !(mixEnabled[key] ?: false) },
                                        label = { Text(if (mixEnabled[key] == true) "ON" else "OFF") })
                                }
                                val v = mixLevel[key] ?: 0f
                                ValueSlider("INPUT LEVEL", v, "%.1f dB".format(v), -60f..12f, blue) { mixLevel[key] = it }
                            }
                        }
                    }
                }
                else -> {
                    SectionTitle("SYSTEM SETTINGS", blue)
                    Card(colors = CardDefaults.cardColors(containerColor = Color.White), shape = RoundedCornerShape(7.dp)) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(9.dp)) {
                            Text("PRESET MEMORY", color = dark, fontWeight = FontWeight.Bold)
                            Row(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                (1..6).forEach { slot ->
                                    FilterChip(selected = preset == slot, onClick = { preset = slot }, label = { Text("PR$slot") })
                                }
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Button(onClick = {
                                    val map = mutableMapOf<String, Float>()
                                    level.forEach { (k,v) -> map["level:$k"] = v }
                                    delay.forEach { (k,v) -> map["delay:$k"] = v }
                                    gain.forEach { (k,v) -> map["gain:$k"] = v }
                                    qValues.forEach { (k,v) -> map["q:$k"] = v }
                                    mixLevel.forEach { (k,v) -> map["mix:$k"] = v }
                                    savedPresets[preset] = map
                                }, colors = ButtonDefaults.buttonColors(containerColor = blue)) { Text("SAVE PR$preset") }
                                Button(onClick = {
                                    savedPresets[preset]?.forEach { (key,v) ->
                                        val parts = key.split(":", limit = 2)
                                        if (parts.size == 2) when(parts[0]) {
                                            "level" -> level[parts[1].toInt()] = v
                                            "delay" -> delay[parts[1].toInt()] = v
                                            "gain" -> gain[parts[1]] = v
                                            "q" -> qValues[parts[1]] = v
                                            "mix" -> mixLevel[parts[1]] = v
                                        }
                                    }
                                }, colors = ButtonDefaults.buttonColors(containerColor = dark)) { Text("LOAD PR$preset") }
                            }
                            FilterChip(selected = noiseGate, onClick = { noiseGate = !noiseGate },
                                label = { Text("NOISE GATE  ${if (noiseGate) "ON" else "OFF"}") })
                            Text(if (savedPresets.containsKey(preset)) "PR$preset • Saved for this session" else "PR$preset • Empty")
                            Text("Factory reset, input source level dan local effect akan ditambah selepas spesifikasi model disahkan.", color = Color.Gray, fontSize = 10.sp)
                        }
                    }
                }
            }
            Text("OFFLINE SIMULATION • Tiada arahan Bluetooth / USB dihantar ke DSP.", color = Color(0xFF78858D), fontSize = 10.sp)
        }
    }
}

@Composable
private fun SectionTitle(title: String, accent: Color) {
    Text(title, color = accent, fontSize = 13.sp, fontWeight = FontWeight.Bold,
        modifier = Modifier.fillMaxWidth().background(Color.White, RoundedCornerShape(5.dp)).padding(10.dp))
}

@Composable
private fun ChannelTiles(selected: Int, accent: Color, pale: Color, text: Color, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        (1..2).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                (1..4).forEach { col ->
                    val number = (row - 1) * 4 + col
                    Button(onClick = { onSelect(number) }, modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(5.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (selected == number) accent else pale,
                            contentColor = if (selected == number) Color.White else text
                        )) { Text("CH$number", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@Composable
private fun ValueSlider(title: String, value: Float, display: String, range: ClosedFloatingPointRange<Float>,
                        accent: Color, onValue: (Float) -> Unit) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(title, color = Color(0xFF53636D), fontSize = 10.sp, fontWeight = FontWeight.Bold)
            Text(display, color = Color(0xFF26343D), fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onValue,
            valueRange = range)
    }
}
