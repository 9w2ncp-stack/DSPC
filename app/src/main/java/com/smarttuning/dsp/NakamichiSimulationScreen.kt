package com.smarttuning.dsp

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Offline simulation only. No Bluetooth, USB or DSP hardware writes are performed.
 */
@Composable
fun NakamichiSimulationScreen() {
    var selectedTab by remember { mutableStateOf("CHANNEL") }
    var selectedBrand by remember { mutableStateOf("Nakamichi") }
    var selectedChannel by remember { mutableIntStateOf(1) }
    var selectedBand by remember { mutableIntStateOf(0) }
    var delayUnit by remember { mutableStateOf(DelayUnit.MILLISECONDS) }
    var noiseGate by remember { mutableStateOf(false) }
    var selectedPreset by remember { mutableIntStateOf(1) }
    val levels = remember { mutableStateMapOf<String, Float>() }
    val delays = remember { mutableStateMapOf<String, Float>() }
    val polarities = remember { mutableStateMapOf<String, Boolean>() }
    val gains = remember { mutableStateMapOf<String, Float>() }
    val qs = remember { mutableStateMapOf<String, Float>() }
    val mixerOn = remember { mutableStateMapOf<String, Boolean>() }
    val mixerLevels = remember { mutableStateMapOf<String, Float>() }
    val presets = remember { mutableStateMapOf<Int, Map<String, Float>>() }
    val channel = NakamichiNDSK4085AU.channels[selectedChannel - 1]
    val frequency = NakamichiNDSK4085AU.eqFrequenciesHz[selectedBand]
    val channelKey = selectedChannel.toString()
    val bandKey = "$selectedChannel:$selectedBand"
    val level = levels[channelKey] ?: 60f
    val delay = delays[channelKey] ?: 0f
    val gain = gains[bandKey] ?: 0f
    val q = qs[bandKey] ?: 1f

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(12.dp)) {
                Text("DSP SMART TUNING PRO", style = MaterialTheme.typography.titleMedium)
                Text("UNIVERSAL DSP CONTROL", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Text("Pilih jenama dan model. Mod ini simulasi sahaja; kawalan perkakasan memerlukan protokol model yang disahkan.", style = MaterialTheme.typography.bodySmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = selectedBrand == "Nakamichi", onClick = { selectedBrand = "Nakamichi" },
                        label = { Text("NAKAMICHI") })
                    FilterChip(selected = selectedBrand == "Stellar", onClick = { selectedBrand = "Stellar" },
                        label = { Text("STELLAR") })
                }
                Text(if (selectedBrand == "Nakamichi") "Profil: NDSK4085AU (rujukan UI)" else "Profil: Stellar 8-Channel (susun atur generik)",
                    style = MaterialTheme.typography.labelMedium)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf("CHANNEL", "EQ", "MIXER", "SYSTEM").forEach { tab ->
                FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab }, label = { Text(tab, fontSize = 10.sp) })
            }
        }
        when (selectedTab) {
            "CHANNEL" -> {
                Text("Output Channel • CH1–CH8", style = MaterialTheme.typography.titleSmall)
                ChannelPicker(selectedChannel) { selectedChannel = it }
                Text("Label: ${channel.displayedName}")
                Text("Output level: ${level.toInt()}%")
                Slider(value = level, onValueChange = { levels[channelKey] = it }, valueRange = 0f..100f)
                Text("Delay unit")
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    DelayUnit.values().forEach { unit ->
                        FilterChip(selected = delayUnit == unit, onClick = { delayUnit = unit },
                            label = { Text(when (unit) {
                                DelayUnit.MILLISECONDS -> "MS"
                                DelayUnit.CENTIMETERS -> "CM"
                                DelayUnit.INCHES -> "INCH"
                            }) })
                    }
                }
                Text("Delay: ${"%.3f".format(delay)} ${delayUnit.name}")
                Slider(value = delay, onValueChange = { delays[channelKey] = it }, valueRange = 0f..100f)
                FilterChip(selected = polarities[channelKey] ?: false,
                    onClick = { polarities[channelKey] = !(polarities[channelKey] ?: false) },
                    label = { Text(if (polarities[channelKey] == true) "Polarity: 180°" else "Polarity: 0°") })
            }
            "EQ" -> {
                Text("31-Band Graphic EQ • CH$selectedChannel", style = MaterialTheme.typography.titleSmall)
                ChannelPicker(selectedChannel) { selectedChannel = it }
                Text("Pilih satu daripada 31 jalur frekuensi:")
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    NakamichiNDSK4085AU.eqFrequenciesHz.forEachIndexed { index, hz ->
                        FilterChip(selected = selectedBand == index, onClick = { selectedBand = index },
                            label = { Text("${index + 1}. ${hz} Hz") })
                    }
                }
                Text("Band ${selectedBand + 1}: ${frequency} Hz")
                Text("Gain: ${"%.1f".format(gain)} dB")
                Slider(value = gain, onValueChange = { gains[bandKey] = it }, valueRange = -20f..20f)
                Text("Q: ${"%.2f".format(q)}")
                Slider(value = q, onValueChange = { qs[bandKey] = it }, valueRange = 0.1f..20f)
                Text("Nilai EQ disimpan berasingan bagi setiap channel dan band dalam sesi simulasi ini.")
            }
            "MIXER" -> {
                Text("Mixer Matrix • Input → CH$selectedChannel", style = MaterialTheme.typography.titleSmall)
                ChannelPicker(selectedChannel) { selectedChannel = it }
                NakamichiNDSK4085AU.mixerInputs.forEachIndexed { index, input ->
                    val key = "$selectedChannel:$index"
                    val enabled = mixerOn[key] ?: false
                    val inputLevel = mixerLevels[key] ?: 0f
                    Card {
                        Column(Modifier.padding(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(input, style = MaterialTheme.typography.titleSmall)
                                FilterChip(selected = enabled, onClick = { mixerOn[key] = !enabled },
                                    label = { Text(if (enabled) "ON" else "OFF") })
                            }
                            Text("Input level: ${inputLevel.toInt()} dB")
                            Slider(value = inputLevel, onValueChange = { mixerLevels[key] = it }, valueRange = -60f..12f)
                        }
                    }
                }
            }
            else -> {
                Text("System • Preset PR1–PR6", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..6).forEach { slot ->
                        FilterChip(selected = selectedPreset == slot, onClick = { selectedPreset = slot },
                            label = { Text("PR$slot") })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = false, onClick = {
                        val snapshot = mutableMapOf<String, Float>()
                        levels.forEach { (k, v) -> snapshot["level:$k"] = v }
                        delays.forEach { (k, v) -> snapshot["delay:$k"] = v }
                        gains.forEach { (k, v) -> snapshot["gain:$k"] = v }
                        qs.forEach { (k, v) -> snapshot["q:$k"] = v }
                        mixerLevels.forEach { (k, v) -> snapshot["mix:$k"] = v }
                        presets[selectedPreset] = snapshot
                    }, label = { Text("Save PR$selectedPreset") })
                    FilterChip(selected = false, onClick = {
                        presets[selectedPreset]?.forEach { (key, value) ->
                            val parts = key.split(":", limit = 2)
                            if (parts.size == 2) when (parts[0]) {
                                "level" -> levels[parts[1]] = value
                                "delay" -> delays[parts[1]] = value
                                "gain" -> gains[parts[1]] = value
                                "q" -> qs[parts[1]] = value
                                "mix" -> mixerLevels[parts[1]] = value
                            }
                        }
                    }, label = { Text("Load PR$selectedPreset") })
                }
                FilterChip(selected = noiseGate, onClick = { noiseGate = !noiseGate },
                    label = { Text("Noise Gate: ${if (noiseGate) "ON" else "OFF"}") })
                Text(if (presets.containsKey(selectedPreset)) "PR$selectedPreset mempunyai data simulasi." else "PR$selectedPreset masih kosong.")
                Text("Preset disimpan dalam memori sesi sahaja; belum kekal selepas aplikasi ditutup.")
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun ChannelPicker(selected: Int, onSelect: (Int) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
        (0..1).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (1..4).forEach { col ->
                    val number = row * 4 + col
                    FilterChip(selected = selected == number, onClick = { onSelect(number) },
                        label = { Text("CH$number") })
                }
            }
        }
    }
}
