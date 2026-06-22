package com.example.ekrandaayet.wallpaper

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.ekrandaayet.data.model.Verse
import java.io.File

class MissingWallpaperBackgroundException : IllegalStateException(
    "Mevcut kilit ekranı arka planı okunamadı. Kullanıcının arka planını bozmamak için işlem durduruldu."
)

class WallpaperGenerator(private val context: Context) {

    private data class VerseTextLayouts(
        val translationLayout: StaticLayout,
        val arabicLayout: StaticLayout?,
        val infoLayout: StaticLayout,
        val translationArabicSpacing: Int,
        val infoSpacing: Int,
        val totalHeight: Int
    )

    private fun loadOriginalWallpaper(): Bitmap? {
        android.util.Log.d("WallpaperGenerator", "loadOriginalWallpaper cagrildi.")
        return try {
            val file = File(context.filesDir, "original_wallpaper.png")
            android.util.Log.d("WallpaperGenerator", "original_wallpaper.png yolu: ${file.absolutePath}, Varligi: ${file.exists()}, Boyutu: ${file.length()} bytes")
            
            if (!file.exists()) {
                // No saved wallpaper — try to auto-read the user's current wallpaper
                android.util.Log.d("WallpaperGenerator", "Kaydedilmis arka plan yok. Mevcut duvar kagidini otomatik okumaya calisiliyor...")
                val helper = WallpaperHelper(context)
                val saved = helper.readAndSaveCurrentWallpaper()
                if (saved) {
                    android.util.Log.d("WallpaperGenerator", "Mevcut duvar kagidi otomatik olarak okundu ve kaydedildi.")
                } else {
                    android.util.Log.d("WallpaperGenerator", "Otomatik okuma basarisiz. Kullanici arka plani korunacak, yeni duvar kagidi uretilmeyecek.")
                }
            }

            if (file.exists()) {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                if (bitmap != null) {
                    android.util.Log.d("WallpaperGenerator", "original_wallpaper.png basariyla cozumlendi. Genislik: ${bitmap.width}, Yukseklik: ${bitmap.height}")
                } else {
                    android.util.Log.e("WallpaperGenerator", "original_wallpaper.png cozumlenemedi (decodeFile null dondu).")
                }
                bitmap
            } else {
                android.util.Log.d("WallpaperGenerator", "original_wallpaper.png mevcut degil. Duvar kagidi uretilmeyecek.")
                null
            }
        } catch (e: Exception) {
            android.util.Log.e("WallpaperGenerator", "original_wallpaper.png yuklenirken beklenmedik hata", e)
            null
        }
    }

    private fun drawBitmapCenterCrop(canvas: Canvas, bitmap: Bitmap, destWidth: Int, destHeight: Int) {
        val sourceWidth = bitmap.width
        val sourceHeight = bitmap.height

        val xScale = destWidth.toFloat() / sourceWidth
        val yScale = destHeight.toFloat() / sourceHeight
        val scale = Math.max(xScale, yScale)

        val scaledWidth = scale * sourceWidth
        val scaledHeight = scale * sourceHeight

        val left = (destWidth - scaledWidth) / 2f
        val top = (destHeight - scaledHeight) / 2f

        val destRect = android.graphics.RectF(left, top, left + scaledWidth, top + scaledHeight)
        canvas.drawBitmap(bitmap, null, destRect, Paint(Paint.FILTER_BITMAP_FLAG))
    }

    private fun createCenteredLayout(
        text: String,
        paint: TextPaint,
        textWidth: Int,
        lineSpacingMultiplier: Float
    ): StaticLayout {
        return StaticLayout.Builder.obtain(text, 0, text.length, paint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_CENTER)
            .setLineSpacing(0f, lineSpacingMultiplier)
            .build()
    }

    private fun createVerseTextLayouts(
        verse: Verse,
        showArabic: Boolean,
        turkishTextFont: TurkishTextFont,
        textWidth: Int,
        baseWidth: Int,
        height: Int,
        scale: Float
    ): VerseTextLayouts {
        val translationPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EEEEEE")
            textSize = baseWidth * 0.045f * scale
            typeface = turkishTextFont.toTypeface()
        }

