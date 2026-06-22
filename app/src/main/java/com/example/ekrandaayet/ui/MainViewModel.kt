package com.example.ekrandaayet.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.net.Uri
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.core.content.ContextCompat
import com.example.ekrandaayet.R
import com.example.ekrandaayet.data.VerseRepository
import com.example.ekrandaayet.data.model.Verse
import com.example.ekrandaayet.preferences.UserPreferences
import com.example.ekrandaayet.wallpaper.MissingWallpaperBackgroundException
import com.example.ekrandaayet.wallpaper.WallpaperGenerator
import com.example.ekrandaayet.wallpaper.WallpaperHelper
import com.example.ekrandaayet.wallpaper.WallpaperScheduler
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.io.FileOutputStream

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val repository = VerseRepository(context)
    private val userPreferences = UserPreferences(context)
    private val wallpaperScheduler = WallpaperScheduler(context)
    private val wallpaperHelper = WallpaperHelper(context)
    private val wallpaperGenerator = WallpaperGenerator(context)

    // UI Toast or SnackBar Event messaging
    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent: SharedFlow<String> = _uiEvent.asSharedFlow()

    // Loading indicator for wallpaper set
    private val _isApplyingWallpaper = MutableStateFlow(false)
    val isApplyingWallpaper: StateFlow<Boolean> = _isApplyingWallpaper.asStateFlow()

    // Expose DataStore flows as StateFlows
    val autoUpdateEnabled: StateFlow<Boolean> = userPreferences.autoUpdateFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val showArabic: StateFlow<Boolean> = userPreferences.showArabicFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, true)

    val turkishTextFont: StateFlow<String> = userPreferences.turkishTextFontFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, "modern")

    val onboardingCompleted: StateFlow<Boolean> = userPreferences.onboardingCompletedFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val currentVerseId: StateFlow<Int> = userPreferences.currentVerseIdFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, -1)

    // Combine currentVerseId with all verses list to find current Verse model
    val currentVerse: StateFlow<Verse?> = currentVerseId.combine(
        MutableStateFlow(repository.getAllVerses())
    ) { id, verses ->
        if (id != -1) {
            verses.find { it.id == id }
        } else {
            // If no verse selected yet, pick a default or fallback, but UI handles null properly
            null
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    // Favorites
    val favoriteVerses: StateFlow<List<Verse>> = repository.favoriteVersesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favoriteIds: StateFlow<Set<Int>> = repository.getFavoriteIdsFlow()
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    init {
        // Observe autoUpdate status to schedule or cancel WorkManager
        viewModelScope.launch {
            autoUpdateEnabled.collect { enabled ->
                if (enabled) {
                    wallpaperScheduler.scheduleWallpaperUpdate()
                } else {
                    wallpaperScheduler.cancelWallpaperUpdate()
                }
            }
        }

        viewModelScope.launch {
            if (userPreferences.onboardingCompletedFlow.first()) {
                wallpaperScheduler.enqueueWallpaperChangeCheck()
            }
        }
    }

    /**
     * Completes onboarding, picks a random verse, sets the wallpaper, saves state, and schedules WorkManager.
     */
    fun startApplication() {
        viewModelScope.launch {
            // Pick the first verse
            val initialVerse = repository.getNextSequentialVerse(-1)
            userPreferences.setCurrentVerseId(initialVerse.id)
            userPreferences.setLastVerseId(initialVerse.id)

            // Try to auto-read the user's current wallpaper (works on Android 12 and below)
            withContext(Dispatchers.IO) {
                val file = File(context.filesDir, "original_wallpaper.png")
                if (!file.exists()) {
                    Log.d("MainViewModel", "Ilk acilis: Mevcut duvar kagidini otomatik okumaya calisiliyor...")
                    val saved = wallpaperHelper.readAndSaveCurrentWallpaper()
                    if (saved) {
                        Log.d("MainViewModel", "Mevcut duvar kagidi basariyla okundu ve kaydedildi.")
                    } else {
                        Log.d("MainViewModel", "Otomatik okuma basarisiz. Varsayilan arka plan kopyalaniyor...")
                        val copied = saveReadyBackground(R.drawable.app_page_background)
                        if (copied) {
                            Log.d("MainViewModel", "Varsayilan arka plan basariyla kaydedildi.")
                        }
                    }
                }
            }
            
            // Set wallpaper
            _isApplyingWallpaper.value = true
            val success = applyWallpaperInternal(initialVerse, showArabic.value)
            _isApplyingWallpaper.value = false
            
            if (success) {
                _uiEvent.emit("Uygulama başarıyla kuruldu ve ilk ayet kilit ekranına uygulandı!")
            } else {
                _uiEvent.emit("Mevcut kilit ekranı arka planı okunamadığı için arka planınız değiştirilmedi.")
            }

            // Enable onboarding completed
            userPreferences.setOnboardingCompleted(true)
            
            // Explicitly force scheduling if autoUpdate is enabled
            if (autoUpdateEnabled.value) {
                wallpaperScheduler.scheduleWallpaperUpdate()
            }
        }
    }

    fun startApplicationWithSelectedBackground(uri: Uri) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val initialVerse = repository.getNextSequentialVerse(-1)
            userPreferences.setCurrentVerseId(initialVerse.id)
            userPreferences.setLastVerseId(initialVerse.id)

            val saved = saveSelectedBackground(uri)
            val success = if (saved) {
                applyWallpaperInternal(initialVerse, showArabic.value)
            } else {
                false
            }
            _isApplyingWallpaper.value = false

            if (!saved) {
                _uiEvent.emit("Görsel yüklenemedi. Lütfen galeriden başka bir fotoğraf seçin.")
                return@launch
            }

            if (success) {
                _uiEvent.emit("Kilit ekranı arka planı seçildi ve ilk ayet uygulandı!")
            } else {
                _uiEvent.emit("Arka plan kaydedildi ancak kilit ekranına uygulanamadı.")
            }

            userPreferences.setOnboardingCompleted(true)
            if (autoUpdateEnabled.value) {
                wallpaperScheduler.scheduleWallpaperUpdate()
            }
        }
    }

    fun startApplicationWithReadyBackground(drawableResId: Int) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val initialVerse = repository.getNextSequentialVerse(-1)
            userPreferences.setCurrentVerseId(initialVerse.id)
            userPreferences.setLastVerseId(initialVerse.id)

            val saved = saveReadyBackground(drawableResId)
            val success = if (saved) {
                applyWallpaperInternal(initialVerse, showArabic.value)
            } else {
                false
            }
            _isApplyingWallpaper.value = false

            if (!saved) {
                _uiEvent.emit("Hazır kilit ekranı kaydedilemedi. Lütfen başka bir seçenek deneyin.")
                return@launch
            }

            if (success) {
                _uiEvent.emit("Hazır kilit ekranı seçildi ve ilk ayet uygulandı!")
            } else {
                _uiEvent.emit("Hazır arka plan kaydedildi ancak kilit ekranına uygulanamadı.")
            }

            userPreferences.setOnboardingCompleted(true)
            if (autoUpdateEnabled.value) {
                wallpaperScheduler.scheduleWallpaperUpdate()
            }
        }
    }

    /**
     * Toggles the saved status of a verse
     */
    fun toggleFavorite(verse: Verse) {
        viewModelScope.launch {
            val favs = favoriteIds.value
            if (favs.contains(verse.id)) {
                repository.removeFavorite(verse.id)
                _uiEvent.emit("Ayet kaydedilenlerden kaldırıldı.")
            } else {
                repository.addFavorite(verse.id)
                _uiEvent.emit("Ayet kaydedildi.")
            }
        }
    }

    /**
     * Manually picks the next sequential verse.
     */
    fun showNextVerse() {
        viewModelScope.launch {
            val currentId = userPreferences.currentVerseIdFlow.first()
            Log.d("MainViewModel", "showNextVerse: currentId=$currentId")
            val nextVerse = repository.getNextSequentialVerse(currentId)
            Log.d("MainViewModel", "showNextVerse: nextId=${nextVerse.id}, surah=${nextVerse.surah}")
            userPreferences.setCurrentVerseId(nextVerse.id)
            _uiEvent.emit("Sonraki ayet seçildi. Kilit ekranı güncelleniyor...")
            applyVerseToLockScreen(nextVerse)
        }
    }

    /**
     * Manually applies the current verse wallpaper to the lock screen.
     */
    fun applyCurrentVerseToLockScreen() {
        val verse = currentVerse.value
        if (verse == null) {
            viewModelScope.launch { _uiEvent.emit("Uygulanacak etkin bir ayet yok.") }
            return
        }
        applyVerseToLockScreen(verse)
    }

    /**
     * Manually applies any given verse to the lock screen wallpaper.
     */
    fun applyVerseToLockScreen(verse: Verse) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            try {
                val success = withTimeoutOrNull(20_000) {
                    applyWallpaperInternal(verse, showArabic.value)
                }
                if (success == true) {
                    userPreferences.setLastVerseId(verse.id)
                    _uiEvent.emit("Kilit ekranı başarıyla güncellendi!")
                } else {
                    _uiEvent.emit("Kilit ekranı güncellenemedi. Lütfen tekrar deneyin.")
                }
            } finally {
                _isApplyingWallpaper.value = false
            }
        }
    }

    fun setSelectedUserBackground(uri: Uri) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val saved = saveSelectedBackground(uri)
                if (!saved) {
                    _uiEvent.emit("Görsel çözümlenemedi.")
                    return@launch
                }

                // Get the active verse safely
                val activeVerse = currentVerse.value ?: repository.getNextSequentialVerse(-1)

                // Automatically apply to lock screen immediately
                val applied = applyWallpaperInternal(activeVerse, showArabic.value)

                if (applied) {
                    _uiEvent.emit("Arka plan görseli başarıyla kilit ekranına uygulandı!")
                } else {
                    _uiEvent.emit("Arka plan kaydedildi ancak kilit ekranına uygulanamadı.")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error saving user selected background", e)
                _uiEvent.emit("Görsel yüklenirken bir hata oluştu.")
            }
        }
    }

    fun setReadyUserBackground(drawableResId: Int) {
        viewModelScope.launch {
            _isApplyingWallpaper.value = true
            val saved = saveReadyBackground(drawableResId)
            val activeVerse = currentVerse.value ?: repository.getNextSequentialVerse(-1)
            val applied = saved && applyWallpaperInternal(activeVerse, showArabic.value)
            _isApplyingWallpaper.value = false

            if (applied) {
                _uiEvent.emit("Hazır arka plan kilit ekranına uygulandı!")
            } else {
                _uiEvent.emit("Hazır arka plan kaydedilemedi veya kilit ekranına uygulanamadı.")
            }
        }
    }

    /**
     * Toggle show Arabic text
     */
    fun setShowArabic(show: Boolean) {
        viewModelScope.launch {
            userPreferences.setShowArabic(show)
            val msg = if (show) "Arapça metin gösteriliyor." else "Arapça metin gizlendi."
            _uiEvent.emit(msg)

            val verse = currentVerse.value
            if (verse != null) {
                _isApplyingWallpaper.value = true
                val success = applyWallpaperInternal(verse, show)
                _isApplyingWallpaper.value = false
                if (success) {
                    userPreferences.setLastVerseId(verse.id)
                    _uiEvent.emit("Kilit ekranı başarıyla güncellendi!")
                } else {
                    _uiEvent.emit("Mevcut kilit ekranı arka planı okunamadığı için arka planınız değiştirilmedi.")
                }
            }
        }
    }

    fun setTurkishTextFont(font: String) {
        viewModelScope.launch {
            userPreferences.setTurkishTextFont(font)
            val verse = currentVerse.value
            if (verse != null) {
                _isApplyingWallpaper.value = true
                val success = applyWallpaperInternal(verse, showArabic.value)
                _isApplyingWallpaper.value = false
                if (success) {
                    userPreferences.setLastVerseId(verse.id)
                    _uiEvent.emit("Yazı tipi kilit ekranına uygulandı.")
                } else {
                    _uiEvent.emit("Yazı tipi kaydedildi; kilit ekranı güncellenemedi.")
                }
            }
        }
    }

    /**
     * Toggle auto-update on/off
     */
    fun setAutoUpdate(enabled: Boolean) {
        viewModelScope.launch {
            userPreferences.setAutoUpdate(enabled)
            val msg = if (enabled) "Saatte bir otomatik güncelleme açıldı." else "Otomatik güncelleme kapatıldı."
            _uiEvent.emit(msg)
        }
    }

    /**
     * Private worker logic to generate bitmap on background thread and apply to wallpaper.
     */
    private suspend fun applyWallpaperInternal(verse: Verse, showArb: Boolean): Boolean {
        Log.d("MainViewModel", "applyWallpaperInternal baslatildi. Ayet ID: ${verse.id}, Arapca gosterimi: $showArb")
        return withContext(Dispatchers.IO) {
            try {
                Log.d("MainViewModel", "Duvar kagidi bitmapi uretiliyor...")
                val turkishTextFont = userPreferences.turkishTextFontFlow.first()
                val bitmap = wallpaperGenerator.generateWallpaper(verse, showArb, turkishTextFont)
                Log.d("MainViewModel", "Duvar kagidi bitmapi uretildi. Genislik: ${bitmap.width}, Yukseklik: ${bitmap.height}")
                
                Log.d("MainViewModel", "Kilit ekranina uygulaniyor...")
                val result = wallpaperHelper.setLockScreenWallpaper(bitmap)
                
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                    Log.d("MainViewModel", "Gecici bitmap recycle edildi.")
                }
                
                if (result.isSuccess) {
                    val newId = result.getOrNull()
                    Log.d("MainViewModel", "Kilit ekrani basariyla guncellendi. Donen ID: $newId")
                    if (newId != null) {
                        userPreferences.setLastAppliedWallpaperId(newId)
                    }
                    true
                } else {
                    val errorMsg = result.exceptionOrNull()?.message
                    Log.e("MainViewModel", "Kilit ekrani guncellemesi basarisiz: $errorMsg")
                    false
                }
            } catch (e: MissingWallpaperBackgroundException) {
                Log.w("MainViewModel", "Mevcut arka plan olmadan kilit ekrani guncellemesi durduruldu.", e)
                false
            } catch (e: Exception) {
                Log.e("MainViewModel", "applyWallpaperInternal icinde beklenmedik hata", e)
                false
            }
        }
    }

    private suspend fun saveSelectedBackground(uri: Uri): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                context.contentResolver.openInputStream(uri)?.use { inputStream ->
                    var bitmap = BitmapFactory.decodeStream(inputStream) ?: return@withContext false
                    val metrics = context.resources.displayMetrics
                    val screenWidth = metrics.widthPixels.coerceAtLeast(1080)
                    val screenHeight = metrics.heightPixels.coerceAtLeast(2400)

                    if (bitmap.width > screenWidth || bitmap.height > screenHeight) {
                        val scale = Math.max(screenWidth.toFloat() / bitmap.width, screenHeight.toFloat() / bitmap.height)
                        val newW = (bitmap.width * scale).toInt()
                        val newH = (bitmap.height * scale).toInt()
                        val scaled = Bitmap.createScaledBitmap(bitmap, newW, newH, true)
                        if (scaled != bitmap) {
                            bitmap.recycle()
                            bitmap = scaled
                        }
                    }

                    val file = File(context.filesDir, "original_wallpaper.png")
                    FileOutputStream(file).use { out ->
                        bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                    if (!bitmap.isRecycled) {
                        bitmap.recycle()
                    }
                    true
                } ?: false
            } catch (e: Exception) {
                Log.e("MainViewModel", "Secilen arka plan kaydedilemedi", e)
                false
            }
        }
    }

    private suspend fun saveReadyBackground(drawableResId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                val drawable = ContextCompat.getDrawable(context, drawableResId) ?: return@withContext false
                val bitmap = Bitmap.createBitmap(1080, 2400, Bitmap.Config.ARGB_8888)
                val canvas = Canvas(bitmap)
                drawable.setBounds(0, 0, canvas.width, canvas.height)
                drawable.draw(canvas)

                val file = File(context.filesDir, "original_wallpaper.png")
                FileOutputStream(file).use { out ->
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                if (!bitmap.isRecycled) {
                    bitmap.recycle()
                }
                true
            } catch (e: Exception) {
                Log.e("MainViewModel", "Hazir arka plan kaydedilemedi", e)
                false
            }
        }
    }

    companion object {
        val READY_WALLPAPER_RES_IDS = listOf(
            R.drawable.ready_wallpaper_01,
            R.drawable.ready_wallpaper_02,
            R.drawable.ready_wallpaper_03,
            R.drawable.ready_wallpaper_04,
            R.drawable.ready_wallpaper_05,
            R.drawable.ready_wallpaper_06,
            R.drawable.ready_wallpaper_07,
            R.drawable.ready_wallpaper_08,
            R.drawable.ready_wallpaper_09,
            R.drawable.ready_wallpaper_10
        )
    }

    /**
     * Returns a preview Bitmap of the given verse with current settings.
     * Useful for the preview screen.
     */
    suspend fun getPreviewBitmap(verse: Verse): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                wallpaperGenerator.generateWallpaper(verse, showArabic.value, turkishTextFont.value)
            } catch (e: MissingWallpaperBackgroundException) {
                Log.w("MainViewModel", "On izleme icin mevcut arka plan bulunamadi.", e)
                null
            }
        }
    }
}
