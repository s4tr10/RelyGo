package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import com.example.finalproject_pemrogramanmobile.network.GeminiMentorClient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MentorTriageTest {

    @Test
    fun parsesTriageTagAndStripsFirstLine() {
        val (triage, body) = GeminiMentorClient.parseTriageAndBody(
            "[TRIAGE:SAFE_DIY]\n1. Grab a dry cloth.\n2. Turn lefty-loosey."
        )
        assertEquals(SafetyTriage.SAFE_DIY, triage)
        assertEquals("1. Grab a dry cloth.\n2. Turn lefty-loosey.", body)
    }

    @Test
    fun parsesSameLineAndMarkdownWrappedTriageTagsCleanly() {
        val (triageInline, bodyInline) = GeminiMentorClient.parseTriageAndBody(
            "**[TRIAGE:CALL_A_PRO]** Stop immediately.\nCall a licensed electrician."
        )
        assertEquals(SafetyTriage.CALL_A_PRO, triageInline)
        assertEquals("Stop immediately.\nCall a licensed electrician.", bodyInline)

        val (triageCode, bodyCode) = GeminiMentorClient.parseTriageAndBody(
            "`[TRIAGE:SAFE_DIY]` Check the tag first."
        )
        assertEquals(SafetyTriage.SAFE_DIY, triageCode)
        assertEquals("Check the tag first.", bodyCode)
    }

    @Test
    fun defaultsMissingTagToUseCaution() {
        val (triage, body) = GeminiMentorClient.parseTriageAndBody("Be careful around the valve.")
        assertEquals(SafetyTriage.USE_CAUTION, triage)
        assertEquals("Be careful around the valve.", body)
    }

    @Test
    fun safetyGuardrailOverridesToCallAProOnHighRiskPrompts() {
        assertEquals(
            SafetyTriage.CALL_A_PRO,
            GeminiMentorClient.enforceSafetyGuardrail("I smell gas near my stove", SafetyTriage.SAFE_DIY)
        )
        assertEquals(
            SafetyTriage.CALL_A_PRO,
            GeminiMentorClient.enforceSafetyGuardrail("Bau gas di dapur", SafetyTriage.USE_CAUTION)
        )
        assertEquals(
            SafetyTriage.CALL_A_PRO,
            GeminiMentorClient.enforceSafetyGuardrail("Stopkontak korsleting dan keluar percikan", SafetyTriage.SAFE_DIY)
        )
        assertEquals(
            SafetyTriage.CALL_A_PRO,
            GeminiMentorClient.enforceSafetyGuardrail("Outlet is sparking loudly", SafetyTriage.SAFE_DIY)
        )
        assertEquals(
            SafetyTriage.CALL_A_PRO,
            GeminiMentorClient.enforceSafetyGuardrail("Ada yang kesetrum di kamar mandi", SafetyTriage.SAFE_DIY)
        )
        assertEquals(
            SafetyTriage.SAFE_DIY,
            GeminiMentorClient.enforceSafetyGuardrail("How to tie a necktie", SafetyTriage.SAFE_DIY)
        )
    }

    @Test
    fun offlineFallbackGivesPracticalBilingualStepsAndNeverMislabelsUnknownAsSafe() {
        val laundryReply = GeminiMentorClient.buildLocalFallbackReply(
            userPrompt = "How do I wash a shirt without shrinking it?",
            language = AppLanguage.ENGLISH,
            safeGuard = SafetyTriage.SAFE_DIY,
            isServerBusy = true
        )
        assertEquals(SafetyTriage.SAFE_DIY, laundryReply.triage)
        assertTrue(laundryReply.text.contains("cold water"))
        assertFalse(laundryReply.text.contains("high demand"))

        val boltReply = GeminiMentorClient.buildLocalFallbackReply(
            userPrompt = "Putar ke arah mana buat kendurin baut macet?",
            language = AppLanguage.INDONESIAN,
            safeGuard = SafetyTriage.SAFE_DIY,
            isServerBusy = true
        )
        assertTrue(boltReply.text.contains("jarum jam"))
        assertTrue(boltReply.text.contains("padat"))

        val riskReply = GeminiMentorClient.buildLocalFallbackReply(
            userPrompt = "Bau gas di dapur",
            language = AppLanguage.INDONESIAN,
            safeGuard = SafetyTriage.CALL_A_PRO,
            isServerBusy = true
        )
        assertEquals(SafetyTriage.CALL_A_PRO, riskReply.triage)
        assertTrue(riskReply.text.contains("Sekitar"))

        val genericOffline = GeminiMentorClient.buildLocalFallbackReply(
            userPrompt = "My refrigerator smells strange",
            language = AppLanguage.ENGLISH,
            safeGuard = SafetyTriage.SAFE_DIY,
            isServerBusy = false
        )
        assertEquals(SafetyTriage.USE_CAUTION, genericOffline.triage)
        assertTrue(genericOffline.isOfflineOrMissingKey)

        val configErr = GeminiMentorClient.buildLocalFallbackReply(
            userPrompt = "tes",
            language = AppLanguage.INDONESIAN,
            safeGuard = SafetyTriage.SAFE_DIY,
            isServerBusy = false,
            isConfigError = true
        )
        assertEquals(SafetyTriage.USE_CAUTION, configErr.triage)
        assertTrue(configErr.text.contains("konfigurasi"))
    }

    @Test
    fun buildConversationTurnsPreservesAlternationAndPhotoNote() {
        val history = listOf(
            ChatMessage(id = "1", isUser = true, text = "Baut ini macet", imagePath = "/tmp/bolt.jpg"),
            ChatMessage(id = "2", isUser = false, text = "Putar ke kiri perlahan."),
            ChatMessage(id = "3", isUser = true, text = "Sudah kucoba masih keras.")
        )
        val turns = GeminiMentorClient.buildConversationTurns(
            history = history,
            currentPrompt = "Boleh pakai minyak pelumas?"
        )
        assertEquals(3, turns.size)
        assertEquals("user", turns[0].role)
        assertTrue(turns[0].text.contains("[Photo attached]"))
        assertEquals("model", turns[1].role)
        assertEquals("user", turns[2].role)
        assertTrue(turns[2].text.contains("Sudah kucoba masih keras."))
        assertTrue(turns[2].text.contains("Boleh pakai minyak pelumas?"))
    }

    @Test
    fun buildConversationTurnsDropsLeadingModelAndTruncatesLongMessages() {
        val longText = "a".repeat(1500)
        val history = listOf(
            ChatMessage(id = "0", isUser = false, text = "Orphan model greeting"),
            ChatMessage(id = "1", isUser = true, text = longText),
            ChatMessage(id = "2", isUser = false, text = "Short answer")
        )
        val turns = GeminiMentorClient.buildConversationTurns(
            history = history,
            currentPrompt = "Follow up"
        )
        assertEquals(3, turns.size)
        assertEquals("user", turns[0].role)
        assertEquals(1200, turns[0].text.length)
        assertEquals("model", turns[1].role)
        assertEquals("user", turns[2].role)
        assertEquals("Follow up", turns[2].text)

        val singleTurn = GeminiMentorClient.buildConversationTurns(emptyList(), "Hello")
        assertEquals(1, singleTurn.size)
        assertEquals("user", singleTurn[0].role)
        assertEquals("Hello", singleTurn[0].text)
    }

    @Test
    fun modelPoolPrioritizesStreamlinedLiveGeminiModels() {
        val models = GeminiMentorClient.configuredModels()
        assertEquals(4, models.size)
        assertEquals("gemini-4-hydrogen", models[0])
        assertEquals("gemini-3-flash-preview", models[1])
        assertEquals("gemini-3.5-flash-lite", models[2])
        assertEquals("gemini-flash-latest", models[3])
    }
}
