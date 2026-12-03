package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class AlQuranMultiEditionResponse(
    val code: Int,
    val status: String,
    val data: List<AlQuranEditionData>
)

@JsonClass(generateAdapter = true)
data class AlQuranSingleEditionResponse(
    val code: Int,
    val status: String,
    val data: AlQuranEditionData
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionData(
    val number: Int? = null,
    val name: String? = null,
    val englishName: String? = null,
    val ayahs: List<AlQuranAyahDto> = emptyList()
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val number: Int,
    val text: String,
    val audio: String? = null,
    val numberInSurah: Int,
    val juz: Int,
    val page: Int,
    val surah: AlQuranSurahShort? = null
)

@JsonClass(generateAdapter = true)
data class AlQuranSurahShort(
    val number: Int,
    val name: String,
    val englishName: String
)

interface AlQuranCloudApi {
    // Authentic Arabic Uthmani + Imam Ahmad Raza Khan Kanz-ul-Iman + Mishary Alafasy recitation
    @GET("v1/surah/{surahNumber}/editions/quran-uthmani,ur.kanzuliman,ar.alafasy")
    suspend fun getSurahWithKanzulImanAndAudio(
        @Path("surahNumber") surahNumber: Int
    ): AlQuranMultiEditionResponse

    @GET("v1/juz/{juzNumber}/quran-uthmani")
    suspend fun getJuzArabic(@Path("juzNumber") juzNumber: Int): AlQuranSingleEditionResponse

    @GET("v1/juz/{juzNumber}/ur.kanzuliman")
    suspend fun getJuzKanzulIman(@Path("juzNumber") juzNumber: Int): AlQuranSingleEditionResponse
}
