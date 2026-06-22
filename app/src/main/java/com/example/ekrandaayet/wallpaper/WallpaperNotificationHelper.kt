package com.example.ekrandaayet.wallpaper

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.content.ContextCompat
import com.example.ekrandaayet.MainActivity
import com.example.ekrandaayet.R

class WallpaperNotificationHelper(private val context: Context) {

    fun showWallpaperReadWarning(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return false
        }

        val notificationManager = context.getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            notificationManager.createNotificationChannel(
                NotificationChannel(
                    CHANNEL_ID,
                    "Kilit ekranı uyarıları",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
        }

        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANNEL_ID)
        } else {
            Notification.Builder(context)
        }

        notificationManager.notify(
            NOTIFICATION_ID,
            builder
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Kilit ekranı görseli okunamadı")
                .setContentText("Ekranda Ayet için uygulamadan kilit ekranı resminizi tekrar ayarlayınız.")
                .setStyle(
                    Notification.BigTextStyle().bigText(
                        "Ekranda Ayet için uygulamadan kilit ekranı resminizi tekrar ayarlayınız. " +
                            "Ayet geçişi kayıtlı arka planla sürdürüldü."
                    )
                )
                .setContentIntent(pendingIntent)
                .setAutoCancel(true)
                .build()
        )
        return true
    }

    private companion object {
        const val CHANNEL_ID = "wallpaper_read_warning"
        const val NOTIFICATION_ID = 1001
    }
}
