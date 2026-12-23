package com.example.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R

object PrayerNotificationHelper {
    const val CHANNEL_PRAYER = "noora_prayer_alerts"
    const val CHANNEL_RAMADAN = "noora_ramadan_alerts"

    fun ensureChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(NotificationManager::class.java) ?: return
            val prayerChannel = NotificationChannel(
                CHANNEL_PRAYER,
                context.getString(R.string.notification_channel_prayer_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_prayer_desc)
                enableVibration(true)
            }

            val ramadanChannel = NotificationChannel(
                CHANNEL_RAMADAN,
                context.getString(R.string.notification_channel_ramadan_name),
                NotificationManager.IMPORTANCE_HIGH,
            ).apply {
                description = context.getString(R.string.notification_channel_ramadan_desc)
                enableVibration(true)
            }

            manager.createNotificationChannel(prayerChannel)
            manager.createNotificationChannel(ramadanChannel)
        }
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                android.Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }
    }

    fun showNotification(
        context: Context,
        notificationId: Int,
        channelId: String,
        title: String,
        message: String,
    ) {
        ensureChannels(context)
        if (!hasNotificationPermission(context)) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val defaultSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setSound(defaultSound)
            .setVibrate(longArrayOf(0, 280, 140, 280))
            .setContentIntent(pendingIntent)
            .build()

        NotificationManagerCompat.from(context).notify(notificationId, notification)
    }

    fun sendTestNotification(context: Context, cityNameKu: String) {
        showNotification(
            context = context,
            notificationId = 9901,
            channelId = CHANNEL_PRAYER,
            title = "ئاگەهدارکرنا دەمێن بانگا • $cityNameKu",
            message = "ئەپڵیکەیشنا نوورا رەمەزانێ ئامادەیە بۆ ئاگەهدارکرنا تە ل دەمێ هەر بانگەکی و پاشێڤ و فتارا رەمەزانێ.",
        )
    }
}
