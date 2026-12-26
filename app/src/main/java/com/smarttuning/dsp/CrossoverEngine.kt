package com.smarttuning.dsp

data class CrossoverResult(
    val valid: Boolean,
    val hpf: Int,
    val lpf: Int,
    val message: String
)

object CrossoverEngine {
    fun preset(profile: String): Pair<Int, Int> = when (profile) {
        "Tweeter" -> 3500 to 0
        "Midrange" -> 300 to 3500
        "Midbass" -> 80 to 300
        "Subwoofer" -> 0 to 80
        else -> 80 to 250
    }

    fun calculateThreeWay(
        subLpf: Int?, midbassHpf: Int?, midbassLpf: Int?,
        midrangeHpf: Int?, midrangeLpf: Int?, tweeterHpf: Int?, slope: Int
    ): ThreeWayCrossoverResult {
        val values = listOf(subLpf, midbassHpf, midbassLpf, midrangeHpf, midrangeLpf, tweeterHpf)
        if (values.any { it == null }) return ThreeWayCrossoverResult(false, listOf("Lengkapkan semua frekuensi menggunakan nombor bulat."))
        val v = values.map { it!! }
        if (v.any { it !in 20..20000 }) return ThreeWayCrossoverResult(false, listOf("Frekuensi mesti antara 20 hingga 20000 Hz."))
        if (slope !in listOf(12, 18, 24, 36, 48)) return ThreeWayCrossoverResult(false, listOf("Slope tidak disokong."))
        val s = v[0]
        val bh = v[1]
        val bl = v[2]
        val mh = v[3]
        val ml = v[4]
        val t = v[5]
        val messages = mutableListOf<String>()
        if (bh >= bl) messages += "Midbass HPF mesti lebih rendah daripada LPF."
        if (mh >= ml) messages += "Midrange HPF mesti lebih rendah daripada LPF."
        if (s > bh) messages += "Subwoofer LPF lebih tinggi daripada Midbass HPF: semak pertindihan."
        if (bl > mh) messages += "Midbass LPF lebih tinggi daripada Midrange HPF: semak pertindihan."
        if (ml > t) messages += "Midrange LPF lebih tinggi daripada Tweeter HPF: semak pertindihan."
        if (s < bh) messages += "Ada jurang antara Subwoofer dan Midbass."
        if (bl < mh) messages += "Ada jurang antara Midbass dan Midrange."
        if (ml < t) messages += "Ada jurang antara Midrange dan Tweeter."
        if (messages.isEmpty()) messages += "Susunan frekuensi sah secara angka. Ini bukan pengesahan akustik atau keserasian speaker."
        return ThreeWayCrossoverResult(messages.size == 1 && messages[0].startsWith("Susunan"), messages)
    }

    fun calculate(hpf: Int?, lpf: Int?, slope: Int): CrossoverResult {
        if (hpf == null || lpf == null) return CrossoverResult(false, 0, 0, "Masukkan frekuensi dalam nombor bulat.")
        if (hpf !in 0..20000 || lpf !in 0..20000) return CrossoverResult(false, hpf, lpf, "Frekuensi mesti antara 0 hingga 20000 Hz.")
        if (hpf > 0 && hpf < 20 || lpf > 0 && lpf < 20) return CrossoverResult(false, hpf, lpf, "Frekuensi aktif minimum ialah 20 Hz.")
        if (hpf > 0 && lpf > 0 && hpf >= lpf) return CrossoverResult(false, hpf, lpf, "HPF mesti lebih rendah daripada LPF, atau tetapkan salah satu kepada 0 (OFF).")
        if (hpf > 0 && lpf > 0) {
            val acousticCheck = AcousticCalibrationEngine.validateCrossover(hpf.toFloat(), lpf.toFloat(), slope)
            if (!acousticCheck.valid) return CrossoverResult(false, hpf, lpf, acousticCheck.issues.joinToString(" "))
        }
        if (slope !in listOf(12, 18, 24, 36, 48)) return CrossoverResult(false, hpf, lpf, "Slope tidak disokong.")
        return CrossoverResult(true, hpf, lpf, "Tetapan sah untuk semakan.")
    }
}

 
data class ThreeWayCrossoverResult(
    val valid: Boolean,
    val messages: List<String>
)

