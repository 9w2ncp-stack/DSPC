package com.smarttuning.dsp

/**
 * Calculates relative speaker delays from measured distances to the listening position.
 * Legacy callers retain safe sanitization; the calibration screen validates strict inputs.
 * Output is advisory and is never written to DSP hardware.
 */
object TimeAlignmentEngine {
    fun calculate(distancesCm: List<Float>, temperatureCelsius: Float = 20f): List<Float> {
        if (distancesCm.isEmpty()) return emptyList()
        val safeDistances = distancesCm.map { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
        return AcousticCalibrationEngine.calculateRelativeDelaysMs(safeDistances, temperatureCelsius)
    }
}
