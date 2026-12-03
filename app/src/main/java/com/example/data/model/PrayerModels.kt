package com.example.data.model

data class CityOption(
    val apiCity: String,
    val apiCountry: String,
    val urduName: String,
    val arabicName: String,
    val englishName: String,
    val latitude: Double,
    val longitude: Double,
    val utcOffsetHours: Double
)

object DawatEIslamiCities {
    val cities = listOf(
        CityOption("Karachi", "Pakistan", "کراچی، پاکستان", "كراتشي، باكستان", "Karachi, Pakistan", 24.8607, 67.0011, 5.0),
        CityOption("Lahore", "Pakistan", "لاہور، پاکستان", "لاهور، باكستان", "Lahore, Pakistan", 31.5204, 74.3587, 5.0),
        CityOption("Islamabad", "Pakistan", "اسلام آباد، پاکستان", "إسلام آباد، باكستان", "Islamabad, Pakistan", 33.6844, 73.0479, 5.0),
        CityOption("Rawalpindi", "Pakistan", "راولپنڈی، پاکستان", "روالبندي، باكستان", "Rawalpindi, Pakistan", 33.5651, 73.0169, 5.0),
        CityOption("Multan", "Pakistan", "ملتان، پاکستان", "ملتان، باكستان", "Multan, Pakistan", 30.1575, 71.5249, 5.0),
        CityOption("Faisalabad", "Pakistan", "فیصل آباد، پاکستان", "فيصل آباد، باكستان", "Faisalabad, Pakistan", 31.4504, 73.1350, 5.0),
        CityOption("Hyderabad", "Pakistan", "حیدرآباد، پاکستان", "حيدر آباد، باكستان", "Hyderabad, Pakistan", 25.3960, 68.3578, 5.0),
        CityOption("Peshawar", "Pakistan", "پشاور، پاکستان", "بيشاور، باكستان", "Peshawar, Pakistan", 34.0151, 71.5249, 5.0),
        CityOption("Quetta", "Pakistan", "کوئٹہ، پاکستان", "كويتا، باكستان", "Quetta, Pakistan", 30.1798, 66.9750, 5.0),
        CityOption("Gujranwala", "Pakistan", "گوجرانوالہ، پاکستان", "غوجرانوالا، باكستان", "Gujranwala, Pakistan", 32.1877, 74.1945, 5.0),
        CityOption("Sialkot", "Pakistan", "سیالکوٹ، پاکستان", "سيالكوت، باكستان", "Sialkot, Pakistan", 32.4945, 74.5229, 5.0),
        CityOption("Bahawalpur", "Pakistan", "بہاولپور، پاکستان", "بهاولبور، باكستان", "Bahawalpur, Pakistan", 29.3544, 71.6911, 5.0),
        CityOption("Sukkur", "Pakistan", "سکھر، پاکستان", "سكھر، باكستان", "Sukkur, Pakistan", 27.7052, 68.8574, 5.0),
        CityOption("Makkah", "Saudi Arabia", "مکہ مکرمہ", "مكة المكرمة", "Makkah, KSA", 21.3891, 39.8579, 3.0),
        CityOption("Madinah", "Saudi Arabia", "مدینہ منورہ", "المدينة المنورة", "Madinah, KSA", 24.5247, 39.5692, 3.0),
        CityOption("Dubai", "United Arab Emirates", "دبئی، امارات", "دبي، الإمارات", "Dubai, UAE", 25.2048, 55.2708, 4.0),
        CityOption("London", "United Kingdom", "لندن، برطانیہ", "لندن، بريطانيا", "London, UK", 51.5072, -0.1276, 0.0),
        CityOption("Birmingham", "United Kingdom", "برمنگھم، برطانیہ", "برمنغهام، بريطانيا", "Birmingham, UK", 52.4862, -1.8904, 0.0),
        CityOption("New York", "United States", "نیویارک، امریکہ", "نيويورك، أمريكا", "New York, USA", 40.7128, -74.0060, -5.0)
    )

    fun findByApiCity(name: String): CityOption =
        cities.firstOrNull { it.apiCity.equals(name, ignoreCase = true) } ?: cities.first()
}

data class PrayerTimesDay(
    val city: CityOption,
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
    val methodLabel: String,
    val isLiveApiSource: Boolean
)

data class MonthlyPrayerEntry(
    val dayOfMonth: String,
    val gregorianDate: String,
    val hijriDateShort: String,
    val fajr: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val imsak: String
)
