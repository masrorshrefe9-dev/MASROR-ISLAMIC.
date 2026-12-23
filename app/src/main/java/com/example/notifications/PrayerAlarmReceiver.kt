package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class PrayerAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val title = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_TITLE) ?: "دەمێ بانگێ"
        val message = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_MESSAGE) ?: "دەمێ نڤێژێ هات."
        val channel = intent.getStringExtra(PrayerAlarmScheduler.EXTRA_CHANNEL)
            ?: PrayerNotificationHelper.CHANNEL_PRAYER
        val id = intent.getIntExtra(PrayerAlarmScheduler.EXTRA_NOTIFICATION_ID, 200)

        PrayerNotificationHelper.showNotification(
            context = context,
            notificationId = id,
            channelId = channel,
            title = title,
            message = message,
        )
    }
}
