package com.example.finalproject_pemrogramanmobile.ui.guides.diagrams

import android.graphics.Canvas
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId

object HomeDiagrams {

    fun draw(canvas: Canvas, visualId: StepVisualId, p: DiagramPalette, phase: Float) {
        val pulse = p.pulse(phase)
        when (visualId) {
            StepVisualId.SHELF_1_MARK_FIRST -> drawShelfMarkFirst(canvas, p, pulse)
            StepVisualId.SHELF_2_WALL_SCAN -> drawShelfWallScan(canvas, p, pulse)
            StepVisualId.SHELF_3_SPIRIT_LEVEL -> drawShelfSpiritLevel(canvas, p, pulse)
            StepVisualId.SHELF_4_ANCHOR_TIGHTEN -> drawShelfAnchorTighten(canvas, p, pulse)

            StepVisualId.FAUCET_1_VALVE_BUCKET -> drawFaucetValveBucket(canvas, p, pulse)
            StepVisualId.FAUCET_2_CLEAR_TRAP -> drawFaucetClearTrap(canvas, p, pulse)
            StepVisualId.FAUCET_3_SWAP_WASHER -> drawFaucetSwapWasher(canvas, p, pulse)
            StepVisualId.FAUCET_4_DRY_CHECK -> drawFaucetDryCheck(canvas, p, pulse)

            StepVisualId.POWER_1_LIGHT_SHOES -> drawPowerLightShoes(canvas, p, pulse)
            StepVisualId.POWER_2_UNPLUG_HEAVY -> drawPowerUnplugHeavy(canvas, p, pulse)
            StepVisualId.POWER_3_RESET_MCB -> drawPowerResetMcb(canvas, p, pulse)
            StepVisualId.POWER_4_CHANGE_BULB -> drawPowerChangeBulb(canvas, p, pulse)

            StepVisualId.KNOT_1_SQUARE -> drawKnotSquare(canvas, p, pulse)
            StepVisualId.KNOT_2_CLOVE_HITCH -> drawKnotCloveHitch(canvas, p, pulse)
            StepVisualId.KNOT_3_BOWLINE -> drawKnotBowline(canvas, p, pulse)
            else -> Unit
        }
    }

    private fun drawShelfMarkFirst(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Wall surface & shelf L-bracket
        p.rect.set(66f, 68f, 254f, 84f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)
        // Brackets
        p.rect.set(92f, 84f, 108f, 118f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.stroke)

        // Pencil marking dot 1
        val shift = (pulse - 0.5f) * 4f
        canvas.drawCircle(100f, 101f, 4.5f, p.accentFill)
        p.drawArrow(canvas, 148f + shift, 128f - shift, 107f, 104f, p.accentThickStroke, 7f)
        p.drawNumberBadge(canvas, 76f, 101f, "1", p.accentFill, p.labelLight)
        p.drawPillTag(canvas, 214f, 124f, "MARK SPOT 1", p.surfaceFill, p.labelInk)
    }

    private fun drawShelfWallScan(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Hidden vertical pipe inside wall
        p.rect.set(206f, 30f, 224f, 150f)
        canvas.drawRect(p.rect, p.dangerBgFill)
        canvas.drawRect(p.rect, p.strokeDashed)
        p.drawPillTag(canvas, 215f, 136f, "METAL", p.dangerBgFill, p.labelDanger, p.dangerStroke)

        // Phone scanning across wall
        val slide = (pulse - 0.5f) * 14f
        p.drawPhone(canvas, 118f + slide, 88f, 44f, 76f)
        // Sensor wave arcs radiating right
        for (i in 1..3) {
            val r = 10f + i * 9f + pulse * 4f
            canvas.drawArc(
                136f + slide - r, 88f - r,
                136f + slide + r, 88f + r,
                -40f, 80f, false, p.accentStroke
            )
        }
        p.drawPillTag(canvas, 118f + slide, 144f, "SCAN", p.surfaceFill, p.labelAccent)
    }

