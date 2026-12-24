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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * UI-only Nakamichi NDSK4085AU sandbox.
 * State is held in Compose memory and is never sent to hardware.
 */
@Composable
fun NakamichiSimulationScreen() {
    var selectedTab by remember { mutableStateOf("CHANNEL") }
    var selectedChannel by remember { mutableIntStateOf(1) }
    var selectedBand by remember { mutableIntStateOf(0) }
    var delayUnit by remember { mutableStateOf(DelayUnit.MILLISECONDS) }
    var delayValue by remember { mutableFloatStateOf(0f) }
    var level by remember { mutableFloatStateOf(60f) }
    var gain by remember { mutableFloatStateOf(0f) }
    var q by remember { mutableFloatStateOf(8.01f) }
    var noiseGate by remember { mutableStateOf(false) }
    var selectedPreset by remember { mutableIntStateOf(1) }

    val channel = NakamichiNDSK4085AU.channels[selectedChannel - 1]
    val frequency = NakamichiNDSK4085AU.eqFrequenciesHz[selectedBand]

    Column(
        Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(10.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)) {
            Column(Modifier.padding(12.dp)) {
                Text("NAKAMICHI NDSK4085AU", style = MaterialTheme.typography.titleMedium)
                Text("SIMULATION MODE • OFFLINE", color = MaterialTheme.colorScheme.primary, fontSize = 12.sp)
                Text("Model UI based on Nakamichi-K V1.3.0 screenshots. No hardware commands are sent.",
                    style = MaterialTheme.typography.bodySmall)
            }
        }

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            listOf("CHANNEL", "EQ", "MIXER", "SYSTEM").forEach { tab ->
                FilterChip(selected = selectedTab == tab, onClick = { selectedTab = tab },
                    label = { Text(tab, fontSize = 10.sp) })
            }
        }

        when (selectedTab) {
            "CHANNEL" -> {
                Text("Output Channel • CH1–CH8", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..4).forEach { number ->
                        FilterChip(selected = selectedChannel == number, onClick = { selectedChannel = number },
                            label = { Text("CH$number") })
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (5..8).forEach { number ->
                        FilterChip(selected = selectedChannel == number, onClick = { selectedChannel = number },
                            label = { Text("CH$number") })
                    }
                }
                Text("Label: ${channel.displayedName} • Level: ${level.toInt()}")
                Slider(value = level, onValueChange = { level = it }, valueRange = 0f..100f)
                Text("Delay unit")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    DelayUnit.values().forEach { unit ->
                        FilterChip(selected = delayUnit == unit, onClick = { delayUnit = unit },
                            label = { Text(when (unit) {
                                DelayUnit.MILLISECONDS -> "MS"
                                DelayUnit.CENTIMETERS -> "CM"
                                DelayUnit.INCHES -> "INCH"
                            }) })
                    }
                }
                Text("Delay: ${"%.3f".format(delayValue)}")
                Slider(value = delayValue, onValueChange = { delayValue = it }, valueRange = 0f..100f)
                Text("Polarity / phase: simulation control only")
            }
            "EQ" -> {
                Text("31-Band Graphic EQ • CH$selectedChannel", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..8).forEach { number ->
                        FilterChip(selected = selectedChannel == number, onClick = { selectedChannel = number },
                            label = { Text("CH$number") })
                    }
                }
                Text("Band ${selectedBand + 1} • ${frequency} Hz")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = selectedBand == 0, onClick = { selectedBand = 0 }, label = { Text("First") })
                    FilterChip(selected = selectedBand == 15, onClick = { selectedBand = 15 }, label = { Text("Mid") })
                    FilterChip(selected = selectedBand == 30, onClick = { selectedBand = 30 }, label = { Text("Last") })
                }
                Text("Gain: ${"%.1f".format(gain)} dB")
                Slider(value = gain, onValueChange = { gain = it }, valueRange = -20f..20f)
                Text("Q: ${"%.2f".format(q)}")
                Slider(value = q, onValueChange = { q = it }, valueRange = 0.1f..20f)
                Text("HPF 20 Hz • LPF 20 kHz • PEQ / Bypass / Reset are planned UI controls.")
            }
            "MIXER" -> {
                Text("Mixer • Input source list", style = MaterialTheme.typography.titleSmall)
                Text("Selected output: CH$selectedChannel")
                NakamichiNDSK4085AU.mixerInputs.forEach { input ->
                    var enabled by remember(selectedChannel, input) { mutableStateOf(false) }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(input)
                        FilterChip(selected = enabled, onClick = { enabled = !enabled },
                            label = { Text(if (enabled) "ON" else "OFF") })
                    }
                }
                Text("Mixer values are local simulation state only.")
            }
            else -> {
                Text("System • Preset & Noise Gate", style = MaterialTheme.typography.titleSmall)
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    (1..6).forEach { slot ->
                        FilterChip(selected = selectedPreset == slot, onClick = { selectedPreset = slot },
                            label = { Text("PR$slot") })
                    }
                }
                Text("Selected preset: PR$selectedPreset")
                FilterChip(selected = noiseGate, onClick = { noiseGate = !noiseGate },
                    label = { Text("Noise Gate: ${if (noiseGate) "ON" else "OFF"}") })
                Text("Local effect: Flat • USB: 0 • Bluetooth: 0")
                Text("Factory reset is intentionally not implemented in simulation.")
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}
