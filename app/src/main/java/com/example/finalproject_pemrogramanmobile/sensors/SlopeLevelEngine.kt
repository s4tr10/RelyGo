package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

class SlopeLevelEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val gravitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GRAVITY)
    private val gameRotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
    private val accelSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val rotationSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var onReading: ((pitchDeg: Float, rollDeg: Float, totalSlopeDeg: Float) -> Unit)? = null
    private var rawPitch = 0f
    private var rawRoll = 0f
    private var zeroPitch = 0f
    private var zeroRoll = 0f
    private var filteredPitch = 0f
    private var filteredRoll = 0f
    private var hasInitial = false
    private var hasRawSample = false

    var isCalibrated: Boolean = false
        private set

    private val rotationMatrix = FloatArray(9)

    fun isSupported(): Boolean {
        return gravitySensor != null ||
            gameRotationSensor != null ||
            accelSensor != null ||
            rotationSensor != null
    }

    fun start(listener: (pitchDeg: Float, rollDeg: Float, totalSlopeDeg: Float) -> Unit) {
        onReading = listener
        hasInitial = false
        val chosen = gravitySensor
            ?: gameRotationSensor
            ?: accelSensor
            ?: rotationSensor
        if (chosen != null) {
            sensorManager.registerListener(this, chosen, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onReading = null
    }

    fun calibrateZero(): Boolean {
        if (!hasRawSample) return false
        zeroPitch = rawPitch
        zeroRoll = rawRoll
        isCalibrated = true
        hasInitial = false
        emitFiltered()
        return true
    }

    fun resetCalibration() {
        zeroPitch = 0f
        zeroRoll = 0f
        isCalibrated = false
        hasInitial = false
        emitFiltered()
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_GRAVITY, Sensor.TYPE_ACCELEROMETER -> {
                val (p, r) = SensorMath.computeTiltDegrees(
                    event.values[0],
                    event.values[1],
                    event.values[2]
                )
                rawPitch = p
                rawRoll = r
                hasRawSample = true
                emitFiltered()
            }
            Sensor.TYPE_GAME_ROTATION_VECTOR, Sensor.TYPE_ROTATION_VECTOR -> {
                SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                val (p, r) = SensorMath.computeTiltDegrees(
                    rotationMatrix[6],
                    rotationMatrix[7],
                    rotationMatrix[8]
                )
                rawPitch = p
                rawRoll = r
                hasRawSample = true
                emitFiltered()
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
