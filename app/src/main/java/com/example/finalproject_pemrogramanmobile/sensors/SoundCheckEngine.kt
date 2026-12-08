package com.example.finalproject_pemrogramanmobile.sensors

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicInteger

class SoundCheckEngine {

    private val running = AtomicBoolean(false)
    private val sessionCounter = AtomicInteger(0)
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
        val bufferSize = maxOf(minBuf * 2, 4096)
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

        val mySession = sessionCounter.incrementAndGet()
        try {
            recorder.startRecording()
        } catch (_: Exception) {
            try {
                recorder.release()
            } catch (_: Exception) {
            }
            onError()
            return
        }

        audioRecord = recorder
        running.set(true)

        workerThread = Thread {
            val samples = ShortArray(1024)
            var lastUiDispatchMs = 0L
            try {
                while (running.get() && sessionCounter.get() == mySession) {
                    val read = recorder.read(samples, 0, samples.size)
                    if (read < 0) {
                        break
                    }
                    if (read > 64) {
                        val nowMs = SystemClock.elapsedRealtime()
                        if (nowMs - lastUiDispatchMs >= UI_THROTTLE_MS) {
                            lastUiDispatchMs = nowMs
                            val slice = if (read == samples.size) samples else samples.copyOf(read)
                            val db = SensorMath.computeRmsDb(slice)
                            val hz = SensorMath.computeDominantFrequencyHz(slice, sampleRate)
                            val status = SensorMath.evaluateSoundProfile(db, hz)
                            mainHandler.post {
                                if (running.get() && sessionCounter.get() == mySession) {
                                    onReading(db, hz, status)
                                }
                            }
                        }
                    }
                }
            } finally {
                // Release exclusively on the worker thread after read() exits to avoid native JNI races.
                try {
                    recorder.stop()
                } catch (_: Exception) {
                }
                try {
                    recorder.release()
                } catch (_: Exception) {
                }
            }
        }.apply {
            name = "RelyGoSoundCheck"
            start()
        }
    }

    fun stop() {
        running.set(false)
        sessionCounter.incrementAndGet()
        mainHandler.removeCallbacksAndMessages(null)
        try {
            audioRecord?.stop()
        } catch (_: Exception) {
        }
        audioRecord = null
        workerThread?.interrupt()
        workerThread = null
    }

    companion object {
        private const val UI_THROTTLE_MS = 150L
    }
}
