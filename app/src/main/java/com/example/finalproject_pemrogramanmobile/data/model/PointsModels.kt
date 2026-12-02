package com.example.finalproject_pemrogramanmobile.data.model

import java.text.NumberFormat
import java.util.Locale

enum class PointActionType {
    DAILY_CHECKIN,
    GUIDE_COMPLETE_FIRST,
    GUIDE_PRACTICE,
    TOOL_USED,
    MENTOR_ASKED,
    REMINDER_SAVED
}

data class PointTransaction(
    val id: String,
    val type: PointActionType,
    val label: String,
    val points: Int,
    val timestampMillis: Long
)

data class PointsAwardOutcome(
    val awardedPoints: Int,
    val newTotal: Int,
    val transaction: PointTransaction?,
    val updatedDailyCounts: Map<String, Int>
)

object PointsRules {

    fun pointsFor(type: PointActionType): Int = when (type) {
        PointActionType.DAILY_CHECKIN -> 15
        PointActionType.GUIDE_COMPLETE_FIRST -> 50
        PointActionType.GUIDE_PRACTICE -> 15
        PointActionType.TOOL_USED -> 10
        PointActionType.MENTOR_ASKED -> 10
        PointActionType.REMINDER_SAVED -> 10
    }

    fun dailyCapFor(type: PointActionType): Int = when (type) {
        PointActionType.MENTOR_ASKED -> 3
        PointActionType.REMINDER_SAVED -> 3
        else -> 1
    }

    fun evaluateAward(
        currentTotal: Int,
        type: PointActionType,
        dedupKey: String,
        label: String,
        dailyCounts: Map<String, Int>,
        nowMillis: Long,
        id: String
    ): PointsAwardOutcome {
        val currentCount = dailyCounts[dedupKey] ?: 0
        if (currentCount >= dailyCapFor(type)) {
            return PointsAwardOutcome(
                awardedPoints = 0,
                newTotal = currentTotal,
                transaction = null,
                updatedDailyCounts = dailyCounts
            )
        }
        val pts = pointsFor(type)
        val newTotal = currentTotal + pts
        val updated = dailyCounts.toMutableMap().apply {
            put(dedupKey, currentCount + 1)
        }
        val tx = PointTransaction(
            id = id,
            type = type,
            label = label,
            points = pts,
            timestampMillis = nowMillis
        )
        return PointsAwardOutcome(
            awardedPoints = pts,
            newTotal = newTotal,
            transaction = tx,
            updatedDailyCounts = updated
        )
    }

    fun formatPointsDisplay(points: Int, hidden: Boolean): String {
        if (hidden) return "\u2022\u2022\u2022\u2022 pts"
        val formatted = NumberFormat.getIntegerInstance(Locale.US).format(points.coerceAtLeast(0))
        return "$formatted pts"
    }

    fun rankTier(points: Int): Int = when {
        points >= 600 -> 3
        points >= 300 -> 2
        points >= 100 -> 1
        else -> 0
    }

    fun greetingPeriod(hourOfDay: Int): Int = when (hourOfDay) {
        in 5..11 -> 0
        in 12..17 -> 1
        else -> 2
    }
}
