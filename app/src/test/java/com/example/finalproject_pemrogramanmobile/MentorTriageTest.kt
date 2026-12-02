package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import com.example.finalproject_pemrogramanmobile.network.GeminiMentorClient
import org.junit.Assert.assertEquals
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
            GeminiMentorClient.enforceSafetyGuardrail("My brakes failed on the hill", SafetyTriage.SAFE_DIY)
        )
        assertEquals(
            SafetyTriage.SAFE_DIY,
            GeminiMentorClient.enforceSafetyGuardrail("How to tie a necktie", SafetyTriage.SAFE_DIY)
        )
    }
}
