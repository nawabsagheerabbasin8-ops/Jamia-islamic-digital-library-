package com.example.data.repository

import android.util.Log
import com.example.data.local.CachedPrayerDayEntity
import com.example.data.local.PrayerCacheDao
import com.example.data.model.CityOption
import com.example.data.model.MonthlyPrayerEntry
import com.example.data.model.PrayerTimesDay
import com.example.data.remote.AlAdhanApi
import kotlinx.coroutines.CancellationException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.atan
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

class PrayerRepository(
    private val api: AlAdhanApi,
    private val cacheDao: PrayerCacheDao
) {
    private val hijriUrduMonths = mapOf(
        1 to "محرم الحرام",
        2 to "صفر المظفر",
        3 to "ربیع الاول",
        4 to "ربیع الثانی",
        5 to "جمادی الاولیٰ",
        6 to "جمادی الثانیہ",
        7 to "رجب المرجب",
        8 to "شعبان المعظم",
        9 to "رمضان المبارک",
        10 to "شوال المکرم",
        11 to "ذوالقعدہ",
        12 to "ذوالحجہ"
    )

    suspend fun getTodayPrayerTimes(city: CityOption): PrayerTimesDay {
        val dateStr = SimpleDateFormat("dd-MM-yyyy", Locale.US).format(Date())
        val cacheKey = "${city.apiCity}_$dateStr"
        return try {
            val response = api.getTimingsByCity(
                dateDDMMYYYY = dateStr,
                city = city.apiCity,
                country = city.apiCountry,
                method = 1, // University of Islamic Sciences, Karachi (18/18 - Dawat-e-Islami standard)
                school = 1  // Hanafi
            )
            val d = response.data
            val hijriNum = d.date.hijri.month.number
            val result = PrayerTimesDay(
                city = city,
                gregorianDate = d.date.gregorian.date,
                hijriDay = d.date.hijri.day,
                hijriMonthUrdu = hijriUrduMonths[hijriNum] ?: d.date.hijri.month.ar,
                hijriMonthArabic = d.date.hijri.month.ar,
                hijriMonthEnglish = d.date.hijri.month.en,
                hijriYear = d.date.hijri.year,
                weekdayEnglish = d.date.gregorian.weekday.en,
                imsakSehri = cleanTime(d.timings.Imsak),
                fajr = cleanTime(d.timings.Fajr),
                sunrise = cleanTime(d.timings.Sunrise),
                dhuhr = cleanTime(d.timings.Dhuhr),
                asr = cleanTime(d.timings.Asr),
                maghribIftar = cleanTime(d.timings.Maghrib),
                isha = cleanTime(d.timings.Isha),
                methodLabel = "دعوتِ اسلامی / فقہِ حنفی (جامعہ کراچی 18°)",
                isLiveApiSource = true
            )
            cacheDao.insertPrayerDay(
                CachedPrayerDayEntity(
                    cityAndDateKey = cacheKey,
                    cityApiName = city.apiCity,
                    gregorianDate = result.gregorianDate,
                    hijriDay = result.hijriDay,
                    hijriMonthUrdu = result.hijriMonthUrdu,
                    hijriMonthArabic = result.hijriMonthArabic,
                    hijriMonthEnglish = result.hijriMonthEnglish,
                    hijriYear = result.hijriYear,
                    weekdayEnglish = result.weekdayEnglish,
                    imsakSehri = result.imsakSehri,
                    fajr = result.fajr,
                    sunrise = result.sunrise,
                    dhuhr = result.dhuhr,
                    asr = result.asr,
                    maghribIftar = result.maghribIftar,
                    isha = result.isha,
                    methodLabel = result.methodLabel
                )
            )
            result
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("PrayerRepo", "Falling back to cache/astronomical calc for ${city.apiCity}: ${e.message}")
            val cached = cacheDao.getPrayerDay(cacheKey)
            if (cached != null) {
                PrayerTimesDay(
                    city = city,
                    gregorianDate = cached.gregorianDate,
                    hijriDay = cached.hijriDay,
                    hijriMonthUrdu = cached.hijriMonthUrdu,
                    hijriMonthArabic = cached.hijriMonthArabic,
                    hijriMonthEnglish = cached.hijriMonthEnglish,
                    hijriYear = cached.hijriYear,
                    weekdayEnglish = cached.weekdayEnglish,
                    imsakSehri = cached.imsakSehri,
                    fajr = cached.fajr,
                    sunrise = cached.sunrise,
                    dhuhr = cached.dhuhr,
                    asr = cached.asr,
                    maghribIftar = cached.maghribIftar,
                    isha = cached.isha,
                    methodLabel = "${cached.methodLabel} (محفوظ)",
                    isLiveApiSource = false
                )
            } else {
                calculateAstronomicalFallback(city, Calendar.getInstance())
            }
        }
    }

    suspend fun getMonthlyTimetable(city: CityOption, year: Int, month: Int): List<MonthlyPrayerEntry> {
        return try {
            val res = api.getMonthlyCalendarByCity(
                year = year,
                month = month,
                city = city.apiCity,
                country = city.apiCountry,
                method = 1,
                school = 1
            )
            res.data.mapIndexed { index, d ->
                val hijriUrdu = hijriUrduMonths[d.date.hijri.month.number] ?: d.date.hijri.month.ar
                MonthlyPrayerEntry(
                    dayOfMonth = (index + 1).toString(),
                    gregorianDate = d.date.gregorian.date,
                    hijriDateShort = "${d.date.hijri.day} $hijriUrdu",
                    fajr = cleanTime(d.timings.Fajr),
                    dhuhr = cleanTime(d.timings.Dhuhr),
                    asr = cleanTime(d.timings.Asr),
                    maghrib = cleanTime(d.timings.Maghrib),
                    isha = cleanTime(d.timings.Isha),
                    imsak = cleanTime(d.timings.Imsak)
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w("PrayerRepo", "Monthly API error, generating astronomical Hanafi calendar: ${e.message}")
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, year)
                set(Calendar.MONTH, month - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }
            val maxDays = cal.getActualMaximum(Calendar.DAY_OF_MONTH)
            (1..maxDays).map { day ->
                cal.set(Calendar.DAY_OF_MONTH, day)
                val p = calculateAstronomicalFallback(city, cal)
                MonthlyPrayerEntry(
                    dayOfMonth = day.toString(),
                    gregorianDate = p.gregorianDate,
                    hijriDateShort = "${p.hijriDay} ${p.hijriMonthUrdu}",
                    fajr = p.fajr,
                    dhuhr = p.dhuhr,
                    asr = p.asr,
                    maghrib = p.maghribIftar,
                    isha = p.isha,
                    imsak = p.imsakSehri
                )
            }
        }
    }

    private fun cleanTime(raw: String): String = raw.substringBefore(" ").trim()

    // Accurate solar-declination + Hanafi Asr (2x shadow) + Karachi 18/18 fallback when offline
    private fun calculateAstronomicalFallback(city: CityOption, cal: Calendar): PrayerTimesDay {
        val year = cal.get(Calendar.YEAR)
        val month = cal.get(Calendar.MONTH) + 1
        val day = cal.get(Calendar.DAY_OF_MONTH)
        val jd = julianDate(year, month, day) - city.longitude / (15.0 * 24.0)
        val d = jd - 2451545.0
        val g = fixAngle(357.529 + 0.98560028 * d)
        val q = fixAngle(280.459 + 0.98564736 * d)
        val l = fixAngle(q + 1.915 * dsin(g) + 0.020 * dsin(2 * g))
        val e = 23.439 - 0.00000036 * d
        val ra = darctan2(dcos(e) * dsin(l), dcos(l)) / 15.0
        val eqT = q / 15.0 - fixHour(ra)
        val decl = darcsin(dsin(e) * dsin(l))

        val noon = fixHour(12 + city.utcOffsetHours - city.longitude / 15.0 - eqT)
        val fajr = noon - sunAngleTime(18.0, decl, city.latitude)
        val sunrise = noon - sunAngleTime(0.833, decl, city.latitude)
        val dhuhr = noon + (2.0 / 60.0)
        val asrAngle = -darccot(2.0 + dtan(kotlin.math.abs(city.latitude - decl)))
        val asr = noon + sunAngleTime(-asrAngle, decl, city.latitude)
        val maghrib = noon + sunAngleTime(0.833, decl, city.latitude)
        val isha = noon + sunAngleTime(18.0, decl, city.latitude)
        val imsak = fajr - (10.0 / 60.0)

        val dateStr = String.format(Locale.US, "%02d-%02d-%04d", day, month, year)
        val weekday = SimpleDateFormat("EEEE", Locale.US).format(cal.time)
        val hijri = approximateHijri(year, month, day)

        return PrayerTimesDay(
            city = city,
            gregorianDate = dateStr,
            hijriDay = hijri.first.toString(),
            hijriMonthUrdu = hijriUrduMonths[hijri.second] ?: "",
            hijriMonthArabic = hijriUrduMonths[hijri.second] ?: "",
            hijriMonthEnglish = "Hijri",
            hijriYear = hijri.third.toString(),
            weekdayEnglish = weekday,
            imsakSehri = formatHours(imsak),
            fajr = formatHours(fajr),
            sunrise = formatHours(sunrise),
            dhuhr = formatHours(dhuhr),
            asr = formatHours(asr),
            maghribIftar = formatHours(maghrib),
            isha = formatHours(isha),
            methodLabel = "آف لائن حساب (فقہِ حنفی 18°)",
            isLiveApiSource = false
        )
    }

    private fun approximateHijri(y: Int, m: Int, d: Int): Triple<Int, Int, Int> {
        val jd = floor((1461 * (y + 4800 + (m - 14) / 12)) / 4.0) +
            floor((367 * (m - 2 - 12 * ((m - 14) / 12))) / 12.0) -
            floor((3 * ((y + 4900 + (m - 14) / 12) / 100)) / 4.0) + d - 32075
        val l = jd - 1948440 + 10632
        val n = floor((l - 1) / 10631.0)
        val l2 = l - 10631 * n + 354
        val j = (floor((10985 - l2) / 5316.0)) * (floor((50 * l2) / 17719.0)) +
            (floor(l2 / 5670.0)) * (floor((43 * l2) / 15238.0))
        val l3 = l2 - (floor((30 - j) / 15.0)) * (floor((17719 * j) / 50.0)) -
            (floor(j / 16.0)) * (floor((15238 * j) / 43.0)) + 29
        val hm = floor((24 * l3) / 709.0).toInt()
        val hd = (l3 - floor((709 * hm) / 24.0)).toInt()
        val hy = (30 * n + j - 30).toInt()
        return Triple(hd.coerceIn(1, 30), hm.coerceIn(1, 12), hy)
    }

    private fun julianDate(year: Int, month: Int, day: Int): Double {
        var y = year
        var m = month
        if (m <= 2) { y -= 1; m += 12 }
        val a = floor(y / 100.0)
        val b = 2 - a + floor(a / 4.0)
        return floor(365.25 * (y + 4716)) + floor(30.6001 * (m + 1)) + day + b - 1524.5
    }

    private fun sunAngleTime(angle: Double, decl: Double, lat: Double): Double {
        val num = -dsin(angle) - dsin(lat) * dsin(decl)
        val den = dcos(lat) * dcos(decl)
        val cosVal = (num / den).coerceIn(-0.9999, 0.9999)
        return darccos(cosVal) / 15.0
    }

    private fun formatHours(hoursInput: Double): String {
        val hNorm = fixHour(hoursInput + 0.5 / 60.0)
        val h = floor(hNorm).toInt()
        val m = floor((hNorm - h) * 60.0).toInt()
        return String.format(Locale.US, "%02d:%02d", h, m)
    }

    private fun fixAngle(a: Double): Double = a - 360.0 * floor(a / 360.0)
    private fun fixHour(a: Double): Double = a - 24.0 * floor(a / 24.0)
    private fun dsin(d: Double) = sin(d * PI / 180.0)
    private fun dcos(d: Double) = cos(d * PI / 180.0)
    private fun dtan(d: Double) = tan(d * PI / 180.0)
    private fun darcsin(x: Double) = asin(x) * 180.0 / PI
    private fun darccos(x: Double) = acos(x) * 180.0 / PI
    private fun darctan2(y: Double, x: Double) = atan2(y, x) * 180.0 / PI
    private fun darccot(x: Double) = atan(1.0 / x) * 180.0 / PI
}
