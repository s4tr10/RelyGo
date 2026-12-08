package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.local.AccountScopeHelper
import com.example.finalproject_pemrogramanmobile.data.local.AppPreferences
import com.example.finalproject_pemrogramanmobile.data.local.PasswordHashHelper
import com.example.finalproject_pemrogramanmobile.data.model.MaintenanceReminder
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.security.MessageDigest

class AccountScopeTest {

    @Test
    fun registeredUserScopeIsTrimmedLowercasedAndSanitized() {
        assertEquals("user_satrio_1", AccountScopeHelper.normalizeScope(false, "  Satrio 1 "))
        assertEquals("user_budi.wijaya", AccountScopeHelper.normalizeScope(false, "Budi.Wijaya"))
    }

    @Test
    fun usernameValidationPreventsPunctuationScopeCollisions() {
        assertTrue(AccountScopeHelper.isValidUsername("satrio.dev-1"))
        assertTrue(AccountScopeHelper.isValidUsername("  Satrio_01 "))
        assertFalse(AccountScopeHelper.isValidUsername("ab"))
        assertFalse(AccountScopeHelper.isValidUsername("john doe"))
        assertFalse(AccountScopeHelper.isValidUsername("alex@1"))
        assertFalse(AccountScopeHelper.isValidUsername("alex#1"))
    }

    @Test
    fun pbkdf2PasswordHashingVerifiesCorrectlyAndSupportsLegacyUpgrade() {
        val saltA = PasswordHashHelper.generateSalt()
        val saltB = PasswordHashHelper.generateSalt()
        assertNotEquals(saltA, saltB)

        val hash = PasswordHashHelper.hashPassword(saltA, "RelyGo!2026")
        assertTrue(hash.startsWith("pbkdf2_sha256:65536:"))
        assertFalse(PasswordHashHelper.needsUpgrade(hash))
        assertTrue(PasswordHashHelper.verifyPassword(saltA, "RelyGo!2026", hash))
        assertFalse(PasswordHashHelper.verifyPassword(saltA, "wrongpass", hash))
        assertFalse(PasswordHashHelper.verifyPassword(saltB, "RelyGo!2026", hash))

        val legacySalt = "abcd1234"
        val legacyDigest = MessageDigest.getInstance("SHA-256")
            .digest("$legacySalt:secret99".toByteArray(Charsets.UTF_8))
            .joinToString("") { "%02x".format(it) }
        assertTrue(PasswordHashHelper.needsUpgrade(legacyDigest))
        assertTrue(PasswordHashHelper.verifyPassword(legacySalt, "secret99", legacyDigest))
        assertFalse(PasswordHashHelper.verifyPassword(legacySalt, "wrong", legacyDigest))
    }

    @Test
    fun guestScopeNeverCollidesWithRegisteredUserNamedGuest() {
        val guestScope = AccountScopeHelper.normalizeScope(isGuest = true, currentUsername = "guest")
        val namedUserScope = AccountScopeHelper.normalizeScope(isGuest = false, currentUsername = "guest")
        assertEquals("guest", guestScope)
        assertEquals("user_guest", namedUserScope)
        assertNotEquals(guestScope, namedUserScope)
    }

    @Test
    fun blankUsernameFallsBackToGuestScope() {
        assertEquals("guest", AccountScopeHelper.normalizeScope(isGuest = false, currentUsername = "   "))
    }

    @Test
    fun scopedKeysAreDistinctAcrossAccounts() {
        val keyA = AccountScopeHelper.scopedKey("rely_points", AccountScopeHelper.normalizeScope(false, "alice"))
        val keyB = AccountScopeHelper.scopedKey("rely_points", AccountScopeHelper.normalizeScope(false, "bob"))
        val keyGuest = AccountScopeHelper.scopedKey("rely_points", AccountScopeHelper.normalizeScope(true, ""))

        assertNotEquals(keyA, keyB)
        assertNotEquals(keyA, keyGuest)
        assertNotEquals(keyB, keyGuest)
    }

    @Test
    fun sortRemindersOrdersUpcomingSoonestFirstThenPastNewestFirst() {
        val now = 1_000_000L
        val pastOlder = MaintenanceReminder("1", "Old", "", loggedAtMillis = 100L, scheduledAtMillis = 500_000L)
        val upcomingLater = MaintenanceReminder("2", "Next Week", "", loggedAtMillis = 200L, scheduledAtMillis = 2_000_000L)
        val upcomingSoon = MaintenanceReminder("3", "Soon", "", loggedAtMillis = 300L, scheduledAtMillis = 1_100_000L)
        val pastNewer = MaintenanceReminder("4", "Recent Past", "", loggedAtMillis = 400L, scheduledAtMillis = 900_000L)

        val sorted = AppPreferences.sortReminders(
            listOf(pastOlder, upcomingLater, upcomingSoon, pastNewer),
            nowMillis = now
        )
        assertEquals(listOf("3", "2", "4", "1"), sorted.map { it.id })
    }
}
