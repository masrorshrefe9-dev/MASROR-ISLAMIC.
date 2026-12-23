package com.example.data

enum class PrayerKey(val id: String, val labelKu: String, val labelAr: String, val isObligatory: Boolean) {
    FAJR("fajr", "سپێدە", "الفجر", true),
    SUNRISE("sunrise", "رۆژهەلاتن", "الشروق", false),
    DHUHR("dhuhr", "نیڤرۆ", "الظهر", true),
    ASR("asr", "ئێڤاری", "العصر", true),
    MAGHRIB("maghrib", "مەغرەب", "المغرب", true),
    ISHA("isha", "عەیشا", "العشاء", true),
}

data class CityInfo(
    val id: String,
    val nameKu: String,
    val countryKu: String,
    val latitude: Double,
    val longitude: Double,
    val timezoneId: String,
    val apiCity: String,
    val apiCountry: String,
    val calculationMethod: Int = 3, // MWL default; Kurdistan aligns closely with MWL/Turkey/UmmAlQura
)

data class PrayerTimeItem(
    val key: PrayerKey,
    val hour: Int,
    val minute: Int,
    val isNext: Boolean = false,
    val isCompleted: Boolean = false,
    val alertEnabled: Boolean = true,
) {
    val formatted24h: String
        get() = "%02d:%02d".format(hour, minute)

    val formatted12hKu: String
        get() {
            val h12 = when {
                hour == 0 -> 12
                hour > 12 -> hour - 12
                else -> hour
            }
            val period = if (hour < 12) "س" else "ئ"
            return "%d:%02d %s".format(h12, minute, period)
        }

    val totalMinutes: Int
        get() = hour * 60 + minute
}

data class HijriDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val monthNameKu: String,
    val monthNameAr: String,
) {
    val isRamadan: Boolean get() = month == 9
    val formattedKu: String get() = "$day $monthNameKu $year ک"
}

data class RamadanDay(
    val dayNumber: Int,
    val gregorianLabel: String,
    val suhurTime: String,
    val fajrTime: String,
    val dhuhrTime: String,
    val asrTime: String,
    val iftarTime: String,
    val ishaTime: String,
    val isFasted: Boolean = false,
    val isToday: Boolean = false,
)

data class SurahInfo(
    val number: Int,
    val nameAr: String,
    val nameKu: String,
    val meaningKu: String,
    val ayahsCount: Int,
    val isMeccan: Boolean,
)

data class AyahItem(
    val numberInSurah: Int,
    val textAr: String,
)

enum class ZikrCategory(val id: String, val labelKu: String) {
    MORNING("morning", "سپێدێ"),
    EVENING("evening", "ئێڤارێ"),
    AFTER_PRAYER("after_prayer", "پشتی نڤێژان"),
    SLEEP("sleep", "بەری نڤستنێ"),
    RAMADAN("ramadan", "رەمەزانێ"),
    SALAWAT("salawat", "صەلەوات"),
}

data class ZikrItem(
    val id: String,
    val category: ZikrCategory,
    val textAr: String,
    val translationKu: String,
    val virtueKu: String,
    val targetCount: Int,
)

data class RamadanDua(
    val id: String,
    val titleKu: String,
    val textAr: String,
    val translationKu: String,
)

data class AllahName(
    val number: Int,
    val nameAr: String,
    val meaningKu: String,
    val descriptionKu: String,
)

data class GoodDeedItem(
    val id: String,
    val titleKu: String,
    val subtitleKu: String,
)

data class DailyWisdom(
    val kindKu: String,
    val textAr: String,
    val translationKu: String,
    val sourceKu: String,
)

data class NotificationSettings(
    val masterEnabled: Boolean = true,
    val fajrEnabled: Boolean = true,
    val dhuhrEnabled: Boolean = true,
    val asrEnabled: Boolean = true,
    val maghribEnabled: Boolean = true,
    val ishaEnabled: Boolean = true,
    val suhurReminderEnabled: Boolean = true,
    val iftarReminderEnabled: Boolean = true,
    val reminderMinutesBefore: Int = 10,
) {
    fun isPrayerEnabled(key: PrayerKey): Boolean {
        if (!masterEnabled) return false
        return when (key) {
            PrayerKey.FAJR -> fajrEnabled
            PrayerKey.SUNRISE -> false
            PrayerKey.DHUHR -> dhuhrEnabled
            PrayerKey.ASR -> asrEnabled
            PrayerKey.MAGHRIB -> maghribEnabled
            PrayerKey.ISHA -> ishaEnabled
        }
    }
}

enum class AppTab(val route: String, val labelKu: String) {
    HOME("home", "سەرەکی"),
    RAMADAN("ramadan", "رەمەزان"),
    QURAN("quran", "قورئان"),
    AZKAR("azkar", "زکر"),
    TOOLS("tools", "قبلا و زیاتر"),
}

data class IslamicUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val darkTheme: Boolean = true,
    val selectedCity: CityInfo = CitiesData.defaultCity,
    val hijriOffsetDays: Int = 0,
    val hijriDate: HijriDate = PrayerCalculator.toHijriDate(offsetDays = 0),
    val gregorianDateLabelKu: String = "",
    val dayOfWeekKu: String = "",
    val prayerTimes: List<PrayerTimeItem> = emptyList(),
    val prayerSourceIsLive: Boolean = false,
    val isRefreshingPrayers: Boolean = false,
    val nextPrayerNameKu: String = "",
    val nextPrayerCountdown: String = "--:--:--",
    val ramadanCountdownLabelKu: String = "",
    val ramadanCountdownValue: String = "--:--:--",
    val ramadanDays: List<RamadanDay> = emptyList(),
    val fastedDays: Set<Int> = emptySet(),
    val completedPrayersToday: Set<String> = emptySet(),
    val completedJuz: Set<Int> = emptySet(),
    val completedDeedsToday: Set<String> = emptySet(),
    val azkarProgress: Map<String, Int> = emptyMap(),
    val selectedTasbihIndex: Int = 0,
    val tasbihCount: Int = 0,
    val tasbihTarget: Int = 33,
    val tasbihTotalLifetime: Long = 0L,
    val notificationSettings: NotificationSettings = NotificationSettings(),
    val bookmarkedSurahNumber: Int = 1,
    val quranFontSizeSp: Int = 24,
    val activeSurah: SurahInfo? = null,
    val activeSurahAyahs: List<AyahItem> = emptyList(),
    val isLoadingSurah: Boolean = false,
    val surahLoadErrorKu: String? = null,
    val qiblaBearingDegrees: Float = 195f,
    val distanceToKaabaKm: Int = 0,
    val dailyWisdom: DailyWisdom = IslamicContentData.dailyWisdomList.first(),
    val statusBannerMessageKu: String? = null,
    val zakatCashAmount: String = "",
    val zakatGoldGrams: String = "",
    val zakatFamilyCount: Int = 1,
)
