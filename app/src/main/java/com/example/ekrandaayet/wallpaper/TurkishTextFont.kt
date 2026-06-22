package com.example.ekrandaayet.wallpaper

import android.graphics.Typeface

enum class TurkishTextFont(
    val preferenceValue: String,
    val label: String,
    private val fontFamilyName: String,
    private val typefaceStyle: Int = Typeface.NORMAL
) {
    MODERN("modern", "Modern", "sans-serif"),
    SERIF("serif", "Zarif Serif", "serif"),
    ROUNDED("rounded", "Yuvarlak", "sans-serif-rounded"),
    HANDWRITTEN("handwritten", "El Yazısı", "casual"),
    ITALIC("italic", "İtalik", "serif", Typeface.ITALIC);

    fun toTypeface(): Typeface = Typeface.create(fontFamilyName, typefaceStyle)

    companion object {
        fun fromPreference(value: String): TurkishTextFont =
            entries.firstOrNull { it.preferenceValue == value } ?: MODERN
    }
}
