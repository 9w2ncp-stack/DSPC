package com.smarttuning.dsp

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt

data class MeasurementBandChange(
    val band: Int,
    val frequencyHz: Int,
    val delta: Float
) {
    val frequencyLabel: String
        get() = if (frequencyHz >= 1000) "%.1f kHz".format(frequencyHz / 1000f) else "$frequencyHz Hz"
}

data class MeasurementComparison(
    val meanAbsoluteDelta: Float,
    val maxAbsoluteDelta: Float,
    val increased: Int,
    val decreased: Int,
    val unchanged: Int,
    val topChanges: List<MeasurementBandChange>,
    val summary: String
)

/** Relative comparison only. Input values are normalized phone-microphone RTA amplitudes. */
object SoundMeasurementEngine {
    private const val MIN_HZ = 25.0
    private const val MAX_HZ = 18000.0
    private const val BAND_COUNT = 64

    fun compare(a: List<Float>, b: List<Float>): MeasurementComparison? {
        if (a.size != BAND_COUNT || b.size != BAND_COUNT) return null
        if ((a + b).any { !it.isFinite() || it !in 0f..1f }) return null
        val deltas = a.indices.map { b[it] - a[it] }
        val epsilon = 0.015f
        val increased = deltas.count { it > epsilon }
        val decreased = deltas.count { it < -epsilon }
        val unchanged = BAND_COUNT - increased - decreased
        val top = deltas.indices
            .sortedByDescending { abs(deltas[it]) }
            .take(8)
            .map { index ->
                val center = MIN_HZ * (MAX_HZ / MIN_HZ).pow((index + 0.5) / BAND_COUNT)
                MeasurementBandChange(index + 1, center.roundToInt(), deltas[index])
            }
        val mean = deltas.map { abs(it) }.average().toFloat()
        val max = deltas.maxOf { abs(it) }
        val summary = when {
            mean < 0.025f -> "Perubahan keseluruhan kecil antara dua snapshot."
            increased > decreased * 1.35 -> "Banyak band meningkat dalam snapshot B berbanding A."
            decreased > increased * 1.35 -> "Banyak band menurun dalam snapshot B berbanding A."
            else -> "Perubahan bercampur; semak band utama dan ulang ukuran dalam keadaan sama."
        }
        return MeasurementComparison(mean, max, increased, decreased, unchanged, top, summary)
    }
}
