package com.example.ekrandaayet.wallpaper

import android.content.Context
import android.util.Log
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class WallpaperScheduler(private val context: Context) {

    companion object {
        const val WORK_NAME = "daily_verse_wallpaper"
        const val WALLPAPER_CHANGE_WORK_NAME = "wallpaper_change_check"
    }

    private val workManager = WorkManager.getInstance(context)

    private fun calculateInitialDelayMinutes(): Long {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        val minute = calendar.get(java.util.Calendar.MINUTE)

        if (hour < 8) {
            return ((8 - hour) * 60 - minute).toLong().coerceAtLeast(0)
        }

        if (hour >= 24) {
            return ((24 - hour + 8) * 60 - minute).toLong().coerceAtLeast(0)
        }

        if (hour >= 23 && minute > 0) {
            return ((24 - hour + 8) * 60 - minute).toLong().coerceAtLeast(0)
        }

        val nextHour = if (minute == 0 && hour % 2 == 0) {
            hour
        } else if (hour % 2 == 0) {
            hour + 2
        } else {
            hour + 1
        }

        return if (nextHour < 24) {
            ((nextHour - hour) * 60 - minute).toLong().coerceAtLeast(0)
        } else {
            ((24 - hour + 8) * 60 - minute).toLong().coerceAtLeast(0)
        }
    }

    /**
     * Schedules the periodic wallpaper update task.
     * Runs approximately every 2 hours.
     */
    fun scheduleWallpaperUpdate() {
        Log.d("WallpaperScheduler", "Otomatik kilit ekranı güncelleme görevi planlanıyor...")
        
        // No internet constraint required as we read locally, but we can set basic constraints if we want.
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.NOT_REQUIRED)
            .build()

        val request = PeriodicWorkRequestBuilder<DailyWallpaperWorker>(
            2, TimeUnit.HOURS // Run once every 2 hours
        )
            .setConstraints(constraints)
            .setInitialDelay(calculateInitialDelayMinutes(), TimeUnit.MINUTES)
            .build()

        workManager.enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    /**
     * Cancels the scheduled wallpaper update task.
     */
    fun cancelWallpaperUpdate() {
        Log.d("WallpaperScheduler", "Otomatik kilit ekranı güncelleme görevi iptal ediliyor...")
        workManager.cancelUniqueWork(WORK_NAME)
    }

    fun enqueueWallpaperChangeCheck() {
        Log.d("WallpaperScheduler", "Kilit ekrani degisikligi icin anlik kontrol kuyruga aliniyor...")

        val request = OneTimeWorkRequestBuilder<WallpaperChangeWorker>().build()
        workManager.enqueueUniqueWork(
            WALLPAPER_CHANGE_WORK_NAME,
            ExistingWorkPolicy.REPLACE,
            request
        )
    }
}
