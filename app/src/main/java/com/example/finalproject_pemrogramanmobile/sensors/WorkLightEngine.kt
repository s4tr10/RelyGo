package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager

class WorkLightEngine(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val cameraManager = context.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val torchCameraId: String? = findTorchCameraId()

    private var onLuxReading: ((lux: Float, status: LightStatus) -> Unit)? = null
    var isTorchOn: Boolean = false
        private set

    fun isLightSensorSupported(): Boolean = lightSensor != null
    fun isTorchSupported(): Boolean = torchCameraId != null

    fun start(listener: (lux: Float, status: LightStatus) -> Unit) {
        onLuxReading = listener
        lightSensor?.let {
            sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        onLuxReading = null
    }

    fun setTorch(enabled: Boolean): Boolean {
        val id = torchCameraId ?: return false
        return try {
            cameraManager.setTorchMode(id, enabled)
            isTorchOn = enabled
            true
        } catch (_: Exception) {
            isTorchOn = false
            false
        }
    }

    fun toggleTorch(): Boolean = setTorch(!isTorchOn)

    private fun findTorchCameraId(): String? {
        return try {
            cameraManager.cameraIdList.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        } catch (_: Exception) {
            null
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_LIGHT) return
        val lux = event.values[0]
        onLuxReading?.invoke(lux, SensorMath.evaluateLightLux(lux))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
