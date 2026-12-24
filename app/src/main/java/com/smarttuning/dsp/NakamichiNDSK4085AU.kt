package com.smarttuning.dsp

/**
 * Offline simulation profile for Nakamichi NDSK4085AU.
 *
 * All values in this file describe the UI and configuration fields observed
 * in Nakamichi-K V1.3.0 screenshots. This profile deliberately performs no
 * Bluetooth, USB, or DSP hardware I/O.
 */
object NakamichiNDSK4085AU {
    const val MODEL_ID = "nakamichi-ndsk4085au"
    const val MODEL_NAME = "Nakamichi NDSK4085AU"
    const val APP_NAME = "Nakamichi-K"
    const val APP_VERSION_OBSERVED = "V1.3.0"
    const val INPUT_COUNT = 6
    const val OUTPUT_COUNT = 8
    const val EQ_BAND_COUNT = 31
    const val PRESET_COUNT = 6

    val eqFrequenciesHz = listOf(
        20, 25, 32, 40, 50, 63, 80, 100, 125, 160, 200,
        250, 315, 400, 500, 630, 800, 1000, 1250, 1600,
        2000, 2500, 3150, 4000, 5000, 6300, 8000, 10000,
        12500, 16000, 20000
    )

    val channels = listOf(
        ChannelTemplate(1, "FL-Full", "Front Left"),
        ChannelTemplate(2, "FR-Full", "Front Right"),
        ChannelTemplate(3, "RL-Full", "Rear Left"),
        ChannelTemplate(4, "RR-Full", "Rear Right"),
        ChannelTemplate(5, "L-Subwoofer", "Left Subwoofer"),
        ChannelTemplate(6, "R-Subwoofer", "Right Subwoofer"),
        ChannelTemplate(7, "NULL", "Unassigned"),
        ChannelTemplate(8, "NULL", "Unassigned")
    )

    val mixerInputs = listOf(
        "Analog-1", "Analog-2", "Analog-3", "Analog-4",
        "BT/USB-L", "BT/USB-R"
    )

    val delayUnits = listOf(DelayUnit.MILLISECONDS, DelayUnit.CENTIMETERS, DelayUnit.INCHES)

    fun newSimulationState(): NakamichiSimulationState =
        NakamichiSimulationState(
            channels = channels.map { template ->
                NakamichiChannelState(
                    channel = template,
                    level = 60,
                    delayMs = 0.0,
                    inverted = false,
                    eq = eqFrequenciesHz.map { frequency ->
                        EqBandState(frequencyHz = frequency, gainDb = 0.0, q = 8.010)
                    },
                    mixer = mixerInputs.associateWith { MixerInputState(enabled = false, level = 0) }
                )
            },
            presets = (1..PRESET_COUNT).map { PresetState(slot = it, name = "PR$it") }
        )
}

data class ChannelTemplate(
    val number: Int,
    val displayedName: String,
    val role: String
)

enum class DelayUnit { MILLISECONDS, CENTIMETERS, INCHES }

data class EqBandState(
    val frequencyHz: Int,
    val gainDb: Double,
    val q: Double
)

data class MixerInputState(
    val enabled: Boolean,
    val level: Int
)

data class NakamichiChannelState(
    val channel: ChannelTemplate,
    val level: Int,
    val delayMs: Double,
    val inverted: Boolean,
    val eq: List<EqBandState>,
    val mixer: Map<String, MixerInputState>,
    val highPassHz: Int = 20,
    val lowPassHz: Int = 20000,
    val highPassSlopeLabel: String = "6dB/Oct",
    val lowPassSlopeLabel: String = "6dB/Oct",
    val bypass: Boolean = false
)

data class PresetState(
    val slot: Int,
    val name: String,
    val isSaved: Boolean = false
)

data class NakamichiSimulationState(
    val channels: List<NakamichiChannelState>,
    val presets: List<PresetState>,
    val selectedPreset: Int = 1,
    val mainLevel: Int = 66,
    val subwooferLevel: Int = 60,
    val highToneDb: Double = 0.0,
    val midToneDb: Double = 0.0,
    val lowToneDb: Double = 0.0,
    val noiseGateEnabled: Boolean = false,
    val usbLevel: Int = 0,
    val bluetoothLevel: Int = 0,
    val localEffect: String = "Flat",
    val simulationOnly: Boolean = true
)

/**
 * Converts displayed delay values for simulation and calculations only.
 * It does not send values to a connected DSP.
 */
object NakamichiDelayConverter {
    private const val SPEED_OF_SOUND_METERS_PER_SECOND = 343.0

    fun toMilliseconds(value: Double, unit: DelayUnit): Double {
        require(value >= 0.0) { "Jarak/masa tidak boleh negatif." }
        return when (unit) {
            DelayUnit.MILLISECONDS -> value
            DelayUnit.CENTIMETERS -> (value / 100.0) / SPEED_OF_SOUND_METERS_PER_SECOND * 1000.0
            DelayUnit.INCHES -> (value * 0.0254) / SPEED_OF_SOUND_METERS_PER_SECOND * 1000.0
        }
    }

    fun fromMilliseconds(milliseconds: Double, unit: DelayUnit): Double {
        require(milliseconds >= 0.0) { "Masa kelewatan tidak boleh negatif." }
        return when (unit) {
            DelayUnit.MILLISECONDS -> milliseconds
            DelayUnit.CENTIMETERS -> milliseconds / 1000.0 * SPEED_OF_SOUND_METERS_PER_SECOND * 100.0
            DelayUnit.INCHES -> milliseconds / 1000.0 * SPEED_OF_SOUND_METERS_PER_SECOND / 0.0254
        }
    }
}
