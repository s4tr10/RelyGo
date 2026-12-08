package com.example.finalproject_pemrogramanmobile.data.local

import android.content.Context
import androidx.appcompat.app.AppCompatDelegate
import com.example.finalproject_pemrogramanmobile.BuildConfig
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import com.example.finalproject_pemrogramanmobile.data.model.ChatMessage
import com.example.finalproject_pemrogramanmobile.data.model.CompletedGuideRecord
import com.example.finalproject_pemrogramanmobile.data.model.MaintenanceReminder
import com.example.finalproject_pemrogramanmobile.data.model.PointActionType
import com.example.finalproject_pemrogramanmobile.data.model.PointTransaction
import com.example.finalproject_pemrogramanmobile.data.model.PointsRules
import com.example.finalproject_pemrogramanmobile.data.model.SafetyTriage
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class AuthResult {
    data object Success : AuthResult()
    data class Error(val reason: AuthErrorReason) : AuthResult()
}

enum class AuthErrorReason {
    EMPTY_NICKNAME,
    EMPTY_USERNAME,
    INVALID_USERNAME,
    SHORT_PASSWORD,
    WRONG_CREDENTIALS,
    USER_EXISTS
}

class AppPreferences(context: Context) {

    private val prefs = context.getSharedPreferences("relygo_prefs", Context.MODE_PRIVATE)

    var hasSelectedLanguage: Boolean
        get() = prefs.getBoolean(KEY_LANG_SELECTED, false)
        set(value) = prefs.edit().putBoolean(KEY_LANG_SELECTED, value).apply()

    var language: AppLanguage
        get() = AppLanguage.fromTag(prefs.getString(KEY_LANGUAGE_TAG, AppLanguage.ENGLISH.tag))
        set(value) = prefs.edit().putString(KEY_LANGUAGE_TAG, value.tag).apply()

    var isLoggedIn: Boolean
        get() = prefs.getBoolean(KEY_LOGGED_IN, false)
        set(value) = prefs.edit().putBoolean(KEY_LOGGED_IN, value).apply()

    var isGuest: Boolean
        get() = prefs.getBoolean(KEY_IS_GUEST, false)
        set(value) = prefs.edit().putBoolean(KEY_IS_GUEST, value).apply()

    var nickname: String
        get() = prefs.getString(KEY_NICKNAME, "") ?: ""
        set(value) = prefs.edit().putString(KEY_NICKNAME, value.trim()).apply()

    var currentUsername: String
        get() = prefs.getString(KEY_CURRENT_USER, "") ?: ""
        set(value) = prefs.edit().putString(KEY_CURRENT_USER, value.trim()).apply()

    var avatarPhotoPath: String
        get() = prefs.getString(KEY_AVATAR_PATH, "") ?: ""
        set(value) = prefs.edit().putString(KEY_AVATAR_PATH, value.trim()).apply()

    var themeMode: String
        get() = prefs.getString(KEY_THEME_MODE, THEME_SYSTEM) ?: THEME_SYSTEM
        set(value) = prefs.edit().putString(KEY_THEME_MODE, value).apply()

    var waveControlEnabled: Boolean
        get() = prefs.getBoolean(KEY_WAVE_ENABLED, true)
        set(value) = prefs.edit().putBoolean(KEY_WAVE_ENABLED, value).apply()

    var autoTtsOnWave: Boolean
        get() = prefs.getBoolean(KEY_AUTO_TTS, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_TTS, value).apply()

    var autoDarkLightBanner: Boolean
        get() = prefs.getBoolean(KEY_AUTO_LIGHT_BANNER, true)
        set(value) = prefs.edit().putBoolean(KEY_AUTO_LIGHT_BANNER, value).apply()

    var relyPoints: Int
        get() = prefs.getInt(scoped(KEY_RELY_POINTS), 0)
        set(value) = prefs.edit().putInt(scoped(KEY_RELY_POINTS), value.coerceAtLeast(0)).apply()

    var hidePointsBalance: Boolean
        get() = prefs.getBoolean(scoped(KEY_HIDE_POINTS), false)
        set(value) = prefs.edit().putBoolean(scoped(KEY_HIDE_POINTS), value).apply()

    init {
        if (isLoggedIn) {
            migrateLegacyUserDataIfNeeded()
        }
    }

    private fun activeScope(): String = AccountScopeHelper.normalizeScope(isGuest, currentUsername)

    private fun scoped(baseKey: String): String = AccountScopeHelper.scopedKey(baseKey, activeScope())

