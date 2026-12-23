package com.smarttuning.dsp

data class DspProfile(
    val profileId: String,
    val name: String,
    val unit: String,
    val outputs: Int,
    val inputs: Int,
    val eqBandsPerOutput: List<Int>,
    val eqFrequenciesHz: List<Int>,
    val highPassHz: List<Int>,
    val lowPassHz: List<Int>
)
