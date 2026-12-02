package com.example.finalproject_pemrogramanmobile.data.model

enum class SafetyTriage {
    SAFE_DIY,
    USE_CAUTION,
    CALL_A_PRO
}

data class ChatMessage(
    val id: String,
    val isUser: Boolean,
    val text: String,
    val imagePath: String? = null,
    val triage: SafetyTriage? = null,
    val timestampMillis: Long = System.currentTimeMillis()
)
