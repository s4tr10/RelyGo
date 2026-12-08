package com.example.finalproject_pemrogramanmobile.ui.tools

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

class LevelGaugeView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null
) : View(context, attrs) {

    private var pitchDeg = 0f
    private var rollDeg = 0f
    private var safeThresholdDeg = 0.8f
    private var cautionThresholdDeg = 2.5f
    private var maxScaleDeg = 6f
    private var isLockedLevel = true
    private var statusColor = ContextCompat.getColor(context, R.color.rely_status_safe)
    private val safeColor = ContextCompat.getColor(context, R.color.rely_status_safe)
    private val hairlineColor = ContextCompat.getColor(context, R.color.rely_stroke_subtle)
    private val tickColor = ContextCompat.getColor(context, R.color.rely_stroke_input)

    private val density = resources.displayMetrics.density

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density * 2f
        color = hairlineColor
    }

    private val dialFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = ContextCompat.getColor(context, R.color.rely_bg_canvas)
    }

    private val crossPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density * 1.25f
        color = hairlineColor
    }

    private val midRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density * 1f
        color = hairlineColor
    }

    private val tickPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeCap = Paint.Cap.ROUND
        color = tickColor
    }

    private val bullseyeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bullseyeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = density * 1.6f
    }

    private val bubbleHaloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private val bubblePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = statusColor
    }

    private val specularPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = Color.argb(115, 255, 255, 255)
    }

    fun updateAngles(
        pitch: Float,
        roll: Float,
        indicatorColorRes: Int,
        safeThresholdDeg: Float = 0.8f,
        cautionThresholdDeg: Float = 2.5f,
        maxScaleDeg: Float = 6f,
        locked: Boolean = hypot(pitch.toDouble(), roll.toDouble()) <= safeThresholdDeg
    ) {
        pitchDeg = pitch
        rollDeg = roll
        this.safeThresholdDeg = safeThresholdDeg.coerceAtLeast(0.1f)
        this.cautionThresholdDeg = cautionThresholdDeg.coerceAtLeast(this.safeThresholdDeg + 0.1f)
        this.maxScaleDeg = maxScaleDeg.coerceAtLeast(this.cautionThresholdDeg + 0.5f)
        isLockedLevel = locked
        statusColor = ContextCompat.getColor(context, indicatorColorRes)
        bubblePaint.color = statusColor
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width / 2f
        val cy = height / 2f
        val outerRadius = (minOf(width, height) / 2f) - ringPaint.strokeWidth * 2f
        if (outerRadius <= 0f) return

        val travel = outerRadius * 0.72f
        val bubbleRadius = outerRadius * 0.14f
        val targetRadius = ((safeThresholdDeg / maxScaleDeg) * travel + bubbleRadius)
            .coerceIn(outerRadius * 0.22f, outerRadius * 0.45f)
        val midRingRadius = ((cautionThresholdDeg / maxScaleDeg) * travel + bubbleRadius)
            .coerceIn(targetRadius + density * 6f, outerRadius * 0.78f)

        canvas.drawCircle(cx, cy, outerRadius, dialFillPaint)
        canvas.drawCircle(cx, cy, outerRadius, ringPaint)
        canvas.drawCircle(cx, cy, midRingRadius, midRingPaint)

        for (i in 0 until 12) {
            val isCardinal = i % 3 == 0
            val rad = Math.toRadians(i * 30.0)
            val tickLen = outerRadius * if (isCardinal) 0.11f else 0.06f
            tickPaint.strokeWidth = density * if (isCardinal) 1.75f else 1.1f
            tickPaint.color = if (isCardinal) tickColor else hairlineColor
            val sx = cx + (outerRadius - tickLen) * cos(rad).toFloat()
            val sy = cy + (outerRadius - tickLen) * sin(rad).toFloat()
            val ex = cx + outerRadius * cos(rad).toFloat()
            val ey = cy + outerRadius * sin(rad).toFloat()
            canvas.drawLine(sx, sy, ex, ey, tickPaint)
        }

        val innerStop = outerRadius * 0.86f
        canvas.drawLine(cx - innerStop, cy, cx + innerStop, cy, crossPaint)
        canvas.drawLine(cx, cy - innerStop, cx, cy + innerStop, crossPaint)

        if (isLockedLevel) {
            bullseyeFillPaint.color = Color.argb(
                60,
                Color.red(safeColor),
                Color.green(safeColor),
                Color.blue(safeColor)
            )
            bullseyeStrokePaint.color = safeColor
            canvas.drawCircle(cx, cy, targetRadius, bullseyeFillPaint)
            canvas.drawCircle(cx, cy, targetRadius, bullseyeStrokePaint)
        } else {
            bullseyeStrokePaint.color = tickColor
            canvas.drawCircle(cx, cy, targetRadius, bullseyeStrokePaint)
        }

        val normX = (-rollDeg / maxScaleDeg).coerceIn(-1f, 1f)
        val normY = (pitchDeg / maxScaleDeg).coerceIn(-1f, 1f)
        var bx = normX * travel
        var by = normY * travel
        val dist = hypot(bx.toDouble(), by.toDouble()).toFloat()
        if (dist > travel && dist > 0f) {
            bx = bx / dist * travel
            by = by / dist * travel
        }

        val px = cx + bx
        val py = cy + by
        bubbleHaloPaint.color = Color.argb(
            46,
            Color.red(statusColor),
            Color.green(statusColor),
            Color.blue(statusColor)
        )
        canvas.drawCircle(px, py, bubbleRadius * 1.42f, bubbleHaloPaint)
        canvas.drawCircle(px, py, bubbleRadius, bubblePaint)
        canvas.drawCircle(
            px - bubbleRadius * 0.28f,
            py - bubbleRadius * 0.28f,
            bubbleRadius * 0.30f,
            specularPaint
        )
    }
}
