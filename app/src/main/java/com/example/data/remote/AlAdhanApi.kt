package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AlAdhanSingleResponse(
    val code: Int,
    val status: String,
    val data: AlAdhanDayData
)

@JsonClass(generateAdapter = true)
data class AlAdhanCalendarResponse(
    val code: Int,
    val status: String,
    val data: List<AlAdhanDayData>
)

@JsonClass(generateAdapter = true)
data class AlAdhanDayData(
    val timings: AlAdhanTimings,
    val date: AlAdhanDateWrapper
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String,
    val Imsak: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanDateWrapper(
    val readable: String,
    val gregorian: AlAdhanGregorian,
    val hijri: AlAdhanHijri
)

@JsonClass(generateAdapter = true)
data class AlAdhanGregorian(
    val date: String,
    val weekday: AlAdhanWeekday
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijri(
    val date: String,
    val day: String,
    val month: AlAdhanHijriMonth,
    val year: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonth(
    val number: Int,
    val en: String,
    val ar: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanWeekday(
    val en: String
)

interface AlAdhanApi {
    // method=1 (University of Islamic Sciences, Karachi) + school=1 (Hanafi)
    @GET("v1/timingsByCity/{date}")
    suspend fun getTimingsByCity(
        @Path("date") dateDDMMYYYY: String,
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int = 1,
        @Query("school") school: Int = 1
    ): AlAdhanSingleResponse

    @GET("v1/calendarByCity/{year}/{month}")
    suspend fun getMonthlyCalendarByCity(
        @Path("year") year: Int,
        @Path("month") month: Int,
        @Query("city") city: String,
        @Query("country") country: String,
        @Query("method") method: Int = 1,
        @Query("school") school: Int = 1
    ): AlAdhanCalendarResponse
}
