package com.example.finalproject_pemrogramanmobile

import com.example.finalproject_pemrogramanmobile.data.local.AccountScopeHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class AccountScopeTest {

    @Test
    fun registeredUserScopeIsTrimmedLowercasedAndSanitized() {
        assertEquals("user_satrio_1", AccountScopeHelper.normalizeScope(false, "  Satrio 1 "))
        assertEquals("user_budi.wijaya", AccountScopeHelper.normalizeScope(false, "Budi.Wijaya"))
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
}
