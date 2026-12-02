package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class PointsRulesTest {

    @Test
    fun dailyCheckInAwards15OnceAndCapsDuplicate() {
        val first = PointsRules.evaluateAward(
            currentTotal = 0,
            type = PointActionType.DAILY_CHECKIN,
            dedupKey = "daily_checkin",
            label = "Daily check-in",
            dailyCounts = emptyMap(),
            nowMillis = 1000L,
            id = "tx-1"
        )
        assertEquals(15, first.awardedPoints)
        assertEquals(15, first.newTotal)
        assertNotNull(first.transaction)
        assertEquals(1, first.updatedDailyCounts["daily_checkin"])

        val duplicate = PointsRules.evaluateAward(
            currentTotal = first.newTotal,
            type = PointActionType.DAILY_CHECKIN,
            dedupKey = "daily_checkin",
            label = "Daily check-in",
            dailyCounts = first.updatedDailyCounts,
            nowMillis = 2000L,
            id = "tx-2"
        )
        assertEquals(0, duplicate.awardedPoints)
        assertEquals(15, duplicate.newTotal)
        assertNull(duplicate.transaction)
    }

    @Test
    fun guideCompletionAwards50FirstTimeAnd15PracticeWithCap() {
        val firstGuide = PointsRules.evaluateAward(
            currentTotal = 20,
            type = PointActionType.GUIDE_COMPLETE_FIRST,
            dedupKey = "guide_tie",
            label = "Guide: Tie a Tie",
            dailyCounts = emptyMap(),
            nowMillis = 1000L,
            id = "tx-g1"
        )
        assertEquals(50, firstGuide.awardedPoints)
        assertEquals(70, firstGuide.newTotal)

        val practice = PointsRules.evaluateAward(
            currentTotal = firstGuide.newTotal,
            type = PointActionType.GUIDE_PRACTICE,
            dedupKey = "guide_practice_tie",
            label = "Guide: Tie a Tie",
            dailyCounts = firstGuide.updatedDailyCounts,
            nowMillis = 2000L,
            id = "tx-g2"
        )
        assertEquals(15, practice.awardedPoints)
        assertEquals(85, practice.newTotal)

        val repeatPractice = PointsRules.evaluateAward(
            currentTotal = practice.newTotal,
            type = PointActionType.GUIDE_PRACTICE,
            dedupKey = "guide_practice_tie",
            label = "Guide: Tie a Tie",
            dailyCounts = practice.updatedDailyCounts,
            nowMillis = 3000L,
            id = "tx-g3"
        )
        assertEquals(0, repeatPractice.awardedPoints)
        assertEquals(85, repeatPractice.newTotal)
    }

    @Test
    fun mentorAskAwards10UpToThreeTimesDaily() {
        var total = 0
        var counts = emptyMap<String, Int>()
        for (i in 1..3) {
            val res = PointsRules.evaluateAward(
                currentTotal = total,
                type = PointActionType.MENTOR_ASKED,
                dedupKey = "mentor_ask",
                label = "Mentor session",
                dailyCounts = counts,
                nowMillis = i * 1000L,
                id = "m-$i"
            )
            assertEquals(10, res.awardedPoints)
            total = res.newTotal
            counts = res.updatedDailyCounts
        }
        assertEquals(30, total)

        val fourth = PointsRules.evaluateAward(
            currentTotal = total,
            type = PointActionType.MENTOR_ASKED,
            dedupKey = "mentor_ask",
            label = "Mentor session",
            dailyCounts = counts,
            nowMillis = 4000L,
            id = "m-4"
        )
        assertEquals(0, fourth.awardedPoints)
        assertEquals(30, fourth.newTotal)
    }

    @Test
    fun formatsPointsRankTierAndGreetingPeriodCorrectly() {
        assertEquals("1,250 pts", PointsRules.formatPointsDisplay(1250, hidden = false))
        assertEquals("\u2022\u2022\u2022\u2022 pts", PointsRules.formatPointsDisplay(1250, hidden = true))

        assertEquals(0, PointsRules.rankTier(0))
        assertEquals(0, PointsRules.rankTier(99))
        assertEquals(1, PointsRules.rankTier(100))
        assertEquals(2, PointsRules.rankTier(300))
        assertEquals(3, PointsRules.rankTier(600))

        assertEquals(0, PointsRules.greetingPeriod(7))
        assertEquals(1, PointsRules.greetingPeriod(14))
        assertEquals(2, PointsRules.greetingPeriod(21))
        assertEquals(2, PointsRules.greetingPeriod(2))
    }
}
