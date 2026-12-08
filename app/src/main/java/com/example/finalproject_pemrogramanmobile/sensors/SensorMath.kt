package com.example.finalproject_pemrogramanmobile.sensors

import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.log10
import kotlin.math.sin
import kotlin.math.sqrt

enum class RoadSlopeStatus {
    SAFE,
    CAUTION,
    UNSAFE
}

enum class SpiritLevelStatus {
    LEVEL,
    NEAR,
    TILTED
}

enum class WallScanStatus {
    CLEAR,
    MILD,
    ANOMALY
}

enum class LightStatus {
    DARK,
    DIM,
    BRIGHT
}

enum class SoundStatus {
    QUIET,
    NORMAL,
    LOUD_OR_HUM
}

object SensorMath {

    fun computeTiltDegrees(ax: Float, ay: Float, az: Float): Pair<Float, Float> {
        val norm = sqrt((ax * ax + ay * ay + az * az).toDouble())
        if (norm < 0.01) return Pair(0f, 0f)
        val pitchRad = atan2(-ay.toDouble(), sqrt((ax * ax + az * az).toDouble()))
        val rollRad = atan2(-ax.toDouble(), az.toDouble())
        return Pair(Math.toDegrees(pitchRad).toFloat(), Math.toDegrees(rollRad).toFloat())
    }

    fun computeTotalSlopeDegrees(pitchDeg: Float, rollDeg: Float): Float {
        return hypot(pitchDeg.toDouble(), rollDeg.toDouble()).toFloat()
    }

    fun evaluateRoadSlope(totalSlopeDeg: Float): RoadSlopeStatus {
        return when {
            totalSlopeDeg <= 3.5f -> RoadSlopeStatus.SAFE
            totalSlopeDeg <= 5.0f -> RoadSlopeStatus.CAUTION
            else -> RoadSlopeStatus.UNSAFE
        }
    }

    fun evaluateSpiritLevel(pitchDeg: Float, rollDeg: Float): SpiritLevelStatus {
        val maxAbs = maxOf(kotlin.math.abs(pitchDeg), kotlin.math.abs(rollDeg))
        return when {
            maxAbs <= 0.8f -> SpiritLevelStatus.LEVEL
            maxAbs <= 2.5f -> SpiritLevelStatus.NEAR
            else -> SpiritLevelStatus.TILTED
        }
    }

    fun computeMagneticMagnitude(mx: Float, my: Float, mz: Float): Float {
        return sqrt((mx * mx + my * my + mz * mz).toDouble()).toFloat()
    }

    fun evaluateWallAnomaly(deltaMicroTesla: Float): WallScanStatus {
        return when {
            deltaMicroTesla >= 35f -> WallScanStatus.ANOMALY
            deltaMicroTesla >= 15f -> WallScanStatus.MILD
            else -> WallScanStatus.CLEAR
        }
    }

    fun evaluateLightLux(lux: Float): LightStatus {
        return when {
            lux < 30f -> LightStatus.DARK
            lux < 150f -> LightStatus.DIM
            else -> LightStatus.BRIGHT
        }
    }

    fun normalizeLuxProgress(lux: Float): Int {
        if (lux <= 0f) return 0
        val norm = log10(lux.toDouble() + 1.0) / 3.5
        return (norm * 100.0).toInt().coerceIn(0, 100)
    }

    fun computeRmsDb(samples: ShortArray): Float {
        if (samples.isEmpty()) return 0f
        var sumSq = 0.0
        for (s in samples) {
            val v = s.toDouble()
            sumSq += v * v
        }
        val rms = sqrt(sumSq / samples.size)
        if (rms < 1.0) return 20f
        val dbfs = 20.0 * log10(rms / 32768.0)
        return (dbfs + 96.0).coerceIn(20.0, 110.0).toFloat()
    }

    fun computeDominantFrequencyHz(samples: ShortArray, sampleRate: Int): Float {
        if (samples.size < 64 || sampleRate <= 0) return 0f
        var n = 1
        while (n * 2 <= samples.size && n < 2048) {
            n *= 2
        }
        if (n < 64) return 0f

        val real = DoubleArray(n)
        val imag = DoubleArray(n)
        for (i in 0 until n) {
            val hann = 0.5 * (1.0 - cos(2.0 * PI * i / (n - 1)))
            real[i] = samples[i].toDouble() * hann
        }

        fftRadix2(real, imag)

        var maxMag = 0.0
        var maxIdx = 1
        val half = n / 2
        for (i in 1 until half) {
            val mag = hypot(real[i], imag[i])
            if (mag > maxMag) {
                maxMag = mag
                maxIdx = i
            }
        }
        return (maxIdx.toDouble() * sampleRate / n).toFloat()
    }

    fun evaluateSoundProfile(db: Float, peakHz: Float): SoundStatus {
        val isMainsHum = db >= 52f && peakHz in 45f..65f
        return when {
            db >= 75f || isMainsHum -> SoundStatus.LOUD_OR_HUM
            db >= 48f -> SoundStatus.NORMAL
            else -> SoundStatus.QUIET
        }
    }

    fun haversineDistanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val earthRadius = 6371000.0
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a = sin(dLat / 2) * sin(dLat / 2) +
            cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) *
            sin(dLon / 2) * sin(dLon / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return earthRadius * c
    }

    private fun fftRadix2(real: DoubleArray, imag: DoubleArray) {
        val n = real.size
        var j = 0
        for (i in 1 until n) {
            var bit = n shr 1
            while (j and bit != 0) {
                j = j xor bit
                bit = bit shr 1
            }
            j = j xor bit
            if (i < j) {
                val tr = real[i]
                val ti = imag[i]
                real[i] = real[j]
                imag[i] = imag[j]
                real[j] = tr
                imag[j] = ti
            }
        }

        var len = 2
        while (len <= n) {
            val ang = -2.0 * PI / len
            val wLenReal = cos(ang)
            val wLenImag = sin(ang)
            var i = 0
            while (i < n) {
                var wReal = 1.0
                var wImag = 0.0
                for (k in 0 until len / 2) {
                    val uR = real[i + k]
                    val uI = imag[i + k]
                    val vR = real[i + k + len / 2] * wReal - imag[i + k + len / 2] * wImag
                    val vI = real[i + k + len / 2] * wImag + imag[i + k + len / 2] * wReal
                    real[i + k] = uR + vR
                    imag[i + k] = uI + vI
                    real[i + k + len / 2] = uR - vR
                    imag[i + k + len / 2] = uI - vI
                    val nextWReal = wReal * wLenReal - wImag * wLenImag
                    wImag = wReal * wLenImag + wImag * wLenReal
                    wReal = nextWReal
                }
                i += len
            }
            len = len shl 1
        }
    }
}
