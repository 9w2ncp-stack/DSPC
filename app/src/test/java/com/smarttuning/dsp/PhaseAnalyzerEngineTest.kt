package com.smarttuning.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PhaseAnalyzerEngineTest {
    @Test
    fun reverseRecordsAreNotCountedAsNormal() {
        val result = PhaseAnalyzerEngine.summarize(
            listOf("Lulus • 180°", "Lulus • 180°") + List(6) { "Belum diuji" }
        )
        assertEquals(2, result.confirmed)
        assertEquals(0, result.normal)
        assertEquals(2, result.reversed)
        assertEquals(6, result.pending)
    }

    @Test
    fun mixedResultsAreCountedExactlyOnce() {
        val result = PhaseAnalyzerEngine.summarize(
            listOf("Lulus • 0°", "Lulus • 180°", "Lulus • 0°") +
                List(5) { "Belum diuji" }
        )
        assertEquals(3, result.confirmed)
        assertEquals(2, result.normal)
        assertEquals(1, result.reversed)
        assertEquals(5, result.pending)
    }

    @Test
    fun malformedAndUnconfirmedStatesRemainPending() {
        val result = PhaseAnalyzerEngine.summarize(
            listOf("Lulus", "Lulus • 90°", "Belum diuji")
        )
        assertEquals(0, result.confirmed)
        assertEquals(0, result.normal)
        assertEquals(0, result.reversed)
        assertEquals(8, result.pending)
    }

    @Test
    fun onlyEightChannelsAreIncluded() {
        val result = PhaseAnalyzerEngine.summarize(
            List(8) { "Lulus • 0°" } + "Lulus • 180°"
        )
        assertEquals(8, result.confirmed)
        assertEquals(8, result.normal)
        assertEquals(0, result.reversed)
        assertEquals(0, result.pending)
        assertTrue(result.advice.contains("rekod manual"))
    }
}
