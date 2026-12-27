package com.smarttuning.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StellarApkReferenceTest {
    @Test
    fun referenceCatalogueContainsAllSeventeenProfiles() {
        assertEquals(17, StellarApkModelCatalog.models.size)
    }

    @Test
    fun referenceCatalogueContainsEightOutputProfilesWithThirtyOneBandEq() {
        val eightOutput = StellarApkModelCatalog.models.filter { it.outputs == 8 }
        assertTrue(eightOutput.isNotEmpty())
        assertTrue(eightOutput.all { it.eqBandsPerOutput == 31 })
        assertTrue(eightOutput.all { it.inputs > 0 })
    }

    @Test
    fun referenceCatalogueDoesNotPretendToMatchSdDspEightPlusTwo() {
        assertFalse(StellarApkModelCatalog.TARGET_MODEL_MATCHED)
        assertFalse(StellarApkModelCatalog.models.any { it.name.contains("SD DSP 8+2", ignoreCase = true) })
    }

    @Test
    fun apkUuidAndCommandEvidenceIsPresentButNotMarkedAsWireVerified() {
        assertEquals(3, StellarProtocolResearch.observedUuids.size)
        assertTrue(StellarProtocolResearch.observedCommandIdentifiers.contains("FUN_AM_EQ_GET"))
        assertTrue(StellarProtocolResearch.observedCommandIdentifiers.contains("FUN_AM_HPF_SET"))
        assertTrue(StellarProtocolResearch.observedCommandIdentifiers.contains("FUN_PRESET_SAVE"))
        assertTrue(StellarProtocolResearch.unresolvedItems.any { it.contains("payload") })
        assertEquals("APK_IDENTIFIERS_EXTRACTED_WIRE_PROTOCOL_UNVERIFIED", StellarProtocolResearch.STATUS)
    }
}
