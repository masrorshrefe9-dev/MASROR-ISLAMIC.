package com.example.data

import java.util.Calendar
import java.util.TimeZone
import kotlin.math.*

/**
 * Pure Kotlin astronomical prayer time calculator, Hijri calendar converter,
 * and exact geodesic Qibla bearing & distance calculator.
 * Ensures full offline functionality for any city worldwide.
 */
object PrayerCalculator {
    private const val KAABA_LAT = 21.422487
    private const val KAABA_LNG = 39.826206

    val hijriMonthsKu = listOf(
        "موحەڕڕەم",
        "سەفەر",
        "ڕەبیعولئەوەل",
        "ڕەبیعولسانی",
        "جومادولئولا",
        "جومادولئاخیر",
        "ڕەجەب",
        "شەعبان",
        "رەمەزان",
        "شەوال",
        "زولقەعدە",
        "زولحیججە",
    )

    val hijriMonthsAr = listOf(
        "محرم", "صفر", "ربيع الأول", "ربيع الآخر",
        "جمادى الأولى", "جمادى الآخرة", "رجب", "شعبان",
        "رمضان", "شوال", "ذو القعدة", "ذو الحجة",
    )

    val gregorianMonthsKu = listOf(
        "کانوونا دووێ", "شوبات", "ئادار", "نیسان",
        "گولان", "حوزەیران", "تیرمەهـ", "تەباخ",
        "ئەیلول", "چیریا ئێکێ", "چیریا دووێ", "کانوونا ئێکێ",
    )

    val weekDaysKu = mapOf(
        Calendar.SUNDAY to "ئێکشەمب",
        Calendar.MONDAY to "دووشەمب",
        Calendar.TUESDAY to "سێشەمب",
        Calendar.WEDNESDAY to "چارشەمب",
        Calendar.THURSDAY to "پێنجشەمب",
        Calendar.FRIDAY to "ئەینی",
        Calendar.SATURDAY to "شەمبی",
    )

    fun calculateDailyPrayers(
        city: CityInfo,
        calendar: Calendar = Calendar.getInstance(TimeZone.getTimeZone(city.timezoneId)),
    ): List<PrayerTimeItem> {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val cal = Calendar.getInstance(tz).apply { timeInMillis = calendar.timeInMillis }
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val tzOffsetHours = tz.getOffset(cal.timeInMillis) / 3600000.0

        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val (decl, eqTime) = sunPosition(jd)

        // Angles per standard MWL (Kurdistan compatible): Fajr 18°, Isha 17°
        val fajrAngle = if (city.calculationMethod == 4) 18.5 else 18.0
        val ishaAngle = if (city.calculationMethod == 4) 18.0 else 17.0
        val midday = fixHour(12.0 + tzOffsetHours - city.longitude / 15.0 - eqTime)

        val sunriseHa = hourAngle(city.latitude, decl, -0.833)
        val fajrHa = hourAngle(city.latitude, decl, -fajrAngle)
        val ishaHa = hourAngle(city.latitude, decl, -ishaAngle)
        val asrHa = asrHourAngle(city.latitude, decl, shadowFactor = 1.0) // Shafi'i standard

        val fajr = fixHour(midday - fajrHa)
        val sunrise = fixHour(midday - sunriseHa)
        val dhuhr = fixHour(midday + 2.0 / 60.0)
        val asr = fixHour(midday + asrHa)
        val maghrib = fixHour(midday + sunriseHa + 2.0 / 60.0)
        val isha = if (city.calculationMethod == 4) fixHour(maghrib + 1.5) else fixHour(midday + ishaHa)

        return listOf(
            toItem(PrayerKey.FAJR, fajr),
            toItem(PrayerKey.SUNRISE, sunrise),
            toItem(PrayerKey.DHUHR, dhuhr),
            toItem(PrayerKey.ASR, asr),
            toItem(PrayerKey.MAGHRIB, maghrib),
            toItem(PrayerKey.ISHA, isha),
        )
    }

    fun generateRamadanSchedule(city: CityInfo, fastedDays: Set<Int>): List<RamadanDay> {
        val tz = TimeZone.getTimeZone(city.timezoneId)
        val baseCal = Calendar.getInstance(tz)
        val currentHijri = toHijriDate(baseCal)

        // Align day 1 of Ramadan: if currently in Ramadan, go back (day-1) days; otherwise project forward to next Ramadan 1
        val daysShift = if (currentHijri.isRamadan) {
            -(currentHijri.day - 1)
        } else {
            val approxMonthsUntil = if (currentHijri.month < 9) (9 - currentHijri.month) else (12 - currentHijri.month + 9)
            (approxMonthsUntil * 29.53 - currentHijri.day + 1).toInt().coerceAtLeast(1)
        }
        baseCal.add(Calendar.DAY_OF_YEAR, daysShift)

        return (1..30).map { dayNum ->
            val dayCal = Calendar.getInstance(tz).apply {
                timeInMillis = baseCal.timeInMillis
                add(Calendar.DAY_OF_YEAR, dayNum - 1)
            }
            val prayers = calculateDailyPrayers(city, dayCal)
            val fajr = prayers.first { it.key == PrayerKey.FAJR }
            // Suhur/Imsak is 10 minutes before Fajr
            val suhurTotalMin = (fajr.totalMinutes - 10 + 1440) % 1440
            val suhurStr = "%02d:%02d".format(suhurTotalMin / 60, suhurTotalMin % 60)
            val monthShort = gregorianMonthsKu.getOrElse(dayCal.get(Calendar.MONTH)) { "" }
            val gregLabel = "${dayCal.get(Calendar.DAY_OF_MONTH)} $monthShort"

            RamadanDay(
                dayNumber = dayNum,
                gregorianLabel = gregLabel,
                suhurTime = suhurStr,
                fajrTime = fajr.formatted24h,
                dhuhrTime = prayers.first { it.key == PrayerKey.DHUHR }.formatted24h,
                asrTime = prayers.first { it.key == PrayerKey.ASR }.formatted24h,
                iftarTime = prayers.first { it.key == PrayerKey.MAGHRIB }.formatted24h,
                ishaTime = prayers.first { it.key == PrayerKey.ISHA }.formatted24h,
                isFasted = dayNum in fastedDays,
                isToday = currentHijri.isRamadan && currentHijri.day == dayNum,
            )
        }
    }