    private fun migrateLegacyUserDataIfNeeded() {
        if (prefs.getBoolean(KEY_LEGACY_MIGRATED, false)) return
        val editor = prefs.edit()

        if (prefs.contains(KEY_RELY_POINTS)) {
            val targetKey = scoped(KEY_RELY_POINTS)
            if (!prefs.contains(targetKey)) {
                editor.putInt(targetKey, prefs.getInt(KEY_RELY_POINTS, 0))
            }
            editor.remove(KEY_RELY_POINTS)
        }

        if (prefs.contains(KEY_HIDE_POINTS)) {
            val targetKey = scoped(KEY_HIDE_POINTS)
            if (!prefs.contains(targetKey)) {
                editor.putBoolean(targetKey, prefs.getBoolean(KEY_HIDE_POINTS, false))
            }
            editor.remove(KEY_HIDE_POINTS)
        }

        val legacyStringKeys = listOf(
            KEY_COMPLETED_JSON,
            KEY_REMINDERS_JSON,
            KEY_CHAT_JSON,
            KEY_POINTS_HISTORY_JSON,
            KEY_POINTS_DAILY_DATE,
            KEY_POINTS_DAILY_COUNTS
        )
        for (legacyKey in legacyStringKeys) {
            if (prefs.contains(legacyKey)) {
                val targetKey = scoped(legacyKey)
                if (!prefs.contains(targetKey)) {
                    editor.putString(targetKey, prefs.getString(legacyKey, null))
                }
                editor.remove(legacyKey)
            }
        }

        editor.putBoolean(KEY_LEGACY_MIGRATED, true).apply()
    }

    fun getEffectiveGeminiApiKey(): String {
        return BuildConfig.DEFAULT_GEMINI_API_KEY.trim()
    }

    fun applyThemeMode() {
        val mode = when (themeMode) {
            THEME_LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
            THEME_DARK -> AppCompatDelegate.MODE_NIGHT_YES
            else -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        }
        AppCompatDelegate.setDefaultNightMode(mode)
    }

    fun createAccount(nicknameInput: String, usernameInput: String, passwordInput: String): AuthResult {
        val cleanNick = nicknameInput.trim().take(48)
        val cleanUser = usernameInput.trim().lowercase(Locale.US)
        if (cleanNick.isEmpty()) return AuthResult.Error(AuthErrorReason.EMPTY_NICKNAME)
        if (cleanUser.isEmpty()) return AuthResult.Error(AuthErrorReason.EMPTY_USERNAME)
        if (!AccountScopeHelper.isValidUsername(cleanUser)) {
            return AuthResult.Error(AuthErrorReason.INVALID_USERNAME)
        }
        if (passwordInput.trim().length < 4) return AuthResult.Error(AuthErrorReason.SHORT_PASSWORD)

        val newScope = AccountScopeHelper.normalizeScope(isGuest = false, currentUsername = cleanUser)
        val accounts = readAccountsArray()
        for (i in 0 until accounts.length()) {
            val obj = accounts.optJSONObject(i) ?: continue
            val existingUser = obj.optString("username").lowercase(Locale.US)
            val existingScope = AccountScopeHelper.normalizeScope(isGuest = false, currentUsername = existingUser)
            if (existingUser == cleanUser || existingScope == newScope) {
                return AuthResult.Error(AuthErrorReason.USER_EXISTS)
            }
        }

        val salt = PasswordHashHelper.generateSalt()
        val newAccount = JSONObject().apply {
            put("username", cleanUser)
            put("nickname", cleanNick)
            put("salt", salt)
            put("passwordHash", PasswordHashHelper.hashPassword(salt, passwordInput))
        }
        accounts.put(newAccount)
        prefs.edit()
            .putString(KEY_ACCOUNTS_JSON, accounts.toString())
            .putBoolean(KEY_LEGACY_MIGRATED, true)
            .apply()

        currentUsername = cleanUser
        nickname = cleanNick
        avatarPhotoPath = ""
        isGuest = false
        isLoggedIn = true
        return AuthResult.Success
    }

