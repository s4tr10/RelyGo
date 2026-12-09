package com.example.finalproject_pemrogramanmobile.ui.common

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.annotation.SuppressLint
import android.content.Context
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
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

    fun playBouncyLaunchSplash(
        overlay: View,
        logo: View,
        onExitStart: () -> Unit,
        onFinished: () -> Unit
    ): Animator {
        overlay.visibility = View.VISIBLE
        overlay.alpha = 1f
        overlay.isClickable = true
        overlay.isFocusable = true

        if (isReducedMotion(overlay.context)) {
            logo.scaleX = 1f
            logo.scaleY = 1f
            logo.translationY = 0f
            logo.rotation = 0f
            logo.alpha = 1f

            var cancelled = false
            return ObjectAnimator.ofFloat(overlay, View.ALPHA, 1f, 0f).apply {
                startDelay = 180L
                duration = 180L
                interpolator = appleEase
                addListener(object : AnimatorListenerAdapter() {
                    override fun onAnimationStart(animation: Animator) {
                        overlay.isClickable = false
                        overlay.isFocusable = false
                        onExitStart()
                    }

                    override fun onAnimationCancel(animation: Animator) {
                        cancelled = true
                    }

                    override fun onAnimationEnd(animation: Animator) {
                        if (!cancelled) {
                            overlay.visibility = View.GONE
                            overlay.alpha = 1f
                            onFinished()
                        }
                    }
                })
                start()
            }
        }

        val density = overlay.resources.displayMetrics.density
        // Anchor squash-and-stretch near the house base so each bounce feels grounded.
        logo.pivotX = if (logo.width > 0) logo.width * 0.5f else 112f * density
        logo.pivotY = if (logo.height > 0) logo.height * 0.62f else 139f * density
        logo.alpha = 1f
        logo.scaleX = 0.72f
        logo.scaleY = 0.72f
        logo.translationY = 0f
        logo.rotation = 0f

        val stage1Crouch = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.72f, 0.86f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.72f, 0.60f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 0f, 12f * density)
            )
            duration = 120L
            interpolator = AccelerateDecelerateInterpolator()
        }

        val stage2Leap = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.86f, 1.13f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.60f, 1.15f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 12f * density, -24f * density),
                ObjectAnimator.ofFloat(logo, View.ROTATION, 0f, -3.5f)
            )
            duration = 240L
            interpolator = appleEase
        }

        val stage3Squash = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 1.13f, 1.11f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1.15f, 0.88f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, -24f * density, 8f * density),
                ObjectAnimator.ofFloat(logo, View.ROTATION, -3.5f, 2.4f)
            )
            duration = 170L
            interpolator = AccelerateDecelerateInterpolator()
        }

        val stage4Rebound = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 1.11f, 0.96f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 0.88f, 1.06f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, 8f * density, -9f * density),
                ObjectAnimator.ofFloat(logo, View.ROTATION, 2.4f, -1.2f)
            )
            duration = 160L
            interpolator = appleEase
        }

        val stage5Settle = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 0.96f, 1.0f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1.06f, 1.0f),
                ObjectAnimator.ofFloat(logo, View.TRANSLATION_Y, -9f * density, 0f),
                ObjectAnimator.ofFloat(logo, View.ROTATION, -1.2f, 0f)
            )
            duration = 190L
            interpolator = OvershootInterpolator(1.25f)
        }

        var exitCancelled = false
        val stage6Exit = AnimatorSet().apply {
            playTogether(
                ObjectAnimator.ofFloat(overlay, View.ALPHA, 1f, 0f),
                ObjectAnimator.ofFloat(logo, View.SCALE_X, 1.0f, 1.08f),
                ObjectAnimator.ofFloat(logo, View.SCALE_Y, 1.0f, 1.08f)
            )
            startDelay = 240L
            duration = 260L
            interpolator = appleEase
            addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationStart(animation: Animator) {
                    overlay.isClickable = false
                    overlay.isFocusable = false
                    onExitStart()
                }

                override fun onAnimationCancel(animation: Animator) {
                    exitCancelled = true
                }

                override fun onAnimationEnd(animation: Animator) {
                    if (!exitCancelled) {
                        overlay.visibility = View.GONE
                        overlay.alpha = 1f
                        logo.scaleX = 1f
                        logo.scaleY = 1f
                        logo.translationY = 0f
                        logo.rotation = 0f
                        onFinished()
                    }
                }
            })
        }

        return AnimatorSet().apply {
            playSequentially(stage1Crouch, stage2Leap, stage3Squash, stage4Rebound, stage5Settle, stage6Exit)
            start()
        }
    }
}
