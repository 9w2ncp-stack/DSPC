package com.smarttuning.dsp

import org.json.JSONArray
import org.json.JSONObject

/**
 * User-confirmed Myvi Gen 2 reference preset.
 * Values are stored as a local profile reference only; no hardware protocol is implied.
 */
object MyviGen2Preset {
    const val NAME = "MYVI GEN 2 - SPDIF 3-WAY + MONO SUB"

    private val eqFrequencies = listOf(20, 25, 31, 40, 50, 63, 80, 100)
    private val eqQ = List(8) { 4.32 }
    private val eqByChannel = mapOf(
        1 to listOf(0, 0, 0, 0, 0, 0, 0, 0),
        2 to listOf(0, 0, 0, 0, 0, 0, 0, 0),
        3 to listOf(0, 0, 0, 0, 0, 0, 0, 0),
        4 to listOf(0, 0, 0, 0, 0, 0, 0, 0),
        5 to listOf(0, 0, 0, 0, 2, 3, 5, 5),
        6 to listOf(0, 0, 0, 0, 2, 3, 5, 5),
        7 to listOf(0, 3, 4, 4, 3, 2, 0, 0),
        8 to listOf(0, 3, 4, 4, 3, 2, 0, 0)
    )

    private val outputs = listOf(
        output(1, "FL Tweeter", 3500, 20000, 2.0, 100, 0),
        output(2, "FR Tweeter", 3500, 20000, 2.0, 0, 100),
        output(3, "FL Midrange", 300, 3500, 0.0, 100, 0),
        output(4, "FR Midrange", 300, 3500, 0.0, 0, 100),
        output(5, "FL Midbass", 70, 300, 3.0, 100, 0),
        output(6, "FR Midbass", 70, 300, 3.0, 0, 100),
        output(7, "Mono Sub", 20, 70, 3.0, 50, 50),
        output(8, "Unused", 20, 70, 0.0, 0, 0).put("enabled", false)
    )

    private fun output(
        channel: Int, name: String, hpf: Int, lpf: Int, gain: Double,
        spdifLeft: Int, spdifRight: Int
    ) = JSONObject()
        .put("channel", channel)
        .put("name", name)
        .put("hpfHz", hpf)
        .put("lpfHz", lpf)
        .put("filter", "Linkwitz-Riley")
        .put("slopeDbPerOct", 24)
        .put("gainDb", gain)
        .put("phaseDegrees", 0)
        .put("spdifLeft", spdifLeft)
        .put("spdifRight", spdifRight)
        .put("enabled", true)

    fun toJson(): JSONObject = JSONObject()
        .put("name", NAME)
        .put("source", "SPDIF_STEREO")
        .put("subwooferConfiguration", "SINGLE_MONO")
        .put("eqFrequenciesHz", JSONArray(eqFrequencies))
        .put("eqQ", JSONArray(eqQ))
        .put("eqGainByChannel", JSONObject().apply {
            eqByChannel.forEach { (channel, gains) -> put("CH$channel", JSONArray(gains)) }
        })
        .put("outputs", JSONArray(outputs))
        .put("inputMix", JSONObject()
            .put("hiLevel1", 0).put("hiLevel2", 0).put("hiLevel3", 0).put("hiLevel4", 0)
            .put("aux1", 0).put("aux2", 0)
            .put("bluetoothLeft", 0).put("bluetoothRight", 0)
            .put("playerLeft", 0).put("playerRight", 0)
            .put("spdifEnabled", true))
        .put("delay", JSONObject()
            .put("unit", "cm")
            .put("unmappedScreenshotValues", JSONArray(listOf(15.3, 5.1, 0.0, 55.42, 45.22, 39.78, 2.38, 2.38)))
            .put("mappingConfirmed", false))
        .put("hardwareWriteEnabled", false)
}
