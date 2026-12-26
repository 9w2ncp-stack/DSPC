package com.smarttuning.dsp

/**
 * Research catalogue extracted from the user-supplied 9W2NCP APK.
 * Command identifiers and UUID strings are observed in the APK DEX; this does
 * not establish packet framing, characteristic roles, or model compatibility.
 * No encoder or hardware write path is provided until those are verified.
 */
data class ProtocolEvidence(
    val feature: String,
    val readCommand: String?,
    val writeCommand: String?,
    val verification: String
)

object StellarProtocolResearch {
    const val SOURCE_APK = "Document from 9W2NCP.apk"
    const val SOURCE_SHA256 = "972a80a6be5f31fe2914046150c1d94b24ac2ceeba9eda14e1ae7e2430f9385d"
    const val STATUS = "APK_IDENTIFIERS_EXTRACTED_WIRE_PROTOCOL_UNVERIFIED"

    val observedUuids = listOf(
        "0000ae01-0000-1000-8000-00805f9b34fb",
        "0000ae02-0000-1000-8000-00805f9b34fb",
        "0000ae30-0000-1000-8000-00805f9b34fb"
    )

    val observedCommandIdentifiers = listOf(
        "FUN_ACK",
        "FUN_DEV_INFO_GET", "FUN_DEV_INFO_SET", "FUN_DEV_RESET",
        "FUN_LINK_STATUS_GET", "FUN_PASSWORD_GET", "FUN_PASSWORD_SET",
        "FUN_AM_EQ_GET", "FUN_AM_EQ_SET", "FUN_AM_EQ_MULTI_GET",
        "FUN_AM_EQ_MULTI_SET", "FUN_AM_EQ_RESET", "FUN_AM_EQ_BYPASS_SET",
        "FUN_AM_GAIN_GET", "FUN_AM_GAIN_SET", "FUN_AM_GAIN_MULTI_GET",
        "FUN_AM_GAIN_MULTI_SET", "FUN_AM_DELAY_GET", "FUN_AM_DELAY_SET",
        "FUN_AM_DELAY_MULTI_GET", "FUN_AM_DELAY_MULTI_SET",
        "FUN_AM_DELAY_MODE_GET", "FUN_AM_DELAY_MODE_SET",
        "FUN_AM_DELAY_BYPASS_SET", "FUN_AM_HPF_GET", "FUN_AM_HPF_SET",
        "FUN_AM_HPF_MULTI_GET", "FUN_AM_HPF_MULTI_SET",
        "FUN_AM_LPF_GET", "FUN_AM_LPF_SET", "FUN_AM_LPF_MULTI_GET",
        "FUN_AM_LPF_MULTI_SET", "FUN_AM_MIXERS_GET", "FUN_AM_MIXERS_SET",
        "FUN_AM_MIXERS_MULTI_GET", "FUN_AM_MIXERS_MULTI_SET",
        "FUN_AM_INSRC_GET", "FUN_AM_INSRC_SET",
        "FUN_AM_MASTERVOL_GET", "FUN_AM_MASTERVOL_SET",
        "FUN_AM_MAIN_SRC_ATTEN_GET", "FUN_AM_MAIN_SRC_ATTEN_SET",
        "FUN_AM_BOOSTER_GET", "FUN_AM_BOOSTER_SET",
        "FUN_AM_BOOSTER_MULTI_GET", "FUN_AM_BOOSTER_MULTI_SET",
        "FUN_AM_NG_GET", "FUN_AM_NG_SET", "FUN_AM_OUTMODE_GET",
        "FUN_AM_OUTMODE_SET", "FUN_AM_OUTMODE_MULTI_GET",
        "FUN_AM_OUTMODE_MULTI_SET", "FUN_AM_REMOUT_GET",
        "FUN_AM_REMOUT_SET", "FUN_PRESET_INFO_GET", "FUN_PRESET_INFO_SET",
        "FUN_PRESET_NAME_GET", "FUN_PRESET_NAME_MULTI_GET",
        "FUN_PRESET_SAVE", "FUN_PRESET_LOAD", "FUN_PRESET_DEL", "FUN_PRESET_WR"
    )

    val evidence = listOf(
        ProtocolEvidence("EQ", "FUN_AM_EQ_GET", "FUN_AM_EQ_SET", "Identifier strings found in DEX; numeric command mapping and payload unknown."),
        ProtocolEvidence("Gain", "FUN_AM_GAIN_GET", "FUN_AM_GAIN_SET", "Identifier strings found in DEX; units, scale and payload unknown."),
        ProtocolEvidence("Delay", "FUN_AM_DELAY_GET", "FUN_AM_DELAY_SET", "Identifier strings found in DEX; units, range and payload unknown."),
        ProtocolEvidence("High-pass filter", "FUN_AM_HPF_GET", "FUN_AM_HPF_SET", "Identifier strings found in DEX; filter payload unknown."),
        ProtocolEvidence("Low-pass filter", "FUN_AM_LPF_GET", "FUN_AM_LPF_SET", "Identifier strings found in DEX; filter payload unknown."),
        ProtocolEvidence("Mixer", "FUN_AM_MIXERS_GET", "FUN_AM_MIXERS_SET", "Identifier strings found in DEX; routing payload unknown."),
        ProtocolEvidence("Input source", "FUN_AM_INSRC_GET", "FUN_AM_INSRC_SET", "Identifier strings found in DEX; source enum unknown."),
        ProtocolEvidence("Master volume", "FUN_AM_MASTERVOL_GET", "FUN_AM_MASTERVOL_SET", "Identifier strings found in DEX; scale unknown."),
        ProtocolEvidence("Preset", "FUN_PRESET_INFO_GET", "FUN_PRESET_SAVE", "Identifier strings found in DEX; storage layout unknown."),
        ProtocolEvidence("Device information", "FUN_DEV_INFO_GET", "FUN_DEV_INFO_SET", "Identifier strings found in DEX; identity fields unknown.")
    )

    val unresolvedItems = listOf(
        "Pemetaan UUID kepada service dan characteristic belum disahkan.",
        "Peranan TX/RX dan kaedah notify/indicate belum disahkan.",
        "Format frame, header, panjang paket dan byte order belum dikenal pasti.",
        "Nilai numeric command ID dan struktur payload belum dipastikan.",
        "Algoritma checksum/CRC dan acknowledgement belum dipastikan.",
        "Keserasian model serta firmware STELLAR SD DSP 8+2 belum dipadankan."
    )
}
