package com.example.finalproject_pemrogramanmobile.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.os.Handler
import android.os.Looper

class WorkLightEngine(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)
    private val cameraManager = appContext.getSystemService(Context.CAMERA_SERVICE) as CameraManager
    private val torchCameraId: String? = findTorchCameraId(cameraManager)
    private val mainHandler = Handler(Looper.getMainLooper())

    private var onLuxReading: ((lux: Float, status: LightStatus) -> Unit)? = null
    private var onTorchChanged: ((Boolean) -> Unit)? = null

    @Volatile
    var isTorchOn: Boolean = appEnabledTorch
        private set

    private val torchCallback = object : CameraManager.TorchCallback() {
        override fun onTorchModeChanged(cameraId: String, enabled: Boolean) {
            if (cameraId == torchCameraId) {
                isTorchOn = enabled
                appEnabledTorch = enabled
                onTorchChanged?.invoke(enabled)
            }
        }

        override fun onTorchModeUnavailable(cameraId: String) {
            if (cameraId == torchCameraId) {
                isTorchOn = false
                appEnabledTorch = false
                onTorchChanged?.invoke(false)
            }
        }
    }

    fun isLightSensorSupported(): Boolean = lightSensor != null
    fun isTorchSupported(): Boolean = torchCameraId != null

    fun start(
        listenToLight: Boolean = true,
        onTorchChanged: ((Boolean) -> Unit)? = null,
        listener: (lux: Float, status: LightStatus) -> Unit
    ) {
        onLuxReading = listener
        this.onTorchChanged = onTorchChanged
        runCatching {
            cameraManager.registerTorchCallback(torchCallback, mainHandler)
        }
        if (listenToLight && lightSensor != null) {
            sensorManager.registerListener(this, lightSensor, SensorManager.SENSOR_DELAY_UI)
        }
    }

    fun stop() {
        sensorManager.unregisterListener(this)
        runCatching {
            cameraManager.unregisterTorchCallback(torchCallback)
        }
        onLuxReading = null
        onTorchChanged = null
    }

    fun setTorch(enabled: Boolean): Boolean {
        val id = torchCameraId ?: return false
        return try {
            cameraManager.setTorchMode(id, enabled)
            isTorchOn = enabled
            appEnabledTorch = enabled
            true
        } catch (_: Exception) {
            isTorchOn = false
            appEnabledTorch = false
            false
        }
    }

    fun toggleTorch(): Boolean = setTorch(!isTorchOn)

    override fun onSensorChanged(event: SensorEvent) {
        if (event.sensor.type != Sensor.TYPE_LIGHT) return
        val lux = event.values[0]
        onLuxReading?.invoke(lux, SensorMath.evaluateLightLux(lux))
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        @Volatile
        var appEnabledTorch: Boolean = false
            private set

        fun turnOffTorchIfActive(context: Context) {
            if (!appEnabledTorch) return
            appEnabledTorch = false
            runCatching {
                val cm = context.applicationContext.getSystemService(Context.CAMERA_SERVICE) as CameraManager
                val id = findTorchCameraId(cm) ?: return
                cm.setTorchMode(id, false)
            }
        }

        private fun findTorchCameraId(cm: CameraManager): String? {
            return try {
                var anyFlashId: String? = null
                for (id in cm.cameraIdList) {
                    val chars = cm.getCameraCharacteristics(id)
                    if (chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true) {
                        if (chars.get(CameraCharacteristics.LENS_FACING) == CameraCharacteristics.LENS_FACING_BACK) {
                            return id
                        }
                        if (anyFlashId == null) {
                            anyFlashId = id
                        }
                    }
                }
                anyFlashId
            } catch (_: Exception) {
                null
            }
        }
    }
}
