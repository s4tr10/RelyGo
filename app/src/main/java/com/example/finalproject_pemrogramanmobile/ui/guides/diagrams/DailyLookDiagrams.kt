package com.example.finalproject_pemrogramanmobile.ui.guides.diagrams

import android.graphics.Canvas
import com.example.finalproject_pemrogramanmobile.data.model.StepVisualId

object DailyLookDiagrams {

    fun draw(canvas: Canvas, visualId: StepVisualId, p: DiagramPalette, phase: Float) {
        val pulse = p.pulse(phase)
        when (visualId) {
            StepVisualId.TIE_1_DRAPE -> drawTieDrape(canvas, p, pulse)
            StepVisualId.TIE_2_CROSS -> drawTieCross(canvas, p, pulse)
            StepVisualId.TIE_3_FRONT_LOOP -> drawTieFrontLoop(canvas, p, pulse)
            StepVisualId.TIE_4_TUCK_SLIDE -> drawTieTuckSlide(canvas, p, pulse)

            StepVisualId.BUTTON_1_THREAD_KNOT -> drawButtonThreadKnot(canvas, p, pulse)
            StepVisualId.BUTTON_2_ANCHOR_UNDER -> drawButtonAnchorUnder(canvas, p, pulse)
            StepVisualId.BUTTON_3_CROSS_STITCH -> drawButtonCrossStitch(canvas, p, pulse)
            StepVisualId.BUTTON_4_WRAP_SHANK -> drawButtonWrapShank(canvas, p, pulse)

            StepVisualId.IRON_1_COLLAR -> drawIronCollar(canvas, p, pulse)
            StepVisualId.IRON_2_CUFFS_SLEEVES -> drawIronCuffsSleeves(canvas, p, pulse)
            StepVisualId.IRON_3_BACK_FRONT -> drawIronBackFront(canvas, p, pulse)
            StepVisualId.IRON_4_HANG_UNPLUG -> drawIronHangUnplug(canvas, p, pulse)

            StepVisualId.LAUNDRY_1_SORT_PILES -> drawLaundrySort(canvas, p, pulse)
            StepVisualId.LAUNDRY_2_CARE_TAGS -> drawLaundryTags(canvas, p, pulse)
            StepVisualId.LAUNDRY_3_DRUM_CAP -> drawLaundryDrumCap(canvas, p, pulse)
            StepVisualId.LAUNDRY_4_SHAKE_HANG -> drawLaundryShakeHang(canvas, p, pulse)
            else -> Unit
        }
    }

    private fun drawCollarBase(canvas: Canvas, p: DiagramPalette, cx: Float, topY: Float) {
        p.path.reset()
        p.path.moveTo(cx - 40f, topY)
        p.path.lineTo(cx - 18f, topY + 26f)
        p.path.lineTo(cx + 18f, topY + 26f)
        p.path.lineTo(cx + 40f, topY)
        canvas.drawPath(p.path, p.stroke)
        canvas.drawArc(cx - 26f, topY - 12f, cx + 26f, topY + 26f, 0f, -180f, false, p.strokeThin)
    }

    private fun drawTieDrape(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCollarBase(canvas, p, 145f, 34f)
        // Wide end on user's right (viewer left: x=122) hanging lower
        p.path.reset()
        p.path.moveTo(132f, 44f)
        p.path.lineTo(122f, 134f)
        p.path.lineTo(132f, 146f)
        p.path.lineTo(142f, 134f)
        p.path.close()
        canvas.drawPath(p.path, p.accentTintFill)
        canvas.drawPath(p.path, p.accentStroke)

        // Narrow end (viewer right: x=166) higher up
        p.path.reset()
        p.path.moveTo(158f, 44f)
        p.path.lineTo(162f, 96f)
        p.path.lineTo(167f, 104f)
        p.path.lineTo(172f, 96f)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)