    private fun drawShelfSpiritLevel(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Shelf top edge + second mark
        p.rect.set(56f, 94f, 264f, 112f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)
        canvas.drawCircle(86f, 103f, 4f, p.inkFill)
        canvas.drawCircle(234f, 103f, 4.5f, p.accentFill)

        // Phone lying flat on shelf showing 0.0 deg & centered bubble
        p.rect.set(112f, 60f, 208f, 92f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)
        val jitter = (pulse - 0.5f) * 2f
        canvas.drawCircle(160f + jitter, 76f, 7f, p.safeBgFill)
        canvas.drawCircle(160f + jitter, 76f, 7f, p.safeStroke)
        canvas.drawLine(148f, 66f, 148f, 86f, p.strokeThin)
        canvas.drawLine(172f, 66f, 172f, 86f, p.strokeThin)

        p.drawPillTag(canvas, 160f, 38f, "0.0 deg", p.safeBgFill, p.labelSafe, p.safeStroke)
        p.drawNumberBadge(canvas, 250f, 78f, "2", p.accentFill, p.labelLight)
    }

    private fun drawShelfAnchorTighten(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Wall cross section on right
        p.rect.set(174f, 36f, 254f, 144f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)

        // Anchor sleeve flush inside wall
        p.rect.set(174f, 80f, 224f, 100f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.stroke)

        // Screw sliding into anchor
        val push = (pulse - 0.5f) * 8f
        canvas.drawLine(104f + push, 90f, 198f + push, 90f, p.accentThickStroke)
        canvas.drawLine(100f + push, 80f, 100f + push, 100f, p.accentThickStroke)
        p.drawArrow(canvas, 62f, 90f, 92f + push, 90f, p.inkFill, 7f)
        p.drawPillTag(canvas, 118f, 128f, "FLUSH FIT", p.surfaceFill, p.labelInk)
    }

    private fun drawFaucetValveBucket(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Angle valve + clockwise OFF arrow on left
        canvas.drawLine(64f, 68f, 146f, 68f, p.strokeThick)
        canvas.drawCircle(105f, 68f, 12f, p.surfaceFill)
        canvas.drawCircle(105f, 68f, 12f, p.stroke)
        val rot = (pulse - 0.5f) * 6f
        p.drawCurvedArrow(canvas, 84f, 48f, 105f, 34f + rot, 126f, 48f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 105f, 98f, "OFF", p.dangerBgFill, p.labelDanger, p.dangerStroke)

        // Bucket under pipe on right
        p.path.reset()
        p.path.moveTo(192f, 76f)
        p.path.lineTo(202f, 136f)
        p.path.lineTo(248f, 136f)
        p.path.lineTo(258f, 76f)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        canvas.drawLine(188f, 76f, 262f, 76f, p.strokeThick)
        p.drawPillTag(canvas, 225f, 108f, "BUCKET", p.surfaceFill, p.labelInk)
    }

    private fun drawFaucetClearTrap(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // U-trap pipe curve
        p.path.reset()
        p.path.moveTo(106f, 44f)
        p.path.lineTo(106f, 96f)
        p.path.quadTo(106f, 132f, 160f, 132f)
        p.path.quadTo(214f, 132f, 214f, 96f)
        p.path.lineTo(214f, 64f)
        p.path.lineTo(256f, 64f)
        canvas.drawPath(p.path, p.strokeThick)

        // Two slip nuts
        p.rect.set(94f, 66f, 118f, 78f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.accentStroke)
        p.rect.set(202f, 80f, 226f, 92f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.accentStroke)

        // Drop down arrow to bucket
        val drop = pulse * 6f
        p.drawArrow(canvas, 160f, 138f, 160f, 158f + drop * 0.4f, p.accentStroke, 6f)
        p.drawNumberBadge(canvas, 76f, 72f, "1", p.accentFill, p.labelLight)
        p.drawNumberBadge(canvas, 244f, 86f, "2", p.accentFill, p.labelLight)
    }

