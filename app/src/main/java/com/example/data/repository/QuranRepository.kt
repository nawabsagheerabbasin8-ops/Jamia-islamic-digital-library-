package com.example.data.repository

import android.util.Log
import com.example.data.local.CachedAyahEntity
import com.example.data.local.QuranCacheDao
import com.example.data.model.QuranAyah
import com.example.data.remote.AlQuranCloudApi
import kotlinx.coroutines.CancellationException

class QuranRepository(
    private val api: AlQuranCloudApi,
    private val cacheDao: QuranCacheDao
) {
    suspend fun getSurahAyahs(surahNumber: Int): Result<List<QuranAyah>> {
        return try {
            val cached = cacheDao.getSurahAyahs(surahNumber)
            if (cached.isNotEmpty()) {
                return Result.success(
                    cached.map {
                        QuranAyah(
                            numberInSurah = it.numberInSurah,
                            globalNumber = it.globalNumber,
                            arabicText = it.arabicText,
                            kanzulImanUrdu = it.kanzulImanUrdu,
                            audioUrl = it.audioUrl,
                            juz = it.juz,
                            page = it.page
                        )
                    }
                )
            }

            val response = api.getSurahWithKanzulImanAndAudio(surahNumber)
            val editions = response.data
            if (editions.size < 2) {
                return Result.failure(IllegalStateException("قرآن مجید اور ترجمہ کنزالایمان کا ڈیٹا دستیاب نہیں ہو سکا"))
            }
            val arabicEdition = editions[0].ayahs
            val kanzulImanEdition = editions[1].ayahs
            val audioEdition = editions.getOrNull(2)?.ayahs ?: emptyList()

            val ayahs = arabicEdition.mapIndexed { idx, ar ->
                val ur = kanzulImanEdition.getOrNull(idx)?.text ?: ""
                val audio = audioEdition.getOrNull(idx)?.audio
                QuranAyah(
                    numberInSurah = ar.numberInSurah,
                    globalNumber = ar.number,
                    arabicText = ar.text,
                    kanzulImanUrdu = ur,
                    audioUrl = audio,
                    juz = ar.juz,
                    page = ar.page
                )
            }

            cacheDao.insertAyahs(
                ayahs.map {
                    CachedAyahEntity(
                        id = "${surahNumber}_${it.numberInSurah}",
                        surahNumber = surahNumber,
                        numberInSurah = it.numberInSurah,
                        globalNumber = it.globalNumber,
                        arabicText = it.arabicText,
                        kanzulImanUrdu = it.kanzulImanUrdu,
                        audioUrl = it.audioUrl,
                        juz = it.juz,
                        page = it.page
                    )
                }
            )
            Result.success(ayahs)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e("QuranRepo", "Failed to load Surah $surahNumber", e)
            Result.failure(e)
        }
    }

    suspend fun searchCached(query: String): List<CachedAyahEntity> {
        if (query.isBlank()) return emptyList()
        return cacheDao.searchCachedAyahs(query.trim())
    }
}
