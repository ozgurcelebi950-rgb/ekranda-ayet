package com.example.ekrandaayet.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.favoritesDataStore: DataStore<Preferences> by preferencesDataStore(name = "ayetim_favorites")

class FavoritesStorage(private val context: Context) {

    companion object {
        private val KEY_FAVORITES = stringSetPreferencesKey("favorite_ids")
    }

    val favoriteIdsFlow: Flow<Set<Int>> = context.favoritesDataStore.data.map { preferences ->
        val stringSet = preferences[KEY_FAVORITES] ?: emptySet()
        stringSet.mapNotNull { it.toIntOrNull() }.toSet()
    }

    suspend fun addFavorite(verseId: Int) {
        context.favoritesDataStore.edit { preferences ->
            val currentSet = preferences[KEY_FAVORITES] ?: emptySet()
            val newSet = currentSet.toMutableSet()
            newSet.add(verseId.toString())
            preferences[KEY_FAVORITES] = newSet
        }
    }

    suspend fun removeFavorite(verseId: Int) {
        context.favoritesDataStore.edit { preferences ->
            val currentSet = preferences[KEY_FAVORITES] ?: emptySet()
            val newSet = currentSet.toMutableSet()
            newSet.remove(verseId.toString())
            preferences[KEY_FAVORITES] = newSet
        }
    }

    suspend fun isFavorite(verseId: Int): Boolean {
        var result = false
        context.favoritesDataStore.edit { preferences ->
            val currentSet = preferences[KEY_FAVORITES] ?: emptySet()
            result = currentSet.contains(verseId.toString())
        }
        return result
    }
}