    private fun drawFaucetSwapWasher(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Faucet stem on left
        p.rect.set(66f, 74f, 132f, 106f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)
        canvas.drawLine(132f, 90f, 164f, 90f, p.strokeThick)

        // Worn washer with X above
        canvas.drawCircle(194f, 58f, 14f, p.dangerBgFill)
        canvas.drawCircle(194f, 58f, 14f, p.dangerStroke)
        canvas.drawCircle(194f, 58f, 5f, p.surfaceFill)
        p.drawCrossCircle(canvas, 234f, 58f, 10f)

        // New rubber washer sliding in below
        val nudge = (pulse - 0.5f) * 6f
        canvas.drawCircle(194f + nudge, 122f, 14f, p.safeBgFill)
        canvas.drawCircle(194f + nudge, 122f, 14f, p.safeStroke)
        canvas.drawCircle(194f + nudge, 122f, 5f, p.surfaceFill)
        p.drawCheckCircle(canvas, 234f, 122f, 10f)
    }

    private fun drawFaucetDryCheck(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Pipe joint
        canvas.drawLine(64f, 82f, 184f, 82f, p.strokeThick)
        p.rect.set(112f, 72f, 138f, 92f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 4f, 92f - 72f, p.stroke)
        p.drawPillTag(canvas, 96f, 52f, "VALVE ON", p.safeBgFill, p.labelSafe, p.safeStroke)

        // Dry tissue check under joint
        val sway = (pulse - 0.5f) * 5f
        p.rect.set(104f + sway, 108f, 148f + sway, 140f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.strokeThin)
        p.drawCheckCircle(canvas, 232f, 90f, 14f)
        p.drawPillTag(canvas, 232f, 124f, "0 DRIPS", p.safeBgFill, p.labelSafe, p.safeStroke)
    }

    private fun drawPowerLightShoes(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Work light casting beam toward MCB box
        p.rect.set(56f, 72f, 106f, 108f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)

        // Light cone
        p.path.reset()
        p.path.moveTo(108f, 76f)
        p.path.lineTo(192f, 46f)
        p.path.lineTo(192f, 134f)
        p.path.lineTo(108f, 104f)
        p.path.close()
        canvas.drawPath(p.path, p.cautionBgFill)

        // MCB box on right
        p.rect.set(194f, 48f, 258f, 132f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        val glow = 3f + pulse * 3f
        canvas.drawCircle(226f, 90f, glow, p.accentFill)
        p.drawPillTag(canvas, 81f, 134f, "DRY SHOES", p.safeBgFill, p.labelSafe, p.safeStroke)
    }

    private fun drawPowerUnplugHeavy(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Wall outlet on left
        p.rect.set(66f, 56f, 126f, 124f)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.stroke)
        canvas.drawCircle(86f, 90f, 4f, p.inkFill)
        canvas.drawCircle(106f, 90f, 4f, p.inkFill)

        // Heavy plug pulled cleanly away
        val pull = pulse * 8f
        p.rect.set(182f + pull, 68f, 232f + pull, 112f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.accentStroke)
        canvas.drawLine(162f + pull, 80f, 182f + pull, 80f, p.strokeThick)
        canvas.drawLine(162f + pull, 100f, 182f + pull, 100f, p.strokeThick)

        p.drawArrow(canvas, 146f, 90f, 174f + pull * 0.5f, 90f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 206f, 138f, "UNPLUG FIRST", p.surfaceFill, p.labelAccent)
    }

    private fun drawPowerResetMcb(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // 4 breaker switches inside MCB panel
        p.rect.set(66f, 42f, 214f, 138f)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 12f, 12f, p.stroke)

        for (i in 0..3) {
            val sx = 82f + i * 32f
            p.rect.set(sx, 58f, sx + 22f, 122f)
            val tripped = (i == 2)
            canvas.drawRoundRect(p.rect, 6f, 6f, if (tripped) p.accentTintFill else p.mutedFill)
            canvas.drawRoundRect(p.rect, 6f, 6f, if (tripped) p.accentStroke else p.strokeThin)
            // Switch toggle bar (up for normal, center/down for tripped)
            val barY = if (tripped) 100f else 72f
            canvas.drawLine(sx + 4f, barY, sx + 18f, barY, if (tripped) p.accentThickStroke else p.strokeThick)
        }

