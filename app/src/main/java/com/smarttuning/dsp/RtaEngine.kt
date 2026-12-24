package com.smarttuning.dsp

import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.concurrent.thread
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.ln
import kotlin.math.sqrt

/**
 * Microphone RTA engine. Relative spectrum only; not calibrated SPL.
 */
class RtaEngine(
    private val onSpectrum: (FloatArray) -> Unit,
    private val onError: (String) -> Unit
) {
    private val running = AtomicBoolean(false)
    private var recorder: AudioRecord? = null
    private var worker: Thread? = null

    fun start() {
        if (!running.compareAndSet(false, true)) return
        worker = thread(name = "DSP-RTA", priority = Thread.MAX_PRIORITY) {
            try {
                val sampleRate = 44100
                val size = 2048
                val minBytes = AudioRecord.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_IN_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                if (minBytes <= 0) throw IllegalStateException("Format mikrofon tidak disokong")
                val bufferBytes = maxOf(minBytes, size * 4)
                // UNPROCESSED is not supported by every Android device; fall back to MIC.
                val audio = listOf(MediaRecorder.AudioSource.UNPROCESSED, MediaRecorder.AudioSource.MIC)
                    .asSequence()
                    .map { source ->
                        AudioRecord(source, sampleRate, AudioFormat.CHANNEL_IN_MONO,
                            AudioFormat.ENCODING_PCM_16BIT, bufferBytes)
                    }
                    .firstOrNull { candidate ->
                        val ready = candidate.state == AudioRecord.STATE_INITIALIZED
                        if (!ready) candidate.release()
                        ready
                    } ?: throw IllegalStateException("Mikrofon gagal dimulakan pada 44.1 kHz")
                recorder = audio
                val buffer = ShortArray(size)
                audio.startRecording()
                while (running.get()) {
                    val count = audio.read(buffer, 0, size)
                    if (count == size) {
                        val magnitudes = fftSpectrum(buffer, sampleRate)
                        onSpectrum(magnitudes)
                    } else if (count < 0) {
                        throw IllegalStateException("Ralat membaca mikrofon: $count")
                    }
                }
                audio.stop()
                audio.release()
                recorder = null
            } catch (security: SecurityException) {
                running.set(false)
                onError("Kebenaran mikrofon diperlukan.")
            } catch (error: Exception) {
                running.set(false)
                onError(error.message ?: "Ralat RTA tidak diketahui")
                try { recorder?.release() } catch (_: Exception) {}
                recorder = null
            }
        }
    }

    fun stop() {
        running.set(false)
        // stop() unblocks AudioRecord.read(); the worker owns final release to avoid
        // racing a second release from the UI thread.
        try { recorder?.stop() } catch (_: Exception) {}
        try { worker?.join(1200) } catch (_: InterruptedException) { Thread.currentThread().interrupt() }
        worker = null
        if (recorder != null) {
            try { recorder?.release() } catch (_: Exception) {}
            recorder = null
        }
    }

    private fun fftSpectrum(input: ShortArray, sampleRate: Int): FloatArray {
        val n = input.size
        val real = DoubleArray(n)
        val imag = DoubleArray(n)
        for (i in 0 until n) {
            val hann = 0.5 * (1.0 - cos(2.0 * PI * i / (n - 1)))
            real[i] = input[i] / 32768.0 * hann
        }

        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) { j = j xor bit; bit = bit shr 1 }
            j = j xor bit
            if (i < j) {
                val t = real[i]; real[i] = real[j]; real[j] = t
                val u = imag[i]; imag[i] = imag[j]; imag[j] = u
            }
        }

        var len = 2
        while (len <= n) {
            val angle = -2.0 * PI / len
            val wLenR = cos(angle)
            val wLenI = kotlin.math.sin(angle)
            var start = 0
            while (start < n) {
                var wr = 1.0
                var wi = 0.0
                for (k in 0 until len / 2) {
                    val even = start + k
                    val odd = even + len / 2
                    val tr = wr * real[odd] - wi * imag[odd]
                    val ti = wr * imag[odd] + wi * real[odd]
                    real[odd] = real[even] - tr
                    imag[odd] = imag[even] - ti
                    real[even] += tr
                    imag[even] += ti
                    val nextWr = wr * wLenR - wi * wLenI
                    wi = wr * wLenI + wi * wLenR
                    wr = nextWr
                }
                start += len
            }
            len = len shl 1
        }

        val bars = FloatArray(64)
        val minHz = 25.0
        val maxHz = 18000.0
        for (b in bars.indices) {
            val lowHz = minHz * Math.pow(maxHz / minHz, b.toDouble() / bars.size)
            val highHz = minHz * Math.pow(maxHz / minHz, (b + 1).toDouble() / bars.size)
            val lowBin = maxOf(1, (lowHz * n / sampleRate).toInt())
            val highBin = minOf(n / 2 - 1, (highHz * n / sampleRate).toInt())
            var peak = 0.0
            for (bin in lowBin..maxOf(lowBin, highBin)) {
                val magnitude = sqrt(real[bin] * real[bin] + imag[bin] * imag[bin])
                if (magnitude > peak) peak = magnitude
            }
            val db = 20.0 * kotlin.math.log10(maxOf(peak, 1e-7))
            bars[b] = ((db + 75.0) / 75.0).toFloat().coerceIn(0f, 1f)
        }
        return bars
    }
}
