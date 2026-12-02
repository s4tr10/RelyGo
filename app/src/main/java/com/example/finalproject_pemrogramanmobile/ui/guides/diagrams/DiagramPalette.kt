package com.example.finalproject_pemrogramanmobile.ui.guides.diagrams

import android.content.Context
import android.graphics.Canvas
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

class DiagramPalette(context: Context) {

    val inkColor = ContextCompat.getColor(context, R.color.rely_text_primary)
    val secondaryColor = ContextCompat.getColor(context, R.color.rely_text_secondary)
    val surfaceColor = ContextCompat.getColor(context, R.color.rely_bg_surface)
    val mutedColor = ContextCompat.getColor(context, R.color.rely_bg_surface_muted)
    val accentColor = ContextCompat.getColor(context, R.color.rely_brand_accent)
    val accentTintColor = ContextCompat.getColor(context, R.color.rely_accent_tint)
    val safeColor = ContextCompat.getColor(context, R.color.rely_points_text)
    val safeBgColor = ContextCompat.getColor(context, R.color.rely_points_bg)
    val dangerColor = ContextCompat.getColor(context, R.color.rely_status_danger)
    val dangerBgColor = ContextCompat.getColor(context, R.color.rely_status_danger_bg)
    val cautionColor = ContextCompat.getColor(context, R.color.rely_status_caution)
    val cautionBgColor = ContextCompat.getColor(context, R.color.rely_status_caution_bg)

    val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.4f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = inkColor
    }

    val strokeThin = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = secondaryColor
    }

    val strokeThick = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.5f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = inkColor
    }

    val strokeDashed = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f
        strokeCap = Paint.Cap.ROUND
        pathEffect = DashPathEffect(floatArrayOf(5f, 4f), 0f)
        color = secondaryColor
    }

    val accentStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = accentColor
    }

    val accentThickStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 4.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = accentColor
    }

    val safeStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.6f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = safeColor
    }

    val dangerStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3.2f
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
        color = dangerColor
    }

    val surfaceFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = surfaceColor
    }

    val mutedFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = mutedColor
    }

    val inkFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = inkColor
    }

    val accentFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = accentColor
    }

    val accentTintFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = accentTintColor
    }

    val safeBgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = safeBgColor
    }

    val safeFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = safeColor
    }

    val dangerBgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = dangerBgColor
    }

    val dangerFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = dangerColor
    }

    val cautionBgFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cautionBgColor
    }

    val cautionFill = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = cautionColor
    }

    val labelInk = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = inkColor
        textSize = 10.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val labelSecondary = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = secondaryColor
        textSize = 9.5f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val labelLight = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = surfaceColor
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val labelSafe = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = safeColor
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val labelAccent = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    val labelDanger = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = dangerColor
        textSize = 10f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        textAlign = Paint.Align.CENTER
    }

    private val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
        color = secondaryColor
        alpha = 42
    }

    val rect = RectF()
    val path = Path()
    val auxPath = Path()

    fun pulse(phase: Float): Float {
        return ((sin(phase * Math.PI * 2.0) + 1.0) * 0.5).toFloat()
    }

    fun drawDotGrid(canvas: Canvas) {
        var y = 16f
        while (y <= 164f) {
            var x = 16f
            while (x <= 304f) {
                canvas.drawCircle(x, y, 1.1f, gridPaint)
                x += 20f
            }
            y += 20f
        }
    }

    fun drawArrow(
        canvas: Canvas,
        x1: Float,
        y1: Float,
        x2: Float,
        y2: Float,
        paint: Paint,
        headLen: Float = 7f
    ) {
        canvas.drawLine(x1, y1, x2, y2, paint)
        drawArrowHead(canvas, x1, y1, x2, y2, paint, headLen)
    }

    fun drawCurvedArrow(
        canvas: Canvas,
        x1: Float,
        y1: Float,
        cx: Float,
        cy: Float,
        x2: Float,
        y2: Float,
        paint: Paint,
        headLen: Float = 7f
    ) {
        path.reset()
        path.moveTo(x1, y1)
        path.quadTo(cx, cy, x2, y2)
        canvas.drawPath(path, paint)
        drawArrowHead(canvas, cx, cy, x2, y2, paint, headLen)
    }

    private fun drawArrowHead(
        canvas: Canvas,
        fromX: Float,
        fromY: Float,
        toX: Float,
        toY: Float,
        paint: Paint,
        headLen: Float
    ) {
        val angle = atan2((toY - fromY).toDouble(), (toX - fromX).toDouble())
        val spread = 0.52
        val ax = toX - headLen * cos(angle - spread).toFloat()
        val ay = toY - headLen * sin(angle - spread).toFloat()
        val bx = toX - headLen * cos(angle + spread).toFloat()
        val by = toY - headLen * sin(angle + spread).toFloat()
        canvas.drawLine(toX, toY, ax, ay, paint)
        canvas.drawLine(toX, toY, bx, by, paint)
    }

    fun drawNumberBadge(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        numText: String,
        bgPaint: Paint = inkFill,
        textPaint: Paint = labelLight,
        radius: Float = 10f
    ) {
        canvas.drawCircle(cx, cy, radius, bgPaint)
        val baseline = cy - (textPaint.descent() + textPaint.ascent()) * 0.5f
        canvas.drawText(numText, cx, baseline, textPaint)
    }

    fun drawPillTag(
        canvas: Canvas,
        cx: Float,
        cy: Float,
        text: String,
        bgPaint: Paint = surfaceFill,
        textPaint: Paint = labelInk,
        strokePaint: Paint? = strokeThin
    ) {
        val w = textPaint.measureText(text) + 16f
        val h = 20f
        rect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        canvas.drawRoundRect(rect, 10f, 10f, bgPaint)
        if (strokePaint != null) {
            canvas.drawRoundRect(rect, 10f, 10f, strokePaint)
        }
        val baseline = cy - (textPaint.descent() + textPaint.ascent()) * 0.5f
        canvas.drawText(text, cx, baseline, textPaint)
    }

    fun drawCheckCircle(canvas: Canvas, cx: Float, cy: Float, radius: Float = 11f) {
        canvas.drawCircle(cx, cy, radius, safeBgFill)
        path.reset()
        path.moveTo(cx - radius * 0.45f, cy + radius * 0.05f)
        path.lineTo(cx - radius * 0.1f, cy + radius * 0.38f)
        path.lineTo(cx + radius * 0.48f, cy - radius * 0.32f)
        canvas.drawPath(path, safeStroke)
    }

    fun drawCrossCircle(canvas: Canvas, cx: Float, cy: Float, radius: Float = 10f) {
        canvas.drawCircle(cx, cy, radius, dangerBgFill)
        val d = radius * 0.38f
        canvas.drawLine(cx - d, cy - d, cx + d, cy + d, dangerStroke)
        canvas.drawLine(cx - d, cy + d, cx + d, cy - d, dangerStroke)
    }

    fun drawPhone(canvas: Canvas, cx: Float, cy: Float, w: Float, h: Float) {
        rect.set(cx - w * 0.5f, cy - h * 0.5f, cx + w * 0.5f, cy + h * 0.5f)
        canvas.drawRoundRect(rect, 8f, 8f, surfaceFill)
        canvas.drawRoundRect(rect, 8f, 8f, stroke)
        canvas.drawLine(cx - w * 0.18f, cy - h * 0.5f + 5f, cx + w * 0.18f, cy - h * 0.5f + 5f, strokeThin)
    }
}
