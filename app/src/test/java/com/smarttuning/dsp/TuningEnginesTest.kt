package com.smarttuning.dsp

import org.junit.Assert.*
import org.junit.Test

class TuningEnginesTest {
    @Test fun crossoverAcceptsValidRangeAndRejectsInvertedRange() {
        assertTrue(CrossoverEngine.calculate(80, 250, 24).valid)
        assertTrue(CrossoverEngine.calculate(250, 80, 24).message.contains("HPF"))
        assertTrue(CrossoverEngine.calculate(0, 80, 24).valid)
        assertFalse(CrossoverEngine.calculate(10, 80, 24).valid)
        assertFalse(CrossoverEngine.calculate(80, 250, 10).valid)
    }

    @Test fun threeWayCrossoverFlagsInvalidOrdering() {
        val valid = CrossoverEngine.calculateThreeWay(80, 80, 300, 300, 3500, 3500, 24)
        assertTrue(valid.valid)
        val invalid = CrossoverEngine.calculateThreeWay(100, 80, 300, 300, 3500, 3500, 24)
        assertFalse(invalid.valid)
    }

    @Test fun timeAlignmentUsesFarthestSpeakerAsZeroAndSanitizesInvalidValues() {
        val delays = TimeAlignmentEngine.calculate(listOf(100f, 134.3f, Float.NaN, -5f))
        assertEquals(4, delays.size)
        assertEquals(34.3f / (331.3f + 0.606f * 20f) * 10f, delays[0], 0.001f)
        assertEquals(0f, delays[1], 0.001f)
        assertTrue(delays.all { it.isFinite() && it >= 0f })
    }

    @Test fun temperatureAdjustedAlignmentUsesSpeedOfSound() {
        val cool = TimeAlignmentEngine.calculate(listOf(0f, 100f), 10f).first()
        val warm = TimeAlignmentEngine.calculate(listOf(0f, 100f), 30f).first()
        assertTrue(warm < cool)
    }

    @Test fun autoEqAlwaysReturnsThirtyOneBoundedBands() {
        val result = AutoEqEngine.suggest(List(64) { 0.5f })
        assertEquals(31, result.size)
        assertTrue(result.all { it.isFinite() && it in -3f..3f })
    }

    @Test fun autoEqSanitizesNonFiniteSensitivity() {
        val result = AutoEqEngine.suggest(List(64) { 0.5f }, "Flat", Float.NaN)
        assertEquals(31, result.size)
        assertTrue(result.all { it.isFinite() && it in -3f..3f })
    }

    @Test fun autoEqRejectsMalformedSpectrumSafely() {
        assertEquals(List(31) { 0f }, AutoEqEngine.suggest(List(63) { 0.5f }))
        assertEquals(List(31) { 0f }, AutoEqEngine.suggest(List(64) { Float.NaN }))
    }

    @Test fun measurementComparisonRejectsInvalidAndComparesValidSnapshots() {
        assertNull(SoundMeasurementEngine.compare(List(63) { 0f }, List(64) { 0f }))
        assertNull(SoundMeasurementEngine.compare(List(64) { Float.NaN }, List(64) { 0f }))
        val result = SoundMeasurementEngine.compare(List(64) { 0.2f }, List(64) { 0.3f })
        assertNotNull(result)
        assertEquals(64, result!!.increased + result.decreased + result.unchanged)
        assertTrue(result.meanAbsoluteDelta > 0f)
    }
}
