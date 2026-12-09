package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.sensors.LightStatus
import com.example.finalproject_pemrogramanmobile.sensors.RoadSlopeStatus
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import com.example.finalproject_pemrogramanmobile.sensors.SoundStatus
import com.example.finalproject_pemrogramanmobile.sensors.SpiritLevelStatus
import com.example.finalproject_pemrogramanmobile.sensors.WallScanStatus
import com.example.finalproject_pemrogramanmobile.sensors.WallScannerFilter
import com.example.finalproject_pemrogramanmobile.sensors.WaveAction
import com.example.finalproject_pemrogramanmobile.sensors.WaveGestureDetector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.PI
import kotlin.math.sin

class SensorMathTest {

    @Test
    fun flatDeviceGivesNearZeroTilt() {
        val (pitch, roll) = SensorMath.computeTiltDegrees(0f, 0f, 9.81f)
        assertTrue(kotlin.math.abs(pitch) < 0.1f)
        assertTrue(kotlin.math.abs(roll) < 0.1f)
        assertEquals(RoadSlopeStatus.SAFE, SensorMath.evaluateRoadSlope(0.5f))
        assertEquals(SpiritLevelStatus.LEVEL, SensorMath.evaluateSpiritLevel(pitch, roll))
    }

    @Test
    fun roadSlopeThresholdsMatchSafetyBands() {
        assertEquals(RoadSlopeStatus.SAFE, SensorMath.evaluateRoadSlope(3.4f))
        assertEquals(RoadSlopeStatus.CAUTION, SensorMath.evaluateRoadSlope(4.2f))
        assertEquals(RoadSlopeStatus.UNSAFE, SensorMath.evaluateRoadSlope(6.1f))
    }

    @Test
    fun spiritLevelThresholdsMatchBands() {
        assertEquals(SpiritLevelStatus.LEVEL, SensorMath.evaluateSpiritLevel(0.4f, -0.5f))
        assertEquals(SpiritLevelStatus.NEAR, SensorMath.evaluateSpiritLevel(1.5f, 0.2f))
        assertEquals(SpiritLevelStatus.TILTED, SensorMath.evaluateSpiritLevel(0.2f, 4.0f))
    }

    @Test
    fun wallAnomalyThresholdsMatchBands() {
        assertEquals(50f, SensorMath.computeMagneticMagnitude(30f, 40f, 0f), 0.01f)
        assertEquals(WallScanStatus.CLEAR, SensorMath.evaluateWallAnomaly(5f))
        assertEquals(WallScanStatus.MILD, SensorMath.evaluateWallAnomaly(20f))
        assertEquals(WallScanStatus.ANOMALY, SensorMath.evaluateWallAnomaly(42f))
    }

    @Test
    fun lightThresholdsClassifyDarkDimBright() {
        assertEquals(LightStatus.DARK, SensorMath.evaluateLightLux(12f))
        assertEquals(LightStatus.DIM, SensorMath.evaluateLightLux(75f))
        assertEquals(LightStatus.BRIGHT, SensorMath.evaluateLightLux(320f))
    }

    @Test
    fun fftDetectsSynthetic250HzToneAnd50HzHum() {
        val sampleRate = 16000
        val tone250 = ShortArray(1024) { i ->
            (10000.0 * sin(2.0 * PI * 250.0 * i / sampleRate)).toInt().toShort()
        }
        val detected250 = SensorMath.computeDominantFrequencyHz(tone250, sampleRate)
        assertTrue("Expected ~250 Hz but got $detected250", detected250 in 225f..275f)

        val hum50 = ShortArray(1024) { i ->
            (6000.0 * sin(2.0 * PI * 50.0 * i / sampleRate)).toInt().toShort()
        }
        val detected50 = SensorMath.computeDominantFrequencyHz(hum50, sampleRate)
        val db = SensorMath.computeRmsDb(hum50)
        assertTrue("Expected ~50 Hz but got $detected50", detected50 in 35f..65f)
        assertTrue(db > 60f)
        assertEquals(SoundStatus.LOUD_OR_HUM, SensorMath.evaluateSoundProfile(db, detected50))
    }

    @Test
    fun haversineDistanceIsAccurateForKnownPair() {
        val dist = SensorMath.haversineDistanceMeters(-6.2000, 106.8166, -6.2088, 106.8166)
        assertTrue("Expected ~978m but got $dist", dist in 940.0..1020.0)
    }