    fun signIn(usernameInput: String, passwordInput: String): AuthResult {
        val cleanUser = usernameInput.trim().lowercase(Locale.US)
        if (cleanUser.isEmpty()) return AuthResult.Error(AuthErrorReason.EMPTY_USERNAME)
        if (passwordInput.trim().length < 4) return AuthResult.Error(AuthErrorReason.SHORT_PASSWORD)

        val accounts = readAccountsArray()
        for (i in 0 until accounts.length()) {
            val obj = accounts.optJSONObject(i) ?: continue
            if (obj.optString("username").lowercase(Locale.US) == cleanUser) {
                val salt = obj.optString("salt")
                val expectedHash = obj.optString("passwordHash")
                if (PasswordHashHelper.verifyPassword(salt, passwordInput, expectedHash)) {
                    if (PasswordHashHelper.needsUpgrade(expectedHash)) {
                        val upgradedSalt = PasswordHashHelper.generateSalt()
                        obj.put("salt", upgradedSalt)
                        obj.put("passwordHash", PasswordHashHelper.hashPassword(upgradedSalt, passwordInput))
                        prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply()
                    }
                    currentUsername = cleanUser
                    nickname = obj.optString("nickname", cleanUser)
                    avatarPhotoPath = obj.optString("avatarPath", "")
                    isGuest = false
                    isLoggedIn = true
                    migrateLegacyUserDataIfNeeded()
                    return AuthResult.Success
                }
            }
        }
        return AuthResult.Error(AuthErrorReason.WRONG_CREDENTIALS)
    }

    fun signInAsGuest(defaultName: String) {
        currentUsername = "guest"
        nickname = defaultName
        avatarPhotoPath = ""
        isGuest = true
        isLoggedIn = true
        prefs.edit().putBoolean(KEY_LEGACY_MIGRATED, true).apply()
    }

    fun logout() {
        isLoggedIn = false
        isGuest = false
        currentUsername = ""
        nickname = ""
        avatarPhotoPath = ""
    }

    fun updateAvatarPath(path: String?) {
        val clean = path?.trim().orEmpty()
        avatarPhotoPath = clean
        val username = currentUsername
        if (!isGuest && username.isNotEmpty()) {
            val accounts = readAccountsArray()
            var changed = false
            for (i in 0 until accounts.length()) {
                val obj = accounts.optJSONObject(i) ?: continue
                if (obj.optString("username") == username) {
                    obj.put("avatarPath", clean)
                    changed = true
                    break
                }
            }
            if (changed) {
                prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply()
            }
        }
    }

    fun updateNickname(newNickname: String): Boolean {
        val clean = newNickname.trim()
        if (clean.isEmpty()) return false
        nickname = clean
        val username = currentUsername
        if (!isGuest && username.isNotEmpty()) {
            val accounts = readAccountsArray()
            var changed = false
            for (i in 0 until accounts.length()) {
                val obj = accounts.optJSONObject(i) ?: continue
                if (obj.optString("username") == username) {
                    obj.put("nickname", clean)
                    changed = true
                    break
                }
            }
            if (changed) {
                prefs.edit().putString(KEY_ACCOUNTS_JSON, accounts.toString()).apply()
            }
        }
        return true
    }

    fun recordDailyCheckIn(label: String): Int {
        return awardPoints(PointActionType.DAILY_CHECKIN, "daily_checkin", label)
    }

    fun awardPoints(type: PointActionType, dedupKey: String, label: String): Int {
        val today = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val dailyDateKey = scoped(KEY_POINTS_DAILY_DATE)
        val dailyCountsKey = scoped(KEY_POINTS_DAILY_COUNTS)
        val storedDate = prefs.getString(dailyDateKey, "") ?: ""
        val dailyCounts = if (storedDate == today) readDailyCounts() else emptyMap()
        val now = System.currentTimeMillis()
        val outcome = PointsRules.evaluateAward(
            currentTotal = relyPoints,
            type = type,
            dedupKey = dedupKey,
            label = label,
            dailyCounts = dailyCounts,
            nowMillis = now,
            id = UUID.randomUUID().toString()
        )
        if (outcome.awardedPoints <= 0) {
            if (storedDate != today) {
                prefs.edit()
                    .putString(dailyDateKey, today)
                    .putString(dailyCountsKey, "{}")
                    .apply()
            }
            return 0
        }

        relyPoints = outcome.newTotal
        writeDailyCounts(today, outcome.updatedDailyCounts)
        outcome.transaction?.let { tx ->
            val updatedHistory = listOf(tx) + getPointHistory()
            savePointHistory(updatedHistory.take(30))
        }
        return outcome.awardedPoints
    }

