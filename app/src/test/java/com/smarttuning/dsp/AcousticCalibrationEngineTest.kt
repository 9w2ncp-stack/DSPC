package com.smarttuning.dsp

import org.junit.Assert.*
import org.junit.Test

class AcousticCalibrationEngineTest {
    @Test fun delayIsRelativeToFarthestSpeaker() {
        val delays = AcousticCalibrationEngine.calculateRelativeDelaysMs(listOf(100f, 200f, 300f))
        assertEquals(0f, delays[2], 0.0001f)
        assertTrue(delays[0] > delays[1])
        assertTrue(delays[1] > 0f)
    }

    @Test fun hotterAirProducesSlightlyShorterDelayForSameDistanceDifference() {
        val cool = AcousticCalibrationEngine.calculateRelativeDelaysMs(listOf(0f, 100f), 10f)[0]
        val warm = AcousticCalibrationEngine.calculateRelativeDelaysMs(listOf(0f, 100f), 30f)[0]
        assertTrue(warm < cool)
    }

    @Test fun eqSuggestionIsSmoothedAndBounded() {
        val measured = List(31) { if (it == 15) -20f else 0f }
        val result = AcousticCalibrationEngine.suggestGraphicEq(measured, List(31) { 0f }, sensitivity = 1f)
        assertEquals(31, result.gainsDb.size)
        assertTrue(result.gainsDb.all { it in -6f..3f })
        assertEquals(3f, result.gainsDb[15], 0.0001f)
        assertTrue(result.limitedBandCount > 0)
    }

    @Test fun crossoverRejectsInvalidOrderingAndUnsupportedSlope() {
        val result = AcousticCalibrationEngine.validateCrossover(250f, 80f, 30)
        assertFalse(result.valid)
        assertEquals(2, result.issues.size)
    }

    @Test fun crossoverAcceptsSupportedBandPass() {
        assertTrue(AcousticCalibrationEngine.validateCrossover(80f, 250f, 24).valid)
    }

    @Test fun polarityDetectsInvertedWaveform() {
        val reference = List(64) { index -> kotlin.math.sin(index * 0.2).toFloat() }
        val estimate = AcousticCalibrationEngine.estimateRelativePolarity(reference, reference.map { -it })
        assertTrue(estimate.invertPolarityRecommended)
        assertEquals(-1f, estimate.correlation, 0.0001f)
        assertTrue(estimate.confidence > 0.99f)
    }

    @Test fun smoothingPreservesConstantSignal() {
        val result = AcousticCalibrationEngine.smoothSpectrum(List(16) { 4f }, 2)
        assertTrue(result.all { it == 4f })
    }

    @Test(expected = IllegalArgumentException::class)
    fun eqRejectsWrongBandCount() {
        AcousticCalibrationEngine.suggestGraphicEq(List(30) { 0f }, List(31) { 0f })
    }

    @Test(expected = IllegalArgumentException::class)
    fun delayRejectsNegativeDistance() {
        AcousticCalibrationEngine.calculateRelativeDelaysMs(listOf(100f, -1f))
    }
}
