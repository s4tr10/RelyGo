package com.example.finalproject_pemrogramanmobile.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Shader
import android.util.AttributeSet
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R
import kotlin.math.min

/**
 * Calm ambient breathing medallion rendered at the top of the empty AI Mentor screen.
 */
class MentorOrbView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val accentColor = ContextCompat.getColor(context, R.color.rely_brand_accent)
    private val darkStart = ContextCompat.getColor(context, R.color.rely_card_dark_start)
    private val darkEnd = ContextCompat.getColor(context, R.color.rely_card_dark_end)
    private val onDark = ContextCompat.getColor(context, R.color.rely_card_on_dark)

    private val outerRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.FILL
    }
    private val midRingPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = accentColor
        style = Paint.Style.FILL
    }
    private val corePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = onDark
        style = Paint.Style.FILL
    }
    private val starPath = Path()

    private var pulse = 0f
    private var animator: ValueAnimator? = null

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        val radius = min(w, h) * 0.28f
        val cx = w * 0.5f
        val cy = h * 0.5f
        corePaint.shader = LinearGradient(
            cx - radius,
            cy - radius,
            cx + radius,
            cy + radius,
            darkStart,
            darkEnd,
            Shader.TileMode.CLAMP
        )
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        if (AppleMotion.isReducedMotion(context)) {
            pulse = 0.5f
            return
        }
        animator?.cancel()
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2800L
            repeatCount = ValueAnimator.INFINITE
            repeatMode = ValueAnimator.REVERSE
            interpolator = AccelerateDecelerateInterpolator()
            addUpdateListener { anim ->
                pulse = anim.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    override fun onDetachedFromWindow() {
        animator?.cancel()
        animator = null
        super.onDetachedFromWindow()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * 0.5f
        val cy = height * 0.5f
        val maxR = min(width, height) * 0.48f
        if (maxR <= 0f) return

        val outerR = maxR * (0.86f + 0.14f * pulse)
        outerRingPaint.alpha = (22 - 10 * pulse).toInt().coerceIn(8, 30)
        canvas.drawCircle(cx, cy, outerR, outerRingPaint)

        val midR = maxR * (0.68f + 0.08f * pulse)
        midRingPaint.alpha = (38 - 10 * pulse).toInt().coerceIn(18, 48)
        canvas.drawCircle(cx, cy, midR, midRingPaint)

        val coreR = maxR * (0.52f + 0.03f * pulse)
        canvas.drawCircle(cx, cy, coreR, corePaint)

        // Crisp 4-point geometric spark inside the orb
        val arm = coreR * 0.48f
        val inner = coreR * 0.16f
        starPath.reset()
        starPath.moveTo(cx, cy - arm)
        starPath.quadTo(cx + inner * 0.4f, cy - inner * 0.4f, cx + arm, cy)
        starPath.quadTo(cx + inner * 0.4f, cy + inner * 0.4f, cx, cy + arm)
        starPath.quadTo(cx - inner * 0.4f, cy + inner * 0.4f, cx - arm, cy)
        starPath.quadTo(cx - inner * 0.4f, cy - inner * 0.4f, cx, cy - arm)
        starPath.close()
        canvas.drawPath(starPath, starPaint)
    }
}
