package com.example.finalproject_pemrogramanmobile.ui.common

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Matrix
import android.graphics.PointF
import android.graphics.RectF
import android.graphics.drawable.Drawable
import android.util.AttributeSet
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.animation.PathInterpolator
import androidx.appcompat.widget.AppCompatImageView

class ZoomableImageView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : AppCompatImageView(context, attrs, defStyleAttr) {

    var onZoomChanged: ((isZoomed: Boolean) -> Unit)? = null

    private val matrixValues = FloatArray(9)
    private val imageMatrixCurrent = Matrix()
    private val baseMatrix = Matrix()
    private var baseScale = 1f
    private var currentScale = 1f
    private var minScale = 1f
    private var maxScale = 3.5f

    private val lastTouch = PointF()
    private var activePointerId = MotionEvent.INVALID_POINTER_ID
    private var zoomAnimator: ValueAnimator? = null
    private val easeInterpolator = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    private val scaleDetector = ScaleGestureDetector(
        context,
        object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
            override fun onScaleBegin(detector: ScaleGestureDetector): Boolean {
                zoomAnimator?.cancel()
                return true
            }

            override fun onScale(detector: ScaleGestureDetector): Boolean {
                val targetScale = (currentScale * detector.scaleFactor).coerceIn(minScale, maxScale)
                val deltaFactor = targetScale / currentScale
                if (deltaFactor != 1f) {
                    imageMatrixCurrent.postScale(deltaFactor, deltaFactor, detector.focusX, detector.focusY)
                    currentScale = targetScale
                    clampTranslation()
                    imageMatrix = imageMatrixCurrent
                    notifyZoomState()
                }
                return true
            }
        }
    )

    private val gestureDetector = GestureDetector(
        context,
        object : GestureDetector.SimpleOnGestureListener() {
            override fun onDoubleTap(e: MotionEvent): Boolean {
                val target = if (currentScale > 1.15f) 1f else 2.2f
                animateZoomTo(target, e.x, e.y)
                return true
            }
        }
    )

    init {
        scaleType = ScaleType.MATRIX
    }

    override fun setImageDrawable(drawable: Drawable?) {
        super.setImageDrawable(drawable)
        post { configureBaseMatrix() }
    }

    override fun setImageResource(resId: Int) {
        super.setImageResource(resId)
        post { configureBaseMatrix() }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        configureBaseMatrix()
    }

    fun resetZoom() {
        animateZoomTo(1f, width * 0.5f, height * 0.5f)
    }

    private fun configureBaseMatrix() {
        val d = drawable ?: return
        val vw = width.toFloat()
        val vh = height.toFloat()
        val dw = d.intrinsicWidth.toFloat()
        val dh = d.intrinsicHeight.toFloat()
        if (vw <= 0f || vh <= 0f || dw <= 0f || dh <= 0f) return

        zoomAnimator?.cancel()
        val fitScale = minOf(vw / dw, vh / dh)
        baseScale = fitScale
        baseMatrix.reset()
        baseMatrix.postScale(fitScale, fitScale)
        baseMatrix.postTranslate((vw - dw * fitScale) * 0.5f, (vh - dh * fitScale) * 0.5f)

        imageMatrixCurrent.set(baseMatrix)
        currentScale = 1f
        imageMatrix = imageMatrixCurrent
        notifyZoomState()
    }

    private fun animateZoomTo(targetScale: Float, focalX: Float, focalY: Float) {
        val clampedTarget = targetScale.coerceIn(minScale, maxScale)
        if (AppleMotion.isReducedMotion(context)) {
            if (clampedTarget <= 1.01f) {
                imageMatrixCurrent.set(baseMatrix)
                currentScale = 1f
            } else {
                val factor = clampedTarget / currentScale
                imageMatrixCurrent.postScale(factor, factor, focalX, focalY)
                currentScale = clampedTarget
                clampTranslation()
            }
            imageMatrix = imageMatrixCurrent
            notifyZoomState()
            return
        }

        zoomAnimator?.cancel()
        val startScale = currentScale
        val startMatrix = Matrix(imageMatrixCurrent)
        val endMatrix = if (clampedTarget <= 1.01f) {
            Matrix(baseMatrix)
        } else {
            Matrix(startMatrix).apply {
                val factor = clampedTarget / startScale
                postScale(factor, factor, focalX, focalY)
                clampMatrixTranslation(this)
            }
        }

        val startVals = FloatArray(9)
        val endVals = FloatArray(9)
        val curVals = FloatArray(9)
        startMatrix.getValues(startVals)
        endMatrix.getValues(endVals)

        zoomAnimator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = 220L
            interpolator = easeInterpolator
            addUpdateListener { anim ->
                val f = anim.animatedValue as Float
                for (i in 0 until 9) {
                    curVals[i] = startVals[i] + (endVals[i] - startVals[i]) * f
                }
                imageMatrixCurrent.setValues(curVals)
                currentScale = startScale + (clampedTarget - startScale) * f
                imageMatrix = imageMatrixCurrent
                if (f >= 1f) {
                    notifyZoomState()
                }
            }
            start()
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        scaleDetector.onTouchEvent(event)
        gestureDetector.onTouchEvent(event)

        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                zoomAnimator?.cancel()
                activePointerId = event.getPointerId(0)
                lastTouch.set(event.x, event.y)
            }
            MotionEvent.ACTION_MOVE -> {
                if (!scaleDetector.isInProgress && currentScale > 1.01f) {
                    val idx = event.findPointerIndex(activePointerId)
                    if (idx >= 0) {
                        val x = event.getX(idx)
                        val y = event.getY(idx)
                        val dx = x - lastTouch.x
                        val dy = y - lastTouch.y
                        imageMatrixCurrent.postTranslate(dx, dy)
                        clampTranslation()
                        imageMatrix = imageMatrixCurrent
                        lastTouch.set(x, y)
                    }
                }
            }
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                activePointerId = MotionEvent.INVALID_POINTER_ID
            }
            MotionEvent.ACTION_POINTER_UP -> {
                val pointerIdx = event.actionIndex
                val pointerId = event.getPointerId(pointerIdx)
                if (pointerId == activePointerId) {
                    val newIndex = if (pointerIdx == 0) 1 else 0
                    if (newIndex < event.pointerCount) {
                        lastTouch.set(event.getX(newIndex), event.getY(newIndex))
                        activePointerId = event.getPointerId(newIndex)
                    }
                }
            }
        }
        return true
    }

    private fun clampTranslation() {
        clampMatrixTranslation(imageMatrixCurrent)
    }

    private fun clampMatrixTranslation(targetMatrix: Matrix) {
        val d = drawable ?: return
        val rect = RectF(0f, 0f, d.intrinsicWidth.toFloat(), d.intrinsicHeight.toFloat())
        targetMatrix.mapRect(rect)
        val vw = width.toFloat()
        val vh = height.toFloat()
        var dx = 0f
        var dy = 0f

        if (rect.width() <= vw) {
            dx = (vw - rect.width()) * 0.5f - rect.left
        } else if (rect.left > 0f) {
            dx = -rect.left
        } else if (rect.right < vw) {
            dx = vw - rect.right
        }

        if (rect.height() <= vh) {
            dy = (vh - rect.height()) * 0.5f - rect.top
        } else if (rect.top > 0f) {
            dy = -rect.top
        } else if (rect.bottom < vh) {
            dy = vh - rect.bottom
        }

        targetMatrix.getValues(matrixValues)
        targetMatrix.postTranslate(dx, dy)
    }

    private fun notifyZoomState() {
        onZoomChanged?.invoke(currentScale > 1.04f)
    }

    override fun onDetachedFromWindow() {
        zoomAnimator?.cancel()
        zoomAnimator = null
        super.onDetachedFromWindow()
    }
}
