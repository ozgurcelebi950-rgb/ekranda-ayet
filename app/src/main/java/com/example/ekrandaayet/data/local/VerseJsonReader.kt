package com.example.ekrandaayet.data.local

import android.content.Context
import com.example.ekrandaayet.data.model.Verse
import org.json.JSONArray
import java.io.IOException

class VerseJsonReader(private val context: Context) {

    fun readVerses(): List<Verse> {
        val verses = mutableListOf<Verse>()
        try {
            val jsonString = context.assets.open("verses.json").bufferedReader().use { it.readText() }
            val jsonArray = JSONArray(jsonString)
            for (i in 0 until jsonArray.length()) {
                val jsonObject = jsonArray.getJSONObject(i)
                val verse = Verse(
                    id = jsonObject.getInt("id"),
                    surah = jsonObject.getString("surah"),
                    verseNumber = jsonObject.getInt("verseNumber"),
                    arabic = jsonObject.getString("arabic"),
                    translation = jsonObject.getString("translation"),
                    translator = jsonObject.getString("translator")
                )
                verses.add(verse)
            }
        } catch (e: IOException) {
            e.printStackTrace()
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return verses
    }
}
