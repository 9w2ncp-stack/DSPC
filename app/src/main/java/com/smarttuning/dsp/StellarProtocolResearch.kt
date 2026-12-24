package com.smarttuning.dsp

/**
 * Research catalogue extracted from the user-supplied 9W2NCP APK.
 * Entries are evidence strings, not a verified Stellar wire protocol.
 * No encoder or write path is provided until hardware compatibility is proven.
 */
data class ProtocolEvidence(
    val feature: String,
    val readCommand: String?,
    val writeCommand: String?,
    val verification: String
)

object StellarProtocolResearch {
    const val SOURCE_APK = "Document from 9W2NCP.apk"
    const val STATUS = "RESEARCH_ONLY_NOT_STELLAR_VERIFIED"

    val observedUuids = listOf(
        "0000ae01-0000-1000-8000-00805f9b34fb",
        "0000ae02-0000-1000-8000-00805f9b34fb",
        "0000ae30-0000-1000-8000-00805f9b34fb"
    )

    val evidence = listOf(
        ProtocolEvidence("EQ", "FUN_AM_EQ_GET", "FUN_AM_EQ_SET", "Command names found in APK; payload schema unknown."),
        ProtocolEvidence("EQ multi-channel", "FUN_AM_EQ_MULTI_GET", "FUN_AM_EQ_MULTI_SET", "Command names found in APK; channel indexing unknown."),
        ProtocolEvidence("EQ reset", null, "FUN_AM_EQ_RESET", "Command name found in APK; reset scope unknown."),
        ProtocolEvidence("Gain", "FUN_AM_GAIN_GET", "FUN_AM_GAIN_SET", "Command names found in APK; units and byte layout unknown."),
        ProtocolEvidence("Delay", "FUN_AM_DELAY_GET", "FUN_AM_DELAY_SET", "Command names found in APK; units and range unknown."),
        ProtocolEvidence("Delay mode", "FUN_AM_DELAY_MODE_GET", "FUN_AM_DELAY_MODE_SET", "Command names found in APK; enum values unknown."),
        ProtocolEvidence("High-pass filter", "FUN_AM_HPF_GET", "FUN_AM_HPF_SET", "Command names found in APK; filter payload unknown."),
        ProtocolEvidence("Low-pass filter", "FUN_AM_LPF_GET", "FUN_AM_LPF_SET", "Command names found in APK; filter payload unknown."),
        ProtocolEvidence("Mixer", "FUN_AM_MIXERS_GET", "FUN_AM_MIXERS_SET", "Command names found in APK; routing payload unknown."),
        ProtocolEvidence("Input source", "FUN_AM_INSRC_GET", "FUN_AM_INSRC_SET", "Command names found in APK; source enum unknown."),
        ProtocolEvidence("Master volume", "FUN_AM_MASTERVOL_GET", "FUN_AM_MASTERVOL_SET", "Command names found in APK; scale unknown."),
        ProtocolEvidence("Preset", "FUN_PRESET_INFO_GET", "FUN_PRESET_SAVE", "Preset save/load commands found; storage layout unknown."),
        ProtocolEvidence("Device info", "FUN_DEV_INFO_GET", "FUN_DEV_INFO_SET", "Command names found in APK; identity fields unknown."),
        ProtocolEvidence("Link status", "FUN_LINK_STATUS_GET", null, "Command name found in APK.")
    )

    val unresolvedItems = listOf(
        "Pemetaan UUID kepada service dan characteristic belum disahkan.",
        "Format frame, header, panjang paket dan byte order belum dikenal pasti.",
        "Command ID numeric dan parameter payload belum dipastikan.",
        "Checksum, sequence number dan acknowledgement belum dipastikan.",
        "Model sasaran Stellar dan keserasian firmware belum dibuktikan."
    )
}
