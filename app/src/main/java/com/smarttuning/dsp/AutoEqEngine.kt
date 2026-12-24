package com.smarttuning.dsp

import kotlin.math.roundToInt

/**
 * Conservative advisory 31-band EQ suggestions from the phone-mic RTA curve.
 * Results are not calibrated and are never transmitted to DSP hardware.
 */
object AutoEqEngine {
    private val warmCurve = List(31) { index ->
        when {
            index <= 6 -> 1.0f
            index <= 17 -> 0.0f
            else -> -1.0f
        }
    }
    private val brightCurve = List(31) { index ->
        when {
            index <= 6 -> -1.0f
            index <= 17 -> 0.0f
            else -> 1.0f
        }
    }

    fun targetCurve(name: String): List<Float> = when (name) {
        "Warm" -> warmCurve
        "Bright" -> brightCurve
        else -> List(31) { 0f }
    }

    fun suggest(spectrum64: List<Float>): List<Float> = suggest(spectrum64, "Flat", 1.0f)

    fun suggest(spectrum64: List<Float>, target: String, sensitivity: Float = 1.0f): List<Float> {
        if (spectrum64.size < 8 || spectrum64.none { it.isFinite() && it > 0f }) return List(31) { 0f }
        val safe = spectrum64.map { if (it.isFinite()) it.coerceIn(0f, 1f) else 0f }
        val mapped = List(31) { band ->
            val start = band * safe.size / 31
            val end = ((band + 1) * safe.size / 31).coerceAtLeast(start + 1)
            safe.subList(start, end.coerceAtMost(safe.size)).average().toFloat()
        }
        val smoothed = mapped.indices.map { i ->
            val from = (i - 1).coerceAtLeast(0)
            val to = (i + 1).coerceAtMost(mapped.lastIndex)
            mapped.subList(from, to + 1).average().toFloat()
        }
        val average = smoothed.average().toFloat()
        val targetOffsets = targetCurve(target)
        val scale = sensitivity.coerceIn(0.5f, 1.5f)
        return smoothed.mapIndexed { index, level ->
            val correction = (average - level) * 8f * scale + targetOffsets[index]
            ((correction.coerceIn(-3f, 3f) * 10f).roundToInt() / 10f)
        }
    }
}
