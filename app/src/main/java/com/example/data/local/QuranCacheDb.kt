package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase

@Entity(tableName = "cached_ayahs")
data class CachedAyahEntity(
    @PrimaryKey val id: String, // "surah_ayah" e.g., "1_1"
    val surahNumber: Int,
    val numberInSurah: Int,
    val globalNumber: Int,
    val arabicText: String,
    val kanzulImanUrdu: String,
    val audioUrl: String?,
    val juz: Int,
    val page: Int
)

@Entity(tableName = "cached_prayers")
data class CachedPrayerDayEntity(
    @PrimaryKey val cityAndDateKey: String, // e.g., "Karachi_02-12-2026"
    val cityApiName: String,
    val gregorianDate: String,
    val hijriDay: String,
    val hijriMonthUrdu: String,
    val hijriMonthArabic: String,
    val hijriMonthEnglish: String,
    val hijriYear: String,
    val weekdayEnglish: String,
    val imsakSehri: String,
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghribIftar: String,
    val isha: String,
    val methodLabel: String
)

@Dao
interface QuranCacheDao {
    @Query("SELECT * FROM cached_ayahs WHERE surahNumber = :surahNumber ORDER BY numberInSurah ASC")
    suspend fun getSurahAyahs(surahNumber: Int): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE juz = :juzNumber ORDER BY globalNumber ASC")
    suspend fun getJuzAyahs(juzNumber: Int): List<CachedAyahEntity>

    @Query("SELECT * FROM cached_ayahs WHERE kanzulImanUrdu LIKE '%' || :query || '%' OR arabicText LIKE '%' || :query || '%' LIMIT 50")
    suspend fun searchCachedAyahs(query: String): List<CachedAyahEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAyahs(ayahs: List<CachedAyahEntity>)
}

@Dao
interface PrayerCacheDao {
    @Query("SELECT * FROM cached_prayers WHERE cityAndDateKey = :key LIMIT 1")
    suspend fun getPrayerDay(key: String): CachedPrayerDayEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPrayerDay(day: CachedPrayerDayEntity)
}

@Database(
    entities = [CachedAyahEntity::class, CachedPrayerDayEntity::class],
    version = 1,
    exportSchema = false
)
abstract class JamiaCacheDatabase : RoomDatabase() {
    abstract fun quranDao(): QuranCacheDao
    abstract fun prayerDao(): PrayerCacheDao

    companion object {
        @Volatile
        private var instance: JamiaCacheDatabase? = null

        fun getInstance(context: Context): JamiaCacheDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    JamiaCacheDatabase::class.java,
                    "jamia_cache_db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { instance = it }
            }
    }
}
