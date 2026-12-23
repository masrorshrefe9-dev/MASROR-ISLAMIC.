package com.example.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.example.data.AppPreferences
import com.example.data.CitiesData
import com.example.data.PrayerCalculator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val prefs = AppPreferences(context.applicationContext)
                val snap = prefs.getSnapshot()
                val city = CitiesData.findById(snap.cityId)
                val prayers = PrayerCalculator.calculateDailyPrayers(city)
                PrayerAlarmScheduler.scheduleAll(
                    context = context.applicationContext,
                    city = city,
                    prayers = prayers,
                    settings = snap.notifications,
                )
            } finally {
                pendingResult.finish()
            }
        }
    }
}
