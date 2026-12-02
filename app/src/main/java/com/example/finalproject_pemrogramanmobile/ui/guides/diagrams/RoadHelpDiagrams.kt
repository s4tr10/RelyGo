package com.example.finalproject_pemrogramanmobile.ui.guides.diagrams

import android.graphics.Canvas
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId
import kotlin.math.cos
import kotlin.math.sin

object RoadHelpDiagrams {

    fun draw(canvas: Canvas, visualId: StepVisualId, p: DiagramPalette, phase: Float) {
        val pulse = p.pulse(phase)
        when (visualId) {
            StepVisualId.TIRE_1_SLOPE_PARK -> drawTireSlopePark(canvas, p, pulse)
            StepVisualId.TIRE_2_LOOSEN_LUGS -> drawTireLoosenLugs(canvas, p, pulse)
            StepVisualId.TIRE_3_JACK_PINCH -> drawTireJackPinch(canvas, p, pulse)
            StepVisualId.TIRE_4_STAR_PATTERN -> drawTireStarPattern(canvas, p, pulse)
            StepVisualId.TIRE_5_LOWER_TIGHTEN -> drawTireLowerTighten(canvas, p, pulse)

            StepVisualId.JUMP_1_POSITION_CARS -> drawJumpPositionCars(canvas, p, pulse)
            StepVisualId.JUMP_2_RED_POSITIVE -> drawJumpRedPositive(canvas, p, pulse)
            StepVisualId.JUMP_3_BLACK_GROUND -> drawJumpBlackGround(canvas, p, pulse)
            StepVisualId.JUMP_4_REVERSE_REMOVE -> drawJumpReverseRemove(canvas, p, pulse)

            StepVisualId.OIL_1_DIPSTICK -> drawOilDipstick(canvas, p, pulse)
            StepVisualId.OIL_2_IDLE_SOUND -> drawOilIdleSound(canvas, p, pulse)
            StepVisualId.OIL_3_TIRE_PSI -> drawOilTirePsi(canvas, p, pulse)

            StepVisualId.FIRSTAID_1_PRESS_RINSE -> drawFirstAidPressRinse(canvas, p, pulse)
            StepVisualId.FIRSTAID_2_COVER_CLEAN -> drawFirstAidCoverClean(canvas, p, pulse)
            StepVisualId.FIRSTAID_3_COOL_BURN -> drawFirstAidCoolBurn(canvas, p, pulse)
            StepVisualId.FIRSTAID_4_PROTECT_BLISTER -> drawFirstAidProtectBlister(canvas, p, pulse)
            else -> Unit
        }
    }

    private fun drawCarSilhouette(canvas: Canvas, p: DiagramPalette, x: Float, groundY: Float, wheelLift: Float = 0f) {
        // Flat road line
        canvas.drawLine(36f, groundY, 284f, groundY, p.stroke)
        // Car body
        p.path.reset()
        p.path.moveTo(x, groundY - 22f - wheelLift)
        p.path.lineTo(x + 18f, groundY - 46f - wheelLift)
        p.path.lineTo(x + 88f, groundY - 46f - wheelLift)
        p.path.lineTo(x + 112f, groundY - 24f - wheelLift)
        p.path.lineTo(x + 144f, groundY - 22f - wheelLift)
        p.path.lineTo(x + 144f, groundY - 12f - wheelLift)
        p.path.lineTo(x, groundY - 12f - wheelLift)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        // Wheels
        canvas.drawCircle(x + 30f, groundY - 12f, 12f, p.mutedFill)
        canvas.drawCircle(x + 30f, groundY - 12f, 12f, p.stroke)
        canvas.drawCircle(x + 114f, groundY - 12f - wheelLift, 12f, p.mutedFill)
        canvas.drawCircle(x + 114f, groundY - 12f - wheelLift, 12f, p.stroke)
    }

    private fun drawTireSlopePark(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCarSilhouette(canvas, p, 82f, 134f, 0f)
        // Wheel chock wedge on front wheel
        p.path.reset()
        p.path.moveTo(90f, 134f)
        p.path.lineTo(99f, 124f)
        p.path.lineTo(99f, 134f)
        p.path.close()
        canvas.drawPath(p.path, p.accentFill)

        // Phone level check beside car
        val jiggle = (pulse - 0.5f) * 2f
        p.drawPillTag(canvas, 160f + jiggle, 44f, "SLOPE < 3.5 deg", p.safeBgFill, p.labelSafe, p.safeStroke)
        p.drawPillTag(canvas, 84f, 156f, "CHOCK", p.surfaceFill, p.labelAccent)
    }

