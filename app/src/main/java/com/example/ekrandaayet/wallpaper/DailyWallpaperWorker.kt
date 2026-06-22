package com.example.ekrandaayet.wallpaper

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.ekrandaayet.data.VerseRepository
import com.example.ekrandaayet.preferences.UserPreferences
import kotlinx.coroutines.flow.first

class DailyWallpaperWorker(
    context: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(context, workerParams) {

    private fun isVerseTransitionTime(): Boolean {
        val calendar = java.util.Calendar.getInstance()
        val hour = calendar.get(java.util.Calendar.HOUR_OF_DAY)
        return hour in 8..23
    }

    override suspend fun doWork(): Result {
        Log.d("DailyWallpaperWorker", "Kilit ekranı güncelleme görevi başlatıldı.")
        
        try {
            if (!isVerseTransitionTime()) {
                Log.d("DailyWallpaperWorker", "Ayet gecis saati disindayiz. Gecis araligi: 08:00 - 00:00")
                return Result.success()
            }

            val repository = VerseRepository(applicationContext)
            val preferences = UserPreferences(applicationContext)
            val helper = WallpaperHelper(applicationContext)

            val currentWallpaperId = helper.getLockScreenWallpaperId()
            val lastAppliedWallpaperId = preferences.lastAppliedWallpaperIdFlow.first()
            val userChangedLockWallpaper = currentWallpaperId != null &&
                lastAppliedWallpaperId != -1 &&
                currentWallpaperId != lastAppliedWallpaperId

            if (userChangedLockWallpaper) {
                Log.d("DailyWallpaperWorker", "Kullanici kilit ekrani arka planini degistirmis. Yeni arka plan kaydedilmeye calisiliyor.")
                val saved = helper.readAndSaveCurrentWallpaper()
                if (!saved) {
                    Log.w(
                        "DailyWallpaperWorker",
                        "Yeni arka plan okunamadi. Ayet gecisi, uygulamanin kayitli arka planiyla surdurulecek."
                    )
                    if (!preferences.wallpaperReadWarningShownFlow.first() &&
                        WallpaperNotificationHelper(applicationContext).showWallpaperReadWarning()
                    ) {
                        preferences.setWallpaperReadWarningShown(true)
                    }
                } else {
                    preferences.setWallpaperReadWarningShown(false)
                }
            }

            // 1. Get user preferences
            val lastVerseId = preferences.lastVerseIdFlow.first()
            val showArabic = preferences.showArabicFlow.first()
            val turkishTextFont = preferences.turkishTextFontFlow.first()

            // 2. Select next sequential verse
            val newVerse = try {
                repository.getNextSequentialVerse(lastVerseId)
            } catch (e: Exception) {
                Log.e("DailyWallpaperWorker", "Ayet seçilemedi", e)
                return Result.failure()
            }

            // 3. Generate wallpaper bitmap
            val generator = WallpaperGenerator(applicationContext)
            val bitmap = try {
                generator.generateWallpaper(newVerse, showArabic, turkishTextFont)
            } catch (e: MissingWallpaperBackgroundException) {
                Log.w("DailyWallpaperWorker", "Mevcut arka plan okunamadigi icin kilit ekrani degistirilmedi.", e)
                return Result.success()
            } catch (e: Exception) {
                Log.e("DailyWallpaperWorker", "Duvar kâğıdı görseli üretilemedi", e)
                return Result.failure()
            }

            // 4. Set lock screen wallpaper
            val applyResult = helper.setLockScreenWallpaper(bitmap)
            
            // Recyle bitmap to prevent memory leak
            if (!bitmap.isRecycled) {
                bitmap.recycle()
            }

            return if (applyResult.isSuccess) {
                Log.d("DailyWallpaperWorker", "Kilit ekranı başarıyla güncellendi. Ayet ID: ${newVerse.id}")
                // Save current and last verse id
                preferences.setLastVerseId(newVerse.id)
                preferences.setCurrentVerseId(newVerse.id)
                
                // Save last applied wallpaper ID
                applyResult.getOrNull()?.let { newId ->
                    preferences.setLastAppliedWallpaperId(newId)
                }
                
                Result.success()
            } else {
                Log.e("DailyWallpaperWorker", "Kilit ekranı güncellenemedi: ${applyResult.exceptionOrNull()?.message}")
                Result.retry()
            }
        } catch (e: Exception) {
            Log.e("DailyWallpaperWorker", "Worker çalışırken beklenmeyen hata", e)
            return Result.failure()
        }
    }
}
