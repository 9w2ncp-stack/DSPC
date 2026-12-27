package com.smarttuning.dsp

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.SettingsInputComponent
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

enum class StudioMode { EASY, PRO }

private val StudioGraphite = Color(0xFF101820)
private val StudioSurface = Color(0xFF202B36)
private val StudioSurfaceRaised = Color(0xFF293846)
private val StudioCyan = Color(0xFF20B8E8)
private val StudioGreen = Color(0xFF65D6A3)
private val StudioMuted = Color(0xFF9BAAB7)

@Composable
fun StudioTopBar(
    title: String,
    mode: StudioMode,
    onModeChange: (StudioMode) -> Unit,
    language: String,
    onLanguageToggle: () -> Unit,
    onBack: (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().background(StudioGraphite).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        if (onBack != null) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(horizontal = 8.dp)) {
                Text("‹", color = StudioCyan, style = MaterialTheme.typography.headlineSmall)
            }
        }
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Text("PROFESSIONAL AUDIO STUDIO", color = StudioMuted, style = MaterialTheme.typography.labelSmall)
        }
        Row(
            modifier = Modifier.background(StudioSurface, RoundedCornerShape(50)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeChip("EASY", mode == StudioMode.EASY) { onModeChange(StudioMode.EASY) }
            ModeChip("PRO", mode == StudioMode.PRO) { onModeChange(StudioMode.PRO) }
        }
        TextButton(onClick = onLanguageToggle, contentPadding = PaddingValues(horizontal = 4.dp)) {
            Text(language, color = StudioCyan, style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun ModeChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        modifier = Modifier.padding(3.dp).clickable(onClick = onClick),
        color = if (selected) StudioCyan else Color.Transparent,
        shape = RoundedCornerShape(50)
    ) {
        Text(
            label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
            color = if (selected) StudioGraphite else StudioMuted,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun StudioDashboard(
    mode: StudioMode,
    onNavigate: (String) -> Unit,
    selectedPreset: Int,
    onPresetSelect: (Int) -> Unit,
    onPresetSave: (Int) -> Unit,
    onPresetLoad: (Int) -> Unit,
    channelRoles: List<String>,
    channelPositions: List<String>,
    speakerDistances: List<String>,
    polarityStates: List<String>
) {
    val modules = if (mode == StudioMode.EASY) {
        listOf(
            Triple("AUTO TUNING", "Wizard ukur, analisis dan cadangan pintar", "AUTO_TUNING"),
            Triple("RTA ANALYZER", "Lihat spektrum audio secara langsung", "RTA"),
            Triple("MASTER TUNING", "Semak keseimbangan sistem", "MASTER"),
            Triple("DSP CONNECTION", "Sambungan dan status peranti", "DSP_CONNECT")
        )
    } else {
        listOf(
            Triple("AUTO TUNING", "Wizard ukur, analisis dan cadangan", "AUTO_TUNING"),
            Triple("RTA ANALYZER", "Spektrum 64 band dan peak hold", "RTA"),
            Triple("AUTO EQ", "Pelarasan EQ 31 band mengikut channel", "AUTO_EQ"),
            Triple("MASTER TUNING", "Analisis gabungan konfigurasi", "MASTER"),
            Triple("CROSSOVER", "HPF, LPF dan reka bentuk 3-way", "CROSSOVER"),
            Triple("TIME ALIGNMENT", "Delay berdasarkan jarak speaker", "ALIGNMENT"),
            Triple("PHASE / POLARITY", "Semakan polariti 8 channel", "PHASE"),
            Triple("CHANNEL SETUP", "Peranan dan lokasi output", "CHANNEL_SETUP"),
            Triple("PROFILE MANAGER", "Simpan dan urus profil", "PROFILES"),
            Triple("MEASUREMENT LAB", "Banding bacaan ukuran A/B", "MEASURE"),
            Triple("DSP CONNECTION", "Sambungan dan status peranti", "DSP_CONNECT")
        )
    }

    Column(
        Modifier.fillMaxSize().background(StudioGraphite).verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Column {
                Text("SOUND SYSTEM OVERVIEW", color = Color.White, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                Text(if (mode == StudioMode.EASY) "Mod ringkas • panduan pintar" else "Mod profesional • kawalan penuh", color = StudioCyan, style = MaterialTheme.typography.bodySmall)
            }
            Surface(color = StudioSurfaceRaised, shape = CircleShape) {
                Text("8 CH", modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp), color = StudioGreen, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            }
        }

        StudioSpeakerStage(channelRoles, channelPositions, speakerDistances, polarityStates)

        Card(
            colors = CardDefaults.cardColors(containerColor = StudioSurface),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SettingsInputComponent, contentDescription = null, tint = StudioCyan)
                    Spacer(Modifier.width(8.dp))
                    Text("DEVICE PRESET", color = Color.White, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.weight(1f))
                    Text("6 SLOT", color = StudioMuted, style = MaterialTheme.typography.labelSmall)
                }
                (1..6).toList().chunked(3).forEach { slots ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        slots.forEach { slot ->
                            OutlinedButton(
                                onClick = { onPresetSelect(slot); onPresetLoad(slot) },
                                modifier = Modifier.weight(1f).height(46.dp),
                                shape = RoundedCornerShape(12.dp),
                                border = androidx.compose.foundation.BorderStroke(1.dp, StudioCyan.copy(alpha = 0.45f)),
                                contentPadding = PaddingValues(4.dp)
                            ) { Text("PRESET $slot", color = StudioCyan, style = MaterialTheme.typography.labelSmall) }
                        }
                    }
                }
                OutlinedButton(
                    onClick = { onPresetSave(selectedPreset) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) { Text("SIMPAN KE SLOT $selectedPreset", color = StudioGreen) }
            }
        }

        Text("STUDIO MODULES", color = StudioCyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        modules.chunked(2).forEach { rowModules ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowModules.forEach { (name, description, route) ->
                    Card(
                        modifier = Modifier.weight(1f).heightIn(min = 112.dp).clickable { onNavigate(route) },
                        colors = CardDefaults.cardColors(containerColor = StudioSurfaceRaised),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Column(Modifier.padding(13.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
                            Icon(
                                when (route) {
                                    "RTA" -> Icons.Filled.GraphicEq
                                    "DSP_CONNECT" -> Icons.Filled.Bluetooth
                                    "MASTER" -> Icons.Filled.Tune
                                    else -> Icons.Filled.Mic
                                },
                                contentDescription = null,
                                tint = StudioCyan
                            )
                            Text(name, color = Color.White, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                            Text(description, color = StudioMuted, style = MaterialTheme.typography.bodySmall)
                        }
                    }
                }
                if (rowModules.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        Text(
            "Perubahan tetapan fizikal DSP kekal dikunci sehingga protokol dan keserasian perkakasan disahkan.",
            color = StudioMuted,
            style = MaterialTheme.typography.bodySmall
        )
    }
}

@Composable
private fun StudioSpeakerStage(
    channelRoles: List<String>,
    channelPositions: List<String>,
    speakerDistances: List<String>,
    polarityStates: List<String>
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = StudioSurface),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("8-CHANNEL SOUNDSTAGE", color = Color.White, fontWeight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Text("LAYOUT", color = StudioCyan, style = MaterialTheme.typography.labelSmall)
            }
            Canvas(Modifier.fillMaxWidth().height(190.dp)) {
                val w = size.width
                val h = size.height
                drawRoundRect(
                    color = StudioMuted.copy(alpha = 0.35f),
                    topLeft = Offset(w * 0.27f, h * 0.04f),
                    size = Size(w * 0.46f, h * 0.92f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(42.dp.toPx()),
                    style = Stroke(width = 2.dp.toPx())
                )
                drawRoundRect(
                    color = StudioCyan.copy(alpha = 0.18f),
                    topLeft = Offset(w * 0.32f, h * 0.18f),
                    size = Size(w * 0.36f, h * 0.64f),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(24.dp.toPx())
                )
                val points = listOf(
                    Offset(w * 0.35f, h * 0.22f), Offset(w * 0.65f, h * 0.22f),
                    Offset(w * 0.35f, h * 0.40f), Offset(w * 0.65f, h * 0.40f),
                    Offset(w * 0.35f, h * 0.68f), Offset(w * 0.65f, h * 0.68f),
                    Offset(w * 0.42f, h * 0.84f), Offset(w * 0.58f, h * 0.84f)
                )
                points.forEachIndexed { index, point ->
                    drawCircle(if (index < 6) StudioCyan else StudioGreen, 10.dp.toPx(), point)
                    drawCircle(Color.White.copy(alpha = 0.8f), 3.dp.toPx(), point)
                }
            }
            Text("CHANNEL TECHNICAL STATUS", color = StudioCyan, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
            (0 until 8).toList().chunked(2).forEach { channelPair ->
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    channelPair.forEach { index ->
                        StudioChannelPanel(
                            channel = index + 1,
                            role = channelRoles.getOrNull(index) ?: "—",
                            position = channelPositions.getOrNull(index) ?: "—",
                            distance = speakerDistances.getOrNull(index)?.takeIf { it != "0" } ?: "—",
                            polarity = polarityStates.getOrNull(index) ?: "—"
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RowScope.StudioChannelPanel(
    channel: Int,
    role: String,
    position: String,
    distance: String,
    polarity: String
) {
    Card(
        modifier = Modifier.weight(1f),
        colors = CardDefaults.cardColors(containerColor = StudioSurfaceRaised),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("CH$channel", color = StudioCyan, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
            Text(role, color = Color.White, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Medium)
            Text(position, color = StudioMuted, style = MaterialTheme.typography.labelSmall)
            Text("Jarak: $distance", color = StudioMuted, style = MaterialTheme.typography.labelSmall)
            Text("Polariti: $polarity", color = StudioMuted, style = MaterialTheme.typography.labelSmall)
        }
    }
}
