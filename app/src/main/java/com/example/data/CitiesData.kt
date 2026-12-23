package com.example.data

object CitiesData {
    val allCities: List<CityInfo> = listOf(
        CityInfo("duhok", "دهۆک", "کوردستان", 36.8669, 42.9884, "Asia/Baghdad", "Duhok", "Iraq", 3),
        CityInfo("zakho", "زاخۆ", "کوردستان", 37.1436, 42.6819, "Asia/Baghdad", "Zakho", "Iraq", 3),
        CityInfo("erbil", "هەولێر", "کوردستان", 36.1911, 44.0092, "Asia/Baghdad", "Erbil", "Iraq", 3),
        CityInfo("suli", "سلێمانی", "کوردستان", 35.5650, 45.4329, "Asia/Baghdad", "Sulaymaniyah", "Iraq", 3),
        CityInfo("akre", "ئاکرێ", "کوردستان", 36.7420, 43.8933, "Asia/Baghdad", "Akre", "Iraq", 3),
        CityInfo("amedi", "ئامێدی", "کوردستان", 37.0925, 43.4878, "Asia/Baghdad", "Amedi", "Iraq", 3),
        CityInfo("halabja", "هەڵەبجە", "کوردستان", 35.1778, 45.9861, "Asia/Baghdad", "Halabja", "Iraq", 3),
        CityInfo("kirkuk", "کەرکوک", "کوردستان", 35.4681, 44.3922, "Asia/Baghdad", "Kirkuk", "Iraq", 3),
        CityInfo("mosul", "موسڵ", "عێراق", 36.3489, 43.1577, "Asia/Baghdad", "Mosul", "Iraq", 3),
        CityInfo("baghdad", "بەغدا", "عێراق", 33.3152, 44.3661, "Asia/Baghdad", "Baghdad", "Iraq", 3),
        CityInfo("basra", "بەسرە", "عێراق", 30.5085, 47.7804, "Asia/Baghdad", "Basra", "Iraq", 3),
        CityInfo("mecca", "مەککەیا پیرۆز", "سعودیە", 21.4225, 39.8262, "Asia/Riyadh", "Mecca", "Saudi Arabia", 4),
        CityInfo("medina", "مەدینەیا پیرۆز", "سعودیە", 24.4672, 39.6111, "Asia/Riyadh", "Medina", "Saudi Arabia", 4),
        CityInfo("istanbul", "ئەستەنبوڵ", "تورکیا", 41.0082, 28.9784, "Europe/Istanbul", "Istanbul", "Turkey", 13),
        CityInfo("berlin", "بەرلین", "ئەڵمانیا", 52.5200, 13.4050, "Europe/Berlin", "Berlin", "Germany", 3),
        CityInfo("stockholm", "ستۆکهۆڵم", "سوێد", 59.3293, 18.0686, "Europe/Stockholm", "Stockholm", "Sweden", 3),
        CityInfo("london", "لەندەن", "بەریتانیا", 51.5072, -0.1276, "Europe/London", "London", "United Kingdom", 3),
        CityInfo("paris", "پاریس", "فەرەنسا", 48.8566, 2.3522, "Europe/Paris", "Paris", "France", 12),
    )

    val defaultCity: CityInfo = allCities.first()

    fun findById(id: String): CityInfo = allCities.firstOrNull { it.id == id } ?: defaultCity
}
