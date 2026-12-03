package com.example.finalproject_pemrogramanmobile.ui.guides.diagrams

import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import android.view.animation.LinearInterpolator
import androidx.core.content.ContextCompat
import com.example.finalproject_pemrogramanmobile.R
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId
import com.example.finalproject_pemrogramanmobile.ui.common.AppleMotion
import kotlin.math.min

class StepDiagramView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    private val palette = DiagramPalette(context)
    private var visualId: StepVisualId = StepVisualId.TIE_1_DRAPE
    private var animPhase: Float = 0f
    private var animator: ValueAnimator? = null

    fun setVisual(id: StepVisualId) {
        visualId = id
        invalidate()
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        syncAnimator()
    }

    override fun onDetachedFromWindow() {
        stopAnimator()
        super.onDetachedFromWindow()
    }

    override fun onVisibilityChanged(changedView: View, visibility: Int) {
        super.onVisibilityChanged(changedView, visibility)
        syncAnimator()
    }

    private fun syncAnimator() {
        if (!isAttachedToWindow || !isShown || AppleMotion.isReducedMotion(context)) {
            stopAnimator()
            animPhase = 0.25f
            invalidate()
            return
        }
        if (animator != null) return
        animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 2400L
            repeatCount = ValueAnimator.INFINITE
            interpolator = LinearInterpolator()
            addUpdateListener { anim ->
                animPhase = anim.animatedValue as Float
                invalidate()
            }
            start()
        }
    }

    private fun stopAnimator() {
        animator?.cancel()
        animator = null
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return
        renderDiagram(canvas, w, h, animPhase)
    }

    /** Renders a high-resolution snapshot bitmap of the active vector diagram for the lightbox viewer. */
    fun renderSnapshotBitmap(widthPx: Int = 1280, heightPx: Int = 720): Bitmap {
        val bitmap = Bitmap.createBitmap(widthPx, heightPx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        canvas.drawColor(ContextCompat.getColor(context, R.color.rely_bg_canvas))
        renderDiagram(canvas, widthPx.toFloat(), heightPx.toFloat(), 0.25f)
        val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = ContextCompat.getColor(context, R.color.rely_stroke_subtle)
        }
        canvas.drawRect(1f, 1f, widthPx - 1f, heightPx - 1f, borderPaint)
        return bitmap
    }

    private fun renderDiagram(canvas: Canvas, w: Float, h: Float, phase: Float) {
        val scale = min(w / ARTBOARD_W, h / ARTBOARD_H)
        val offsetX = (w - ARTBOARD_W * scale) * 0.5f
        val offsetY = (h - ARTBOARD_H * scale) * 0.5f

        canvas.save()
        canvas.translate(offsetX, offsetY)
        canvas.scale(scale, scale)

        palette.drawDotGrid(canvas)

        when (visualId) {
            StepVisualId.TIE_1_DRAPE,
            StepVisualId.TIE_2_CROSS,
            StepVisualId.TIE_3_FRONT_LOOP,
            StepVisualId.TIE_4_TUCK_SLIDE,
            StepVisualId.BUTTON_1_THREAD_KNOT,
            StepVisualId.BUTTON_2_ANCHOR_UNDER,
            StepVisualId.BUTTON_3_CROSS_STITCH,
            StepVisualId.BUTTON_4_WRAP_SHANK,
            StepVisualId.IRON_1_COLLAR,
            StepVisualId.IRON_2_CUFFS_SLEEVES,
            StepVisualId.IRON_3_BACK_FRONT,
            StepVisualId.IRON_4_HANG_UNPLUG,
            StepVisualId.LAUNDRY_1_SORT_PILES,
            StepVisualId.LAUNDRY_2_CARE_TAGS,
            StepVisualId.LAUNDRY_3_DRUM_CAP,
            StepVisualId.LAUNDRY_4_SHAKE_HANG -> DailyLookDiagrams.draw(canvas, visualId, palette, phase)

            StepVisualId.SHELF_1_MARK_FIRST,
            StepVisualId.SHELF_2_WALL_SCAN,
            StepVisualId.SHELF_3_SPIRIT_LEVEL,
            StepVisualId.SHELF_4_ANCHOR_TIGHTEN,
            StepVisualId.FAUCET_1_VALVE_BUCKET,
            StepVisualId.FAUCET_2_CLEAR_TRAP,
            StepVisualId.FAUCET_3_SWAP_WASHER,
            StepVisualId.FAUCET_4_DRY_CHECK,
            StepVisualId.POWER_1_LIGHT_SHOES,
            StepVisualId.POWER_2_UNPLUG_HEAVY,
            StepVisualId.POWER_3_RESET_MCB,
            StepVisualId.POWER_4_CHANGE_BULB,
            StepVisualId.KNOT_1_SQUARE,
            StepVisualId.KNOT_2_CLOVE_HITCH,
            StepVisualId.KNOT_3_BOWLINE -> HomeDiagrams.draw(canvas, visualId, palette, phase)

            StepVisualId.TIRE_1_SLOPE_PARK,
            StepVisualId.TIRE_2_LOOSEN_LUGS,
            StepVisualId.TIRE_3_JACK_PINCH,
            StepVisualId.TIRE_4_STAR_PATTERN,
            StepVisualId.TIRE_5_LOWER_TIGHTEN,
            StepVisualId.JUMP_1_POSITION_CARS,
            StepVisualId.JUMP_2_RED_POSITIVE,
            StepVisualId.JUMP_3_BLACK_GROUND,
            StepVisualId.JUMP_4_REVERSE_REMOVE,
            StepVisualId.OIL_1_DIPSTICK,
            StepVisualId.OIL_2_IDLE_SOUND,
            StepVisualId.OIL_3_TIRE_PSI,
            StepVisualId.FIRSTAID_1_PRESS_RINSE,
            StepVisualId.FIRSTAID_2_COVER_CLEAN,
            StepVisualId.FIRSTAID_3_COOL_BURN,
            StepVisualId.FIRSTAID_4_PROTECT_BLISTER -> RoadHelpDiagrams.draw(canvas, visualId, palette, phase)
        }

        canvas.restore()
    }

    companion object {
        private const val ARTBOARD_W = 320f
        private const val ARTBOARD_H = 180f
    }
}
