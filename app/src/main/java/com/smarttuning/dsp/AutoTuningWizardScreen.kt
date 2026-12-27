package com.smarttuning.dsp

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlin.math.abs

/** Guided, explainable Auto Tuning assistant. Never writes to DSP hardware. */
@Composable
fun AutoTuningWizardScreen(
    spectrum: List<Float>,
    distancesCm: List<Float>,
    roles: List<String>,
    positions: List<String>,
    crossoverName: String,
    hpf: Int?,
    lpf: Int?,
    slope: Int,
    phaseChecks: List<String>,
    onOpenRta: () -> Unit,
    onOpenChannelSetup: () -> Unit,
    onOpenAlignment: () -> Unit,
    onOpenCrossover: () -> Unit
) {
    // Keep the wizard's working set when navigating to RTA, channel setup or alignment.
    val floatListSaver = remember {
        listSaver<List<Float>, Float>(save = { it }, restore = { it })
    }
    val stringListSaver = remember {
        listSaver<List<String>, String>(save = { it }, restore = { it })
    }
    var captured by rememberSaveable(stateSaver = floatListSaver) { mutableStateOf(emptyList()) }
    var report by rememberSaveable(stateSaver = stringListSaver) { mutableStateOf(emptyList()) }
    var selectedTarget by rememberSaveable { mutableStateOf("Flat") }
    var sensitivity by rememberSaveable { mutableFloatStateOf(1f) }
    var selectedChannel by rememberSaveable { mutableIntStateOf(1) }
    var eq by rememberSaveable(stateSaver = floatListSaver) { mutableStateOf(emptyList()) }

    val validSpectrum = captured.size == 64 && captured.any { it.isFinite() && it > 0f }
    val validDistances = distancesCm.size == 8 && distancesCm.all { it.isFinite() && it >= 0f } && distancesCm.any { it > 0f }
    val setupCount = roles.count { it.isNotBlank() && it != "Tidak ditetapkan" }

    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text("AI AUTO TUNING • 8 CHANNEL", style = MaterialTheme.typography.headlineSmall)
        Text("Wizard analisis berpandukan ukuran. AI menerangkan cadangan; pengguna menyemak sebelum sebarang tetapan manual dibuat.",
            style = MaterialTheme.typography.bodySmall)

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LANGKAH 1 • KONFIGURASI SPEAKER", style = MaterialTheme.typography.titleMedium)
                Text("$setupCount/8 channel mempunyai peranan speaker.")
                Text("${distancesCm.count { it > 0f }}/8 jarak speaker telah diisi.")
                Text("${phaseChecks.count { it.startsWith("Lulus") }}/8 semakan polariti direkodkan.")
                OutlinedButton(onClick = onOpenChannelSetup, modifier = Modifier.fillMaxWidth()) { Text("SEMAK 8-CHANNEL SETUP") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LANGKAH 2 • UKUR RESPONS AUDIO", style = MaterialTheme.typography.titleMedium)
                Text(if (validSpectrum) "Snapshot disimpan: 64 band tersedia." else "Belum ada bacaan. Buka RTA, jalankan pengukuran dan kembali ke wizard.")
                OutlinedButton(onClick = onOpenRta, modifier = Modifier.fillMaxWidth()) { Text("BUKA RTA ANALYZER") }
                Button(onClick = { captured = spectrum.toList(); report = emptyList(); eq = emptyList() },
                    enabled = spectrum.size == 64 && spectrum.any { it.isFinite() && it > 0f },
                    modifier = Modifier.fillMaxWidth()) { Text("AMBIL SNAPSHOT RTA") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LANGKAH 3 • AI EQ RECOMMENDATION", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Flat", "Warm", "Bright").forEach { target ->
                        FilterChip(selected = selectedTarget == target, onClick = { selectedTarget = target }, label = { Text(target) })
                    }
                }
                Text("Kepekaan analisis: %.1fx".format(sensitivity))
                Slider(value = sensitivity, onValueChange = { sensitivity = it }, valueRange = 0.5f..1.5f)
                Text("Channel EQ: CH$selectedChannel")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..8).forEach { ch -> FilterChip(selected = selectedChannel == ch, onClick = { selectedChannel = ch }, label = { Text("$ch") }) }
                }
                Button(enabled = validSpectrum, onClick = { eq = AutoEqEngine.suggest(captured, selectedTarget, sensitivity) },
                    modifier = Modifier.fillMaxWidth()) { Text("JANA CADANGAN EQ 31-BAND") }
                if (eq.isNotEmpty()) {
                    Text("Cadangan CH$selectedChannel • had ±3 dB", style = MaterialTheme.typography.titleSmall)
                    eq.forEachIndexed { index, gain ->
                        if (abs(gain) >= 0.1f) Text("Band ${index + 1}: ${if (gain >= 0) "+" else ""}${"%.1f".format(gain)} dB")
                    }
                    if (eq.all { abs(it) < 0.1f }) Text("Tiada pelarasan ketara dicadangkan untuk bacaan ini.")
                }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("LANGKAH 4 • ANALISIS SISTEM", style = MaterialTheme.typography.titleMedium)
                Text("Crossover: $crossoverName • HPF ${hpf ?: "—"} Hz • LPF ${lpf ?: "—"} Hz • slope $slope dB/oct")
                Button(onClick = {
                    report = MasterTuningEngine.analyze(captured, distancesCm, roles, positions,
                        crossoverName, hpf, lpf, slope, phaseChecks).lines()
                }, enabled = validSpectrum || validDistances || setupCount > 0, modifier = Modifier.fillMaxWidth()) {
                    Text("JANA LAPORAN AI MASTER")
                }
                if (report.isNotEmpty()) report.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                OutlinedButton(onClick = onOpenAlignment, modifier = Modifier.fillMaxWidth()) { Text("SEMAK TIME ALIGNMENT") }
                OutlinedButton(onClick = onOpenCrossover, modifier = Modifier.fillMaxWidth()) { Text("SEMAK CROSSOVER") }
            }
        }

        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("LANGKAH 5 • PENGESAHAN KESELAMATAN", style = MaterialTheme.typography.titleMedium)
                Text("Status: CADANGAN SAHAJA. Tiada data ditulis ke DSP daripada wizard ini.")
                Text("Mikrofon telefon belum dianggap terkalibrasi. Fasa akustik sebenar memerlukan pengukuran rujukan masa. Sahkan cadangan melalui pengukuran dan pendengaran.")
                Text("Penghantaran automatik hanya boleh diaktifkan selepas protokol STELLAR/Nakamichi bagi model sebenar disahkan.")
            }
        }
    }
}
