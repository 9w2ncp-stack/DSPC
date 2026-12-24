package com.smarttuning.dsp

/**
 * Extended command inventory observed in the user-supplied reference APK.
 * These are names only: numeric IDs, payloads, framing and Stellar compatibility
 * are unknown. This catalogue must never be used as a packet encoder.
 */
data class ReferenceCommandGroup(
    val name: String,
    val commands: List<String>,
    val status: String = "Ditemui dalam APK rujukan; format dan keserasian Stellar belum disahkan."
)

object ReferenceProtocolCatalog {
    const val SAFETY_STATUS = "CATALOG_ONLY_NO_DSP_WRITE"

    val groups = listOf(
        ReferenceCommandGroup("EQ", listOf("FUN_AM_EQ_GET", "FUN_AM_EQ_SET", "FUN_AM_EQ_MULTI_GET", "FUN_AM_EQ_MULTI_SET", "FUN_AM_EQ_BYPASS_SET", "FUN_AM_EQ_RESET")),
        ReferenceCommandGroup("Gain & volume", listOf("FUN_AM_GAIN_GET", "FUN_AM_GAIN_SET", "FUN_AM_GAIN_MULTI_GET", "FUN_AM_GAIN_MULTI_SET", "FUN_AM_MASTERVOL_GET", "FUN_AM_MASTERVOL_SET")),
        ReferenceCommandGroup("Delay", listOf("FUN_AM_DELAY_GET", "FUN_AM_DELAY_SET", "FUN_AM_DELAY_MULTI_GET", "FUN_AM_DELAY_MULTI_SET", "FUN_AM_DELAY_BYPASS_SET", "FUN_AM_DELAY_MODE_GET", "FUN_AM_DELAY_MODE_SET")),
        ReferenceCommandGroup("Crossover", listOf("FUN_AM_HPF_GET", "FUN_AM_HPF_SET", "FUN_AM_HPF_MULTI_GET", "FUN_AM_HPF_MULTI_SET", "FUN_AM_LPF_GET", "FUN_AM_LPF_SET", "FUN_AM_LPF_MULTI_GET", "FUN_AM_LPF_MULTI_SET")),
        ReferenceCommandGroup("Mixer & input", listOf("FUN_AM_MIXERS_GET", "FUN_AM_MIXERS_SET", "FUN_AM_MIXERS_MULTI_GET", "FUN_AM_MIXERS_MULTI_SET", "FUN_AM_INSRC_GET", "FUN_AM_INSRC_SET", "FUN_AM_MAIN_SRC_ATTEN_GET", "FUN_AM_MAIN_SRC_ATTEN_SET")),
        ReferenceCommandGroup("Output & booster", listOf("FUN_AM_OUTMODE_GET", "FUN_AM_OUTMODE_SET", "FUN_AM_OUTMODE_MULTI_GET", "FUN_AM_OUTMODE_MULTI_SET", "FUN_AM_BOOSTER_GET", "FUN_AM_BOOSTER_SET", "FUN_AM_BOOSTER_MULTI_GET", "FUN_AM_BOOSTER_MULTI_SET", "FUN_AM_REMOUT_GET", "FUN_AM_REMOUT_SET")),
        ReferenceCommandGroup("Noise gate", listOf("FUN_AM_NG_GET", "FUN_AM_NG_SET")),
        ReferenceCommandGroup("Preset", listOf("FUN_PRESET_INFO_GET", "FUN_PRESET_INFO_SET", "FUN_PRESET_NAME_GET", "FUN_PRESET_NAME_MULTI_GET", "FUN_PRESET_SAVE", "FUN_PRESET_LOAD", "FUN_PRESET_DEL", "FUN_PRESET_WR")),
        ReferenceCommandGroup("Device & connection", listOf("FUN_DEV_INFO_GET", "FUN_DEV_INFO_SET", "FUN_DEV_RESET", "FUN_LINK_STATUS_GET", "FUN_ACK")),
        ReferenceCommandGroup("Password", listOf("FUN_PASSWORD_GET", "FUN_PASSWORD_SET"))
    )

    val commandCount: Int get() = groups.sumOf { it.commands.size }
}
