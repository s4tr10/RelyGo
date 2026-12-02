package com.example.finalproject_pemrogramanmobile.sensors

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import java.util.concurrent.atomic.AtomicBoolean

class SoundCheckEngine {

    private val running = AtomicBoolean(false)
    private val mainHandler = Handler(Looper.getMainLooper())
    private var workerThread: Thread? = null
    private var audioRecord: AudioRecord? = null

    val isRunning: Boolean
        get() = running.get()

    @SuppressLint("MissingPermission")
    fun start(
        onReading: (db: Float, peakHz: Float, status: SoundStatus) -> Unit,
        onError: () -> Unit
    ) {
        if (running.get()) return
        val sampleRate = 16000
        val minBuf = AudioRecord.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_IN_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        if (minBuf <= 0) {
            onError()
            return
        }
        val bufferSize = maxOf(minBuf, 2048)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                bufferSize
            )
        } catch (_: Exception) {
            onError()
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            onError()
            return
        }

        audioRecord = recorder
        running.set(true)
        recorder.startRecording()

        workerThread = Thread {
            val samples = ShortArray(1024)
            while (running.get()) {
                val read = recorder.read(samples, 0, samples.size)
                if (read > 64) {
                    val slice = if (read == samples.size) samples else samples.copyOf(read)
                    val db = SensorMath.computeRmsDb(slice)
                    val hz = SensorMath.computeDominantFrequencyHz(slice, sampleRate)
                    val status = SensorMath.evaluateSoundProfile(db, hz)
                    mainHandler.post {
                        if (running.get()) {
                            onReading(db, hz, status)
                        }
                    }
                }
                try {
                    Thread.sleep(150L)
                } catch (_: InterruptedException) {
                    break
                }
            }
        }.apply {
            name = "RelyGoSoundCheck"
            start()
        }
    }

    fun stop() {
        running.set(false)
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        try {
            audioRecord?.release()
        } catch (_: Exception) {
        }
        audioRecord = null
        workerThread?.interrupt()
        workerThread = null
    }
}
