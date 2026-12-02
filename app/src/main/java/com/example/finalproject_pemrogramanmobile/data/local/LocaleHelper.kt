package com.example.finalproject_pemrogramanmobile.data.local

import android.content.Context
import android.content.res.Configuration
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import com.example.finalproject_pemrogramanmobile.data.model.AppLanguage
import java.util.Locale

object LocaleHelper {

    fun applyAppLanguage(language: AppLanguage) {
        val locales = LocaleListCompat.forLanguageTags(language.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    fun wrapContext(base: Context, language: AppLanguage): Context {
        val locale = if (language == AppLanguage.INDONESIAN) {
            Locale.forLanguageTag("id-ID")
        } else {
            Locale.ENGLISH
        }
        Locale.setDefault(locale)
        val config = Configuration(base.resources.configuration)
        config.setLocale(locale)
        config.setLayoutDirection(locale)
        return base.createConfigurationContext(config)
    }
}
