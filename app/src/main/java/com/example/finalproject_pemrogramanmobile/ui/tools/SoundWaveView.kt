package com.example.finalproject_pemrogramanmobile.ui.tools

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R

class SoundWaveView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private val barCount = 24
    private val levels = FloatArray(barCount) { 0.08f }
    private var activeColor = ContextCompat.getColor(context, R.color.rely_stroke_subtle)

    private val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    fun pushLevel(db: Float, statusColorRes: Int) {
        for (i in 0 until barCount - 1) {
            levels[i] = levels[i + 1]
        }
        levels[barCount - 1] = ((db - 20f) / 85f).coerceIn(0.06f, 1f)
        activeColor = ContextCompat.getColor(context, statusColorRes)
        invalidate()
    }

    fun reset() {
        levels.fill(0.08f)
        activeColor = ContextCompat.getColor(context, R.color.rely_stroke_subtle)
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        if (width <= 0 || height <= 0) return

        val slotW = width.toFloat() / barCount
        val barW = (slotW * 0.56f).coerceAtLeast(3f)
        val radius = barW / 2f
        val maxBarH = height * 0.88f
        val minBarH = (barW * 1.4f).coerceAtMost(maxBarH)
        val midY = height / 2f

        for (i in 0 until barCount) {
            val alpha = 90 + ((165 * i) / (barCount - 1))
            barPaint.color = Color.argb(
                alpha,
                Color.red(activeColor),
                Color.green(activeColor),
                Color.blue(activeColor)
            )
            val barH = (levels[i] * maxBarH).coerceIn(minBarH, maxBarH)
            val cx = slotW * i + slotW / 2f
            val left = cx - barW / 2f
            val top = midY - barH / 2f
            val right = cx + barW / 2f
            val bottom = midY + barH / 2f
            canvas.drawRoundRect(left, top, right, bottom, radius, radius, barPaint)
        }
    }
}
