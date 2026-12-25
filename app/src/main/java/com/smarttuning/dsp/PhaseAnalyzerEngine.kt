package com.smarttuning.dsp

data class PhaseSummary(
    val confirmed: Int,
    val normal: Int,
    val reversed: Int,
    val pending: Int,
    val advice: String
)

object PhaseAnalyzerEngine {
    fun summarize(states: List<String>): PhaseSummary {
        val safe = states.take(8)
        var normal = 0
        var reversed = 0

        safe.forEach { state ->
            if (!state.startsWith("Lulus")) return@forEach
            // Match the complete recorded angle. A 180° result must never also
            // be counted as 0° merely because its text ends in the digit zero.
            when (state.substringAfter("•", "").trim()) {
                "0°" -> normal++
                "180°" -> reversed++
            }
        }

        val confirmed = normal + reversed
        val pending = (8 - confirmed).coerceAtLeast(0)
        val advice = when {
            confirmed == 0 -> "Mulakan rekod satu channel pada satu masa; semak sambungan dan rujukan polariti."
            pending > 0 -> "Masih ada $pending channel belum disahkan. Lengkapkan ujian sebelum membuat kesimpulan sistem."
            normal == 8 -> "Semua channel direkodkan 0°. Ini rekod manual, bukan pengesahan fasa akustik."
            reversed == 8 -> "Semua channel direkodkan 180°. Semak semula rujukan dan konfigurasi sebelum menerima hasil."
            else -> "Rekod bercampur: semak hubungan antara speaker yang berkongsi kawasan crossover dengan pengukuran yang sesuai."
        }
        return PhaseSummary(confirmed, normal, reversed, pending, advice)
    }
}
