package com.example.data.local

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.localization.AppLanguage
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "jamia_preferences")

data class UserLocalPrefs(
    val language: AppLanguage = AppLanguage.URDU,
    val selectedCity: String = "Karachi",
    val prayerNotificationsEnabled: Boolean = true,
    val adhanAlertEnabled: Boolean = true,
    val darkModeOverride: Boolean? = null,
    val lastReadSurah: Int = 1,
    val lastReadAyah: Int = 1,
    val duroodCount: Long = 0L
)

class AppPreferences(private val context: Context) {
    private val appContext = context.applicationContext

    private object Keys {
        val LANGUAGE = stringPreferencesKey("language")
        val SELECTED_CITY = stringPreferencesKey("selected_city")
        val PRAYER_NOTIF = booleanPreferencesKey("prayer_notif")
        val ADHAN_ALERT = booleanPreferencesKey("adhan_alert")
        val DARK_MODE = stringPreferencesKey("dark_mode") // "system", "light", "dark"
        val LAST_SURAH = intPreferencesKey("last_surah")
        val LAST_AYAH = intPreferencesKey("last_ayah")
        val DUROOD_COUNT = longPreferencesKey("durood_count")
    }

    val prefsFlow: Flow<UserLocalPrefs> = appContext.dataStore.data.map { prefs ->
        val darkPref = when (prefs[Keys.DARK_MODE]) {
            "dark" -> true
            "light" -> false
            else -> null
        }
        UserLocalPrefs(
            language = AppLanguage.fromCode(prefs[Keys.LANGUAGE]),
            selectedCity = prefs[Keys.SELECTED_CITY] ?: "Karachi",
            prayerNotificationsEnabled = prefs[Keys.PRAYER_NOTIF] ?: true,
            adhanAlertEnabled = prefs[Keys.ADHAN_ALERT] ?: true,
            darkModeOverride = darkPref,
            lastReadSurah = prefs[Keys.LAST_SURAH] ?: 1,
            lastReadAyah = prefs[Keys.LAST_AYAH] ?: 1,
            duroodCount = prefs[Keys.DUROOD_COUNT] ?: 0L
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        appContext.dataStore.edit { it[Keys.LANGUAGE] = language.code }
    }

    suspend fun setCity(city: String) {
        appContext.dataStore.edit { it[Keys.SELECTED_CITY] = city }
    }

    suspend fun setPrayerNotifications(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.PRAYER_NOTIF] = enabled }
    }

    suspend fun setAdhanAlert(enabled: Boolean) {
        appContext.dataStore.edit { it[Keys.ADHAN_ALERT] = enabled }
    }

    suspend fun setDarkMode(mode: Boolean?) {
        appContext.dataStore.edit {
            it[Keys.DARK_MODE] = when (mode) {
                true -> "dark"
                false -> "light"
                null -> "system"
            }
        }
    }

    suspend fun setLastRead(surah: Int, ayah: Int) {
        appContext.dataStore.edit {
            it[Keys.LAST_SURAH] = surah
            it[Keys.LAST_AYAH] = ayah
        }
    }

    suspend fun setDuroodCount(count: Long) {
        appContext.dataStore.edit { it[Keys.DUROOD_COUNT] = count }
    }
}
