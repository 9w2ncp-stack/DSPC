package com.smarttuning.dsp

import org.junit.Assert.*
import org.junit.Test

class CompletionAuditTest {
    @Test fun phaseAnalyzerCountsExactRecordedAnglesOnly() {
        val result = PhaseAnalyzerEngine.summarize(
            listOf("Lulus • 0°", "Lulus • 180°", "Belum diuji", "Lulus • 90°")
        )
        assertEquals(2, result.confirmed)
        assertEquals(1, result.normal)
        assertEquals(1, result.reversed)
        assertEquals(6, result.pending)
    }

    @Test fun phaseAnalyzerCapsInputAtEightChannels() {
        val result = PhaseAnalyzerEngine.summarize(List(12) { "Lulus • 0°" })
        assertEquals(8, result.confirmed)
        assertEquals(0, result.pending)
    }

    @Test fun timeAlignmentHandlesEmptyAndExtremeInputs() {
        assertTrue(TimeAlignmentEngine.calculate(emptyList()).isEmpty())
        val result = TimeAlignmentEngine.calculate(listOf(Float.POSITIVE_INFINITY, 100000f, 0f))
        assertEquals(3, result.size)
        assertTrue(result.all { it.isFinite() && it >= 0f })
        assertEquals(0f, result[1], 0.0001f)
    }

    @Test fun autoEqClampsSensitivityAndNeverExceedsAdvisoryLimit() {
        val input = List(64) { index -> if (index < 32) 0.1f else 0.9f }
        for (sensitivity in listOf(-100f, 0.5f, 1f, 1.5f, 100f)) {
            val result = AutoEqEngine.suggest(input, "Flat", sensitivity)
            assertEquals(31, result.size)
            assertTrue(result.all { it.isFinite() && it in -3f..3f })
        }
    }

    @Test fun crossoverRejectsUnsupportedSlopeAndOutOfRangeValues() {
        assertFalse(CrossoverEngine.calculate(80, 250, 6).valid)
        assertFalse(CrossoverEngine.calculate(-1, 250, 24).valid)
        assertFalse(CrossoverEngine.calculate(80, 20001, 24).valid)
    }

    @Test fun hardwareWriteGateRemainsClosedForAllTargets() {
        DspTarget.values().forEach { target ->
            val readiness = HardwareIntegrationReadiness.forTarget(target)
            assertFalse(readiness.canWriteSettings)
            assertFalse(readiness.canReadSettings)
        }
    }
}
