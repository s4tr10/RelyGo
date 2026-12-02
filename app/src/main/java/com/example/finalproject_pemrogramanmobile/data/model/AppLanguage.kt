package com.example.finalproject_pemrogramanmobile.data.model

enum class AppLanguage(val tag: String, val displayName: String) {
    ENGLISH("en", "English"),
    INDONESIAN("id", "Bahasa Indonesia");

    companion object {
        fun fromTag(tag: String?): AppLanguage {
            return if (tag == "id" || tag == "in") INDONESIAN else ENGLISH
        }
    }
}