    fun getPointHistory(): List<PointTransaction> {
        val raw = prefs.getString(scoped(KEY_POINTS_HISTORY_JSON), "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<PointTransaction>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val typeName = obj.optString("type", "")
            val type = PointActionType.entries.firstOrNull { it.name == typeName }
                ?: PointActionType.DAILY_CHECKIN
            result.add(
                PointTransaction(
                    id = obj.optString("id"),
                    type = type,
                    label = obj.optString("label"),
                    points = obj.optInt("points"),
                    timestampMillis = obj.optLong("timestampMillis")
                )
            )
        }
        return result.sortedByDescending { it.timestampMillis }
    }

    private fun savePointHistory(list: List<PointTransaction>) {
        val arr = JSONArray()
        list.take(30).forEach { tx ->
            arr.put(JSONObject().apply {
                put("id", tx.id)
                put("type", tx.type.name)
                put("label", tx.label)
                put("points", tx.points)
                put("timestampMillis", tx.timestampMillis)
            })
        }
        prefs.edit().putString(scoped(KEY_POINTS_HISTORY_JSON), arr.toString()).apply()
    }

    private fun readDailyCounts(): Map<String, Int> {
        val raw = prefs.getString(scoped(KEY_POINTS_DAILY_COUNTS), "{}") ?: "{}"
        val obj = runCatching { JSONObject(raw) }.getOrElse { JSONObject() }
        val map = mutableMapOf<String, Int>()
        val keys = obj.keys()
        while (keys.hasNext()) {
            val key = keys.next()
            map[key] = obj.optInt(key, 0)
        }
        return map
    }

    private fun writeDailyCounts(dateStr: String, counts: Map<String, Int>) {
        val obj = JSONObject()
        counts.forEach { (k, v) -> obj.put(k, v) }
        prefs.edit()
            .putString(scoped(KEY_POINTS_DAILY_DATE), dateStr)
            .putString(scoped(KEY_POINTS_DAILY_COUNTS), obj.toString())
            .apply()
    }

