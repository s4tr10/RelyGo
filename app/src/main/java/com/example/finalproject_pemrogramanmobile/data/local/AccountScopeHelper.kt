package com.example.finalproject_pemrogramanmobile.data.local

import java.util.Locale

/**
 * Pure-Kotlin helper that validates usernames and isolates persisted user data per account.
 */
object AccountScopeHelper {

    private val USERNAME_REGEX = Regex("^[a-z0-9._-]{3,32}$")

    fun isValidUsername(username: String): Boolean {
        val clean = username.trim().lowercase(Locale.US)
        return USERNAME_REGEX.matches(clean)
    }

    fun normalizeScope(isGuest: Boolean, currentUsername: String): String {
        if (isGuest) return "guest"
        val clean = currentUsername.trim().lowercase(Locale.US)
        if (clean.isEmpty()) return "guest"
        val sanitized = clean.replace(Regex("[^a-z0-9._-]"), "_")
        return "user_$sanitized"
    }

    fun scopedKey(baseKey: String, scope: String): String = "acct_${scope}_${baseKey}"
}
