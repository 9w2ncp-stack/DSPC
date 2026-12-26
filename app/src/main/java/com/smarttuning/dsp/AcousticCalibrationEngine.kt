package com.smarttuning.dsp

import kotlin.math.abs
import kotlin.math.sqrt

/**
 * Pure, offline acoustic-calibration calculations.
 * These functions only produce recommendations. They never communicate with a DSP.
 */
object AcousticCalibrationEngine {
    const val EQ_BAND_COUNT = 31
    private const val MIN_FREQUENCY_HZ = 20f
    private const val MAX_FREQUENCY_HZ = 20000f

    data class EqSuggestion(val gainsDb: List<Float>, val limitedBandCount: Int, val maxAbsoluteGainDb: Float)
    data class CrossoverCheck(val valid: Boolean, val issues: List<String>)
    data class PolarityEstimate(val correlation: Float, val confidence: Float, val invertPolarityRecommended: Boolean)

    fun suggestGraphicEq(
        measuredDb: List<Float>,
        targetDb: List<Float>,
        sensitivity: Float = 0.7f,
        maxCutDb: Float = 6f,
        maxBoostDb: Float = 3f,
        smoothingRadius: Int = 1
    ): EqSuggestion {
        require(measuredDb.size == EQ_BAND_COUNT) { "Measured response must contain 31 bands." }
        require(targetDb.size == EQ_BAND_COUNT) { "Target response must contain 31 bands." }
        require(measuredDb.all { it.isFinite() } && targetDb.all { it.isFinite() }) { "Response contains non-finite values." }
        require(sensitivity.isFinite() && sensitivity in 0f..1.5f) { "Sensitivity must be between 0 and 1.5." }
        require(maxCutDb.isFinite() && maxCutDb in 0f..12f) { "Maximum cut must be between 0 and 12 dB." }
        require(maxBoostDb.isFinite() && maxBoostDb in 0f..6f) { "Maximum boost must be between 0 and 6 dB." }
        require(smoothingRadius in 0..5) { "Smoothing radius must be between 0 and 5." }
        val raw = measuredDb.indices.map { (targetDb[it] - measuredDb[it]) * sensitivity }
        val smoothed = raw.indices.map { index ->
            if (smoothingRadius == 0) raw[index] else {
                val from = (index - smoothingRadius).coerceAtLeast(0)
                val to = (index + smoothingRadius).coerceAtMost(raw.lastIndex)
                raw.subList(from, to + 1).average().toFloat()
            }
        }
        var limited = 0
        val gains = smoothed.map { value ->
            val bounded = value.coerceIn(-maxCutDb, maxBoostDb)
            if (bounded != value) limited++
            bounded
        }
        return EqSuggestion(gains, limited, gains.maxOfOrNull { abs(it) } ?: 0f)
    }

    fun calculateRelativeDelaysMs(distancesCm: List<Float>, temperatureCelsius: Float = 20f): List<Float> {
        require(distancesCm.isNotEmpty()) { "At least one speaker distance is required." }
        require(distancesCm.all { it.isFinite() && it >= 0f && it <= 2000f }) { "Distances must be between 0 and 2000 cm." }
        require(temperatureCelsius.isFinite() && temperatureCelsius in -20f..60f) { "Temperature must be between -20 and 60 C." }
        val speedOfSoundMps = 331.3f + 0.606f * temperatureCelsius
        val farthest = distancesCm.maxOrNull() ?: 0f
        return distancesCm.map { ((farthest - it) / (speedOfSoundMps * 100f)) * 1000f }
    }

    fun validateCrossover(hpfHz: Float, lpfHz: Float, slopeDbPerOctave: Int): CrossoverCheck {
        val issues = mutableListOf<String>()
        if (!hpfHz.isFinite() || hpfHz !in MIN_FREQUENCY_HZ..MAX_FREQUENCY_HZ) issues += "HPF must be between 20 Hz and 20 kHz."
        if (!lpfHz.isFinite() || lpfHz !in MIN_FREQUENCY_HZ..MAX_FREQUENCY_HZ) issues += "LPF must be between 20 Hz and 20 kHz."
        if (hpfHz.isFinite() && lpfHz.isFinite() && hpfHz >= lpfHz) issues += "HPF must be lower than LPF."
        if (slopeDbPerOctave !in setOf(12, 18, 24, 36, 48)) issues += "Slope must be 12, 18, 24, 36 or 48 dB/oct."
        return CrossoverCheck(issues.isEmpty(), issues)
    }

    /** Correlation aid only; not a substitute for calibrated acoustic phase measurement. */
    fun estimateRelativePolarity(reference: List<Float>, measured: List<Float>): PolarityEstimate {
        require(reference.size == measured.size && reference.size >= 8) { "Signals must have equal length and at least 8 samples." }
        require(reference.all { it.isFinite() } && measured.all { it.isFinite() }) { "Signal contains non-finite samples." }
        val meanA = reference.average().toFloat()
        val meanB = measured.average().toFloat()
        val a = reference.map { it - meanA }
        val b = measured.map { it - meanB }
        val numerator = a.indices.sumOf { (a[it] * b[it]).toDouble() }
        val energyA = a.sumOf { (it * it).toDouble() }
        val energyB = b.sumOf { (it * it).toDouble() }
        require(energyA > 1e-12 && energyB > 1e-12) { "Signals must contain measurable variation." }
        val correlation = (numerator / sqrt(energyA * energyB)).toFloat().coerceIn(-1f, 1f)
        return PolarityEstimate(correlation, abs(correlation), correlation <= -0.5f)
    }

    fun smoothSpectrum(values: List<Float>, radius: Int = 1): List<Float> {
        require(values.isNotEmpty()) { "Spectrum cannot be empty." }
        require(values.all { it.isFinite() }) { "Spectrum contains non-finite values." }
        require(radius in 0..10) { "Radius must be between 0 and 10." }
        if (radius == 0) return values.toList()
        return values.indices.map { index ->
            val start = (index - radius).coerceAtLeast(0)
            val end = (index + radius).coerceAtMost(values.lastIndex)
            values.subList(start, end + 1).average().toFloat()
        }
    }
}