    @Test
    fun waveDetectorTriggersNextOnQuickProximityWaveAndRepeatOnHold() {
        val detector = WaveGestureDetector()

        // Quick 200ms wave
        assertEquals(WaveAction.NONE, detector.onProximitySample(0f, 5f, 1000L))
        assertTrue(detector.isActiveNear())
        assertEquals(WaveAction.NEXT, detector.onProximitySample(5f, 5f, 1200L))
        assertFalse(detector.isActiveNear())

        // Cooldown suppresses immediate bounce within 650ms
        assertEquals(WaveAction.NONE, detector.onProximitySample(0f, 5f, 1300L))
        assertEquals(WaveAction.NONE, detector.onProximitySample(5f, 5f, 1400L))

        // Hold >= 1100ms triggers REPEAT via checkHoldElapsed without duplicating on release
        assertEquals(WaveAction.NONE, detector.onProximitySample(0f, 5f, 2200L))
        assertEquals(WaveAction.REPEAT, detector.checkHoldElapsed(3350L))
        assertEquals(WaveAction.NONE, detector.onProximitySample(5f, 5f, 3500L))
    }

    @Test
    fun waveDetectorSupportsLightShadowAndDeduplicatesDualSensors() {
        val detector = WaveGestureDetector()

        // Establish 200 lux room baseline
        assertEquals(WaveAction.NONE, detector.onLightSample(200f, 1000L))
        assertEquals(WaveAction.NONE, detector.onLightSample(195f, 1100L))

        // Hand shadow drops light below 52% and both proximity + light fire together
        assertEquals(WaveAction.NONE, detector.onLightSample(40f, 1200L))
        assertEquals(WaveAction.NONE, detector.onProximitySample(0f, 5f, 1220L))
        assertTrue(detector.isActiveNear())

        // Proximity clears first -> still near because light shadow holds until light recovers
        assertEquals(WaveAction.NONE, detector.onProximitySample(5f, 5f, 1350L))
        assertTrue(detector.isActiveNear())
        assertEquals(WaveAction.NEXT, detector.onLightSample(190f, 1450L))
        assertFalse(detector.isActiveNear())
    }

    @Test
    fun normalizesLuxProgressSmoothlyAcrossDarkIndoorAndBrightLevels() {
        assertEquals(0, SensorMath.normalizeLuxProgress(-10f))
        assertEquals(0, SensorMath.normalizeLuxProgress(0f))
        assertTrue(SensorMath.normalizeLuxProgress(30f) in 35..50)
        assertTrue(SensorMath.normalizeLuxProgress(150f) in 55..70)
        assertEquals(100, SensorMath.normalizeLuxProgress(5000f))
    }

    @Test
    fun tiltDegreesMatchesAndroidAxesAndSigns() {
        val (topUpPitch, topUpRoll) = SensorMath.computeTiltDegrees(0f, 9.81f, 0f)
        assertEquals(-90f, topUpPitch, 0.5f)
        assertEquals(0f, topUpRoll, 0.5f)

        val (rightUpPitch, rightUpRoll) = SensorMath.computeTiltDegrees(9.81f, 0f, 0f)
        assertEquals(0f, rightUpPitch, 0.5f)
        assertEquals(-90f, rightUpRoll, 0.5f)
    }

    @Test
    fun wallScannerFilterAveragesBaselineSmoothsAndTracksPeak() {
        val filter = WallScannerFilter(alpha = 0.5f, baselineSampleCount = 5)
        repeat(4) {
            val calibrating = filter.onSample(48f)
            assertTrue(calibrating.isCalibrating)
            assertEquals(0f, calibrating.deltaUt, 0.01f)
            assertEquals(WallScanStatus.CLEAR, calibrating.status)
        }
        val calibrated = filter.onSample(48f)
        assertFalse(calibrated.isCalibrating)
        assertEquals(48f, calibrated.totalUt, 0.01f)

        var peakSeen = 0f
        repeat(5) {
            val spike = filter.onSample(98f)
            peakSeen = spike.peakDeltaUt
            if (spike.deltaUt >= 35f) {
                assertEquals(WallScanStatus.ANOMALY, spike.status)
            }
        }
        assertTrue(peakSeen >= 35f)

        val settle = filter.onSample(48f)
        assertTrue(settle.peakDeltaUt >= peakSeen - 0.01f)

        filter.requestCalibration()
        val recalibrating = filter.onSample(50f)
        assertTrue(recalibrating.isCalibrating)
        assertEquals(0f, recalibrating.peakDeltaUt, 0.01f)
    }

