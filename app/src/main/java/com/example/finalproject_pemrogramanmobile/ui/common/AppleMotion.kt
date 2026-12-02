package com.example.finalproject_pemrogramanmobile.ui.common

import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.animation.OvershootInterpolator
import android.view.animation.PathInterpolator
import android.widget.TextView
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules

object AppleMotion {

    private val appleEase = PathInterpolator(0.22f, 1f, 0.36f, 1f)

    fun isReducedMotion(context: Context): Boolean {
        val scale = runCatching {
            Settings.Global.getFloat(
                context.contentResolver,
                Settings.Global.ANIMATOR_DURATION_SCALE,
                1f
            )
        }.getOrDefault(1f)
        return scale <= 0f
    }

    @SuppressLint("ClickableViewAccessibility")
    fun View.attachApplePress(scaleDown: Float = 0.97f, haptic: Boolean = true) {
        setOnTouchListener { v, event ->
            when (event.actionMasked) {
                MotionEvent.ACTION_DOWN -> {
                    if (haptic) {
                        v.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
                    }
                    if (!isReducedMotion(v.context)) {
                        v.animate().cancel()
                        v.animate()
                            .scaleX(scaleDown)
                            .scaleY(scaleDown)
                            .setDuration(110L)
                            .setInterpolator(appleEase)
                            .start()
                    }
                }
                MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                    if (!isReducedMotion(v.context)) {
                        v.animate().cancel()
                        v.animate()
                            .scaleX(1f)
                            .scaleY(1f)
                            .setDuration(180L)
                            .setInterpolator(appleEase)
                            .start()
                    }
                }
            }
            false
        }
    }

    fun TextView.animatePointsCount(
        targetValue: Int,
        fromValue: Int = 0,
        hidden: Boolean = false
    ) {
        if (hidden) {
            text = PointsRules.formatPointsDisplay(targetValue, hidden = true)
            return
        }
        val safeTarget = targetValue.coerceAtLeast(0)
        val safeFrom = fromValue.coerceIn(0, safeTarget)
        if (isReducedMotion(context) || safeFrom == safeTarget) {
            text = PointsRules.formatPointsDisplay(safeTarget, hidden = false)
            return
        }
        val animator = ValueAnimator.ofInt(safeFrom, safeTarget).apply {
            duration = 460L
            interpolator = appleEase
            addUpdateListener { anim ->
                val v = anim.animatedValue as Int
                text = PointsRules.formatPointsDisplay(v, hidden = false)
            }
        }
        animator.start()
    }

    fun animateStaggerEntrance(vararg views: View) {
        if (views.isEmpty()) return
        val firstCtx = views.first().context
        if (isReducedMotion(firstCtx)) {
            views.forEach { v ->
                v.alpha = 1f
                v.translationY = 0f
            }
            return
        }
        val density = firstCtx.resources.displayMetrics.density
        val shiftPx = 16f * density
        views.forEachIndexed { idx, v ->
            v.animate().cancel()
            v.alpha = 0f
            v.translationY = shiftPx
            v.animate()
                .alpha(1f)
                .translationY(0f)
                .setStartDelay(idx * 45L)
                .setDuration(260L)
                .setInterpolator(appleEase)
                .start()
        }
    }

    fun animateSmoothFadeIn(view: View) {
        if (isReducedMotion(view.context)) {
            view.alpha = 1f
            return
        }
        view.animate().cancel()
        view.alpha = 0f
        view.animate()
            .alpha(1f)
            .setDuration(170L)
            .setInterpolator(appleEase)
            .start()
    }

    fun animatePopIn(view: View) {
        if (isReducedMotion(view.context)) {
            view.alpha = 1f
            view.scaleX = 1f
            view.scaleY = 1f
            return
        }
        view.animate().cancel()
        view.alpha = 0f
        view.scaleX = 0.92f
        view.scaleY = 0.92f
        view.animate()
            .alpha(1f)
            .scaleX(1f)
            .scaleY(1f)
            .setDuration(280L)
            .setInterpolator(OvershootInterpolator(1.05f))
            .start()
    }
}
