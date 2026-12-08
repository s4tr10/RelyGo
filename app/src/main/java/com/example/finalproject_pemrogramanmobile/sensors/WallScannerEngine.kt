package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.abs

data class WallFilterReading(
    val totalUt: Float,
    val deltaUt: Float,
    val peakDeltaUt: Float,
    val status: WallScanStatus,
    val isCalibrating: Boolean
)

class WallScannerFilter(
    private val alpha: Float = 0.25f,
    private val baselineSampleCount: Int = 5
) {
    private var hasSmoothed = false
    private var smoothedUt = 0f
    private var baselineUt: Float? = null
    private var calibrating = true
    private var sampleSum = 0f
    private var sampleCount = 0
    private var peakDeltaUt = 0f

    fun requestCalibration() {
        calibrating = true
        sampleSum = 0f
        sampleCount = 0
        baselineUt = null
        peakDeltaUt = 0f
    }

    fun reset() {
        hasSmoothed = false
        smoothedUt = 0f
        requestCalibration()
    }

    fun onSample(rawMagnitudeUt: Float): WallFilterReading {
        val clean = if (rawMagnitudeUt.isFinite() && rawMagnitudeUt >= 0f) rawMagnitudeUt else 0f
        smoothedUt = if (!hasSmoothed) {
            hasSmoothed = true
            clean
        } else {
            smoothedUt + alpha * (clean - smoothedUt)
        }

        if (calibrating) {
            sampleSum += smoothedUt
            sampleCount++
            if (sampleCount >= baselineSampleCount) {
                baselineUt = sampleSum / sampleCount.toFloat()
                calibrating = false
                peakDeltaUt = 0f
            } else {
                return WallFilterReading(
                    totalUt = smoothedUt,
                    deltaUt = 0f,
                    peakDeltaUt = 0f,
                    status = WallScanStatus.CLEAR,
                    isCalibrating = true
                )
            }
        }

        val base = baselineUt ?: smoothedUt
        val delta = abs(smoothedUt - base)
        if (delta > peakDeltaUt) {
            peakDeltaUt = delta
        }
        val status = SensorMath.evaluateWallAnomaly(delta)
        return WallFilterReading(
            totalUt = smoothedUt,
            deltaUt = delta,
            peakDeltaUt = peakDeltaUt,
            status = status,
            isCalibrating = false
        )
    }
}

class WallScannerEngine(private val context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val magSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private var onReading: ((
        totalUt: Float,
        deltaUt: Float,
        peakDeltaUt: Float,
        status: WallScanStatus,
        isCalibrating: Boolean,
        accuracyLow: Boolean
    ) -> Unit)? = null
    private val filter = WallScannerFilter()
    private var accuracyLow = false
    private var lastVibrateMs = 0L

    fun isSupported(): Boolean = magSensor != null

    fun start(
        listener: (
            totalUt: Float,
            deltaUt: Float,
            peakDeltaUt: Float,
            status: WallScanStatus,
            isCalibrating: Boolean,
            accuracyLow: Boolean
        ) -> Unit
    ) {
        onReading = listener
        filter.reset()
        accuracyLow = false
        magSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onReading = null
    }

    fun calibrateBaseline() {
        filter.requestCalibration()
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_MAGNETIC_FIELD) return
        val mag = SensorMath.computeMagneticMagnitude(
            event.values[0],
            event.values[1],
            event.values[2]
        )
        val reading = filter.onSample(mag)
        if (!reading.isCalibrating && reading.status == WallScanStatus.ANOMALY) {
            vibrateGently()
        }
        onReading?.invoke(
            reading.totalUt,
            reading.deltaUt,
            reading.peakDeltaUt,
            reading.status,
            reading.isCalibrating,
            accuracyLow
        )
    }

    private fun vibrateGently() {
        val now = SystemClock.elapsedRealtime()
        if (now - lastVibrateMs < 750L) return
        lastVibrateMs = now
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            }
            if (vibrator == null || !vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(45L, VibrationEffect.DEFAULT_AMPLITUDE))
            } else {
                @Suppress("DEPRECATION")
                vibrator.vibrate(45L)
            }
        } catch (_: Exception) {
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD) {
            accuracyLow = accuracy <= SensorManager.SENSOR_STATUS_ACCURACY_LOW
        }
    }
}