    fun getCompletedGuides(): List<CompletedGuideRecord> {
        val raw = prefs.getString(scoped(KEY_COMPLETED_JSON), "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<CompletedGuideRecord>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            result.add(
                CompletedGuideRecord(
                    guideId = obj.optString("guideId"),
                    titleSnapshot = obj.optString("titleSnapshot"),
                    completedAtMillis = obj.optLong("completedAtMillis")
                )
            )
        }
        return result.sortedByDescending { it.completedAtMillis }
    }

    fun markGuideCompleted(guideId: String, titleSnapshot: String) {
        val existing = getCompletedGuides().toMutableList()
        val now = System.currentTimeMillis()
        existing.removeAll { it.guideId == guideId }
        existing.add(0, CompletedGuideRecord(guideId, titleSnapshot, now))
        val arr = JSONArray()
        existing.forEach { record ->
            arr.put(JSONObject().apply {
                put("guideId", record.guideId)
                put("titleSnapshot", record.titleSnapshot)
                put("completedAtMillis", record.completedAtMillis)
            })
        }
        prefs.edit().putString(scoped(KEY_COMPLETED_JSON), arr.toString()).apply()
    }

    fun isGuideCompleted(guideId: String): Boolean {
        return getCompletedGuides().any { it.guideId == guideId }
    }

    fun getReminders(): List<MaintenanceReminder> {
        val raw = prefs.getString(scoped(KEY_REMINDERS_JSON), "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<MaintenanceReminder>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            result.add(
                MaintenanceReminder(
                    id = obj.optString("id"),
                    title = obj.optString("title"),
                    note = obj.optString("note"),
                    loggedAtMillis = obj.optLong("loggedAtMillis"),
                    scheduledAtMillis = obj.optLong("scheduledAtMillis", 0L)
                )
            )
        }
        return sortReminders(result)
    }

    fun addReminder(
        title: String,
        note: String,
        scheduledAtMillis: Long = 0L
    ): MaintenanceReminder {
        val item = MaintenanceReminder(
            id = UUID.randomUUID().toString(),
            title = title.trim(),
            note = note.trim(),
            loggedAtMillis = System.currentTimeMillis(),
            scheduledAtMillis = scheduledAtMillis
        )
        val list = getReminders().toMutableList()
        list.add(0, item)
        saveReminders(list)
        return item
    }

    fun updateReminder(
        id: String,
        title: String,
        note: String,
        scheduledAtMillis: Long
    ): MaintenanceReminder? {
        val list = getReminders().toMutableList()
        val index = list.indexOfFirst { it.id == id }
        if (index < 0) return null
        val updated = list[index].copy(
            title = title.trim(),
            note = note.trim(),
            scheduledAtMillis = scheduledAtMillis
        )
        list[index] = updated
        saveReminders(list)
        return updated
    }

    fun deleteReminder(id: String) {
        val list = getReminders().filterNot { it.id == id }
        saveReminders(list)
    }

    private fun saveReminders(list: List<MaintenanceReminder>) {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(JSONObject().apply {
                put("id", item.id)
                put("title", item.title)
                put("note", item.note)
                put("loggedAtMillis", item.loggedAtMillis)
                put("scheduledAtMillis", item.scheduledAtMillis)
            })
        }
        prefs.edit().putString(scoped(KEY_REMINDERS_JSON), arr.toString()).apply()
    }

    fun getChatHistory(): List<ChatMessage> {
        val raw = prefs.getString(scoped(KEY_CHAT_JSON), "[]") ?: "[]"
        val arr = runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
        val result = mutableListOf<ChatMessage>()
        for (i in 0 until arr.length()) {
            val obj = arr.optJSONObject(i) ?: continue
            val triageName = obj.optString("triage", "")
            val triage = SafetyTriage.entries.firstOrNull { it.name == triageName }
            result.add(
                ChatMessage(
                    id = obj.optString("id"),
                    isUser = obj.optBoolean("isUser"),
                    text = obj.optString("text"),
                    imagePath = obj.optString("imagePath", "").ifEmpty { null },
                    triage = triage,
                    timestampMillis = obj.optLong("timestampMillis")
                )
            )
        }
        return result
    }

    fun saveChatHistory(messages: List<ChatMessage>) {
        val trimmed = messages.takeLast(40)
        val arr = JSONArray()
        trimmed.forEach { msg ->
            arr.put(JSONObject().apply {
                put("id", msg.id)
                put("isUser", msg.isUser)
                put("text", msg.text)
                put("imagePath", msg.imagePath ?: "")
                put("triage", msg.triage?.name ?: "")
                put("timestampMillis", msg.timestampMillis)
            })
        }
        prefs.edit().putString(scoped(KEY_CHAT_JSON), arr.toString()).apply()
    }

    private fun readAccountsArray(): JSONArray {
        val raw = prefs.getString(KEY_ACCOUNTS_JSON, "[]") ?: "[]"
        return runCatching { JSONArray(raw) }.getOrElse { JSONArray() }
    }

    companion object {
        const val THEME_SYSTEM = "system"
        const val THEME_LIGHT = "light"
        const val THEME_DARK = "dark"

        private const val KEY_LANG_SELECTED = "lang_selected"
        private const val KEY_LANGUAGE_TAG = "lang_tag"
        private const val KEY_LOGGED_IN = "logged_in"
        private const val KEY_IS_GUEST = "is_guest"
        private const val KEY_NICKNAME = "nickname"
        private const val KEY_CURRENT_USER = "current_user"
        private const val KEY_AVATAR_PATH = "avatar_photo_path"
        private const val KEY_ACCOUNTS_JSON = "accounts_json"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_WAVE_ENABLED = "wave_enabled"
        private const val KEY_AUTO_TTS = "auto_tts"
        private const val KEY_AUTO_LIGHT_BANNER = "auto_light_banner"
        private const val KEY_COMPLETED_JSON = "completed_json"
        private const val KEY_REMINDERS_JSON = "reminders_json"
        private const val KEY_CHAT_JSON = "chat_json"
        private const val KEY_RELY_POINTS = "rely_points"
        private const val KEY_HIDE_POINTS = "hide_points"
        private const val KEY_POINTS_HISTORY_JSON = "points_history_json"
        private const val KEY_POINTS_DAILY_DATE = "points_daily_date"
        private const val KEY_POINTS_DAILY_COUNTS = "points_daily_counts"
        private const val KEY_LEGACY_MIGRATED = "acct_legacy_migrated_v1"

        fun sortReminders(
            list: List<MaintenanceReminder>,
            nowMillis: Long = System.currentTimeMillis()
        ): List<MaintenanceReminder> {
            val upcoming = list
                .filter { it.scheduledAtMillis > nowMillis }
                .sortedBy { it.scheduledAtMillis }
            val pastOrUnscheduled = list
                .filter { it.scheduledAtMillis <= nowMillis }
                .sortedByDescending { maxOf(it.scheduledAtMillis, it.loggedAtMillis) }
            return upcoming + pastOrUnscheduled
        }
    }
}
