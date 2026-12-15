package com.example.core

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.appDataStore: DataStore<Preferences> by preferencesDataStore(name = "upboard_ai_teacher_prefs")

data class LocalAppPrefs(
    val languageCode: String = "en",
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val onboardingCompleted: Boolean = false,
    val voiceAutoSpeak: Boolean = true,
)

class PreferencesStore(private val context: Context) {
    private object Keys {
        val LANGUAGE = stringPreferencesKey("language_code")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val VOICE_AUTO_SPEAK = booleanPreferencesKey("voice_auto_speak")
    }

    val prefsFlow: Flow<LocalAppPrefs> = context.appDataStore.data.map { prefs ->
        val themeRaw = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = ThemeMode.entries.firstOrNull { it.name == themeRaw } ?: ThemeMode.SYSTEM
        LocalAppPrefs(
            languageCode = prefs[Keys.LANGUAGE] ?: "en",
            themeMode = theme,
            onboardingCompleted = prefs[Keys.ONBOARDING_DONE] ?: false,
            voiceAutoSpeak = prefs[Keys.VOICE_AUTO_SPEAK] ?: true,
        )
    }

    suspend fun setLanguage(code: String) {
        val safeCode = if (code == "hi") "hi" else "en"
        context.appDataStore.edit { it[Keys.LANGUAGE] = safeCode }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.appDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.appDataStore.edit { it[Keys.ONBOARDING_DONE] = completed }
    }

    suspend fun setVoiceAutoSpeak(enabled: Boolean) {
        context.appDataStore.edit { it[Keys.VOICE_AUTO_SPEAK] = enabled }
    }
}
