package com.smarttuning.dsp

import androidx.compose.ui.geometry.Offset

/**
 * Converts a calibrated 2-D cabin map into relative acoustic arrival delays.
 * mapCentimetresPerUnit must be measured for the exact map bounds; an arbitrary
 * screen coordinate must never be treated as a physical distance.
 */
data class SoundstageCalculation(
    val delaysMs: List<Float>,
    val distancesCm: List<Float>,
    val calibrated: Boolean,
    val message: String
)

object SoundstageAlignmentEngine {
    fun calculate(
        speakerPositions: List<Offset>,
        focusPosition: Offset,
        mapCentimetresPerUnit: Float
    ): SoundstageCalculation {
        if (speakerPositions.size != 8) {
            return SoundstageCalculation(emptyList(), emptyList(), false, "Perlukan tepat 8 kedudukan speaker.")
        }
        if (!mapCentimetresPerUnit.isFinite() || mapCentimetresPerUnit <= 0f) {
            return SoundstageCalculation(emptyList(), emptyList(), false, "Kalibrasi skala peta dalam cm belum dibuat.")
        }
        if (!focusPosition.x.isFinite() || !focusPosition.y.isFinite()) {
            return SoundstageCalculation(emptyList(), emptyList(), false, "Kedudukan fokus tidak sah.")
        }
        val distances = speakerPositions.map { speaker ->
            val dx = (speaker.x - focusPosition.x) * mapCentimetresPerUnit
            val dy = (speaker.y - focusPosition.y) * mapCentimetresPerUnit
            kotlin.math.sqrt(dx * dx + dy * dy)
        }
        val farthest = distances.maxOrNull() ?: 0f
        val delays = distances.map { ((farthest - it) / 34.3f).coerceAtLeast(0f) }
        return SoundstageCalculation(
            delaysMs = delays,
            distancesCm = distances,
            calibrated = true,
            message = "Kiraan geometri 2-D menggunakan skala peta yang ditentukur. Sahkan dengan mikrofon/ukuran akustik."
        )
    }
}

/** Hardware writes are permitted only when every readiness condition is true. */
object SoundstageHardwareCoordinator {
    fun readiness(target: DspTarget): HardwareReadiness =
        HardwareIntegrationReadiness.forTarget(target)

    fun canApply(target: DspTarget): Boolean =
        readiness(target).canWriteSettings

    fun blockedReason(target: DspTarget): String {
        val status = readiness(target)
        return if (status.canWriteSettings) "Protokol disahkan; operasi masih memerlukan sesi peranti aktif dan readback."
        else status.blockers.joinToString("\n")
    }
}
