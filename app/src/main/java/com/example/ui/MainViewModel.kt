package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppPreferences
import com.example.data.AppTab
import com.example.data.CitiesData
import com.example.data.CityInfo
import com.example.data.IslamicContentData
import com.example.data.IslamicNetworkClient
import com.example.data.IslamicUiState
import com.example.data.NotificationSettings
import com.example.data.PrayerCalculator
import com.example.data.PrayerKey
import com.example.data.PrayerTimeItem
import com.example.data.SurahInfo
import com.example.notifications.PrayerAlarmScheduler
import com.example.notifications.PrayerNotificationHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefs = AppPreferences(application.applicationContext)
    private val _uiState = MutableStateFlow(IslamicUiState())
    val uiState: StateFlow<IslamicUiState> = _uiState.asStateFlow()

    private var rawPrayers: List<PrayerTimeItem> = emptyList()

    init {
        PrayerNotificationHelper.ensureChannels(application.applicationContext)
        loadInitialState()
        startLiveCountdownTicker()
    }

    private fun todayDateKey(city: CityInfo): String {
        val cal = Calendar.getInstance(TimeZone.getTimeZone(city.timezoneId))
        return "%04d-%02d-%02d".format(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH),
        )
    }

    private fun loadInitialState() {
        viewModelScope.launch {
            val snap = prefs.getSnapshot()
            val city = CitiesData.findById(snap.cityId)
            val cal = Calendar.getInstance(TimeZone.getTimeZone(city.timezoneId))
            val todayKey = todayDateKey(city)
            val completedPrayers = if (snap.completedPrayersDate == todayKey) snap.completedPrayers else emptySet()
            val completedDeeds = if (snap.completedDeedsDate == todayKey) snap.completedDeeds else emptySet()
            val (gregLabel, dayOfWeek) = PrayerCalculator.formatGregorianKu(cal)
            val hijri = PrayerCalculator.toHijriDate(cal, snap.hijriOffset)
            val dayWisdomIdx = cal.get(Calendar.DAY_OF_YEAR) % IslamicContentData.dailyWisdomList.size

            rawPrayers = PrayerCalculator.calculateDailyPrayers(city, cal)
            val ramadanDays = PrayerCalculator.generateRamadanSchedule(city, snap.fastedDays)

            _uiState.update {
                it.copy(
                    darkTheme = snap.darkTheme,
                    selectedCity = city,
                    hijriOffsetDays = snap.hijriOffset,
                    hijriDate = hijri,
                    gregorianDateLabelKu = gregLabel,
                    dayOfWeekKu = dayOfWeek,
                    prayerSourceIsLive = false,
                    ramadanDays = ramadanDays,
                    fastedDays = snap.fastedDays,
                    completedPrayersToday = completedPrayers,
                    completedJuz = snap.completedJuz,
                    completedDeedsToday = completedDeeds,
                    selectedTasbihIndex = snap.tasbihIndex.coerceIn(0, IslamicContentData.tasbihPresets.lastIndex),
                    tasbihCount = snap.tasbihCount,
                    tasbihTarget = snap.tasbihTarget,
                    tasbihTotalLifetime = snap.tasbihTotal,
                    notificationSettings = snap.notifications,
                    bookmarkedSurahNumber = snap.bookmarkedSurah,
                    quranFontSizeSp = snap.quranFontSp,
                    qiblaBearingDegrees = PrayerCalculator.calculateQiblaBearing(city.latitude, city.longitude),
                    distanceToKaabaKm = PrayerCalculator.calculateDistanceToKaabaKm(city.latitude, city.longitude),
                    dailyWisdom = IslamicContentData.dailyWisdomList[dayWisdomIdx],
                )
            }
            recomputeCountdownsAndPrayerFlags()
            refreshLivePrayerTimes(city, showBanner = false)
            scheduleAlarmsForCurrentState()
        }
    }

    private fun startLiveCountdownTicker() {
        viewModelScope.launch {
            while (true) {
                recomputeCountdownsAndPrayerFlags()
                delay(1000L)
            }
        }
    }

    private fun recomputeCountdownsAndPrayerFlags() {
        val state = _uiState.value
        val tz = TimeZone.getTimeZone(state.selectedCity.timezoneId)
        val now = Calendar.getInstance(tz)
        val nowSeconds = now.get(Calendar.HOUR_OF_DAY) * 3600 +
            now.get(Calendar.MINUTE) * 60 +
            now.get(Calendar.SECOND)

        val base = rawPrayers.ifEmpty { PrayerCalculator.calculateDailyPrayers(state.selectedCity, now) }

        val obligatory = base.filter { it.key.isObligatory }
        val nextObligatory = obligatory.firstOrNull { it.totalMinutes * 60 > nowSeconds }
            ?: obligatory.firstOrNull()

        val diffNextSeconds = if (nextObligatory != null) {
            val targetSec = nextObligatory.totalMinutes * 60
            if (targetSec > nowSeconds) targetSec - nowSeconds else (86400 - nowSeconds) + targetSec
        } else 0

        // Ramadan countdown: toggle between Suhur (Fajr - 10 min) and Iftar (Maghrib)
        val fajr = base.firstOrNull { it.key == PrayerKey.FAJR }
        val maghrib = base.firstOrNull { it.key == PrayerKey.MAGHRIB }
        val (ramadanLabel, ramadanSec) = if (fajr != null && maghrib != null) {
            val suhurSec = ((fajr.totalMinutes - 10 + 1440) % 1440) * 60
            val iftarSec = maghrib.totalMinutes * 60
            when {
                nowSeconds < suhurSec -> "بۆ پاشێڤێ مایە" to (suhurSec - nowSeconds)
                nowSeconds < iftarSec -> "بۆ فتارێ مایە" to (iftarSec - nowSeconds)
                else -> "بۆ پاشێڤا سوبەهی مایە" to ((86400 - nowSeconds) + suhurSec)
            }
        } else "" to 0

        val enriched = base.map { item ->
            item.copy(
                isNext = nextObligatory?.key == item.key,
                isCompleted = item.key.id in state.completedPrayersToday,
                alertEnabled = state.notificationSettings.isPrayerEnabled(item.key),
            )
        }

        _uiState.update {
            it.copy(
                prayerTimes = enriched,
                nextPrayerNameKu = nextObligatory?.key?.labelKu ?: "",
                nextPrayerCountdown = formatHms(diffNextSeconds),
                ramadanCountdownLabelKu = ramadanLabel,
                ramadanCountdownValue = formatHms(ramadanSec),
            )
        }
    }

    private fun formatHms(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return "%02d:%02d:%02d".format(h, m, s)
    }

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(selectedTab = tab) }
    }

    fun toggleTheme() {
        val next = !_uiState.value.darkTheme
        _uiState.update { it.copy(darkTheme = next) }
        viewModelScope.launch { prefs.setDarkTheme(next) }
    }

    fun selectCity(city: CityInfo) {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val cal = Calendar.getInstance(tz)
        val (gregLabel, dayOfWeek) = PrayerCalculator.formatGregorianKu(cal)
        rawPrayers = PrayerCalculator.calculateDailyPrayers(city, cal)
        val ramadanDays = PrayerCalculator.generateRamadanSchedule(city, _uiState.value.fastedDays)
        val hijri = PrayerCalculator.toHijriDate(cal, _uiState.value.hijriOffsetDays)

        _uiState.update {
            it.copy(
                selectedCity = city,
                hijriDate = hijri,
                gregorianDateLabelKu = gregLabel,
                dayOfWeekKu = dayOfWeek,
                prayerSourceIsLive = false,
                ramadanDays = ramadanDays,
                qiblaBearingDegrees = PrayerCalculator.calculateQiblaBearing(city.latitude, city.longitude),
                distanceToKaabaKm = PrayerCalculator.calculateDistanceToKaabaKm(city.latitude, city.longitude),
                statusBannerMessageKu = "باژێڕ هاتە گوهۆڕین بۆ ${city.nameKu}",
            )
        }
        recomputeCountdownsAndPrayerFlags()
        viewModelScope.launch {
            prefs.setCityId(city.id)
            refreshLivePrayerTimes(city, showBanner = false)
            scheduleAlarmsForCurrentState()
        }
    }

    fun refreshLivePrayerTimes(city: CityInfo = _uiState.value.selectedCity, showBanner: Boolean = true) {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshingPrayers = true) }
            try {
                val cal = Calendar.getInstance(TimeZone.getTimeZone(city.timezoneId))
                val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(cal.time)
                val response = withContext(Dispatchers.IO) {
                    IslamicNetworkClient.aladhanApi.getTimings(
                        date = dateStr,
                        latitude = city.latitude,
                        longitude = city.longitude,
                        method = city.calculationMethod,
                    )
                }
                val t = response.data?.timings
                if (t != null) {
                    val liveList = listOfNotNull(
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.FAJR, t.Fajr),
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.SUNRISE, t.Sunrise),
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.DHUHR, t.Dhuhr),
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.ASR, t.Asr),
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.MAGHRIB, t.Maghrib),
                        IslamicNetworkClient.parseTimeToItem(PrayerKey.ISHA, t.Isha),
                    )
                    if (liveList.size == 6) {
                        rawPrayers = liveList
                        _uiState.update {
                            it.copy(
                                prayerSourceIsLive = true,
                                statusBannerMessageKu = if (showBanner) "دەمێن بانگا ب شێوێ زیندی هاتنە نووکرن" else it.statusBannerMessageKu,
                            )
                        }
                        recomputeCountdownsAndPrayerFlags()
                        scheduleAlarmsForCurrentState()
                    }
                }
            } catch (_: Exception) {
                if (showBanner) {
                    _uiState.update {
                        it.copy(statusBannerMessageKu = "دەمێن بانگا ب حیسابا ناوخۆیی (ئۆفلاین) دهێنە نیشاندان")
                    }
                }
            } finally {
                _uiState.update { it.copy(isRefreshingPrayers = false) }
            }
        }
    }

    fun togglePrayerCompleted(key: PrayerKey) {
        if (!key.isObligatory) return
        val updated = _uiState.value.completedPrayersToday.toMutableSet().apply {
            if (contains(key.id)) remove(key.id) else add(key.id)
        }
        _uiState.update { it.copy(completedPrayersToday = updated) }
        recomputeCountdownsAndPrayerFlags()
        val dateKey = todayDateKey(_uiState.value.selectedCity)
        viewModelScope.launch { prefs.setCompletedPrayers(dateKey, updated) }
    }

    fun togglePrayerAlert(key: PrayerKey) {
        if (!key.isObligatory) return
        val cur = _uiState.value.notificationSettings
        val updated = when (key) {
            PrayerKey.FAJR -> cur.copy(fajrEnabled = !cur.fajrEnabled)
            PrayerKey.DHUHR -> cur.copy(dhuhrEnabled = !cur.dhuhrEnabled)
            PrayerKey.ASR -> cur.copy(asrEnabled = !cur.asrEnabled)
            PrayerKey.MAGHRIB -> cur.copy(maghribEnabled = !cur.maghribEnabled)
            PrayerKey.ISHA -> cur.copy(ishaEnabled = !cur.ishaEnabled)
            PrayerKey.SUNRISE -> cur
        }
        updateNotificationSettings(updated)
    }

    fun updateNotificationSettings(updated: NotificationSettings) {
        _uiState.update { it.copy(notificationSettings = updated) }
        recomputeCountdownsAndPrayerFlags()
        viewModelScope.launch {
            prefs.setNotifications(updated)
            scheduleAlarmsForCurrentState()
        }
    }

    fun setHijriOffset(offset: Int) {
        val clamped = offset.coerceIn(-2, 2)
        val cal = Calendar.getInstance(TimeZone.getTimeZone(_uiState.value.selectedCity.timezoneId))
        val hijri = PrayerCalculator.toHijriDate(cal, clamped)
        _uiState.update { it.copy(hijriOffsetDays = clamped, hijriDate = hijri) }
        viewModelScope.launch { prefs.setHijriOffset(clamped) }
    }

    fun toggleFastedDay(dayNumber: Int) {
        val updated = _uiState.value.fastedDays.toMutableSet().apply {
            if (contains(dayNumber)) remove(dayNumber) else add(dayNumber)
        }
        val updatedDays = _uiState.value.ramadanDays.map { it.copy(isFasted = it.dayNumber in updated) }
        _uiState.update { it.copy(fastedDays = updated, ramadanDays = updatedDays) }
        viewModelScope.launch { prefs.setFastedDays(updated) }
    }

    fun toggleJuzCompleted(juzNumber: Int) {
        val updated = _uiState.value.completedJuz.toMutableSet().apply {
            if (contains(juzNumber)) remove(juzNumber) else add(juzNumber)
        }
        _uiState.update { it.copy(completedJuz = updated) }
        viewModelScope.launch { prefs.setCompletedJuz(updated) }
    }

    fun toggleGoodDeed(deedId: String) {
        val updated = _uiState.value.completedDeedsToday.toMutableSet().apply {
            if (contains(deedId)) remove(deedId) else add(deedId)
        }
        _uiState.update { it.copy(completedDeedsToday = updated) }
        val dateKey = todayDateKey(_uiState.value.selectedCity)
        viewModelScope.launch { prefs.setCompletedDeeds(dateKey, updated) }
    }

    fun incrementZikr(zikrId: String, target: Int) {
        val cur = _uiState.value.azkarProgress[zikrId] ?: 0
        val next = if (cur >= target) 0 else cur + 1
        val updated = _uiState.value.azkarProgress.toMutableMap().apply { put(zikrId, next) }
        _uiState.update { it.copy(azkarProgress = updated) }
    }

    fun resetZikr(zikrId: String) {
        val updated = _uiState.value.azkarProgress.toMutableMap().apply { put(zikrId, 0) }
        _uiState.update { it.copy(azkarProgress = updated) }
    }

    fun incrementTasbih() {
        val s = _uiState.value
        val nextCount = s.tasbihCount + 1
        val nextTotal = s.tasbihTotalLifetime + 1
        _uiState.update { it.copy(tasbihCount = nextCount, tasbihTotalLifetime = nextTotal) }
        viewModelScope.launch {
            prefs.setTasbihState(s.selectedTasbihIndex, nextCount, s.tasbihTarget, nextTotal)
        }
    }

    fun resetTasbih() {
        val s = _uiState.value
        _uiState.update { it.copy(tasbihCount = 0) }
        viewModelScope.launch {
            prefs.setTasbihState(s.selectedTasbihIndex, 0, s.tasbihTarget, s.tasbihTotalLifetime)
        }
    }

    fun selectTasbihPreset(index: Int) {
        val clamped = index.coerceIn(0, IslamicContentData.tasbihPresets.lastIndex)
        val s = _uiState.value
        _uiState.update { it.copy(selectedTasbihIndex = clamped, tasbihCount = 0) }
        viewModelScope.launch {
            prefs.setTasbihState(clamped, 0, s.tasbihTarget, s.tasbihTotalLifetime)
        }
    }

    fun setTasbihTarget(target: Int) {
        val s = _uiState.value
        _uiState.update { it.copy(tasbihTarget = target) }
        viewModelScope.launch {
            prefs.setTasbihState(s.selectedTasbihIndex, s.tasbihCount, target, s.tasbihTotalLifetime)
        }
    }

    fun openSurah(surah: SurahInfo) {
        val offline = IslamicContentData.offlineSurahs[surah.number]
        _uiState.update {
            it.copy(
                activeSurah = surah,
                activeSurahAyahs = offline ?: emptyList(),
                isLoadingSurah = offline == null,
                surahLoadErrorKu = null,
            )
        }
        viewModelScope.launch {
            try {
                val res = withContext(Dispatchers.IO) {
                    IslamicNetworkClient.alQuranApi.getSurah(surah.number)
                }
                val ayahs = res.data?.ayahs?.map {
                    com.example.data.AyahItem(it.numberInSurah, it.text)
                }.orEmpty()
                if (ayahs.isNotEmpty() && _uiState.value.activeSurah?.number == surah.number) {
                    _uiState.update {
                        it.copy(
                            activeSurahAyahs = ayahs,
                            isLoadingSurah = false,
                            surahLoadErrorKu = null,
                        )
                    }
                } else if (offline == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahLoadErrorKu = "سورەت نەهاتە بارکرن، پەیوەندیا ئینتەرنێتێ بپشکنە.",
                        )
                    }
                }
            } catch (_: Exception) {
                if (offline == null) {
                    _uiState.update {
                        it.copy(
                            isLoadingSurah = false,
                            surahLoadErrorKu = "بۆ خوێندنا تەماما ڤێ سورەتێ پێدڤی ب ئینتەرنێتێ یە.",
                        )
                    }
                } else {
                    _uiState.update { it.copy(isLoadingSurah = false) }
                }
            }
        }
    }

    fun closeSurah() {
        _uiState.update {
            it.copy(activeSurah = null, activeSurahAyahs = emptyList(), isLoadingSurah = false, surahLoadErrorKu = null)
        }
    }

    fun bookmarkSurah(surahNumber: Int) {
        _uiState.update {
            it.copy(
                bookmarkedSurahNumber = surahNumber,
                statusBannerMessageKu = "نیشانا خوێندنێ ل سەر سورەتا ژمارە $surahNumber هاتە دانان",
            )
        }
        viewModelScope.launch { prefs.setBookmarkedSurah(surahNumber) }
    }

    fun changeQuranFontSize(delta: Int) {
        val next = (_uiState.value.quranFontSizeSp + delta).coerceIn(18, 36)
        _uiState.update { it.copy(quranFontSizeSp = next) }
        viewModelScope.launch { prefs.setQuranFontSp(next) }
    }

    fun updateZakatCash(value: String) {
        _uiState.update { it.copy(zakatCashAmount = value.filter { ch -> ch.isDigit() || ch == '.' }) }
    }

    fun updateZakatGold(value: String) {
        _uiState.update { it.copy(zakatGoldGrams = value.filter { ch -> ch.isDigit() || ch == '.' }) }
    }

    fun updateZakatFamilyCount(count: Int) {
        _uiState.update { it.copy(zakatFamilyCount = count.coerceIn(1, 30)) }
    }

    fun sendTestNotification() {
        PrayerNotificationHelper.sendTestNotification(
            context = getApplication<Application>().applicationContext,
            cityNameKu = _uiState.value.selectedCity.nameKu,
        )
        _uiState.update {
            it.copy(statusBannerMessageKu = "ئاگەهدارکرنا تێستێ هاتە هنارتن")
        }
    }

    fun clearBanner() {
        _uiState.update { it.copy(statusBannerMessageKu = null) }
    }

    private fun scheduleAlarmsForCurrentState() {
        val s = _uiState.value
        val prayers = rawPrayers.ifEmpty { s.prayerTimes }
        PrayerAlarmScheduler.scheduleAll(
            context = getApplication<Application>().applicationContext,
            city = s.selectedCity,
            prayers = prayers,
            settings = s.notificationSettings,
        )
    }
}
