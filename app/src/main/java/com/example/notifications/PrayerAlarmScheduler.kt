package com.example.notifications

import android.content.Context
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Intent
import com.example.data.CityInfo
import com.example.data.NotificationSettings
import com.example.data.PrayerKey
import com.example.data.PrayerTimeItem
import java.util.Calendar
import java.util.TimeZone

object PrayerAlarmScheduler {
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_MESSAGE = "extra_message"
    const val EXTRA_CHANNEL = "extra_channel"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    private val allRequestCodes = listOf(101, 102, 103, 104, 105, 111, 112, 121, 122)

    fun scheduleAll(
        context: Context,
        city: CityInfo,
        prayers: List<PrayerTimeItem>,
        settings: NotificationSettings,
    ) {
        cancelAll(context)
        if (!settings.masterEnabled) return

        val tz = TimeZone.getTimeZone(city.timezoneId)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return

        prayers.filter { it.key.isObligatory && settings.isPrayerEnabled(it.key) }.forEachIndexed { idx, prayer ->
            val requestCode = 101 + idx
            scheduleDailyAlarm(
                context = context,
                alarmManager = alarmManager,
                tz = tz,
                hour = prayer.hour,
                minute = prayer.minute,
                requestCode = requestCode,
                channelId = PrayerNotificationHelper.CHANNEL_PRAYER,
                title = "دەمێ بانگێ ${prayer.key.labelKu} یە • ${city.nameKu}",
                message = "اللَّهُ أَكْبَرُ • دەمێ نڤێژا ${prayer.key.labelKu} هات (${prayer.formatted24h}).",
            )
        }

        // Ramadan Suhur reminder (30 min before Fajr)
        if (settings.suhurReminderEnabled) {
            prayers.firstOrNull { it.key == PrayerKey.FAJR }?.let { fajr ->
                val suhurMin = (fajr.totalMinutes - 30 + 1440) % 1440
                scheduleDailyAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    tz = tz,
                    hour = suhurMin / 60,
                    minute = suhurMin % 60,
                    requestCode = 121,
                    channelId = PrayerNotificationHelper.CHANNEL_RAMADAN,
                    title = "بیرئینانا پاشێڤێ • ${city.nameKu}",
                    message = "٣٠ خۆلەک ماینە بۆ بانگێ سپێدێ (${fajr.formatted24h}). بەرەکەتا پاشێڤێ ژ دەست نەدەن.",
                )
            }
        }

        // Ramadan Iftar reminder (reminderMinutesBefore before Maghrib)
        if (settings.iftarReminderEnabled) {
            prayers.firstOrNull { it.key == PrayerKey.MAGHRIB }?.let { maghrib ->
                val offset = settings.reminderMinutesBefore.coerceIn(5, 30)
                val iftarMin = (maghrib.totalMinutes - offset + 1440) % 1440
                scheduleDailyAlarm(
                    context = context,
                    alarmManager = alarmManager,
                    tz = tz,
                    hour = iftarMin / 60,
                    minute = iftarMin % 60,
                    requestCode = 122,
                    channelId = PrayerNotificationHelper.CHANNEL_RAMADAN,
                    title = "نێزیکی دەمێ فتارێ یە • ${city.nameKu}",
                    message = "$offset خۆلەک ماینە بۆ بانگێ مەغرەب (${maghrib.formatted24h}). دوعایێن خۆ بکەن.",
                )
            }
        }
    }

    private fun scheduleDailyAlarm(
        context: Context,
        alarmManager: AlarmManager,
        tz: TimeZone,
        hour: Int,
        minute: Int,
        requestCode: Int,
        channelId: String,
        title: String,
        message: String,
    ) {
        val now = Calendar.getInstance(tz)
        val target = Calendar.getInstance(tz).apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (!after(now)) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }

        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(EXTRA_TITLE, title)
            putExtra(EXTRA_MESSAGE, message)
            putExtra(EXTRA_CHANNEL, channelId)
            putExtra(EXTRA_NOTIFICATION_ID, requestCode)
        }
        val pending = PendingIntent.getBroadcast(
            context,
            requestCode,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        try {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                target.timeInMillis,
                pending,
            )
        } catch (_: SecurityException) {
            // Gracefully ignore if system restricts background alarms
        }
    }

    fun cancelAll(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
        allRequestCodes.forEach { code ->
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pending = PendingIntent.getBroadcast(
                context,
                code,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            alarmManager.cancel(pending)
        }
    }
}