    @Test
    fun waveDetectorSuppressesLightTimeoutAndShortGlitches() {
        val proxOnly = WaveGestureDetector(lightShadowEnabled = false)
        assertEquals(WaveAction.NONE, proxOnly.onLightSample(200f, 100L))
        assertEquals(WaveAction.NONE, proxOnly.onLightSample(20f, 300L))
        assertEquals(WaveAction.NONE, proxOnly.onLightSample(200f, 500L))
        assertFalse(proxOnly.isActiveNear())

        // Sub-45ms glitch must be ignored
        assertEquals(WaveAction.NONE, proxOnly.onProximitySample(0f, 5f, 1000L))
        assertEquals(WaveAction.NONE, proxOnly.onProximitySample(5f, 5f, 1020L))

        // Long >6s light darkening resets silently without firing a spurious NEXT/REPEAT
        val lightDetector = WaveGestureDetector(lightShadowEnabled = true)
        assertEquals(WaveAction.NONE, lightDetector.onLightSample(200f, 1000L))
        assertEquals(WaveAction.NONE, lightDetector.onLightSample(20f, 1200L))
        assertTrue(lightDetector.isActiveNear())
        assertEquals(WaveAction.NONE, lightDetector.onLightSample(20f, 8000L))
        assertFalse(lightDetector.isActiveNear())
    }

    @Test
    fun waveDetectorCatchesDimRoomLightWaveWhileSuppressingSlowDimming() {
        val detector = WaveGestureDetector(lightShadowEnabled = true)
        assertEquals(WaveAction.NONE, detector.onLightSample(25f, 1000L))
        assertEquals(WaveAction.NONE, detector.onLightSample(11f, 1100L))
        assertTrue(detector.isActiveNear())
        assertEquals(WaveAction.NEXT, detector.onLightSample(24f, 1300L))
        assertFalse(detector.isActiveNear())

        detector.reset()
        assertEquals(WaveAction.NONE, detector.onLightSample(100f, 2000L))
        assertEquals(WaveAction.NONE, detector.onLightSample(70f, 2150L))
        assertFalse(detector.isActiveNear())
        assertEquals(WaveAction.NONE, detector.onLightSample(100f, 2350L))
    }

    @Test
    fun waveDetectorCatchesVeryDimRoomLightWave() {
        val detector = WaveGestureDetector(lightShadowEnabled = true, shakeEnabled = false)
        assertEquals(WaveAction.NONE, detector.onLightSample(4f, 1000L))
        assertEquals(WaveAction.NONE, detector.onLightSample(1f, 1120L))
        assertTrue(detector.isActiveNear())
        assertEquals(WaveAction.NEXT, detector.onLightSample(3.8f, 1300L))
        assertFalse(detector.isActiveNear())

        // Sub-1.5 lux noise stays ignored
        detector.reset()
        assertEquals(WaveAction.NONE, detector.onLightSample(0.8f, 2000L))
        assertEquals(WaveAction.NONE, detector.onLightSample(0f, 2100L))
        assertFalse(detector.isActiveNear())
        assertEquals(WaveAction.NONE, detector.onLightSample(0.8f, 2300L))
    }

    @Test
    fun waveDetectorTriggersOnGentleDoubleShakeAndIgnoresSingleBump() {
        val detector = WaveGestureDetector(lightShadowEnabled = false, shakeEnabled = true)
        // Startup sample initializes gravity baseline silently
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(0f, 9.81f, 0f, 900L))

        // Gentle hand movement (~6.5 m/s^2) must be ignored
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(6.5f, 9.81f, 0f, 1000L))
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(-6.5f, 9.81f, 0f, 1150L))

        // Same-direction bumps must not trigger (direction reversal required)
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(16f, 9.81f, 0f, 1400L))
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(16f, 9.81f, 0f, 1550L))

        // Deliberate opposite-direction wrist shake (+X then -X within window) triggers NEXT
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(16f, 9.81f, 0f, 2200L))
        assertEquals(WaveAction.NEXT, detector.onAccelerometerSample(-16f, 9.81f, 0f, 2350L))

        // 1300ms cooldown prevents accidental double-step skipping
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(16f, 9.81f, 0f, 2600L))
        assertEquals(WaveAction.NONE, detector.onAccelerometerSample(-16f, 9.81f, 0f, 2750L))
    }
}
