package com.example.finalproject_pemrogramanmobile.data.model

enum class GuideCategory {
    DAILY_LOOK,
    HOME,
    ROAD,
    HELP
}

enum class SensorToolType {
    SLOPE_LEVEL,
    WALL_SCANNER,
    WORK_LIGHT,
    SOUND_CHECK,
    WAVE_CONTROL
}

enum class SlopeToolMode {
    ROAD_SLOPE,
    SPIRIT_LEVEL
}

data class GuideStep(
    val stepNumber: Int,
    val titleEn: String,
    val titleId: String,
    val instructionEn: String,
    val instructionId: String,
    val tipEn: String,
    val tipId: String,
    val toolType: SensorToolType? = null,
    val toolActionLabelEn: String? = null,
    val toolActionLabelId: String? = null,
    val slopeMode: SlopeToolMode? = null,
    val needsWorkLight: Boolean = false
) {
    fun requiresWorkLight(): Boolean = needsWorkLight || toolType == SensorToolType.WORK_LIGHT
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) titleId else titleEn
    fun instruction(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) instructionId else instructionEn
    fun tip(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) tipId else tipEn
    fun toolActionLabel(lang: AppLanguage): String? =
        if (lang == AppLanguage.INDONESIAN) toolActionLabelId else toolActionLabelEn
}

data class GuideItem(
    val id: String,
    val category: GuideCategory,
    val titleEn: String,
    val titleId: String,
    val summaryEn: String,
    val summaryId: String,
    val minutes: Int,
    val difficultyEn: String,
    val difficultyId: String,
    val toolsNeededEn: List<String>,
    val toolsNeededId: List<String>,
    val safetyNoteEn: String,
    val safetyNoteId: String,
    val completionPraiseEn: String,
    val completionPraiseId: String,
    val supportsReminder: Boolean = false,
    val defaultReminderTitleEn: String = "",
    val defaultReminderTitleId: String = "",
    val defaultReminderNoteEn: String = "",
    val defaultReminderNoteId: String = "",
    val steps: List<GuideStep>
) {
    fun title(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) titleId else titleEn
    fun summary(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) summaryId else summaryEn
    fun difficulty(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) difficultyId else difficultyEn
    fun toolsNeeded(lang: AppLanguage): List<String> = if (lang == AppLanguage.INDONESIAN) toolsNeededId else toolsNeededEn
    fun safetyNote(lang: AppLanguage): String = if (lang == AppLanguage.INDONESIAN) safetyNoteId else safetyNoteEn
    fun completionPraise(lang: AppLanguage): String =
        if (lang == AppLanguage.INDONESIAN) completionPraiseId else completionPraiseEn
    fun defaultReminderTitle(lang: AppLanguage): String =
        if (lang == AppLanguage.INDONESIAN) defaultReminderTitleId else defaultReminderTitleEn
    fun defaultReminderNote(lang: AppLanguage): String =
        if (lang == AppLanguage.INDONESIAN) defaultReminderNoteId else defaultReminderNoteEn
}

data class CompletedGuideRecord(
    val guideId: String,
    val titleSnapshot: String,
    val completedAtMillis: Long
)

data class MaintenanceReminder(
    val id: String,
    val title: String,
    val note: String,
    val loggedAtMillis: Long,
    val scheduledAtMillis: Long = 0L
)
