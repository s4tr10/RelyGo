package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.sensors.LightStatus
import com.example.finalproject_pemrogramanmobile.sensors.RoadSlopeStatus
import com.example.finalproject_pemrogramanmobile.sensors.SensorMath
import com.example.finalproject_pemrogramanmobile.sensors.SoundStatus
import com.example.finalproject_pemrogramanmobile.sensors.SpiritLevelStatus
import com.example.finalproject_pemrogramanmobile.sensors.WallScanStatus
import org.junit.Assert.assertEquals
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
}
