package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import kotlin.math.abs

class WallScannerEngine(private val context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val magSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private var onReading: ((totalUt: Float, deltaUt: Float, status: WallScanStatus) -> Unit)? = null
    private var currentTotalUt = 0f
    private var baselineUt: Float? = null
    private var lastVibrateMs = 0L

    fun isSupported(): Boolean = magSensor != null

    fun start(listener: (totalUt: Float, deltaUt: Float, status: WallScanStatus) -> Unit) {
        onReading = listener
        magSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onReading = null
    }

    fun calibrateBaseline() {
        baselineUt = currentTotalUt
        onReading?.invoke(currentTotalUt, 0f, WallScanStatus.CLEAR)
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_MAGNETIC_FIELD) return
        val mag = SensorMath.computeMagneticMagnitude(
            event.values[0],
            event.values[1],
            event.values[2]
        )
        currentTotalUt = mag
        if (baselineUt == null) {
            baselineUt = mag
        }
        val delta = abs(mag - (baselineUt ?: mag))
        val status = SensorMath.evaluateWallAnomaly(delta)
        if (status == WallScanStatus.ANOMALY) {
            vibrateGently()
        }
        onReading?.invoke(mag, delta, status)
    }

    private fun vibrateGently() {
        val now = System.currentTimeMillis()
        if (now - lastVibrateMs < 750L) return
        lastVibrateMs = now
        try {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
                vm?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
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

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