        val arabicPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#EEEEEE")
            textSize = baseWidth * 0.052f * scale
            typeface = Typeface.DEFAULT
        }

        val infoPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCCCCC")
            textSize = baseWidth * 0.038f * scale
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        }

        val translationLayout = createCenteredLayout(verse.translation, translationPaint, textWidth, 1.15f)
        val arabicLayout = if (showArabic) {
            createCenteredLayout(verse.arabic, arabicPaint, textWidth, 1.2f)
        } else {
            null
        }
        val infoText = "${verse.surah} Suresi, ${verse.verseNumber}. Ayet"
        val infoLayout = createCenteredLayout(infoText, infoPaint, textWidth, 1.1f)

        val translationArabicSpacing = if (arabicLayout != null) (height * 0.025f * scale).toInt() else 0
        val infoSpacing = (height * 0.03f * scale).toInt()
        val totalHeight = translationLayout.height +
            translationArabicSpacing +
            (arabicLayout?.height ?: 0) +
            infoSpacing +
            infoLayout.height

        return VerseTextLayouts(
            translationLayout = translationLayout,
            arabicLayout = arabicLayout,
            infoLayout = infoLayout,
            translationArabicSpacing = translationArabicSpacing,
            infoSpacing = infoSpacing,
            totalHeight = totalHeight
        )
    }

    fun generateWallpaper(
        verse: Verse,
        showArabic: Boolean,
        turkishTextFontValue: String
    ): Bitmap {
        android.util.Log.d("WallpaperGenerator", "generateWallpaper baslatildi. Ayet ID: ${verse.id}, showArabic: $showArabic, Arapca Metin: ${verse.arabic}")
        
        // 1. Get physical screen dimensions (including system bars) or use default
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as android.view.WindowManager
        val displayMetrics = android.util.DisplayMetrics()
        try {
            windowManager.defaultDisplay.getRealMetrics(displayMetrics)
        } catch (e: Exception) {
            val fallbackMetrics = context.resources.displayMetrics
            displayMetrics.widthPixels = fallbackMetrics.widthPixels
            displayMetrics.heightPixels = fallbackMetrics.heightPixels
        }
        var width = displayMetrics.widthPixels
        var height = displayMetrics.heightPixels
        
        if (width <= 0 || height <= 0) {
            width = 1080
            height = 2400
        }
        if (width > height) {
            val previousWidth = width
            width = height
            height = previousWidth
        }

        // 2. Load background before creating output. Fall back to app_page_background resource if not found.
        val bgBitmap = loadOriginalWallpaper() ?: try {
            BitmapFactory.decodeResource(context.resources, com.example.ekrandaayet.R.drawable.app_page_background)
        } catch (e: Exception) {
            null
        } ?: throw MissingWallpaperBackgroundException()

        // 3. Create mutable bitmap and canvas
        val resultBitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(resultBitmap)

        drawBitmapCenterCrop(canvas, bgBitmap, width, height)
        if (!bgBitmap.isRecycled) {
            bgBitmap.recycle()
        }

        // 4. Draw a subtle dark overlay for readability while preserving the selected background
        val overlayPaint = Paint().apply {
            color = Color.parseColor("#4D000000") // 30% opacity black overlay
            style = Paint.Style.FILL
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), overlayPaint)

        // 6. Setup layout and padding
        val padding = (width * 0.1f).toInt() // 10% side padding
        val textWidth = width - (padding * 2)
        val maxTextBlockHeight = (height * 0.42f).toInt()
        var textScale = 1f
        val turkishTextFont = TurkishTextFont.fromPreference(turkishTextFontValue)
        var layouts = createVerseTextLayouts(verse, showArabic, turkishTextFont, textWidth, width, height, textScale)
        while (layouts.totalHeight > maxTextBlockHeight && textScale > 0.72f) {
            textScale -= 0.04f
            layouts = createVerseTextLayouts(verse, showArabic, turkishTextFont, textWidth, width, height, textScale)
        }

        // Middle-bottom zone: start at height * 0.45 (below typical lock screen clock)
        // If the block is too tall, we adapt, but usually it fits easily.
        val startY = height * 0.45f + (height * 0.45f - layouts.totalHeight) / 2f
        var currentY = startY.coerceAtLeast(height * 0.42f)

        // 9. Draw elements
        // Draw Turkish translation
        canvas.save()
        canvas.translate(padding.toFloat(), currentY)
        layouts.translationLayout.draw(canvas)
        canvas.restore()
        currentY += layouts.translationLayout.height

        // Draw Arabic verse if enabled
        if (layouts.arabicLayout != null) {
            currentY += layouts.translationArabicSpacing
            canvas.save()
            canvas.translate(padding.toFloat(), currentY)
            layouts.arabicLayout.draw(canvas)
            canvas.restore()
            currentY += layouts.arabicLayout.height
        }

        currentY += layouts.infoSpacing

        // Draw Info text
        canvas.save()
        canvas.translate(padding.toFloat(), currentY)
        layouts.infoLayout.draw(canvas)
        canvas.restore()

        return resultBitmap
    }
}
