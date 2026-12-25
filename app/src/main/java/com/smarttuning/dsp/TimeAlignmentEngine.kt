package com.smarttuning.dsp

/**
 * Calculates relative speaker delays from measured distances to the listening position.
 * Output is advisory and is not written to DSP hardware.
 */
object TimeAlignmentEngine {
    fun calculate(distancesCm: List<Float>): List<Float> {
        if (distancesCm.isEmpty()) return emptyList()
        // Invalid sensor/UI values must not propagate NaN or infinity into saved settings.
        val safe = distancesCm.map { if (it.isFinite()) it.coerceAtLeast(0f) else 0f }
        val farthest = safe.maxOrNull() ?: 0f
        return safe.map { distance ->
            ((farthest - distance) / 34.3f).coerceAtLeast(0f)
        }
    }
}