    fun calculateQiblaBearing(latitude: Double, longitude: Double): Float {
        val latRad = Math.toRadians(latitude)
        val lngRad = Math.toRadians(longitude)
        val kaabaLatRad = Math.toRadians(KAABA_LAT)
        val kaabaLngRad = Math.toRadians(KAABA_LNG)
        val dLng = kaabaLngRad - lngRad

        val y = sin(dLng)
        val x = cos(latRad) * tan(kaabaLatRad) - sin(latRad) * cos(dLng)
        val bearing = Math.toDegrees(atan2(y, x))
        return ((bearing + 360.0) % 360.0).toFloat()
    }

    fun calculateDistanceToKaabaKm(latitude: Double, longitude: Double): Int {
        val r = 6371.0
        val dLat = Math.toRadians(KAABA_LAT - latitude)
        val dLng = Math.toRadians(KAABA_LNG - longitude)
        val a = sin(dLat / 2).pow(2) +
            cos(Math.toRadians(latitude)) * cos(Math.toRadians(KAABA_LAT)) * sin(dLng / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return (r * c).roundToInt()
    }

    fun toHijriDate(calendar: Calendar = Calendar.getInstance(), offsetDays: Int = 0): HijriDate {
        val cal = Calendar.getInstance(calendar.timeZone).apply {
            timeInMillis = calendar.timeInMillis
            add(Calendar.DAY_OF_YEAR, offsetDays)
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)

        val jd = floor(julianDate(y, m, d) + 0.5).toLong()
        var l = jd - 1948440L + 10632L
        val n = (l - 1L) / 10631L
        l = l - 10631L * n + 354L
        val j = ((10985L - l) / 5316L) * ((50L * l) / 17719L) + (l / 5670L) * ((43L * l) / 15238L)
        l = l - ((30L - j) / 15L) * ((17719L * j) / 50L) - (j / 16L) * ((15238L * j) / 43L) + 29L
        val hMonth = ((24L * l) / 709L).toInt().coerceIn(1, 12)
        val hDay = (l - (709L * hMonth) / 24L).toInt().coerceIn(1, 30)
        val hYear = (30L * n + j - 30L).toInt()

        return HijriDate(
            day = hDay,
            month = hMonth,
            year = hYear,
            monthNameKu = hijriMonthsKu[hMonth - 1],
            monthNameAr = hijriMonthsAr[hMonth - 1],
        )
    }

    fun formatGregorianKu(calendar: Calendar): Pair<String, String> {
        val day = calendar.get(Calendar.DAY_OF_MONTH)
        val month = gregorianMonthsKu.getOrElse(calendar.get(Calendar.MONTH)) { "" }
        val year = calendar.get(Calendar.YEAR)
        val dayOfWeek = weekDaysKu[calendar.get(Calendar.DAY_OF_WEEK)] ?: ""
        return "$day $month $year" to dayOfWeek
    }

    private fun toItem(key: PrayerKey, decimalHours: Double): PrayerTimeItem {
        val totalMinutes = ((decimalHours * 60.0).roundToInt() % 1440 + 1440) % 1440
        return PrayerTimeItem(
            key = key,
            hour = totalMinutes / 60,
            minute = totalMinutes % 60,
        )
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) {
            y -= 1
            m += 12
        }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunPosition(jd: Double): Pair<Double, Double> {
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * sinDeg(g) + 0.020 * sinDeg(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = Math.toDegrees(atan2(cosDeg(e) * sinDeg(l), cosDeg(l))) / 15.0
        val decl = Math.toDegrees(asin(sinDeg(e) * sinDeg(l)))
        val eqTime = q / 15.0 - fixHour(ra)
        return decl to eqTime
    }

    private fun hourAngle(lat: Double, decl: Double, altDeg: Double): Double {
        val cosH = (sinDeg(altDeg) - sinDeg(lat) * sinDeg(decl)) / (cosDeg(lat) * cosDeg(decl))
        val clamped = cosH.coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(clamped)) / 15.0
    }

    private fun asrHourAngle(lat: Double, decl: Double, shadowFactor: Double): Double {
        val altitudeDeg = Math.toDegrees(atan(1.0 / (shadowFactor + tanDeg(abs(lat - decl)))))
        return hourAngle(lat, decl, altitudeDeg)
    }

    private fun sinDeg(deg: Double) = sin(Math.toRadians(deg))
    private fun cosDeg(deg: Double) = cos(Math.toRadians(deg))
    private fun tanDeg(deg: Double) = tan(Math.toRadians(deg))
    private fun fixAngle(a: Double) = (a % 360.0 + 360.0) % 360.0
    private fun fixHour(h: Double) = (h % 24.0 + 24.0) % 24.0
}
