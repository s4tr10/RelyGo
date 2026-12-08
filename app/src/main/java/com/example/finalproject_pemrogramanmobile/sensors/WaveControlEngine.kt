package com.example.finalproject_pemrogramanmobile.sensors

import android.annotation.SuppressLint
import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

enum class WaveAction {
    NONE,
    NEXT,
    REPEAT
}

/**
 * Pure-Kotlin wave detector prioritizing hardware proximity sensors, with a hardened
 * ambient-light shadow fallback for devices that lack a physical proximity sensor.
 */
class WaveGestureDetector(
    private val minWaveMs: Long = 45L,
    private val holdMs: Long = 1100L,
    private val cooldownMs: Long = 650L,
    private val lightShadowEnabled: Boolean = true
) {
    private var proxNear = false
    private var lightNear = false
    private var baselineInitialized = false
    private var baselineLux = 0f
    private var lightNearStartMs = 0L

    private var combinedNear = false
    private var nearStartMs = 0L
    private var lastTriggerMs = -cooldownMs
    private var holdAlreadyFired = false

    fun isActiveNear(): Boolean = combinedNear

    fun reset() {
        proxNear = false
        lightNear = false
        baselineInitialized = false
        baselineLux = 0f
        lightNearStartMs = 0L
        combinedNear = false
        nearStartMs = 0L
        lastTriggerMs = -cooldownMs
        holdAlreadyFired = false
    }

    fun onProximitySample(distance: Float, maxRange: Float, nowMs: Long): WaveAction {
        val safeMax = if (maxRange > 0f) maxRange else 5.0f
        val threshold = minOf(safeMax * 0.85f, 5.0f).coerceAtLeast(0.5f)
        proxNear = distance < threshold
        return updateCombinedState(nowMs)
    }

    fun onLightSample(lux: Float, nowMs: Long): WaveAction {
        if (!lightShadowEnabled) return WaveAction.NONE
        val cleanLux = lux.coerceAtLeast(0f)
        if (!baselineInitialized) {
            baselineInitialized = true
            baselineLux = cleanLux
            return WaveAction.NONE
        }

        if (!lightNear) {
            if (baselineLux >= 15f &&
                cleanLux <= baselineLux * 0.45f &&
                (baselineLux - cleanLux) >= 12f
            ) {
                lightNear = true
                lightNearStartMs = nowMs
                return updateCombinedState(nowMs)
            }
            baselineLux = if (cleanLux > baselineLux) {
                baselineLux * 0.70f + cleanLux * 0.30f
            } else {
                baselineLux * 0.90f + cleanLux * 0.10f
            }
            return WaveAction.NONE
        } else {
            if (cleanLux >= baselineLux * 0.72f) {
                lightNear = false
                return updateCombinedState(nowMs)
            }
            if (nowMs - lightNearStartMs > 6000L) {
                // Room ambient lighting likely darkened permanently; reset baseline without firing a wave.
                lightNear = false
                baselineLux = cleanLux
                combinedNear = proxNear
                holdAlreadyFired = true
                return WaveAction.NONE
            }
            return WaveAction.NONE
        }
    }

    fun checkHoldElapsed(nowMs: Long): WaveAction {
        if (combinedNear && !holdAlreadyFired &&
            nowMs - nearStartMs >= holdMs &&
            nowMs - lastTriggerMs >= cooldownMs
        ) {
            holdAlreadyFired = true
            lastTriggerMs = nowMs
            return WaveAction.REPEAT
        }
        return WaveAction.NONE
    }

    private fun updateCombinedState(nowMs: Long): WaveAction {
        val nowNear = proxNear || lightNear
        if (nowNear && !combinedNear) {
            combinedNear = true
            nearStartMs = nowMs
            holdAlreadyFired = false
            return WaveAction.NONE
        }
        if (!nowNear && combinedNear) {
            combinedNear = false
            if (holdAlreadyFired) {
                return WaveAction.NONE
            }
            val elapsed = nowMs - nearStartMs
            if (nowMs - lastTriggerMs < cooldownMs) {
                return WaveAction.NONE
            }
            return when {
                elapsed >= holdMs -> {
                    lastTriggerMs = nowMs
                    WaveAction.REPEAT
                }
                elapsed >= minWaveMs -> {
                    lastTriggerMs = nowMs
                    WaveAction.NEXT
                }
                else -> WaveAction.NONE
            }
        }
        return WaveAction.NONE
    }
}

