package com.example.ekrandaayet.wallpaper

import android.content.Context
import android.util.Log
import androidx.work.ListenableWorker
import com.example.ekrandaayet.data.VerseRepository
import com.example.ekrandaayet.preferences.UserPreferences
import kotlinx.coroutines.flow.first

object WallpaperChangeHandler {

    suspend fun applyCurrentVerseToCurrentLockWallpaper(context: Context): ListenableWorker.Result {
        val appContext = context.applicationContext
        val preferences = UserPreferences(appContext)
        if (!preferences.onboardingCompletedFlow.first()) {
            Log.d("WallpaperChangeHandler", "Onboarding tamamlanmamis. Kilit ekrani degisikligi islenmeyecek.")
            return ListenableWorker.Result.success()
        }

        val helper = WallpaperHelper(appContext)

        val saved = helper.readAndSaveCurrentWallpaper()
        if (!saved) {
            Log.w("WallpaperChangeHandler", "Yeni kilit ekrani arka plani okunamadi. Arka plan degistirilmeyecek.")
            helper.getLockScreenWallpaperId()?.let { preferences.setCachedWallpaperId(it) }
            return ListenableWorker.Result.success()
        }

        val repository = VerseRepository(appContext)
        val currentVerseId = preferences.currentVerseIdFlow.first()
        val verse = if (currentVerseId != -1) {
            repository.getAllVerses().find { it.id == currentVerseId }
        } else {
            null
        } ?: repository.getNextSequentialVerse(preferences.lastVerseIdFlow.first())

        val showArabic = preferences.showArabicFlow.first()
        val turkishTextFont = preferences.turkishTextFontFlow.first()
        val bitmap = try {
            WallpaperGenerator(appContext).generateWallpaper(verse, showArabic, turkishTextFont)
        } catch (e: MissingWallpaperBackgroundException) {
            Log.w("WallpaperChangeHandler", "Kaydedilen arka plan yuklenemedi. Islem durduruldu.", e)
            return ListenableWorker.Result.success()
        } catch (e: Exception) {
            Log.e("WallpaperChangeHandler", "Ayetli kilit ekrani gorseli uretilemedi.", e)
            return ListenableWorker.Result.failure()
        }

        val applyResult = helper.setLockScreenWallpaper(bitmap)
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }

        return if (applyResult.isSuccess) {
            applyResult.getOrNull()?.let { newId ->
                preferences.setLastAppliedWallpaperId(newId)
                preferences.setCachedWallpaperId(newId)
            }
            preferences.setCurrentVerseId(verse.id)
            preferences.setLastVerseId(verse.id)
            Log.d("WallpaperChangeHandler", "Kullanici arka plani degisti; mevcut ayet yeni arka plana uygulandi.")
            ListenableWorker.Result.success()
        } else {
            Log.e("WallpaperChangeHandler", "Yeni arka plana ayet uygulanamadi: ${applyResult.exceptionOrNull()?.message}")
            ListenableWorker.Result.retry()
        }
    }
}
