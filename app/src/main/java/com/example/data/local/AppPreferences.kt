package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ReaderMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.taatagazaPrefs by preferencesDataStore(name = "taatagaza_preferences")

data class UserPrefsSnapshot(
    val apiBaseUrl: String,
    val darkTheme: Boolean,
    val readerMode: ReaderMode,
    val lastSyncedAtMillis: Long,
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val API_BASE_URL = stringPreferencesKey("api_base_url")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val READER_MODE = stringPreferencesKey("reader_mode")
        val LAST_SYNCED_AT = longPreferencesKey("last_synced_at")
    }

    val preferencesFlow: Flow<UserPrefsSnapshot> = context.taatagazaPrefs.data.map { prefs ->
        val rawMode = prefs[Keys.READER_MODE] ?: ReaderMode.VERTICAL.name
        val mode = runCatching { ReaderMode.valueOf(rawMode) }.getOrDefault(ReaderMode.VERTICAL)
        UserPrefsSnapshot(
            apiBaseUrl = prefs[Keys.API_BASE_URL] ?: DEFAULT_API_BASE_URL,
            darkTheme = prefs[Keys.DARK_THEME] ?: true,
            readerMode = mode,
            lastSyncedAtMillis = prefs[Keys.LAST_SYNCED_AT] ?: 0L,
        )
    }

    suspend fun setApiBaseUrl(url: String) {
        context.taatagazaPrefs.edit { it[Keys.API_BASE_URL] = url.trim() }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.taatagazaPrefs.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setReaderMode(mode: ReaderMode) {
        context.taatagazaPrefs.edit { it[Keys.READER_MODE] = mode.name }
    }

    suspend fun setLastSyncedAt(timestampMillis: Long) {
        context.taatagazaPrefs.edit { it[Keys.LAST_SYNCED_AT] = timestampMillis }
    }

    companion object {
        const val DEFAULT_API_BASE_URL = "http://10.0.2.2:3000/"
    }
}
