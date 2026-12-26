package com.smarttuning.dsp

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HardwareIntegrationReadinessTest {
    @Test fun neitherTargetAllowsWritesBeforeProtocolAndModelVerification() {
        DspTarget.values().forEach { target ->
            val readiness = HardwareIntegrationReadiness.forTarget(target)
            assertFalse(readiness.canWriteSettings)
            assertFalse(readiness.writePathVerified)
            assertTrue(readiness.blockers.isNotEmpty())
        }
    }
    @Test fun targetEvidenceRemainsSeparate() {
        val stellar = HardwareIntegrationReadiness.forTarget(DspTarget.STELLAR_8_CHANNEL)
        val nakamichi = HardwareIntegrationReadiness.forTarget(DspTarget.NAKAMICHI_NDSK4085AU)
        assertFalse(stellar.discoveryAvailable)
        assertTrue(nakamichi.discoveryAvailable)
        assertFalse(stellar.protocolVerified)
        assertFalse(nakamichi.protocolVerified)
    }
}
