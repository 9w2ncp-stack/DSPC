package com.smarttuning.dsp

import androidx.compose.material3.Text as MaterialText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle

val LocalAppLanguage = compositionLocalOf { "ms" }

private val translations = mapOf(
"PUSAT KAWALAN TUNING" to "TUNING CONTROL CENTER",
"Semua analisis dan penyediaan profil boleh dibuat tanpa DSP disambungkan. Penulisan tetapan perkakasan kekal dikunci sehingga protokol disahkan." to "All analysis and profile preparation can be done without a connected DSP. Hardware settings remain locked until the protocol is verified.",
"ANALISIS & AUTO TUNING" to "ANALYSIS & AUTO TUNING",
"REKA BENTUK SISTEM AUDIO" to "AUDIO SYSTEM DESIGN",
"PROFIL & PENGUKURAN" to "PROFILES & MEASUREMENTS",
"SAMBUNGAN PERKAKASAN" to "HARDWARE CONNECTION",
"Spektrum mikrofon 64 band • bacaan relatif" to "64-band microphone spectrum • relative reading",
"Cadangan EQ mengikut channel" to "Channel-based EQ recommendations",
"Analisis gabungan semua tetapan" to "Combined analysis of all settings",
"HPF / LPF dan reka bentuk 3-way" to "HPF / LPF and 3-way design",
"Kiraan kelewatan berdasarkan jarak speaker" to "Delay calculation based on speaker distance",
"Rekod dan semak polariti 8 channel" to "Record and review 8-channel polarity",
"Tetapkan peranan dan lokasi output" to "Set output roles and locations",
"Simpan, muat, eksport dan import profil" to "Save, load, export and import profiles",
"Simpan dan banding bacaan RTA A/B" to "Save and compare RTA A/B readings",
"Pilih sasaran DSP dan semak status sambungan" to "Select a DSP target and check connection status",
"‹ KEMBALI" to "‹ BACK",
"SAMBUNGAN PERANTI DSP" to "DSP DEVICE CONNECTION",
"Pilih sambungan perkakasan. Kawalan tulis hanya akan dibuka selepas protokol model disahkan." to "Select a hardware connection. Write controls will only be enabled after the model protocol is verified.",
"BUKA MODUL TUNING • RTA / AUTO EQ" to "OPEN TUNING MODULE • RTA / AUTO EQ",
"JANA ANALISIS MASTER" to "GENERATE MASTER ANALYSIS",
"Gabungan analisis EQ, crossover, jarak dan konfigurasi speaker. Semua hasil ialah cadangan manual." to "Combined EQ, crossover, distance and speaker-configuration analysis. All results are manual recommendations.",
"Mikrofon telefon tidak terkalibrasi. Phase akustik memerlukan kaedah pengukuran khusus. Tiada tetapan dihantar ke Stellar DSP." to "The phone microphone is not calibrated. Acoustic phase requires a dedicated measurement method. No settings are sent to the Stellar DSP.",
"Mikrofon telefon • 25 Hz – 18 kHz • 64 jalur spektrum" to "Phone microphone • 25 Hz – 18 kHz • 64 spectrum bands",
"MULA ANALISIS" to "START ANALYSIS",
"HENTI" to "STOP",
"Nilai rendah lebih stabil; nilai tinggi lebih responsif." to "Lower values are steadier; higher values respond faster.",
"Paparan dibekukan • mikrofon boleh terus berjalan" to "Display frozen • microphone may continue running",
"Analisis sedang berjalan" to "Analysis is running",
"Amplitud relatif sahaja, bukan dB SPL terkalibrasi." to "Relative amplitude only, not calibrated dB SPL.",
"Target curve, cadangan setiap channel, sejarah dan eksport JSON" to "Target curve, per-channel recommendations, history and JSON export",
"RESET FILTER" to "RESET FILTER",
"SAVE PEQ" to "SAVE PEQ",
"JANA & SIMPAN CADANGAN" to "GENERATE & SAVE RECOMMENDATION",
"Pilih channel, jalankan RTA, kemudian jana cadangan." to "Select a channel, run RTA, then generate a recommendation.",
"Had setiap band ±3 dB. Nilai ialah titik mula, bukan ukuran terkalibrasi." to "Each band is limited to ±3 dB. Values are a starting point, not calibrated measurements.",
"TIME ALIGNMENT PRO" to "TIME ALIGNMENT PRO",
"Masukkan jarak setiap speaker dari kedudukan pendengar (cm)." to "Enter each speaker's distance from the listening position (cm).",
"Jarak (cm)" to "Distance (cm)",
"KIRA DELAY SETIAP CHANNEL" to "CALCULATE DELAY FOR EACH CHANNEL",
"CADANGAN DELAY (ms)" to "DELAY RECOMMENDATION (ms)",
"RESET KIRAAN" to "RESET CALCULATION",
"CROSSOVER DESIGNER PRO" to "CROSSOVER DESIGNER PRO",
"Kalkulator HPF / LPF untuk sistem speaker aktif" to "HPF / LPF calculator for active speaker systems",
"SEMAK CROSSOVER" to "CHECK CROSSOVER",
"TETAPAN SAH" to "VALID SETTINGS",
"CROSSOVER 3-WAY PRO" to "3-WAY CROSSOVER PRO",
"ANALISIS 3-WAY" to "3-WAY ANALYSIS",
"ANALISIS SELESAI" to "ANALYSIS COMPLETE",
"PERLU SEMAK" to "REVIEW REQUIRED",
"Pilih channel untuk direkodkan" to "Select a channel to record",
"Selepas ujian mono dan semakan bunyi, rekod keputusan channel ini:" to "After the mono test and listening check, record this channel's result:",
"SAHKAN 0°" to "CONFIRM 0°",
"SAHKAN 180°" to "CONFIRM 180°",
"RESET CHANNEL" to "RESET CHANNEL",
"RINGKASAN 8 CHANNEL" to "8-CHANNEL SUMMARY",
"Tetapkan fungsi dan lokasi speaker bagi setiap output DSP." to "Set the speaker function and location for each DSP output.",
"SIMPAN KONFIGURASI 8 CHANNEL" to "SAVE 8-CHANNEL CONFIGURATION",
"RESET SEMUA CHANNEL" to "RESET ALL CHANNELS",
"Konfigurasi berjaya disimpan pada telefon ini." to "Configuration saved successfully on this phone.",
"Simpan semua tetapan tuning sebagai profil berasingan pada telefon." to "Save all tuning settings as separate profiles on this phone.",
"Nama profil" to "Profile name",
"SIMPAN PROFIL SEMASA" to "SAVE CURRENT PROFILE",
"EXPORT PROFIL SEMASA" to "EXPORT CURRENT PROFILE",
"IMPORT JSON" to "IMPORT JSON",
"Analisis 64 band, perbezaan A/B dan laporan perubahan relatif." to "64-band analysis, A/B differences and relative-change report.",
"SIMPAN SNAPSHOT A" to "SAVE SNAPSHOT A",
"SIMPAN SNAPSHOT B" to "SAVE SNAPSHOT B",
"ANALISIS PERBANDINGAN" to "COMPARISON ANALYSIS",
"PENGESANAN PERANTI" to "DEVICE DISCOVERY",
"IMBAS BLE" to "SCAN BLE",
"Belum ada peranti ditemui." to "No devices found yet.",
"STATUS PROTOKOL" to "PROTOCOL STATUS",
"BELUM DISAHKAN" to "NOT VERIFIED",
"Pengesanan" to "Discovery",
"Protokol" to "Protocol",
"Bacaan tetapan" to "Settings read",
"Keserasian model" to "Model compatibility",
"Penulisan tetapan" to "Settings write",
"DIKUNCI" to "LOCKED",
"DIBENARKAN" to "ALLOWED",
"Mod selamat aktif: tiada penulisan tetapan perkakasan dibenarkan." to "Safe mode active: hardware settings cannot be written."
)

fun translateUiText(text: String, language: String): String {
    if (language != "en") return text
    translations[text]?.let { return it }
    var translated = text
    listOf(
        "Kebenaran Bluetooth:" to "Bluetooth permission:",
        "Kebenaran mikrofon tidak diberikan." to "Microphone permission was not granted.",
        "Tersimpan:" to "Saved:",
        "Jarak" to "Distance",
        "SIMPAN" to "SAVE",
        "PULIHKAN" to "RESTORE",
        "DUPLICATE" to "DUPLICATE",
        "DELETE" to "DELETE",
        "Belum diuji" to "Not tested",
        "Tidak ditetapkan" to "Not assigned",
        "Belum ditetapkan" to "Not assigned"
    ).forEach { (ms, en) -> translated = translated.replace(ms, en) }
    return translated
}

@Composable
fun Text(text: String, modifier: Modifier = Modifier, color: Color = Color.Unspecified, style: TextStyle = TextStyle.Default) {
    MaterialText(translateUiText(text, LocalAppLanguage.current), modifier = modifier, color = color, style = style)
}
