package com.smarttuning.dsp
import kotlin.math.ln
import kotlin.math.roundToInt
/** Conservative advisory EQ from relative, uncalibrated phone-mic RTA. Never writes to DSP. */
object AutoEqEngine {
    private val frequencies = listOf(20,25,31,40,50,63,80,100,125,160,200,250,315,400,500,630,800,1000,1250,1600,2000,2500,3150,4000,5000,6300,8000,10000,12500,16000,20000)
    fun targetCurve(name: String): List<Float> = List(31) { i ->
        when (name) {
            "Warm" -> if (i <= 6) 0.8f else if (i >= 24) -0.6f else 0f
            "Bright" -> if (i <= 6) -0.6f else if (i >= 24) 0.8f else 0f
            "Rock" -> when { i <= 5 -> 0.9f; i in 10..17 -> -0.25f; i in 20..25 -> 0.55f; else -> 0f }
            "Pop" -> when { i <= 5 -> 0.55f; i in 13..18 -> 0.25f; i in 22..26 -> 0.45f; else -> 0f }
            "Jazz" -> when { i <= 5 -> 0.25f; i in 8..18 -> 0.2f; i >= 25 -> 0.2f; else -> 0f }
            "Classical" -> when { i in 3..6 -> 0.2f; i in 10..18 -> 0.1f; i in 24..28 -> 0.25f; else -> 0f }
            "Acoustic" -> when { i in 5..8 -> 0.2f; i in 17..23 -> 0.35f; else -> 0f }
            "Vocal" -> when { i in 13..20 -> 0.45f; i <= 4 -> -0.15f; else -> 0f }
            "Electronic" -> when { i <= 6 -> 0.8f; i in 13..17 -> -0.2f; i >= 23 -> 0.55f; else -> 0f }
            else -> 0f
        }
    }
    fun suggest(spectrum64: List<Float>): List<Float> = suggest(spectrum64,"Flat",1f)
    fun suggest(spectrum64: List<Float>, target: String, sensitivity: Float = 1f): List<Float> {
        if(spectrum64.size != 64 || spectrum64.none { it.isFinite() && it > 0f }) return List(31) { 0f }
        val safe=spectrum64.map { if(it.isFinite()) it.coerceIn(0f,1f) else 0f }
        val logRange=ln(18000.0/25.0)
        val mapped=frequencies.map { f ->
            val p=(ln(f.coerceIn(25,18000).toDouble()/25.0)/logRange*63.0).coerceIn(0.0,63.0)
            val lo=p.toInt(); val hi=(lo+1).coerceAtMost(63); val t=(p-lo).toFloat()
            safe[lo]*(1f-t)+safe[hi]*t
        }
        val smooth=mapped.indices.map { i -> mapped.subList((i-1).coerceAtLeast(0),(i+2).coerceAtMost(31)).average().toFloat() }
        val reference=smooth.average().toFloat(); val offsets=targetCurve(target)
        // Public engine API must remain safe even when called outside the validated UI/profile path.
        val gain=if (sensitivity.isFinite()) sensitivity.coerceIn(0.5f,1.5f) else 1f
        return smooth.mapIndexed { i,v -> (((reference-v)*6f*gain+offsets[i]).coerceIn(-3f,3f)*10f).roundToInt()/10f }
    }
}