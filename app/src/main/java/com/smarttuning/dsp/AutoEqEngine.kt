package com.smarttuning.dsp

import kotlin.math.roundToInt

/**
 * Creates conservative 31-band suggestions from the phone-mic RTA curve.
 * These are advisory only; they are not sent to the DSP.
 */
object AutoEqEngine {
    fun suggest(spectrum64: List<Float>): List<Float> {
        if (spectrum64.size < 8) return List(31) { 0f }
        val mapped = List(31) { band ->
            val start = band * spectrum64.size / 31
            val end = ((band + 1) * spectrum64.size / 31).coerceAtLeast(start + 1)
            spectrum64.subList(start, end.coerceAtMost(spectrum64.size))
                .average().toFloat()
        }
        val smoothed = mapped.indices.map { i ->
            val from = (i - 1).coerceAtLeast(0)
            val to = (i + 1).coerceAtMost(mapped.lastIndex)
            mapped.subList(from, to + 1).average().toFloat()
        }
        val target = smoothed.average()
        return smoothed.map { level ->
            // Small bounded inverse correction; do not imply calibrated equalization.
            (((target.toDouble() - level.toDouble()) * 8.0).coerceIn(-3.0f, 3.0f) * 2).roundToInt() / 2.0f
        }
    }
}
