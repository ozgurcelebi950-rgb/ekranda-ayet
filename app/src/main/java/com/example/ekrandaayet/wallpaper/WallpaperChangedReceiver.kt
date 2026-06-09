package com.example.ekrandaayet.wallpaper

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class WallpaperChangedReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_WALLPAPER_CHANGED) {
            return
        }

        Log.d("WallpaperChangedReceiver", "Duvar kagidi degisikligi algilandi.")
        WallpaperScheduler(context.applicationContext).enqueueWallpaperChangeCheck()
    }
}