        // Height difference guide + 30 cm tag
        val nudge = (pulse - 0.5f) * 4f
        canvas.drawLine(176f, 104f, 206f, 104f, p.strokeDashed)
        canvas.drawLine(146f, 146f, 206f, 146f, p.strokeDashed)
        p.drawArrow(canvas, 198f, 106f, 198f, 143f + nudge * 0.4f, p.accentStroke, 6f)
        p.drawPillTag(canvas, 240f, 125f, "+30 cm", p.surfaceFill, p.labelAccent)
    }

    private fun drawTieCross(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCollarBase(canvas, p, 155f, 32f)
        // Narrow vertical base behind
        p.rect.set(150f, 62f, 160f, 132f)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 4f, 4f, p.stroke)

        // Wide blade crossing over front to right, then wrapping behind
        p.path.reset()
        p.path.moveTo(134f, 54f)
        p.path.lineTo(176f, 84f)
        p.path.lineTo(184f, 76f)
        p.path.lineTo(144f, 48f)
        p.path.close()
        canvas.drawPath(p.path, p.accentTintFill)
        canvas.drawPath(p.path, p.accentStroke)

        // Behind return arrow
        val shift = (pulse - 0.5f) * 5f
        p.drawCurvedArrow(canvas, 184f, 82f, 198f, 96f, 128f + shift, 98f, p.strokeDashed, 7f)
        p.drawNumberBadge(canvas, 118f, 52f, "1", p.accentFill, p.labelLight)
        p.drawNumberBadge(canvas, 198f, 94f, "2", p.inkFill, p.labelLight)
    }

    private fun drawTieFrontLoop(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCollarBase(canvas, p, 160f, 34f)
        // Knot core
        p.rect.set(148f, 58f, 172f, 86f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)

        // Narrow stem
        canvas.drawLine(160f, 88f, 160f, 146f, p.strokeThick)

        // Horizontal front wrap sweep
        val sweep = pulse * 6f
        p.rect.set(140f, 64f, 180f, 82f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.accentStroke)
        p.drawArrow(canvas, 198f, 73f, 124f + sweep, 73f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 240f, 73f, "FRONT", p.surfaceFill, p.labelAccent)
    }

    private fun drawTieTuckSlide(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        drawCollarBase(canvas, p, 160f, 30f)
        // Knot band
        p.rect.set(145f, 58f, 175f, 82f)
        canvas.drawRoundRect(p.rect, 7f, 7f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 7f, 7f, p.stroke)

        // Up from behind, then down into front loop
        val dy = (pulse - 0.5f) * 5f
        p.drawCurvedArrow(canvas, 134f, 118f, 128f, 52f, 160f, 44f, p.strokeDashed, 6f)
        p.drawArrow(canvas, 160f, 72f, 160f, 136f + dy, p.accentThickStroke, 8f)

        // Finished blade tip peeking below
        p.path.reset()
        p.path.moveTo(153f, 92f)
        p.path.lineTo(150f, 142f)
        p.path.lineTo(160f, 154f)
        p.path.lineTo(170f, 142f)
        p.path.lineTo(167f, 92f)
        p.path.close()
        canvas.drawPath(p.path, p.accentTintFill)
        canvas.drawPath(p.path, p.accentStroke)
        p.drawNumberBadge(canvas, 122f, 54f, "1", p.inkFill, p.labelLight)
        p.drawNumberBadge(canvas, 186f, 112f, "2", p.accentFill, p.labelLight)
    }

    private fun drawButtonThreadKnot(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Needle eye closeup on left
        p.path.reset()
        p.path.moveTo(64f, 84f)
        p.path.lineTo(164f, 84f)
        p.path.lineTo(188f, 90f)
        p.path.lineTo(164f, 96f)
        p.path.lineTo(64f, 96f)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        // Eye hole
        canvas.drawOval(76f, 87f, 102f, 93f, p.mutedFill)
        canvas.drawOval(76f, 87f, 102f, 93f, p.strokeThin)

        // Doubled thread through eye to double knot on right
        val wiggle = (pulse - 0.5f) * 3f
        p.path.reset()
        p.path.moveTo(89f, 89f)
        p.path.quadTo(150f, 54f + wiggle, 234f, 82f)
        canvas.drawPath(p.path, p.accentStroke)

        p.path.reset()
        p.path.moveTo(89f, 91f)
        p.path.quadTo(150f, 126f - wiggle, 234f, 92f)
        canvas.drawPath(p.path, p.accentStroke)

        // Double knot bulb
        canvas.drawCircle(238f, 87f, 7f, p.accentFill)
        canvas.drawCircle(247f, 87f, 6f, p.accentFill)
        p.drawPillTag(canvas, 244f, 122f, "2x KNOT", p.surfaceFill, p.labelAccent)
    }

    private fun drawButtonAnchorUnder(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Horizontal fabric cross section
        p.rect.set(52f, 92f, 268f, 110f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)

        // Button sitting on top
        p.rect.set(122f, 72f, 198f, 86f)
        canvas.drawRoundRect(p.rect, 7f, 7f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 7f, 7f, p.stroke)

        // Hidden knot below fabric
        canvas.drawCircle(142f, 116f, 5.5f, p.accentFill)
        val rise = (pulse - 0.5f) * 6f
        p.drawArrow(canvas, 142f, 142f + rise, 142f, 44f + rise, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 224f, 134f, "INSIDE", p.surfaceFill, p.labelInk)
    }

    private fun drawButtonCrossStitch(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Top-down button
        canvas.drawCircle(160f, 90f, 48f, p.surfaceFill)
        canvas.drawCircle(160f, 90f, 48f, p.stroke)
        canvas.drawCircle(160f, 90f, 38f, p.strokeThin)

        val holes = listOf(146f to 76f, 174f to 76f, 146f to 104f, 174f to 104f)
        holes.forEach { (hx, hy) ->
            canvas.drawCircle(hx, hy, 5f, p.mutedFill)
            canvas.drawCircle(hx, hy, 5f, p.strokeThin)
        }

        // Toothpick spacer sliding diagonally underneath X
        val shift = (pulse - 0.5f) * 4f
        canvas.drawLine(82f, 90f + shift, 238f, 90f + shift, p.cautionFill)
        canvas.drawLine(82f, 90f + shift, 238f, 90f + shift, p.strokeThin)

        // Crisp copper X stitch
        canvas.drawLine(146f, 76f, 174f, 104f, p.accentThickStroke)
        canvas.drawLine(174f, 76f, 146f, 104f, p.accentThickStroke)
        p.drawPillTag(canvas, 246f, 52f, "4-5x", p.surfaceFill, p.labelAccent)
    }

    private fun drawButtonWrapShank(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Side view: fabric at bottom, button at top, shank stem in between
        p.rect.set(56f, 122f, 264f, 138f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.mutedFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.stroke)

        p.rect.set(112f, 46f, 208f, 64f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)

        // Vertical stem + horizontal coil wraps
        canvas.drawLine(152f, 64f, 152f, 122f, p.stroke)
        canvas.drawLine(168f, 64f, 168f, 122f, p.stroke)
        for (i in 0..3) {
            val wy = 78f + i * 9f
            canvas.drawLine(146f, wy, 174f, wy + 2f, p.accentThickStroke)
        }
        val wiggle = (pulse - 0.5f) * 5f
        p.drawCurvedArrow(canvas, 186f, 82f, 212f + wiggle, 96f, 186f, 110f, p.accentStroke, 6f)
        p.drawPillTag(canvas, 242f, 96f, "4x WRAP", p.surfaceFill, p.labelAccent)
    }

    private fun drawIronCollar(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Flat spread shirt collar band
        p.path.reset()
        p.path.moveTo(64f, 110f)
        p.path.lineTo(96f, 56f)
        p.path.quadTo(160f, 68f, 224f, 56f)
        p.path.lineTo(256f, 110f)
        p.path.quadTo(160f, 126f, 64f, 110f)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)

        val sweep = (pulse - 0.5f) * 8f
        p.drawArrow(canvas, 88f, 88f, 144f + sweep, 92f, p.accentThickStroke, 7f)
        p.drawArrow(canvas, 232f, 88f, 176f - sweep, 92f, p.accentThickStroke, 7f)
        p.drawPillTag(canvas, 160f, 144f, "TIPS -> CENTER", p.surfaceFill, p.labelInk)
    }

    private fun drawIronCuffsSleeves(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Flat sleeve body + open cuff
        p.path.reset()
        p.path.moveTo(56f, 62f)
        p.path.lineTo(206f, 70f)
        p.path.lineTo(206f, 118f)
        p.path.lineTo(56f, 128f)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)

        // Open cuff rectangle
        p.rect.set(206f, 66f, 256f, 122f)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.accentTintFill)
        canvas.drawRoundRect(p.rect, 6f, 6f, p.accentStroke)

        val glide = (pulse - 0.5f) * 14f
        p.drawArrow(canvas, 84f, 96f, 184f + glide, 96f, p.accentThickStroke, 7f)
        p.drawNumberBadge(canvas, 231f, 94f, "1", p.accentFill, p.labelLight)
        p.drawNumberBadge(canvas, 126f, 52f, "2", p.inkFill, p.labelLight)
    }

    private fun drawIronBackFront(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Shirt front placket with 3 buttons
        p.rect.set(92f, 34f, 228f, 146f)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 14f, 14f, p.stroke)
        canvas.drawLine(160f, 34f, 160f, 146f, p.strokeThin)

        val ys = listOf(58f, 92f, 126f)
        ys.forEach { by ->
            canvas.drawCircle(160f, by, 6f, p.mutedFill)
            canvas.drawCircle(160f, by, 6f, p.strokeThin)
        }

        // Small iron tip weaving around middle button + cross over plastic button
        val weave = (pulse - 0.5f) * 6f
        p.path.reset()
        p.path.moveTo(126f, 52f)
        p.path.quadTo(120f + weave, 92f, 134f, 128f)
        canvas.drawPath(p.path, p.accentThickStroke)
        p.drawCrossCircle(canvas, 198f, 92f, 11f)
        canvas.drawLine(167f, 92f, 186f, 92f, p.strokeDashed)
    }

    private fun drawIronHangUnplug(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Hanger + hung shirt silhouette on left
        canvas.drawArc(100f, 32f, 120f, 52f, 180f, 180f, false, p.stroke)
        p.path.reset()
        p.path.moveTo(110f, 52f)
        p.path.lineTo(62f, 76f)
        p.path.lineTo(158f, 76f)
        p.path.close()
        canvas.drawPath(p.path, p.stroke)
        p.rect.set(76f, 76f, 144f, 146f)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 8f, 8f, p.stroke)
        canvas.drawCircle(110f, 88f, 4f, p.accentFill)

        // Unplugged socket on right
        p.rect.set(222f, 64f, 262f, 108f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)
        canvas.drawCircle(235f, 86f, 3f, p.inkFill)
        canvas.drawCircle(249f, 86f, 3f, p.inkFill)

        val pull = pulse * 6f
        p.drawArrow(canvas, 214f, 86f, 184f - pull, 86f, p.accentThickStroke, 7f)
        p.drawCheckCircle(canvas, 242f, 132f, 11f)
    }

    private fun drawLaundrySort(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        val bx = listOf(76f, 160f, 244f)
        val labels = listOf("WHITE", "DARK", "COLOR")
        val fills = listOf(p.surfaceFill, p.inkFill, p.accentTintFill)
        val textPaints = listOf(p.labelInk, p.labelLight, p.labelAccent)

        for (i in 0..2) {
            val lift = if (i == 1) (pulse - 0.5f) * 3f else 0f
            p.rect.set(bx[i] - 32f, 66f + lift, bx[i] + 32f, 128f + lift)
            canvas.drawRoundRect(p.rect, 12f, 12f, fills[i])
            canvas.drawRoundRect(p.rect, 12f, 12f, p.stroke)
            canvas.drawText(labels[i], bx[i], 101f + lift, textPaints[i])
        }
        p.drawPillTag(canvas, 160f, 38f, "EMPTY POCKETS FIRST", p.surfaceFill, p.labelInk)
    }

    private fun drawLaundryTags(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Left symbol: wash tub 30C
        p.path.reset()
        p.path.moveTo(64f, 62f)
        p.path.lineTo(74f, 110f)
        p.path.lineTo(136f, 110f)
        p.path.lineTo(146f, 62f)
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        canvas.drawLine(68f, 76f, 142f, 76f, p.accentStroke)
        canvas.drawText("30 C", 105f, 98f, p.labelAccent)
        p.drawPillTag(canvas, 105f, 134f, "COLD WASH", p.surfaceFill, p.labelInk)

        // Right symbol: hand in tub (hand wash only)
        val dip = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(174f, 62f)
        p.path.lineTo(184f, 110f)
        p.path.lineTo(246f, 110f)
        p.path.lineTo(256f, 62f)
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        canvas.drawLine(178f, 76f, 252f, 76f, p.strokeThin)
        // Stylized hand dipping
        canvas.drawLine(215f, 44f + dip, 215f, 92f + dip, p.accentThickStroke)
        canvas.drawCircle(215f, 92f + dip, 8f, p.accentTintFill)
        canvas.drawCircle(215f, 92f + dip, 8f, p.accentStroke)
        p.drawPillTag(canvas, 215f, 134f, "HAND WASH", p.surfaceFill, p.labelAccent)
    }

    private fun drawLaundryDrumCap(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        // Washer drum circle on left
        canvas.drawCircle(116f, 90f, 48f, p.surfaceFill)
        canvas.drawCircle(116f, 90f, 48f, p.stroke)
        // 3/4 fill arc
        p.rect.set(78f, 52f, 154f, 128f)
        canvas.drawArc(p.rect, -20f, 220f, true, p.accentTintFill)
        canvas.drawArc(p.rect, -20f, 220f, false, p.accentStroke)
        p.drawPillTag(canvas, 116f, 90f, "MAX 3/4", p.surfaceFill, p.labelInk)

        // Single detergent cap on right
        val pour = (pulse - 0.5f) * 4f
        p.path.reset()
        p.path.moveTo(206f, 64f + pour)
        p.path.lineTo(246f, 64f + pour)
        p.path.lineTo(240f, 102f + pour)
        p.path.lineTo(212f, 102f + pour)
        p.path.close()
        canvas.drawPath(p.path, p.surfaceFill)
        canvas.drawPath(p.path, p.stroke)
        canvas.drawLine(211f, 84f + pour, 241f, 84f + pour, p.accentThickStroke)
        p.drawPillTag(canvas, 226f, 130f, "1 CAP", p.surfaceFill, p.labelAccent)
    }

    private fun drawLaundryShakeHang(canvas: Canvas, p: DiagramPalette, pulse: Float) {
        val wave = (pulse - 0.5f) * 8f
        // Hanger hook + shoulders
        canvas.drawArc(150f, 28f, 170f, 48f, 180f, 180f, false, p.stroke)
        p.path.reset()
        p.path.moveTo(160f, 48f)
        p.path.lineTo(104f, 76f)
        p.path.lineTo(216f, 76f)
        p.path.close()
        canvas.drawPath(p.path, p.stroke)

        // Shirt body
        p.rect.set(116f, 76f, 204f, 146f)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.surfaceFill)
        canvas.drawRoundRect(p.rect, 10f, 10f, p.stroke)

        // Shake arcs on both sides
        p.drawCurvedArrow(canvas, 78f, 92f + wave, 64f, 112f, 80f, 132f, p.accentStroke, 6f)
        p.drawCurvedArrow(canvas, 242f, 92f - wave, 256f, 112f, 240f, 132f, p.accentStroke, 6f)
        p.drawCheckCircle(canvas, 160f, 112f, 12f)
    }
}
