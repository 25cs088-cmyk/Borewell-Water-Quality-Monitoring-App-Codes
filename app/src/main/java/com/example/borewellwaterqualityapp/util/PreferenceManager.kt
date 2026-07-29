package com.example.borewellwaterqualityapp.util

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferenceManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs: SharedPreferences = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)

    var isDarkMode: Boolean
        get() = prefs.getBoolean("dark_mode", false)
        set(value) {
            if (isDarkMode != value) {
                prefs.edit().putBoolean("dark_mode", value).apply()
                applyTheme(value)
            }
        }

    var soundEnabled: Boolean
        get() = prefs.getBoolean("sound_enabled", true)
        set(value) = prefs.edit().putBoolean("sound_enabled", value).apply()

    var vibrationEnabled: Boolean
        get() = prefs.getBoolean("vibration_enabled", true)
        set(value) = prefs.edit().putBoolean("vibration_enabled", value).apply()

    var lastAlertTimestamp: Long
        get() = prefs.getLong("last_alert_time", 0L)
        set(value) = prefs.edit().putLong("last_alert_time", value).apply()

    var language: String
        get() = prefs.getString("language", "en") ?: "en"
        set(value) {
            if (language != value) {
                prefs.edit().putString("language", value).apply()
                applyLanguage(value)
            }
        }

    fun applySettings() {
        try {
            applyTheme(isDarkMode)
            if (language != "en") {
                applyLanguage(language)
            }
        } catch (e: Exception) {
            Log.e("PreferenceManager", "Error applying settings", e)
        }
    }

    private fun applyTheme(isDark: Boolean) {
        val mode = if (isDark) AppCompatDelegate.MODE_NIGHT_YES else AppCompatDelegate.MODE_NIGHT_NO
        if (AppCompatDelegate.getDefaultNightMode() != mode) {
            AppCompatDelegate.setDefaultNightMode(mode)
        }
    }

    private fun applyLanguage(lang: String) {
        try {
            val appLocale: LocaleListCompat = LocaleListCompat.forLanguageTags(lang)
            if (AppCompatDelegate.getApplicationLocales() != appLocale) {
                AppCompatDelegate.setApplicationLocales(appLocale)
            }
        } catch (e: Exception) {
            Log.e("PreferenceManager", "Error applying language", e)
        }
    }
}
