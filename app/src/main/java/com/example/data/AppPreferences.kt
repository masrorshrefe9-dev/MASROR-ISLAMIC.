package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "noora_ramadan_prefs")

class AppPreferences(private val context: Context) {

    private object Keys {
        val CITY_ID = stringPreferencesKey("city_id")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val HIJRI_OFFSET = intPreferencesKey("hijri_offset")
        val MASTER_ALERTS = booleanPreferencesKey("master_alerts")
        val FAJR_ALERT = booleanPreferencesKey("fajr_alert")
        val DHUHR_ALERT = booleanPreferencesKey("dhuhr_alert")
        val ASR_ALERT = booleanPreferencesKey("asr_alert")
        val MAGHRIB_ALERT = booleanPreferencesKey("maghrib_alert")
        val ISHA_ALERT = booleanPreferencesKey("isha_alert")
        val SUHUR_ALERT = booleanPreferencesKey("suhur_alert")
        val IFTAR_ALERT = booleanPreferencesKey("iftar_alert")
        val REMINDER_MINUTES = intPreferencesKey("reminder_minutes")
        val FASTED_DAYS = stringSetPreferencesKey("fasted_days")
        val COMPLETED_JUZ = stringSetPreferencesKey("completed_juz")
        val COMPLETED_DEEDS = stringSetPreferencesKey("completed_deeds")
        val COMPLETED_DEEDS_DATE = stringPreferencesKey("completed_deeds_date")
        val COMPLETED_PRAYERS = stringSetPreferencesKey("completed_prayers")
        val COMPLETED_PRAYERS_DATE = stringPreferencesKey("completed_prayers_date")
        val TASBIH_INDEX = intPreferencesKey("tasbih_index")
        val TASBIH_COUNT = intPreferencesKey("tasbih_count")
        val TASBIH_TARGET = intPreferencesKey("tasbih_target")
        val TASBIH_TOTAL = longPreferencesKey("tasbih_total")
        val BOOKMARKED_SURAH = intPreferencesKey("bookmarked_surah")
        val QURAN_FONT_SP = intPreferencesKey("quran_font_sp")
    }

    data class Snapshot(
        val cityId: String,
        val darkTheme: Boolean,
        val hijriOffset: Int,
        val notifications: NotificationSettings,
        val fastedDays: Set<Int>,
        val completedJuz: Set<Int>,
        val completedDeeds: Set<String>,
        val completedDeedsDate: String,
        val completedPrayers: Set<String>,
        val completedPrayersDate: String,
        val tasbihIndex: Int,
        val tasbihCount: Int,
        val tasbihTarget: Int,
        val tasbihTotal: Long,
        val bookmarkedSurah: Int,
        val quranFontSp: Int,
    )

