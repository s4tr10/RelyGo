package com.example.finalproject_pemrogramanmobile.ui.tools

import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R
import kotlin.math.hypot

class LevelGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var pitchDeg = 0f
    private var rollDeg = 0f
    private var statusColor = ContextCompat.getColor(context, R.color.rely_status_safe)

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 2.5f
        color = ContextCompat.getColor(context, R.color.rely_stroke_subtle)
    }

    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.rely_bg_surface)
    }

    private val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = resources.displayMetrics.density * 1.5f
        color = ContextCompat.getColor(context, R.color.rely_stroke_input)
    }

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = statusColor
    }

    fun updateAngles(pitch: Float, roll: Float, indicatorColorRes: Int) {
        pitchDeg = pitch
        rollDeg = roll
        statusColor = ContextCompat.getColor(context, indicatorColorRes)
        bubblePaint.color = statusColor
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val outerRadius = (minOf(width, height) / 2f) - ringPaint.strokeWidth * 2f

        canvas.drawCircle(cx, cy, outerRadius, fillPaint)
        canvas.drawCircle(cx, cy, outerRadius, ringPaint)
        canvas.drawCircle(cx, cy, outerRadius * 0.28f, crossPaint)

        canvas.drawLine(cx - outerRadius, cy, cx + outerRadius, cy, crossPaint)
        canvas.drawLine(cx, cy - outerRadius, cx, cy + outerRadius, crossPaint)

        val maxDeg = 12f
        val normX = (rollDeg / maxDeg).coerceIn(-1f, 1f)
        val normY = (-pitchDeg / maxDeg).coerceIn(-1f, 1f)
        val travel = outerRadius * 0.72f
        var bx = normX * travel
        var by = normY * travel
        val dist = hypot(bx.toDouble(), by.toDouble()).toFloat()
        if (dist > travel && dist > 0f) {
            bx = bx / dist * travel
            by = by / dist * travel
        }

        val bubbleRadius = outerRadius * 0.16f
        canvas.drawCircle(cx + bx, cy + by, bubbleRadius, bubblePaint)
    }
}
