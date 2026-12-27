package com.smarttuning.dsp

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MyviGen2PresetTest {
    @Test
    fun presetDefinesSpdifStereoAndSingleMonoSub() {
        val preset = MyviGen2Preset.toJson()
        assertEquals("SPDIF_STEREO", preset.getString("source"))
        assertEquals("SINGLE_MONO", preset.getString("subwooferConfiguration"))
        val outputs = preset.getJSONArray("outputs")
        assertEquals(8, outputs.length())
        assertEquals(50, outputs.getJSONObject(6).getInt("spdifLeft"))
        assertEquals(50, outputs.getJSONObject(6).getInt("spdifRight"))
        assertFalse(outputs.getJSONObject(7).getBoolean("enabled"))
        assertFalse(preset.getBoolean("hardwareWriteEnabled"))
    }

    @Test
    fun presetKeepsScreenshotEqAndCrossoverValues() {
        val preset = MyviGen2Preset.toJson()
        val eq = preset.getJSONObject("eqGainByChannel")
        assertEquals(5, eq.getJSONArray("CH5").getInt(6))
        assertEquals(5, eq.getJSONArray("CH6").getInt(7))
        assertEquals(4, eq.getJSONArray("CH7").getInt(2))
        assertEquals(3500, preset.getJSONArray("outputs").getJSONObject(0).getInt("hpfHz"))
        assertEquals(70, preset.getJSONArray("outputs").getJSONObject(4).getInt("lpfHz"))
        assertTrue(preset.getJSONObject("delay").getBoolean("mappingConfirmed").not())
    }
}
