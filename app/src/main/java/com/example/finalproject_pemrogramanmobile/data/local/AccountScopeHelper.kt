package com.example.finalproject_pemrogramanmobile.data.local

import java.util.Locale

/**
 * Pure-Kotlin helper that isolates persisted user data per account on the device.
 */
object AccountScopeHelper {

    fun normalizeScope(isGuest: Boolean, currentUsername: String): String {
        if (isGuest) return "guest"
        val clean = currentUsername.trim().lowercase(Locale.US)
        if (clean.isEmpty()) return "guest"
        val sanitized = clean.replace(Regex("[^a-z0-9._-]"), "_")
        return "user_$sanitized"
    }

    fun scopedKey(baseKey: String, scope: String): String = "acct_${scope}_${baseKey}"
}
