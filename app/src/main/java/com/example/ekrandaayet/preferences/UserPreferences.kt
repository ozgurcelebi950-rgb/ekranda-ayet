package com.example.ekrandaayet.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ayetim_settings")

class UserPreferences(private val context: Context) {

    companion object {
        private val KEY_AUTO_UPDATE = booleanPreferencesKey("auto_update")
        private val KEY_SHOW_ARABIC = booleanPreferencesKey("show_arabic")
        private val KEY_BG_INDEX = intPreferencesKey("bg_index")
        private val KEY_ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        private val KEY_LAST_VERSE_ID = intPreferencesKey("last_verse_id")
        private val KEY_CURRENT_VERSE_ID = intPreferencesKey("current_verse_id")
        private val KEY_LAST_APPLIED_WALLPAPER_ID = intPreferencesKey("last_applied_wallpaper_id")
        private val KEY_CACHED_WALLPAPER_ID = intPreferencesKey("cached_wallpaper_id")
        private val KEY_WALLPAPER_READ_WARNING_SHOWN = booleanPreferencesKey("wallpaper_read_warning_shown")
        private val KEY_TURKISH_TEXT_FONT = stringPreferencesKey("turkish_text_font")
    }

    // Default values: auto update = true, show arabic = true, bg index = 1, theme = "system", onboarding = false
    val autoUpdateFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_AUTO_UPDATE] ?: true
    }

    val showArabicFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_SHOW_ARABIC] ?: false
    }

    val bgIndexFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_BG_INDEX] ?: 1
    }

    val onboardingCompletedFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_ONBOARDING_COMPLETED] ?: false
    }

    val lastVerseIdFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_LAST_VERSE_ID] ?: -1
    }

    val currentVerseIdFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_CURRENT_VERSE_ID] ?: -1
    }

    val lastAppliedWallpaperIdFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_LAST_APPLIED_WALLPAPER_ID] ?: -1
    }

    val cachedWallpaperIdFlow: Flow<Int> = context.dataStore.data.map { preferences ->
        preferences[KEY_CACHED_WALLPAPER_ID] ?: -1
    }

    val wallpaperReadWarningShownFlow: Flow<Boolean> = context.dataStore.data.map { preferences ->
        preferences[KEY_WALLPAPER_READ_WARNING_SHOWN] ?: false
    }

    val turkishTextFontFlow: Flow<String> = context.dataStore.data.map { preferences ->
        preferences[KEY_TURKISH_TEXT_FONT] ?: "modern"
    }

    suspend fun setAutoUpdate(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_AUTO_UPDATE] = enabled
        }
    }

    suspend fun setShowArabic(show: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_SHOW_ARABIC] = show
        }
    }

    suspend fun setBgIndex(index: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_BG_INDEX] = index
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_ONBOARDING_COMPLETED] = completed
        }
    }

    suspend fun setLastVerseId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LAST_VERSE_ID] = id
        }
    }

    suspend fun setCurrentVerseId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CURRENT_VERSE_ID] = id
        }
    }

    suspend fun setLastAppliedWallpaperId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_LAST_APPLIED_WALLPAPER_ID] = id
        }
    }

    suspend fun setCachedWallpaperId(id: Int) {
        context.dataStore.edit { preferences ->
            preferences[KEY_CACHED_WALLPAPER_ID] = id
        }
    }

    suspend fun setWallpaperReadWarningShown(shown: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[KEY_WALLPAPER_READ_WARNING_SHOWN] = shown
        }
    }

    suspend fun setTurkishTextFont(font: String) {
        context.dataStore.edit { preferences ->
            preferences[KEY_TURKISH_TEXT_FONT] = font
        }
    }
}
