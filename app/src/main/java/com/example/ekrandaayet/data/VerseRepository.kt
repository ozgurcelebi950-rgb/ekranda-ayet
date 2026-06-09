package com.example.ekrandaayet.data

import android.content.Context
import com.example.ekrandaayet.data.local.FavoritesStorage
import com.example.ekrandaayet.data.local.VerseJsonReader
import com.example.ekrandaayet.data.model.Verse
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.random.Random

class VerseRepository(private val context: Context) {

    private val reader = VerseJsonReader(context)
    private val favoritesStorage = FavoritesStorage(context)
    
    // In-memory cache of the verses
    private val versesList: List<Verse> by lazy {
        reader.readVerses()
    }

    fun getAllVerses(): List<Verse> {
        return versesList
    }

    fun getVerseById(id: Int): Verse? {
        return versesList.find { it.id == id }
    }

    /**
     * Selects the next verse sequentially based on [lastVerseId].
     * Wraps around to the first verse if it reaches the end.
     */
    fun getNextSequentialVerse(lastVerseId: Int): Verse {
        val verses = getAllVerses()
        if (verses.isEmpty()) {
            throw IllegalStateException("Ayet listesi boş olamaz.")
        }
        
        val nextId = if (lastVerseId == -1) {
            1
        } else {
            val next = lastVerseId + 1
            if (next > verses.size) 1 else next
        }
        
        return verses.find { it.id == nextId } ?: verses.first()
    }

    // Favorites integration
    val favoriteVersesFlow: Flow<List<Verse>> = favoritesStorage.favoriteIdsFlow.map { ids ->
        versesList.filter { ids.contains(it.id) }
    }

    fun getFavoriteIdsFlow(): Flow<Set<Int>> = favoritesStorage.favoriteIdsFlow

    suspend fun addFavorite(verseId: Int) {
        favoritesStorage.addFavorite(verseId)
    }

    suspend fun removeFavorite(verseId: Int) {
        favoritesStorage.removeFavorite(verseId)
    }
}
