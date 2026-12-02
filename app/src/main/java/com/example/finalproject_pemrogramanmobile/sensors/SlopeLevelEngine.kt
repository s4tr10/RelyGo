package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class SlopeLevelEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val gyroSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    private var onReading: ((pitchDeg: Float, rollDeg: Float, totalSlopeDeg: Float) -> Unit)? = null
    private var rawPitch = 0f
    private var rawRoll = 0f
    private var zeroPitch = 0f
    private var zeroRoll = 0f
    private var filteredPitch = 0f
    private var filteredRoll = 0f
    private var hasInitial = false

    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    fun isSupported(): Boolean = rotationSensor != null || accelSensor != null

    fun start(listener: (pitchDeg: Float, rollDeg: Float, totalSlopeDeg: Float) -> Unit) {
        onReading = listener
        hasInitial = false
        if (rotationSensor != null) {
            sensorManager.registerListener(this, rotationSensor, SensorManager.SENSOR_DELAY_UI)
        } else if (accelSensor != null) {
            sensorManager.registerListener(this, accelSensor, SensorManager.SENSOR_DELAY_UI)
        }
        if (gyroSensor != null) {
            sensorManager.registerListener(this, gyroSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onReading = null
    }

    fun calibrateZero() {
        zeroPitch = rawPitch
        zeroRoll = rawRoll
    }

    fun resetCalibration() {
        zeroPitch = 0f
        zeroRoll = 0f
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                SensorManager.getOrientation(rotationMatrix, orientationAngles)
                rawPitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
                rawRoll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()
                emitFiltered()
            }
            Sensor.TYPE_ACCELEROMETER -> {
                if (rotationSensor == null) {
                    val (p, r) = SensorMath.computeTiltDegrees(
                        event.values[0],
                        event.values[1],
                        event.values[2]
                    )
                    rawPitch = p
                    rawRoll = r
                    emitFiltered()
                }
            }
            Sensor.TYPE_GYROSCOPE -> {
                // Registered alongside accelerometer/rotation vector for stable motion awareness
            }
        }
    }

    private fun emitFiltered() {
        val adjPitch = rawPitch - zeroPitch
        val adjRoll = rawRoll - zeroRoll
        if (!hasInitial) {
            filteredPitch = adjPitch
            filteredRoll = adjRoll
            hasInitial = true
        } else {
            filteredPitch += 0.25f * (adjPitch - filteredPitch)
            filteredRoll += 0.25f * (adjRoll - filteredRoll)
        }
        val total = SensorMath.computeTotalSlopeDegrees(filteredPitch, filteredRoll)
        onReading?.invoke(filteredPitch, filteredRoll, total)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