class WaveControlEngine(context: Context) : SensorEventListener {

    private val appContext = context.applicationContext
    private val sensorManager = appContext.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val proximitySensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY)
    private val lightSensor: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    private val mainHandler = Handler(Looper.getMainLooper())
    private val detector = WaveGestureDetector(lightShadowEnabled = (proximitySensor == null))

    private var onWaveNext: (() -> Unit)? = null
    private var onHoldRepeat: (() -> Unit)? = null
    private var onNearStateChanged: ((Boolean) -> Unit)? = null
    private var wasNearUi = false

    private val holdRunnable = Runnable {
        val action = detector.checkHoldElapsed(SystemClock.elapsedRealtime())
        if (action == WaveAction.REPEAT) {
            vibratePulse(65L)
            onHoldRepeat?.invoke()
        }
    }

    fun isSupported(): Boolean = proximitySensor != null || lightSensor != null
    fun hasProximitySensor(): Boolean = proximitySensor != null
    fun hasLightSensor(): Boolean = lightSensor != null
    fun usesLightFallbackOnly(): Boolean = proximitySensor == null && lightSensor != null

    fun start(
        onNext: () -> Unit,
        onRepeat: () -> Unit,
        onNearChanged: ((Boolean) -> Unit)? = null
    ) {
        onWaveNext = onNext
        onHoldRepeat = onRepeat
        onNearStateChanged = onNearChanged
        detector.reset()
        wasNearUi = false
        mainHandler.removeCallbacks(holdRunnable)

        val prox = proximitySensor
        if (prox != null) {
            sensorManager.registerListener(this, prox, SensorManager.SENSOR_DELAY_FASTEST)
        } else {
            lightSensor?.let {
                sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            }
        }
    }

    fun stop() {
        mainHandler.removeCallbacks(holdRunnable)
        sensorManager.unregisterListener(this)
        detector.reset()
        wasNearUi = false
        onWaveNext = null
        onHoldRepeat = null
        onNearStateChanged = null
    }

    override fun onSensorChanged(event: SensorEvent) {
        val now = SystemClock.elapsedRealtime()
        val action = when (event.sensor.type) {
            Sensor.TYPE_PROXIMITY -> detector.onProximitySample(
                distance = event.values[0],
                maxRange = event.sensor.maximumRange,
                nowMs = now
            )
            Sensor.TYPE_LIGHT -> detector.onLightSample(
                lux = event.values[0],
                nowMs = now
            )
            else -> return
        }

        val nowNear = detector.isActiveNear()
        if (nowNear != wasNearUi) {
            wasNearUi = nowNear
            mainHandler.removeCallbacks(holdRunnable)
            if (nowNear) {
                mainHandler.postDelayed(holdRunnable, 1120L)
            }
            mainHandler.post {
                onNearStateChanged?.invoke(nowNear)
            }
        }

        when (action) {
            WaveAction.NEXT -> {
                mainHandler.removeCallbacks(holdRunnable)
                vibratePulse(35L)
                mainHandler.post { onWaveNext?.invoke() }
            }
            WaveAction.REPEAT -> {
                mainHandler.removeCallbacks(holdRunnable)
                vibratePulse(65L)
                mainHandler.post { onHoldRepeat?.invoke() }
            }
            WaveAction.NONE -> Unit
        }
    }

    @SuppressLint("MissingPermission")
    @Suppress("DEPRECATION")
    private fun vibratePulse(durationMs: Long) {
        runCatching {
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vm = appContext.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                vm.defaultVibrator
            } else {
                appContext.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }
            if (!vibrator.hasVibrator()) return
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(
                    VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE)
                )
            } else {
                vibrator.vibrate(durationMs)
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
