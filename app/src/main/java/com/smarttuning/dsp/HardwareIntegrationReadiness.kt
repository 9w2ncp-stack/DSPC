package com.smarttuning.dsp

/** Fail-closed readiness gate; research evidence is not a verified wire protocol. */
enum class DspTarget { STELLAR_8_CHANNEL, NAKAMICHI_NDSK4085AU }

data class HardwareReadiness(val target: DspTarget, val discoveryAvailable: Boolean, val protocolVerified: Boolean, val readPathVerified: Boolean, val writePathVerified: Boolean, val modelCompatibilityVerified: Boolean, val blockers: List<String>) {
    val canReadSettings: Boolean get() = discoveryAvailable && protocolVerified && readPathVerified && modelCompatibilityVerified
    val canWriteSettings: Boolean get() = canReadSettings && writePathVerified
}

object HardwareIntegrationReadiness {
    fun forTarget(target: DspTarget): HardwareReadiness = when (target) {
        DspTarget.STELLAR_8_CHANNEL -> HardwareReadiness(target, false, false, false, false, false, StellarProtocolResearch.unresolvedItems)
        DspTarget.NAKAMICHI_NDSK4085AU -> HardwareReadiness(target, true, false, false, false, false, NakamichiProtocolResearch.unresolvedItems)
    }
}
