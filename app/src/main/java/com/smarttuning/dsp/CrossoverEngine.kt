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

    fun calculate(hpf: Int?, lpf: Int?, slope: Int): CrossoverResult {
        if (hpf == null || lpf == null) return CrossoverResult(false, 0, 0, "Masukkan frekuensi dalam nombor bulat.")
        if (hpf !in 0..20000 || lpf !in 0..20000) return CrossoverResult(false, hpf, lpf, "Frekuensi mesti antara 0 hingga 20000 Hz.")
        if (hpf > 0 && lpf > 0 && hpf >= lpf) return CrossoverResult(false, hpf, lpf, "HPF mesti lebih rendah daripada LPF, atau tetapkan salah satu kepada 0 (OFF).")
        if (slope !in listOf(12, 18, 24, 36, 48)) return CrossoverResult(false, hpf, lpf, "Slope tidak disokong.")
        return CrossoverResult(true, hpf, lpf, "Tetapan sah untuk semakan.")
    }
}