        // Two-step arrow: 1 DOWN (OFF) -> 2 UP (ON)
        val step = (pulse - 0.5f) * 4f
        p.drawArrow(canvas, 232f, 82f, 232f, 114f + step, p.dangerStroke, 6f)
        p.drawArrow(canvas, 256f, 114f, 256f, 62f + step, p.safeStroke, 6f)
        p.drawNumberBadge(canvas, 232f, 64f, "1", p.dangerFill, p.labelLight, 9f)
        p.drawNumberBadge(canvas, 256f, 132f, "2", p.safeFill, p.labelLight, 9f)
    }

    private fun drawPowerChangeBulb(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Wall switch OFF badge on left
        p.rect.set(56f, 58f, 108f, 122f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        p.drawPillTag(canvas, 82f, 90f, "OFF", p.dangerBgFill, p.labelDanger, p.dangerStroke)

        // LED bulb on right turning counter-clockwise
        canvas.drawCircle(206f, 84f, 28f, p.surfaceFill)
        canvas.drawCircle(206f, 84f, 28f, p.stroke)
        p.rect.set(192f, 44f, 220f, 60f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.stroke)

        val sweep = (pulse - 0.5f) * 6f
        p.drawCurvedArrow(canvas, 174f, 120f, 206f, 138f + sweep, 238f, 120f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 206f, 152f, "COOL 5 MIN", p.surfaceFill, p.labelInk)
    }

    private fun drawKnotSquare(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        val gap = (pulse - 0.5f) * 3f
        // Left loop (dark ink)
        p.path.reset()
        p.path.moveTo(64f, 66f)
        p.path.lineTo(136f, 66f)
        p.path.quadTo(176f, 66f, 176f, 90f)
        p.path.quadTo(176f, 114f, 136f, 114f)
        p.path.lineTo(64f, 114f)
        canvas.drawPath(p.path, p.strokeThick)

        // Right interlocking loop (copper accent)
        p.path.reset()
        p.path.moveTo(256f, 66f + gap)
        p.path.lineTo(184f, 66f + gap)
        p.path.quadTo(144f, 66f + gap, 144f, 90f + gap)
        p.path.quadTo(144f, 114f + gap, 184f, 114f + gap)
        p.path.lineTo(256f, 114f + gap)
        canvas.drawPath(p.path, p.accentThickStroke)

        p.drawPillTag(canvas, 160f, 144f, "R OVER L, L OVER R", p.surfaceFill, p.labelInk)
    }

    private fun drawKnotCloveHitch(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Horizontal wooden/steel bar
        p.rect.set(52f, 74f, 268f, 106f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)

        // Two wraps + diagonal X crossing on front of bar
        canvas.drawLine(126f, 70f, 126f, 110f, p.strokeThick)
        canvas.drawLine(194f, 70f, 194f, 110f, p.strokeThick)
        canvas.drawLine(126f, 72f, 194f, 108f, p.accentThickStroke)
        canvas.drawLine(194f, 72f, 126f, 108f, p.accentThickStroke)

        val tuck = (pulse - 0.5f) * 5f
        p.drawArrow(canvas, 160f, 44f, 160f, 80f + tuck, p.accentStroke, 7f)
        p.drawPillTag(canvas, 160f, 138f, "TUCK UNDER X", p.surfaceFill, p.labelAccent)
    }

    private fun drawKnotBowline(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Standing vertical rope & fixed bottom loop
        canvas.drawLine(116f, 28f, 116f, 76f, p.strokeThick)
        canvas.drawCircle(116f, 76f, 16f, p.surfaceFill)
        canvas.drawCircle(116f, 76f, 16f, p.strokeThick)

        // Large non-jamming bight loop
        canvas.drawOval(106f, 88f, 214f, 148f, p.stroke)

        // Tail going: 1 Up through hole, 2 Around standing line, 3 Back down into hole
        val shift = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(116f, 92f)
        p.path.lineTo(116f, 64f)
        p.path.quadTo(116f, 44f + shift, 144f, 48f)
        p.path.quadTo(154f, 66f, 124f, 76f)
        canvas.drawPath(p.path, p.accentThickStroke)

        p.drawNumberBadge(canvas, 90f, 76f, "1", p.accentFill, p.labelLight, 9f)
        p.drawNumberBadge(canvas, 144f, 44f, "2", p.inkFill, p.labelLight, 9f)
        p.drawPillTag(canvas, 232f, 118f, "NON-JAM", p.safeBgFill, p.labelSafe, p.safeStroke)
    }
}
