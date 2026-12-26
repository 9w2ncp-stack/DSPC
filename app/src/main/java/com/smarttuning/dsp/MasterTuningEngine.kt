package com.smarttuning.dsp

import kotlin.math.abs

/** Combined 8-channel tuning advisor. No hardware writes. */
object MasterTuningEngine {
    fun analyze(
        spectrum: List<Float>,
        distancesCm: List<Float>,
        roles: List<String>,
        positions: List<String>,
        crossoverName: String,
        hpf: Int?,
        lpf: Int?,
        slope: Int,
        phaseChecks: List<String>,
        temperatureCelsius: Float = 20f
    ): String {
        val out = mutableListOf("MASTER TUNING REPORT", "Status: CADANGAN MANUAL • bukan konfigurasi DSP aktif")
        if (spectrum.size == 64 && spectrum.any { it.isFinite() && it > 0f }) {
            val initial = AutoEqEngine.suggest(spectrum, "Flat", 1f)
            val eq = AcousticCalibrationEngine.suggestGraphicEq(
                measuredDb = initial.map { -it },
                targetDb = List(AcousticCalibrationEngine.EQ_BAND_COUNT) { 0f },
                sensitivity = 1f,
                maxCutDb = 3f,
                maxBoostDb = 3f,
                smoothingRadius = 1
            ).gainsDb
            out += "EQ: cadangan 31-band diproses dengan smoothing konservatif, had -3/+3 dB."
            out += "Band perubahan terbesar: " + eq.withIndex().sortedByDescending { abs(it.value) }.take(5)
                .joinToString { "B${it.index + 1} ${if (it.value >= 0) "+" else ""}${"%.1f".format(it.value)} dB" }
        } else out += "EQ: tiada data RTA sah. Jalankan RTA dahulu."

        if (distancesCm.size == 8 && distancesCm.all { it.isFinite() && it in 0f..2000f } && distancesCm.any { it > 0f }) {
            val delays = AcousticCalibrationEngine.calculateRelativeDelaysMs(distancesCm, temperatureCelsius)
            out += "TIME ALIGNMENT: suhu ${"%.1f".format(temperatureCelsius)} °C; " +
                delays.mapIndexed { i, value -> "CH${i + 1} ${"%.2f".format(value)} ms" }.joinToString(" | ")
        } else out += "TIME ALIGNMENT: lengkapkan jarak 8 channel (0–2000 cm)."

        val crossover = CrossoverEngine.calculate(hpf, lpf, slope)
        out += if (crossover.valid) "CROSSOVER ($crossoverName): HPF ${crossover.hpf} Hz, LPF ${crossover.lpf} Hz, slope $slope dB/oct — sah."
            else "CROSSOVER: ${crossover.message}"
        out += "SPEAKER SETUP: ${roles.count { it.isNotBlank() && it != "Tidak ditetapkan" }}/8 peranan; ${positions.count { it.isNotBlank() && it != "Belum ditetapkan" }}/8 lokasi."
        out += "PHASE: ${phaseChecks.count { it.startsWith("Lulus") }}/8 keputusan ujian manual."
        out += "Phase akustik sebenar memerlukan pengukuran rujukan masa/dua saluran; RTA mono telefon tidak mencukupi."
        out += "Semak cadangan dan sahkan melalui pengukuran serta pendengaran sebelum tetapan dimasukkan secara manual."
        return out.joinToString("\n")
    }
}
