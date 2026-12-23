package com.example.data

import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AladhanTimingsResponse(
    val data: AladhanData? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanData(
    val timings: AladhanTimings? = null,
)

@JsonClass(generateAdapter = true)
data class AladhanTimings(
    val Fajr: String = "",
    val Sunrise: String = "",
    val Dhuhr: String = "",
    val Asr: String = "",
    val Maghrib: String = "",
    val Isha: String = "",
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahResponse(
    val data: AlQuranSurahData? = null,
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahData(
    val number: Int = 0,
    val name: String = "",
    val ayahs: List<AlQuranAyah> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class AlQuranAyah(
    val numberInSurah: Int = 0,
    val text: String = "",
)

interface AladhanApiService {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int = 3,
    ): AladhanTimingsResponse
}

interface AlQuranApiService {
    @GET("v1/surah/{number}/quran-uthmani")
    suspend fun getSurah(@Path("number") number: Int): AlQuranSurahResponse
}

object IslamicNetworkClient {
    private val moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient = OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val aladhanApi: AladhanApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AladhanApiService::class.java)
    }

    val alQuranApi: AlQuranApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApiService::class.java)
    }

    fun parseTimeToItem(key: PrayerKey, raw: String): PrayerTimeItem? {
        val clean = raw.substringBefore(" ").trim()
        val parts = clean.split(":")
        if (parts.size < 2) return null
        val h = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        if (h !in 0..23 || m !in 0..59) return null
        return PrayerTimeItem(key = key, hour = h, minute = m)
    }
}
