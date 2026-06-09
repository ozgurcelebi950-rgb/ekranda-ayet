package com.example.ekrandaayet.wallpaper

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ekrandaayet.preferences.UserPreferences
import kotlinx.coroutines.flow.first

class WallpaperChangeWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    override suspend fun doWork(): Result {
        Log.d("WallpaperChangeWorker", "Kilit ekrani degisikligi kontrol ediliyor.")

        val preferences = UserPreferences(applicationContext)
        val helper = WallpaperHelper(applicationContext)
        val currentWallpaperId = helper.getLockScreenWallpaperId()
        val lastAppliedWallpaperId = preferences.lastAppliedWallpaperIdFlow.first()

        if (currentWallpaperId != null && currentWallpaperId == lastAppliedWallpaperId) {
            Log.d("WallpaperChangeWorker", "Degisiklik uygulamanin son uyguladigi duvar kagidi. Islem atlandi.")
            return Result.success()
        }

        return WallpaperChangeHandler.applyCurrentVerseToCurrentLockWallpaper(applicationContext)
    }
}