    private fun drawTireLoosenLugs(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Tire on ground
        canvas.drawLine(52f, 146f, 268f, 146f, p.stroke)
        canvas.drawCircle(140f, 94f, 52f, p.surfaceFill)
        canvas.drawCircle(140f, 94f, 52f, p.strokeThick)
        canvas.drawCircle(140f, 94f, 28f, p.mutedFill)
        canvas.drawCircle(140f, 94f, 28f, p.stroke)

        // Lug wrench turning counter-clockwise 1/2 turn
        canvas.drawLine(140f, 94f, 212f, 94f, p.accentThickStroke)
        val turn = (pulse - 0.5f) * 6f
        p.drawCurvedArrow(canvas, 212f, 82f, 206f, 52f + turn, 174f, 44f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 232f, 120f, "1/2 TURN", p.surfaceFill, p.labelAccent)
    }

    private fun drawTireJackPinch(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Flat road
        canvas.drawLine(46f, 146f, 274f, 146f, p.stroke)
        // Lifted sill rail + pinch weld notch
        canvas.drawLine(64f, 76f, 256f, 76f, p.strokeThick)
        p.rect.set(148f, 76f, 172f, 86f)
        canvas.drawRect(p.rect, p.accentFill)

        // Scissor jack diamond
        val lift = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(160f, 86f)
        p.path.lineTo(186f, 116f)
        p.path.lineTo(160f, 144f)
        p.path.lineTo(134f, 116f)
        p.path.close()
        canvas.drawPath(p.path, p.accentTintFill)
        canvas.drawPath(p.path, p.accentStroke)

        // Wheel hovering 5 cm off ground
        canvas.drawCircle(232f, 108f, 26f, p.surfaceFill)
        canvas.drawCircle(232f, 108f, 26f, p.stroke)
        p.drawArrow(canvas, 268f, 144f, 268f, 134f + lift * 0.4f, p.accentStroke, 5f)
        p.drawPillTag(canvas, 96f, 128f, "CLEAR 5 cm", p.surfaceFill, p.labelInk)
    }

    private fun drawTireStarPattern(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Hub circle + 5 lug bolts arranged in a pentagon
        canvas.drawCircle(140f, 90f, 56f, p.surfaceFill)
        canvas.drawCircle(140f, 90f, 56f, p.stroke)

        val starOrder = listOf(0, 2, 4, 1, 3) // true 5-point star tighten order
        val angles = (0..4).map { -90.0 + it * 72.0 }
        val pts = angles.map { deg ->
            val rad = Math.toRadians(deg)
            140f + 34f * cos(rad).toFloat() to 90f + 34f * sin(rad).toFloat()
        }

        // Draw crisp star lines
        for (k in 0 until starOrder.size - 1) {
            val a = pts[starOrder[k]]
            val b = pts[starOrder[k + 1]]
            canvas.drawLine(a.first, a.second, b.first, b.second, p.accentStroke)
        }
        val activeIdx = ((pulse * 5f).toInt()).coerceIn(0, 4)
        starOrder.forEachIndexed { orderIdx, ptIdx ->
            val (px, py) = pts[ptIdx]
            val highlight = orderIdx == activeIdx
            p.drawNumberBadge(
                canvas,
                px,
                py,
                "${orderIdx + 1}",
                if (highlight) p.accentFill else p.inkFill,
                p.labelLight,
                if (highlight) 11f else 9.5f
            )
        }
        p.drawPillTag(canvas, 244f, 90f, "STAR ORDER", p.surfaceFill, p.labelAccent)
    }

    private fun drawTireLowerTighten(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCarSilhouette(canvas, p, 88f, 134f, 0f)
        val rot = (pulse - 0.5f) * 5f
        p.drawCurvedArrow(canvas, 178f, 96f, 202f, 82f + rot, 224f, 98f, p.accentThickStroke, 7f)
        p.drawCheckCircle(canvas, 160f, 46f, 13f)
        p.drawPillTag(canvas, 232f, 156f, "FINAL TIGHTEN", p.safeBgFill, p.labelSafe, p.safeStroke)
    }

