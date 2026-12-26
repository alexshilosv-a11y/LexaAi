package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppSettings
import com.example.data.model.LexaPersona
import com.example.data.model.LexaTheme
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.lexaDataStore: DataStore<Preferences> by preferencesDataStore(name = "lexa_settings")

class SettingsDataStore(private val context: Context) {
    private object Keys {
        val THEME = stringPreferencesKey("theme")
        val DARK_MODE = booleanPreferencesKey("dark_mode")
        val PERSONA = stringPreferencesKey("persona")
        val AUTO_SPEAK = booleanPreferencesKey("auto_speak")
        val SPEECH_SPEED = floatPreferencesKey("speech_speed")
    }

    val settings: Flow<AppSettings> = context.lexaDataStore.data.map { prefs ->
        AppSettings(
            theme = LexaTheme.fromKey(prefs[Keys.THEME]),
            isDarkMode = prefs[Keys.DARK_MODE] ?: true,
            persona = LexaPersona.fromKey(prefs[Keys.PERSONA]),
            autoSpeak = prefs[Keys.AUTO_SPEAK] ?: false,
            speechSpeed = (prefs[Keys.SPEECH_SPEED] ?: 1.0f).coerceIn(0.75f, 1.5f)
        )
    }

    suspend fun setTheme(theme: LexaTheme) {
        context.lexaDataStore.edit { it[Keys.THEME] = theme.key }
    }

    suspend fun setDarkMode(isDark: Boolean) {
        context.lexaDataStore.edit { it[Keys.DARK_MODE] = isDark }
    }

    suspend fun setPersona(persona: LexaPersona) {
        context.lexaDataStore.edit { it[Keys.PERSONA] = persona.key }
    }

    suspend fun setAutoSpeak(enabled: Boolean) {
        context.lexaDataStore.edit { it[Keys.AUTO_SPEAK] = enabled }
    }

    suspend fun setSpeechSpeed(speed: Float) {
        context.lexaDataStore.edit { it[Keys.SPEECH_SPEED] = speed.coerceIn(0.75f, 1.5f) }
    }
}
