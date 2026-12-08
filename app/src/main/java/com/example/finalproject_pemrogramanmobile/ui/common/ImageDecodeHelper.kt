package com.example.finalproject_pemrogramanmobile.ui.common

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.util.Base64
import java.io.ByteArrayOutputStream

/** Safe, EXIF-aware bitmap downsampling and JPEG encoding that avoids OOM crashes. */
object ImageDecodeHelper {

    fun decodeSampledBitmap(path: String, maxDimensionPx: Int): Bitmap? {
        if (path.isBlank() || maxDimensionPx <= 0) return null
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(path, bounds)
            val rawW = bounds.outWidth
            val rawH = bounds.outHeight
            if (rawW <= 0 || rawH <= 0) return null

            var sampleSize = 1
            while (maxOf(rawW / sampleSize, rawH / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }

            val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = BitmapFactory.decodeFile(path, opts) ?: return null
            val rotated = applyExifOrientation(path, decoded)
            scaleDownIfNeeded(rotated, maxDimensionPx)
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        }
    }

    fun encodeJpegBase64(path: String, maxSide: Int = 1024, quality: Int = 78): String? {
        val bitmap = decodeSampledBitmap(path, maxSide) ?: return null
        return try {
            val out = ByteArrayOutputStream()
            val ok = bitmap.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (!ok) return null
            Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
        } catch (_: OutOfMemoryError) {
            null
        } catch (_: Exception) {
            null
        } finally {
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }
        }
    }

    private fun applyExifOrientation(path: String, source: Bitmap): Bitmap {
        val orientation = try {
            ExifInterface(path).getAttributeInt(
                ExifInterface.TAG_ORIENTATION,
                ExifInterface.ORIENTATION_NORMAL
            )
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_NORMAL
        }
        val matrix = Matrix()
        when (orientation) {
            ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
            ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
            ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
            ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
            ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
            ExifInterface.ORIENTATION_TRANSPOSE -> {
                matrix.postRotate(90f)
                matrix.postScale(-1f, 1f)
            }
            ExifInterface.ORIENTATION_TRANSVERSE -> {
                matrix.postRotate(270f)
                matrix.postScale(-1f, 1f)
            }
            else -> return source
        }
        return try {
            val transformed = Bitmap.createBitmap(
                source, 0, 0, source.width, source.height, matrix, true
            )
            if (transformed !== source) {
                source.recycle()
            }
            transformed
        } catch (_: OutOfMemoryError) {
            source
        }
    }

    private fun scaleDownIfNeeded(source: Bitmap, maxDimensionPx: Int): Bitmap {
        val maxCur = maxOf(source.width, source.height)
        if (maxCur <= maxDimensionPx) return source
        val ratio = maxDimensionPx.toFloat() / maxCur.toFloat()
        val w = (source.width * ratio).toInt().coerceAtLeast(1)
        val h = (source.height * ratio).toInt().coerceAtLeast(1)
        return try {
            val scaled = Bitmap.createScaledBitmap(source, w, h, true)
            if (scaled !== source) {
                source.recycle()
            }
            scaled
        } catch (_: OutOfMemoryError) {
            source
        }
    }
}