    val snapshotFlow: Flow<Snapshot> = context.dataStore.data.map { p ->
        Snapshot(
            cityId = p[Keys.CITY_ID] ?: CitiesData.defaultCity.id,
            darkTheme = p[Keys.DARK_THEME] ?: true,
            hijriOffset = p[Keys.HIJRI_OFFSET] ?: 0,
            notifications = NotificationSettings(
                masterEnabled = p[Keys.MASTER_ALERTS] ?: true,
                fajrEnabled = p[Keys.FAJR_ALERT] ?: true,
                dhuhrEnabled = p[Keys.DHUHR_ALERT] ?: true,
                asrEnabled = p[Keys.ASR_ALERT] ?: true,
                maghribEnabled = p[Keys.MAGHRIB_ALERT] ?: true,
                ishaEnabled = p[Keys.ISHA_ALERT] ?: true,
                suhurReminderEnabled = p[Keys.SUHUR_ALERT] ?: true,
                iftarReminderEnabled = p[Keys.IFTAR_ALERT] ?: true,
                reminderMinutesBefore = p[Keys.REMINDER_MINUTES] ?: 10,
            ),
            fastedDays = (p[Keys.FASTED_DAYS] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
            completedJuz = (p[Keys.COMPLETED_JUZ] ?: emptySet()).mapNotNull { it.toIntOrNull() }.toSet(),
            completedDeeds = p[Keys.COMPLETED_DEEDS] ?: emptySet(),
            completedDeedsDate = p[Keys.COMPLETED_DEEDS_DATE] ?: "",
            completedPrayers = p[Keys.COMPLETED_PRAYERS] ?: emptySet(),
            completedPrayersDate = p[Keys.COMPLETED_PRAYERS_DATE] ?: "",
            tasbihIndex = p[Keys.TASBIH_INDEX] ?: 0,
            tasbihCount = p[Keys.TASBIH_COUNT] ?: 0,
            tasbihTarget = p[Keys.TASBIH_TARGET] ?: 33,
            tasbihTotal = p[Keys.TASBIH_TOTAL] ?: 0L,
            bookmarkedSurah = p[Keys.BOOKMARKED_SURAH] ?: 1,
            quranFontSp = p[Keys.QURAN_FONT_SP] ?: 24,
        )
    }

    suspend fun getSnapshot(): Snapshot = snapshotFlow.first()

    suspend fun setCityId(id: String) {
        context.dataStore.edit { it[Keys.CITY_ID] = id }
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun setHijriOffset(offset: Int) {
        context.dataStore.edit { it[Keys.HIJRI_OFFSET] = offset.coerceIn(-2, 2) }
    }

    suspend fun setNotifications(settings: NotificationSettings) {
        context.dataStore.edit {
            it[Keys.MASTER_ALERTS] = settings.masterEnabled
            it[Keys.FAJR_ALERT] = settings.fajrEnabled
            it[Keys.DHUHR_ALERT] = settings.dhuhrEnabled
            it[Keys.ASR_ALERT] = settings.asrEnabled
            it[Keys.MAGHRIB_ALERT] = settings.maghribEnabled
            it[Keys.ISHA_ALERT] = settings.ishaEnabled
            it[Keys.SUHUR_ALERT] = settings.suhurReminderEnabled
            it[Keys.IFTAR_ALERT] = settings.iftarReminderEnabled
            it[Keys.REMINDER_MINUTES] = settings.reminderMinutesBefore
        }
    }

    suspend fun setFastedDays(days: Set<Int>) {
        context.dataStore.edit { it[Keys.FASTED_DAYS] = days.map(Int::toString).toSet() }
    }

    suspend fun setCompletedJuz(juzSet: Set<Int>) {
        context.dataStore.edit { it[Keys.COMPLETED_JUZ] = juzSet.map(Int::toString).toSet() }
    }

    suspend fun setCompletedDeeds(dateKey: String, deeds: Set<String>) {
        context.dataStore.edit {
            it[Keys.COMPLETED_DEEDS_DATE] = dateKey
            it[Keys.COMPLETED_DEEDS] = deeds
        }
    }

    suspend fun setCompletedPrayers(dateKey: String, prayers: Set<String>) {
        context.dataStore.edit {
            it[Keys.COMPLETED_PRAYERS_DATE] = dateKey
            it[Keys.COMPLETED_PRAYERS] = prayers
        }
    }

    suspend fun setTasbihState(index: Int, count: Int, target: Int, total: Long) {
        context.dataStore.edit {
            it[Keys.TASBIH_INDEX] = index
            it[Keys.TASBIH_COUNT] = count
            it[Keys.TASBIH_TARGET] = target
            it[Keys.TASBIH_TOTAL] = total
        }
    }

    suspend fun setBookmarkedSurah(surahNumber: Int) {
        context.dataStore.edit { it[Keys.BOOKMARKED_SURAH] = surahNumber }
    }

    suspend fun setQuranFontSp(sizeSp: Int) {
        context.dataStore.edit { it[Keys.QURAN_FONT_SP] = sizeSp.coerceIn(18, 36) }
    }
}