    private fun drawJumpPositionCars(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Car A (Dead) on left, Car B (Donor) on right with safe gap
        drawCarSilhouette(canvas, p, 38f, 136f, 0f)
        // Second car facing left (compact outline)
        canvas.drawLine(36f, 136f, 284f, 136f, p.stroke)
        p.rect.set(174f, 98f, 274f, 124f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        canvas.drawCircle(196f, 124f, 11f, p.mutedFill)
        canvas.drawCircle(196f, 124f, 11f, p.stroke)
        canvas.drawCircle(252f, 124f, 11f, p.mutedFill)
        canvas.drawCircle(252f, 124f, 11f, p.stroke)

        val wiggle = (pulse - 0.5f) * 2f
        p.drawPillTag(canvas, 160f + wiggle, 54f, "GAP + OFF", p.dangerBgFill, p.labelDanger, p.dangerStroke)
    }

    private fun drawBatteryBox(canvas: Canvas, p: DiagramPalette, cx: Float, cy: Float, title: String) {
        p.rect.set(cx - 42f, cy - 30f, cx + 42f, cy + 30f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        // Terminals: + (left) and - (right)
        p.rect.set(cx - 30f, cy - 38f, cx - 16f, cy - 30f)
        canvas.drawRect(p.rect, p.dangerFill)
        p.rect.set(cx + 16f, cy - 38f, cx + 30f, cy - 30f)
        canvas.drawRect(p.rect, p.inkFill)
        canvas.drawText("+", cx - 23f, cy - 15f, p.labelDanger)
        canvas.drawText("-", cx + 23f, cy - 15f, p.labelInk)
        canvas.drawText(title, cx, cy + 12f, p.labelSecondary)
    }

    private fun drawJumpRedPositive(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawBatteryBox(canvas, p, 94f, 104f, "DEAD")
        drawBatteryBox(canvas, p, 226f, 104f, "DONOR")

        val lift = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(71f, 64f)
        p.path.quadTo(137f, 26f + lift, 203f, 64f)
        canvas.drawPath(p.path, p.dangerStroke)

        p.drawNumberBadge(canvas, 71f, 48f, "1", p.dangerFill, p.labelLight, 9.5f)
        p.drawNumberBadge(canvas, 203f, 48f, "2", p.dangerFill, p.labelLight, 9.5f)
        p.drawPillTag(canvas, 160f, 154f, "RED: (+) TO (+)", p.dangerBgFill, p.labelDanger, p.dangerStroke)
    }

    private fun drawJumpBlackGround(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawBatteryBox(canvas, p, 214f, 104f, "DONOR")
        // Unpainted engine ground bolt on left away from dead battery
        p.rect.set(52f, 82f, 118f, 128f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        canvas.drawCircle(85f, 104f, 9f, p.surfaceFill)
        canvas.drawCircle(85f, 104f, 9f, p.stroke)
        canvas.drawText("BOLT", 85f, 122f, p.labelInk)

        val lift = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(237f, 64f)
        p.path.quadTo(160f, 28f + lift, 85f, 94f)
        canvas.drawPath(p.path, p.strokeThick)

        p.drawNumberBadge(canvas, 237f, 48f, "3", p.inkFill, p.labelLight, 9.5f)
        p.drawNumberBadge(canvas, 85f, 66f, "4", p.inkFill, p.labelLight, 9.5f)
        p.drawPillTag(canvas, 160f, 154f, "BLACK: (-) TO FRAME", p.surfaceFill, p.labelInk)
    }

    private fun drawJumpReverseRemove(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Crisp 4-step reverse removal sequence
        val labels = listOf("1. GROUND", "2. DONOR -", "3. DONOR +", "4. DEAD +")
        val xs = listOf(64f, 128f, 192f, 256f)
        val active = ((pulse * 4f).toInt()).coerceIn(0, 3)

        for (i in 0..3) {
            val isDanger = i >= 2
            val bg = if (i == active) {
                if (isDanger) p.dangerFill else p.inkFill
            } else {
                p.surfaceFill
            }
            val fg = if (i == active) p.labelLight else if (isDanger) p.labelDanger else p.labelInk
            p.rect.set(xs[i] - 28f, 68f, xs[i] + 28f, 112f)
            canvas.drawRoundRect(p.rect, 12f, 12f, bg)
            canvas.drawRoundRect(p.rect, 12f, 12f, if (isDanger) p.dangerStroke else p.stroke)
            canvas.drawText(labels[i], xs[i], 94f, fg)
        }
        p.drawPillTag(canvas, 160f, 38f, "REMOVE IN REVERSE", p.surfaceFill, p.labelInk)
    }

    private fun drawOilDipstick(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Zoomed vertical dipstick blade
        p.rect.set(142f, 28f, 178f, 152f)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.stroke)

        // Safe oil fill band between MIN and MAX
        val levelShift = (pulse - 0.5f) * 4f
        p.rect.set(148f, 64f + levelShift, 172f, 126f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.cautionBgFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.accentStroke)

        canvas.drawLine(132f, 58f, 188f, 58f, p.strokeDashed)
        canvas.drawLine(132f, 128f, 188f, 128f, p.strokeDashed)
        p.drawPillTag(canvas, 224f, 58f, "MAX", p.surfaceFill, p.labelInk)
        p.drawPillTag(canvas, 224f, 128f, "MIN", p.surfaceFill, p.labelInk)
        p.drawCheckCircle(canvas, 102f, 92f, 12f)
    }

    private fun drawOilIdleSound(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Engine block icon on left
        p.rect.set(62f, 62f, 134f, 118f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        canvas.drawText("ENGINE", 98f, 94f, p.labelInk)

        // Sound waves traveling to phone on right
        for (i in 1..3) {
            val r = 12f + i * 9f + pulse * 4f
            canvas.drawArc(144f - r, 90f - r, 144f + r, 90f + r, -36f, 72f, false, p.accentStroke)
        }
        p.drawPhone(canvas, 232f, 90f, 44f, 74f)
        p.drawPillTag(canvas, 232f, 90f, "dB / Hz", p.surfaceFill, p.labelAccent)
    }

    private fun drawOilTirePsi(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Door frame sticker (correct) on left
        p.rect.set(58f, 46f, 146f, 134f)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.stroke)
        p.drawPillTag(canvas, 102f, 82f, "DOOR PSI", p.safeBgFill, p.labelSafe, p.safeStroke)
        p.drawCheckCircle(canvas, 102f, 114f, 11f)

        // Tire sidewall max PSI (wrong target) on right
        val wiggle = (pulse - 0.5f) * 3f
        canvas.drawCircle(228f, 90f, 44f, p.surfaceFill)
        canvas.drawCircle(228f, 90f, 44f, p.stroke)
        p.drawPillTag(canvas, 228f + wiggle, 74f, "SIDEWALL MAX", p.dangerBgFill, p.labelDanger, p.dangerStroke)
        p.drawCrossCircle(canvas, 228f, 110f, 10f)
    }

    private fun drawFirstAidPressRinse(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Forearm contour
        p.rect.set(56f, 88f, 264f, 130f)
        canvas.drawRoundRect(p.rect, 18f, 18f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 18f, 18f, p.stroke)

        // Sterile gauze pad pressing gently
        val press = (pulse - 0.5f) * 4f
        p.rect.set(126f, 70f + press, 194f, 98f + press)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.accentStroke)
        p.drawArrow(canvas, 160f, 38f, 160f, 66f + press, p.accentThickStroke, 6f)
        p.drawPillTag(canvas, 160f, 152f, "PRESS + COOL WATER", p.surfaceFill, p.labelInk)
    }

    private fun drawFirstAidCoverClean(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        p.rect.set(56f, 76f, 264f, 118f)
        canvas.drawRoundRect(p.rect, 18f, 18f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 18f, 18f, p.stroke)

        // Clean bandage wrap with ventilation dots
        p.rect.set(122f, 70f, 198f, 124f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.accentStroke)
        p.rect.set(144f, 78f, 176f, 116f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.strokeThin)

        val scale = pulse * 1.5f
        p.drawCheckCircle(canvas, 240f, 52f, 11f + scale)
    }

    private fun drawFirstAidCoolBurn(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Tap faucet at top-left
        p.rect.set(56f, 36f, 124f, 54f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)
        // Running cool water lines
        val flow = pulse * 6f
        for (i in 0..2) {
            val lx = 104f + i * 7f
            canvas.drawLine(lx, 58f + flow * 0.5f, lx, 104f + flow * 0.5f, p.safeStroke)
        }
        // Forearm/wrist under stream
        p.rect.set(66f, 108f, 166f, 138f)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.stroke)

        // 15-20 min timer dial on right
        canvas.drawCircle(232f, 88f, 32f, p.surfaceFill)
        canvas.drawCircle(232f, 88f, 32f, p.stroke)
        canvas.drawArc(206f, 62f, 258f, 114f, -90f, 120f, true, p.safeBgFill)
        p.drawPillTag(canvas, 232f, 140f, "15-20 MIN", p.safeBgFill, p.labelSafe, p.safeStroke)
    }

    private fun drawFirstAidProtectBlister(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Skin surface
        p.rect.set(56f, 114f, 264f, 138f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)

        // Blister dome untouched
        canvas.drawArc(128f, 92f, 192f, 134f, 180f, 180f, true, p.cautionBgFill)
        canvas.drawArc(128f, 92f, 192f, 134f, 180f, 180f, false, p.accentStroke)

        // Loose non-stick sterile gauze tent arching OVER blister with clearance gap
        val hover = (pulse - 0.5f) * 3f
        p.path.reset()
        p.path.moveTo(88f, 114f)
        p.path.quadTo(160f, 44f + hover, 232f, 114f)
        canvas.drawPath(p.path, p.safeStroke)
        p.drawPillTag(canvas, 160f, 44f, "LOOSE COVER (NO POP)", p.safeBgFill, p.labelSafe, p.safeStroke)
    }
}
