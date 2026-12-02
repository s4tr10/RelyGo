package com.example.finalproject_pemrogramanmobile.ui.common

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.DecelerateInterpolator
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

/**
 * Celebratory geometric confetti & halo burst rendered behind the badge on guide completion.
 */
class CelebrationBurstView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private data class Particle(
        val angleRad: Float,
        val distanceFactor: Float,
        val radiusDp: Float,
        val isPill: Boolean,
        val color: Int
    )

    private val palette = intArrayOf(
        0xFFA64D14.toInt(),
        0xFF18603A.toInt(),
        0xFFC9902E.toInt(),
        0xFF2F363E.toInt(),
        0xFF285478.toInt()
    )

    private val particles = List(22) { idx ->
        val angle = ((idx * 360f / 22f) + ((idx % 3) - 1) * 6f) * (PI.toFloat() / 180f)
        val dist = 0.56f + ((idx * 17) % 10) * 0.042f
        val size = 3.0f + (idx % 3) * 1.4f
        Particle(
            angleRad = angle,
            distanceFactor = dist,
            radiusDp = size,
            isPill = idx % 2 == 0,
            color = palette[idx % palette.size]
        )
    }

    private val ringPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * resources.displayMetrics.density
        color = 0xFF18603A.toInt()
    }
    private val particlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var progress = 0f
    private var animator: ValueAnimator? = null

    fun playBurst() {
        if (AppleMotion.isReducedMotion(context)) {
            progress = 1f
            invalidate()
            return
        }
        animator?.cancel()
        progress = 0f
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 1500L
            interpolator = DecelerateInterpolator(2.2f)
            addUpdateListener { anim ->
                progress = anim.animatedValue as Float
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
        val maxR = min(width, height) * 0.46f
        if (maxR <= 0f) return

        val density = resources.displayMetrics.density
        val fadeOut = when {
            progress < 0.72f -> 1f
            else -> ((1f - progress) / 0.28f).coerceIn(0f, 1f)
        }

        if (progress < 0.99f) {
            val ringRadius = maxR * (0.36f + 0.62f * progress)
            ringPaint.alpha = (95 * (1f - progress)).toInt().coerceIn(0, 100)
            canvas.drawCircle(cx, cy, ringRadius, ringPaint)

            val ringRadius2 = maxR * (0.28f + 0.44f * progress)
            ringPaint.alpha = (55 * (1f - progress)).toInt().coerceIn(0, 80)
            canvas.drawCircle(cx, cy, ringRadius2, ringPaint)
        }

        val alphaInt = (230 * fadeOut).toInt().coerceIn(0, 235)
        if (alphaInt <= 0) return

        for (p in particles) {
            val travel = maxR * (0.32f + (p.distanceFactor - 0.32f) * progress)
            val px = cx + cos(p.angleRad) * travel
            val py = cy + sin(p.angleRad) * travel
            val rPx = p.radiusDp * density
            particlePaint.color = p.color
            particlePaint.alpha = alphaInt
            if (p.isPill) {
                canvas.save()
                canvas.translate(px, py)
                canvas.rotate(p.angleRad * (180f / PI.toFloat()) + 40f * progress)
                canvas.drawRoundRect(-rPx * 1.4f, -rPx * 0.65f, rPx * 1.4f, rPx * 0.65f, rPx, rPx, particlePaint)
                canvas.restore()
            } else {
                canvas.drawCircle(px, py, rPx, particlePaint)
            }
        }
    }
}
