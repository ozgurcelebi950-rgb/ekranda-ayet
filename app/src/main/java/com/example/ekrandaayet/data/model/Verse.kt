package com.example.ekrandaayet.data.model

data class Verse(
    val id: Int,
    val surah: String,
    val verseNumber: Int,
    val arabic: String,
    val translation: String,
    val translator: String
)
