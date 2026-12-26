package com.smarttuning.dsp

/**
 * Read-only model metadata extracted from assets/devs_app.xml in the user-supplied
 * 9W2NCP APK. These are vendor-app catalogue entries, not proof that a given
 * profile matches the user's STELLAR SD DSP 8+2 hardware/firmware.
 */
data class StellarReferenceModel(
    val productId: Int,
    val name: String,
    val inputs: Int,
    val outputs: Int,
    val eqBandsPerOutput: Int
)

object StellarApkModelCatalog {
    const val SOURCE_SHA256 = "972a80a6be5f31fe2914046150c1d94b24ac2ceeba9eda14e1ae7e2430f9385d"

    val models = listOf(
        StellarReferenceModel(61698, "AK1216", 22, 16, 31),
        StellarReferenceModel(61697, "AK0608", 12, 8, 31),
        StellarReferenceModel(61699, "AK68C", 18, 8, 31),
        StellarReferenceModel(61700, "AKF8", 12, 8, 31),
        StellarReferenceModel(61701, "AK610", 14, 10, 31),
        StellarReferenceModel(61702, "AK608BS", 14, 8, 31),
        StellarReferenceModel(61703, "AK810", 14, 10, 31),
        StellarReferenceModel(61704, "AK610P", 16, 10, 31),
        StellarReferenceModel(61705, "AK810BS", 18, 10, 31),
        StellarReferenceModel(61706, "AK600", 12, 6, 31),
        StellarReferenceModel(61707, "AK808", 12, 8, 31),
        StellarReferenceModel(61712, "AX-812", 14, 12, 31),
        StellarReferenceModel(61713, "DB100.4", 16, 10, 31),
        StellarReferenceModel(61716, "DAP810", 12, 10, 31),
        StellarReferenceModel(61717, "DB100.6", 20, 8, 31),
        StellarReferenceModel(61719, "PICO-812", 10, 12, 31),
        StellarReferenceModel(61720, "OT480S", 14, 8, 31)
    )

    /** The exact SD DSP 8+2 model label is not present in this APK model table. */
    const val TARGET_MODEL_MATCHED = false
}
