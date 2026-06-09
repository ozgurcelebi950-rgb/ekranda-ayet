package com.example.ekrandaayet.wallpaper

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Rect
import android.graphics.drawable.BitmapDrawable
import android.os.Build
import android.util.Log
import java.io.File
import java.io.FileOutputStream

class WallpaperHelper(private val context: Context) {

    fun getLockScreenWallpaperId(): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) {
            return null
        }

        return try {
            WallpaperManager.getInstance(context).getWallpaperId(WallpaperManager.FLAG_LOCK)
        } catch (e: Exception) {
            Log.w("WallpaperHelper", "Kilit ekrani duvar kagidi ID'si okunamadi.", e)
            null
        }
    }

    /**
     * Reads the user's current lock screen wallpaper and saves it as original_wallpaper.png.
     * On newer Android versions, wallpaper reads can be blocked for third-party apps.
     *
     * @return true if wallpaper was successfully read and saved, false otherwise.
     */
    fun readAndSaveCurrentWallpaper(): Boolean {
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            val lockWallpaperBitmap = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                try {
                    wallpaperManager.getWallpaperFile(WallpaperManager.FLAG_LOCK)?.use { descriptor ->
                        BitmapFactory.decodeFileDescriptor(descriptor.fileDescriptor)
                    }
                } catch (e: SecurityException) {
                    Log.w("WallpaperHelper", "Kilit ekrani duvar kagidi okuma izni reddedildi.", e)
                    null
                }
            } else {
                null
            }

            val bitmap: Bitmap = if (lockWallpaperBitmap != null) {
                lockWallpaperBitmap
            } else {
                // On API 33+, getDrawable() is commonly blocked for third-party apps.
                if (Build.VERSION.SDK_INT >= 33) {
                    Log.d("WallpaperHelper", "Android 13+ tespit edildi. Mevcut duvar kagidi okunamaz.")
                    return false
                }

                val drawable = wallpaperManager.drawable
                if (drawable == null) {
                    Log.w("WallpaperHelper", "WallpaperManager.getDrawable() null dondu.")
                    return false
                }

                if (drawable is BitmapDrawable) {
                    drawable.bitmap
                } else {
                    val w = drawable.intrinsicWidth.coerceAtLeast(1)
                    val h = drawable.intrinsicHeight.coerceAtLeast(1)
                    val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
                    val canvas = Canvas(bmp)
                    drawable.setBounds(0, 0, w, h)
                    drawable.draw(canvas)
                    bmp
                }
            }

            // Downscale if too large
            val metrics = context.resources.displayMetrics
            val screenWidth = metrics.widthPixels.coerceAtLeast(1080)
            val screenHeight = metrics.heightPixels.coerceAtLeast(2400)
            var finalBitmap = bitmap
            
            if (bitmap.width > screenWidth * 2 || bitmap.height > screenHeight * 2) {
                val scale = Math.max(screenWidth.toFloat() / bitmap.width, screenHeight.toFloat() / bitmap.height)
                val newW = (bitmap.width * scale).toInt()
                val newH = (bitmap.height * scale).toInt()
                finalBitmap = Bitmap.createScaledBitmap(bitmap, newW, newH, true)
            }

            // Save to internal storage
            val file = File(context.filesDir, "original_wallpaper.png")
            FileOutputStream(file).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
            }
            
            if (finalBitmap != bitmap && !finalBitmap.isRecycled) {
                finalBitmap.recycle()
            }

            Log.d("WallpaperHelper", "Mevcut duvar kagidi basariyla okundu ve kaydedildi. Dosya: ${file.absolutePath}, Boyut: ${file.length()} bytes")
            true
        } catch (e: SecurityException) {
            Log.e("WallpaperHelper", "Duvar kagidi okuma izni reddedildi", e)
            false
        } catch (e: Exception) {
            Log.e("WallpaperHelper", "Mevcut duvar kagidi okunurken hata", e)
            false
        }
    }

    /**
     * Applies [bitmap] exclusively as the lock screen wallpaper.
     * Does NOT modify the home screen background.
     */
    fun setLockScreenWallpaper(bitmap: Bitmap): Result<Int> {
        Log.d("WallpaperHelper", "setLockScreenWallpaper baslatildi. Genislik: ${bitmap.width}, Yukseklik: ${bitmap.height}")
        return try {
            val wallpaperManager = WallpaperManager.getInstance(context)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                Log.d("WallpaperHelper", "Android N uzeri tespit edildi. setBitmap(FLAG_LOCK) cagiriliyor...")
                
                // suggestDesiredDimensions has been removed because it is meant for home screen/launcher 
                // and can cause dimension mismatch/crop failures on the static lock screen.

                val result = wallpaperManager.setBitmap(
                    bitmap,
                    null,
                    true,
                    WallpaperManager.FLAG_LOCK
                )
                Log.d("WallpaperHelper", "setBitmap cagirildi. Sonuc kodu (result): $result")
                
                if (result > 0) {
                    val newId = wallpaperManager.getWallpaperId(WallpaperManager.FLAG_LOCK)
                    Log.d("WallpaperHelper", "Kilit ekrani duvar kagidi basariyla ayarlandi. Yeni ID: $newId")
                    Result.success(newId)
                } else {
                    Log.e("WallpaperHelper", "Duvar kagidi ayarlanamadi, sonuc kodu: $result")
                    Result.failure(Exception("Duvar kâğıdı ayarlanamadı (Sonuç kodu: $result)."))
                }
            } else {
                Log.e("WallpaperHelper", "Desteklenmeyen Android surumu (Min API 24 gerekiyor)")
                Result.failure(Exception("Android sürümü kilit ekranı değişimini desteklemiyor (Min API 24)."))
            }
        } catch (e: SecurityException) {
            Log.e("WallpaperHelper", "İzin hatası: SET_WALLPAPER izni eksik olabilir veya sistem kısıtlıyor.", e)
            Result.failure(e)
        } catch (e: Exception) {
            Log.e("WallpaperHelper", "Kilit ekranı güncellenirken beklenmedik hata oluştu", e)
            Result.failure(e)
        }
    }
}
