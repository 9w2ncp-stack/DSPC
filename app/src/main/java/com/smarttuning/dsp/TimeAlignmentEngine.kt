package com.smarttuning.dsp

/**
 * Relative delay calculation using temperature-adjusted speed of sound.
 * Output is advisory and is never written to DSP hardware.
 */
object TimeAlignmentEngine {
    fun calculate(distancesCm: List<Float>, temperatureCelsius: Float = 20f): List<Float> {
        if (distancesCm.isEmpty()) return emptyList()
        return AcousticCalibrationEngine.calculateRelativeDelaysMs(distancesCm, temperatureCelsius)
    }
}
