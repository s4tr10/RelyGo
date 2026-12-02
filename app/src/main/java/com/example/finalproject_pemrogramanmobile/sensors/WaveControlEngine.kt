package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class WaveControlEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)

    private var onWaveNext: (() -> Unit)? = null
    private var onHoldRepeat: (() -> Unit)? = null
    private var isNear = false
    private var nearStartMs = 0L
    private var lastTriggerMs = 0L

    fun isSupported(): Boolean = proximitySensor != null

    fun start(onNext: () -> Unit, onRepeat: () -> Unit) {
        onWaveNext = onNext
        onHoldRepeat = onRepeat
        isNear = false
        proximitySensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onWaveNext = null
        onHoldRepeat = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_PROXIMITY) return
        val maxRange = event.sensor.maximumRange
        val distance = event.values[0]
        val nowNear = distance < minOf(maxRange, 5.0f)
        val now = System.currentTimeMillis()

        if (nowNear && !isNear) {
            isNear = true
            nearStartMs = now
        } else if (!nowNear && isNear) {
            isNear = false
            val duration = now - nearStartMs
            if (now - lastTriggerMs < 700L) return
            if (duration >= 1400L) {
                lastTriggerMs = now
                onHoldRepeat?.invoke()
            } else if (duration in 40L..1100L) {
                lastTriggerMs = now
                onWaveNext?.invoke()
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
