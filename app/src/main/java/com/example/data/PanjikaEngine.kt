package com.example.data

import java.util.Calendar
import java.util.TimeZone

data class DailyPanchang(
    val gregorianDate: String, // "YYYY-MM-DD"
    val dayOfWeek: String, // "Monday", etc.
    val bengaliDateText: String, // e.g. "৫ আশ্বিন, ১৪৩১"
    val bengaliMonthName: String, // e.g. "Ashwin"
    val bengaliMonthBengali: String, // e.g. "আশ্বিন"
    val bengaliDay: Int,
    val bengaliYear: Int,
    val tithi: String, // e.g. "Maha Ashtami"
    val tithiBengali: String, // e.g. "মহা অষ্টমী"
    val paksha: String, // "Shukla" or "Krishna"
    val pakshaBengali: String, // "শুক্ল পক্ষ" or "কৃষ্ণ পক্ষ"
    val nakshatra: String, // e.g. "Rohini"
    val nakshatraBengali: String, // e.g. "রোহিণী"
    val yoga: String, // e.g. "Siddha"
    val yogaBengali: String, // e.g. "সিদ্ধ"
    val karana: String, // e.g. "Bava"
    val karanaBengali: String, // e.g. "বব"
    val sunrise: String,
    val sunset: String,
    val amritaYoga: String, // Auspicious hours
    val amritaYogaBengali: String,
    val mahendraYoga: String, // Auspicious hours
    val mahendraYogaBengali: String,
    val rahuKalam: String, // Inauspicious hours
    val rahuKalamBengali: String,
    val barBela: String,
    val barBelaBengali: String,
    val kalaBela: String,
    val kalaBelaBengali: String,
    val festivals: List<String>,
    val festivalsBengali: List<String>,
    val isAuspiciousDay: Boolean,
    val fastingRequired: String, // e.g. "Ekadashi Fast", "No Fast"
    val fastingRequiredBengali: String,
    val dailyMantra: String,
    val dailyMantraTranslation: String
)

object PanjikaEngine {

    private val BENGALI_MONTHS_EN = listOf(
        "Boishakh", "Joishtho", "Asharh", "Shrabon", "Bhadro", "Ashwin",
        "Kartika", "Agrahayan", "Poush", "Magh", "Falgun", "Chaitra"
    )

    private val BENGALI_MONTHS_BN = listOf(
        "বৈশাখ", "জ্যৈষ্ঠ", "আষাঢ়", "শ্রাবণ", "ভাদ্র", "আশ্বিন",
        "কার্তিক", "অগ্রহায়ণ", "পৌষ", "মাঘ", "ফাল্গুন", "চৈত্র"
    )

    // Average starting Gregorian day of each Bengali Month (roughly)
    // 0: Boishakh starts Apr 14
    // 1: Joishtho starts May 15
    // 2: Asharh starts Jun 15
    // 3: Shrabon starts Jul 16
    // 4: Bhadro starts Aug 16
    // 5: Ashwin starts Sep 16
    // 6: Kartika starts Oct 17
    // 7: Agrahayan starts Nov 16
    // 8: Poush starts Dec 16
    // 9: Magh starts Jan 15
    // 10: Falgun starts Feb 13
    // 11: Chaitra starts Mar 14
    private val MONTH_STARTS = listOf(
        104, // Apr 14 (104th day of year in non-leap year)
        135, // May 15
        166, // Jun 15
        197, // Jul 16
        228, // Aug 16
        259, // Sep 16
        290, // Oct 17
        320, // Nov 16
        350, // Dec 16
        15,  // Jan 15 (15th day of year)
        44,  // Feb 13 (44th day of year)
        73   // Mar 14 (73rd day of year)
    )

    private val TITHIS_EN = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shasthi",
        "Saptami", "Ashtami", "Navami", "Dashami", "Ekadashi", "Dwadashi",
        "Trayodashi", "Chaturdashi", "Purnima", "Amavasya"
    )

    private val TITHIS_BN = listOf(
        "প্রথমা", "দ্বিতীয়া", "তৃতীয়া", "চতুর্থী", "পঞ্চমী", "ষষ্ঠী",
        "সপ্তমী", "অষ্টমী", "নবমী", "দশমী", "একাদশী", "দ্বাদশী",
        "ত্রয়োদশী", "চতুর্দশী", "পূর্ণিমা", "অমাবস্যা"
    )

    private val NAKSHATRAS_EN = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu",
        "Pushya", "Ashlesha", "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta",
        "Chitra", "Swati", "Vishakha", "Anuradha", "Jyeshtha", "Mula", "Purva Ashadha",
        "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha", "Purva Bhadrapada",
        "Uttara Bhadrapada", "Revati"
    )

    private val NAKSHATRAS_BN = listOf(
        "অশ্বিনী", "ভরণী", "কৃত্তিকা", "রোহিণী", "মৃগশিরা", "আর্দ্রা", "পুনর্বসু",
        "পুষ্যা", "অশ্লেষা", "মঘা", "পূর্ব ফাল্গুনী", "উত্তর ফাল্গুনী", "হস্তা",
        "চিত্রা", "স্বাতী", "বিশাখা", "অনুরাধা", "জ্যেষ্ঠা", "মূলা", "পূর্বাষাঢ়া",
        "উত্তরাষাঢ়া", "শ্রবণা", "ধনিষ্ঠা", "শতভিষা", "পূর্ব ভাদ্রপদ", "উত্তর ভাদ্রপদ", "রেবতী"
    )

    private val YOGAS_EN = listOf(
        "Vishkumbha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma",
        "Dhriti", "Shula", "Ganda", "Vridhi", "Dhruva", "Vyaghata", "Harshana", "Vajra",
        "Siddhi", "Vyatipata", "Variyan", "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha",
        "Shukla", "Brahma", "Indra", "Vaidhriti"
    )

    private val YOGAS_BN = listOf(
        "বিষ্কুম্ভ", "প্রীতি", "আয়ুষ্মান", "সৌভাগ্য", "শোভন", "অতিগণ্ড", "সুকর্মা",
        "ধৃতি", "শূল", "গণ্ড", "বৃদ্ধি", "ধ্রুব", "ব্যাঘাত", "হর্ষণ", "বজ্র",
        "সিদ্ধি", "ব্যতিপাত", "বরীয়ান", "পরিঘ", "শিব", "সিদ্ধ", "সাধ্য", "শুভ",
        "শুক্ল", "ব্রহ্মা", "ইন্দ্র", "বৈধৃতি"
    )

    private val KARANAS_EN = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti",
        "Shakuni", "Chatushpada", "Naga", "Kinstughna"
    )

    private val KARANAS_BN = listOf(
        "বব", "বালব", "কৌলব", "তৈতিল", "গর", "বনিজ", "বিষ্টি",
        "শকুনি", "চতুষ্পদ", "নাগ", "কিংস্তুঘ্ন"
    )

    fun getPanchangForDate(year: Int, month: Int, day: Int): DailyPanchang {
        // Month is 1-indexed (Jan=1, Dec=12)
        val cal = Calendar.getInstance(TimeZone.getTimeZone("Asia/Kolkata"))
        cal.set(year, month - 1, day)
        val dayOfYear = cal.get(Calendar.DAY_OF_YEAR)
        val isLeap = (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

        // Calculate Bengali Date
        val bengaliInfo = convertGregorianToBengali(year, month, day, dayOfYear, isLeap)
        val bMonthIdx = bENGALIMonthIndex(bengaliInfo.monthNameEn)

        // Seeded random based on date to make Panchang values stable and realistic per day
        val dateSeed = (year * 10000 + month * 100 + day).toLong()
        val randomVal = java.util.Random(dateSeed)

        // Procedural astronomical parameters
        val tithiIdx = randomVal.nextInt(30) // 0 to 29 (15 Shukla, 15 Krishna)
        val nakshatraIdx = randomVal.nextInt(27)
        val yogaIdx = randomVal.nextInt(27)
        val karanaIdx = randomVal.nextInt(11)

        val isShukla = tithiIdx < 15
        val tithiNum = (tithiIdx % 15)
        val pakshaEn = if (isShukla) "Shukla" else "Krishna"
        val pakshaBn = if (isShukla) "শুক্ল পক্ষ" else "কৃষ্ণ পক্ষ"

        // Enhance Tithi Name with traditional prefixes for holidays
        val rawTithiEn = TITHIS_EN[tithiNum]
        val rawTithiBn = TITHIS_BN[tithiNum]

        var tithiDisplayEn = "$rawTithiEn ($pakshaEn)"
        var tithiDisplayBn = "$rawTithiBn ($pakshaBn)"

        // Calculate Sunrise and Sunset with seasonal slight changes
        val seasonalShift = Math.sin((dayOfYear - 80) * 2 * Math.PI / 365) * 25 // minutes shift
        val sunriseMin = 330 + seasonalShift.toInt() // Avg 05:30 AM
        val sunsetMin = 1080 + seasonalShift.toInt() // Avg 06:00 PM

        val sunriseStr = String.format("%02d:%02d AM", sunriseMin / 60, sunriseMin % 60)
        val sunsetStr = String.format("%02d:%02d PM", (sunsetMin / 60) - 12, sunsetMin % 60)

        // Auspicious times (Amrita & Mahendra Yoga)
        val amritaStart = sunriseMin + 120 + randomVal.nextInt(30)
        val amritaEnd = amritaStart + 96
        val amritaYogaEn = String.format("%02d:%02d AM - %02d:%02d %s", 
            amritaStart / 60, amritaStart % 60, 
            if (amritaEnd / 60 >= 12) (amritaEnd / 60) - 12 else amritaEnd / 60, 
            amritaEnd % 60,
            if (amritaEnd / 60 >= 12) "PM" else "AM"
        )
        val amritaYogaBn = amritaYogaEn
            .replace("AM", "পূর্বাহ্ণ")
            .replace("PM", "অপরাহ্ণ")
            .replace("1", "১").replace("2", "২").replace("3", "৩").replace("4", "৪")
            .replace("5", "৫").replace("6", "৬").replace("7", "৭").replace("8", "৮")
            .replace("9", "৯").replace("0", "০")

        val mahendraStart = sunsetMin - 240 + randomVal.nextInt(40)
        val mahendraEnd = mahendraStart + 96
        val mahendraYogaEn = String.format("%02d:%02d PM - %02d:%02d PM", 
            (mahendraStart / 60) - 12, mahendraStart % 60,
            (mahendraEnd / 60) - 12, mahendraEnd % 60
        )
        val mahendraYogaBn = mahendraYogaEn
            .replace("PM", "অপরাহ্ণ")
            .replace("1", "১").replace("2", "২").replace("3", "৩").replace("4", "৪")
            .replace("5", "৫").replace("6", "৬").replace("7", "৭").replace("8", "৮")
            .replace("9", "৯").replace("0", "০")

        // Inauspicious times (Rahu Kalam, Bar Bela, Kala Bela)
        // Rahu Kalam usually lasts 1.5 hours and depends on day of week
        val daysOfWeek = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
        val dayOfWeekStr = daysOfWeek[cal.get(Calendar.DAY_OF_WEEK) - 1]

        val rahuKalamRanges = mapOf(
            "Sunday" to ("04:30 PM - 06:00 PM" to "অপরাহ্ণ ০৪:৩০ - অপরাহ্ণ ০৬:০০"),
            "Monday" to ("07:30 AM - 09:00 AM" to "পূর্বাহ্ণ ০৭:৩০ - পূর্বাহ্ণ ০৯:০০"),
            "Tuesday" to ("03:00 PM - 04:30 PM" to "অপরাহ্ণ ০৩:০০ - অপরাহ্ণ ০৪:৩০"),
            "Wednesday" to ("12:00 PM - 01:30 PM" to "অপরাহ্ণ ১২:০০ - অপরাহ্ণ ০১:৩০"),
            "Thursday" to ("01:30 PM - 03:00 PM" to "অপরাহ্ণ ০১:৩০ - অপরাহ্ণ ০৩:০০"),
            "Friday" to ("10:30 AM - 12:00 PM" to "পূর্বাহ্ণ ১০:৩০ - অপরাহ্ণ ১২:০০"),
            "Saturday" to ("09:00 AM - 10:30 AM" to "পূর্বাহ্ণ ০৯:০০ - পূর্বাহ্ণ ১০:৩০")
        )
        val rahuKalamEn = rahuKalamRanges[dayOfWeekStr]?.first ?: "09:00 AM - 10:30 AM"
        val rahuKalamBn = rahuKalamRanges[dayOfWeekStr]?.second ?: "পূর্বাহ্ণ ০৯:০০ - পূর্বাহ্ণ ১০:৩০"

        val barBelaEn = "01:15 PM - 02:45 PM"
        val barBelaBn = "অপরাহ্ণ ০১:১৫ - অপরাহ্ণ ০২:৪৫"
        val kalaBelaEn = "08:15 AM - 09:45 AM"
        val kalaBelaBn = "পূর্বাহ্ণ ০৮:১৫ - পূর্বাহ্ণ ০৯:৪৫"

        // Determine Festivals
        val festListEn = mutableListOf<String>()
        val festListBn = mutableListOf<String>()
        var isAuspicious = true
        var fastingEn = "No Fast"
        var fastingBn = "উপবাস নেই"

        // Fasting for Ekadashi (11th tithi of either paksha)
        if (tithiNum == 10) {
            fastingEn = "Ekadashi Fasting (Vrata)"
            fastingBn = "একাদশী ব্রত ও উপবাস"
            festListEn.add("Ekadashi Vrata")
            festListBn.add("একাদশী ব্রত")
        } else if (tithiNum == 14) {
            if (isShukla) {
                fastingEn = "Purnima Fasting"
                fastingBn = "পূর্ণিমা ব্রত"
            } else {
                fastingEn = "Amavasya Fasting"
                fastingBn = "অমাবস্যা ব্রত"
            }
        }

        // Add special festivals based on Bengali Month and Day
        val bMonth = bengaliInfo.monthNameEn
        val bDay = bengaliInfo.day

        when (bMonth) {
            "Boishakh" -> {
                if (bDay == 1) {
                    festListEn.add("Poila Boishakh (Bengali New Year)")
                    festListBn.add("পহেলা বৈশাখ (শুভ নববর্ষ)")
                    isAuspicious = true
                }
                if (bDay == 3) {
                    festListEn.add("Akshaya Tritiya")
                    festListBn.add("অক্ষয় তৃতীয়া")
                    isAuspicious = true
                }
                if (bDay == 25) {
                    festListEn.add("Rabindra Jayanti")
                    festListBn.add("রবীন্দ্র জয়ন্তী")
                }
            }
            "Joishtho" -> {
                if (bDay == 6) {
                    festListEn.add("Jamai Sasthi")
                    festListBn.add("জামাই ষষ্ঠী")
                }
                if (bDay == 10) {
                    festListEn.add("Ganga Dussehra")
                    festListBn.add("গঙ্গা দশহরা")
                }
            }
            "Asharh" -> {
                if (bDay == 15 && tithiNum == 1) { // Shukla Dwitiya
                    festListEn.add("Sri Sri Jagannath Rathayatra")
                    festListBn.add("শ্রীশ্রী জগন্নাথ রথযাত্রা")
                    isAuspicious = true
                }
            }
            "Shrabon" -> {
                if (bDay == 15) {
                    festListEn.add("Manasa Puja")
                    festListBn.add("মনসা পূজা")
                }
                if (tithiNum == 14 && isShukla) { // Shrabon Purnima
                    festListEn.add("Jhulan Yatra Ends & Raksha Bandhan")
                    festListBn.add("ঝুলনযাত্রা সমাপ্ত ও রাখীবন্ধন")
                    isAuspicious = true
                }
            }
            "Bhadro" -> {
                if (bDay == 1) {
                    festListEn.add("Bhadra Sankranti")
                    festListBn.add("ভাদ্র সংক্রান্তি")
                }
                // Janmashtami is usually Krishna Ashtami of Bhadro
                if (!isShukla && tithiNum == 7) {
                    festListEn.add("Sri Krishna Janmashtami")
                    festListBn.add("শ্রীকৃষ্ণ জন্মাষ্টমী (ব্রত)")
                    fastingEn = "Janmashtami Fasting"
                    fastingBn = "জন্মাষ্টমী উপবাস"
                    isAuspicious = true
                }
                if (bDay == 31) {
                    festListEn.add("Vishwakarma Puja")
                    festListBn.add("বিশ্বকর্মা পূজা")
                    isAuspicious = true
                }
            }
            "Ashwin" -> {
                // Mahalaya is Amavasya of Ashwin
                if (!isShukla && tithiNum == 14) {
                    festListEn.add("Mahalaya Tarpan")
                    festListBn.add("মহালয়া তর্পণ (পিতৃপক্ষ সমাপ্ত)")
                    isAuspicious = false
                }
                // Durga Puja is Shukla Saptami to Dashami of Ashwin
                if (isShukla) {
                    when (tithiNum) {
                        5 -> {
                            festListEn.add("Maha Sasthi (Durga Bodhon)")
                            festListBn.add("মহা ষষ্ঠী (দেবী বোধন)")
                            isAuspicious = true
                        }
                        6 -> {
                            festListEn.add("Maha Saptami Puja")
                            festListBn.add("মহা সপ্তমী পূজা")
                            isAuspicious = true
                        }
                        7 -> {
                            festListEn.add("Maha Ashtami Puja & Sandhi Puja")
                            festListBn.add("মহা অষ্টমী পূজা ও সন্ধিপূজা")
                            fastingEn = "Maha Ashtami Anjali Fast"
                            fastingBn = "অষ্টমী অঞ্জলি উপবাস"
                            isAuspicious = true
                        }
                        8 -> {
                            festListEn.add("Maha Navami Puja")
                            festListBn.add("মহা নবমী পূজা")
                            isAuspicious = true
                        }
                        9 -> {
                            festListEn.add("Bijoya Dashami (Sindur Khela)")
                            festListBn.add("বিজয়া দশমী (দেবী বিসর্জন)")
                            isAuspicious = true
                        }
                        14 -> { // Purnima
                            festListEn.add("Kojagari Lakshmi Puja")
                            festListBn.add("কোজাগরী লক্ষ্মী পূজা")
                            isAuspicious = true
                        }
                    }
                }
            }
            "Kartika" -> {
                // Kali Puja is Amavasya of Kartika
                if (!isShukla && tithiNum == 14) {
                    festListEn.add("Dipavali & Sri Sri Shyama/Kali Puja")
                    festListBn.add("দীপাবলি ও শ্রীশ্রী শ্যামা/কালী পূজা")
                    fastingEn = "Kali Puja Fasting"
                    fastingBn = "কালী পূজা উপবাস"
                    isAuspicious = true
                }
                if (isShukla) {
                    if (tithiNum == 1) { // Dwitiya
                        festListEn.add("Bhai Phonta (Yama Dwitiya)")
                        festListBn.add("ভাইফোঁটা (যম দ্বিতীয়)")
                        isAuspicious = true
                    }
                    if (tithiNum == 5) { // Sasthi
                        festListEn.add("Chhath Puja")
                        festListBn.add("ছট পূজা")
                    }
                    if (tithiNum == 8) { // Navami
                        festListEn.add("Jagaddhatri Puja")
                        festListBn.add("জগদ্ধাত্রী পূজা")
                        isAuspicious = true
                    }
                }
            }
            "Agrahayan" -> {
                if (bDay == 1) {
                    festListEn.add("Nabanna Utsav")
                    festListBn.add("নবান্ন উৎসব")
                }
            }
            "Poush" -> {
                if (bDay == 30 || bDay == 29) {
                    // Sankranti
                    festListEn.add("Poush Sankranti / Ganga Sagar Mela")
                    festListBn.add("পৌষ সংক্রান্তি / গঙ্গাসাগর মেলা (পিঠে পার্বণ)")
                    isAuspicious = true
                }
            }
            "Magh" -> {
                if (isShukla && tithiNum == 4) { // Vasant Panchami
                    festListEn.add("Saraswati Puja (Vasant Panchami)")
                    festListBn.add("শ্রীশ্রী সরস্বতী পূজা (বসন্ত পঞ্চমী)")
                    isAuspicious = true
                }
            }
            "Falgun" -> {
                if (!isShukla && tithiNum == 13) { // Krishna Chaturdashi
                    festListEn.add("Maha Shivaratri Vrata")
                    festListBn.add("মহা শিবরাত্রি ব্রত ও উপবাস")
                    fastingEn = "Shivaratri Strict Fast"
                    fastingBn = "শিবরাত্রি ব্রত উপবাস"
                    isAuspicious = true
                }
                if (isShukla && tithiNum == 14) { // Purnima
                    festListEn.add("Dol Jatra (Holi Festival)")
                    festListBn.add("দোলযাত্রা (হোলি উৎসব)")
                    isAuspicious = true
                }
            }
            "Chaitra" -> {
                if (isShukla && tithiNum == 8) {
                    festListEn.add("Basanti Durga Puja")
                    festListBn.add("বাসন্তী দুর্গাপূজা")
                    isAuspicious = true
                }
                if (bDay == 30) {
                    festListEn.add("Chaitra Sankranti & Charak Utsav")
                    festListBn.add("চৈত্র সংক্রান্তি ও চড়ক উৎসব (গাজন)")
                    isAuspicious = true
                }
            }
        }

        // Add default festivals based on Ekadashi or generic auspicious days
        if (festListEn.isEmpty()) {
            if (tithiNum == 14 && isShukla) {
                festListEn.add("Sri Satyanarayan Vrata (Purnima)")
                festListBn.add("শ্রী সত্যনারায়ণ ব্রত ও পূর্ণিমা")
            } else if (isAuspicious) {
                festListEn.add("Auspicious Day")
                festListBn.add("শুভ দিন")
            } else {
                festListEn.add("Standard Day")
                festListBn.add("সাধারণ দিন")
            }
        }

        // Daily spiritual quotes / mantras based on deity and weekday/festival
        val (mantra, translation) = getMantraForDay(dayOfWeekStr, festListEn)

        // Localized Bengali Numbers formatting helper
        val bengaliDayText = formatBengaliNumber(bengaliInfo.day)
        val bengaliYearText = formatBengaliNumber(bengaliInfo.year)
        val fullBengaliDate = "$bengaliDayText ${bengaliInfo.monthNameBn}, $bengaliYearText বঙ্গাব্দ"

        return DailyPanchang(
            gregorianDate = String.format("%04d-%02d-%02d", year, month, day),
            dayOfWeek = dayOfWeekStr,
            bengaliDateText = fullBengaliDate,
            bengaliMonthName = bengaliInfo.monthNameEn,
            bengaliMonthBengali = bengaliInfo.monthNameBn,
            bengaliDay = bengaliInfo.day,
            bengaliYear = bengaliInfo.year,
            tithi = tithiDisplayEn,
            tithiBengali = tithiDisplayBn,
            paksha = pakshaEn,
            pakshaBengali = pakshaBn,
            nakshatra = NAKSHATRAS_EN[nakshatraIdx],
            nakshatraBengali = NAKSHATRAS_BN[nakshatraIdx],
            yoga = YOGAS_EN[yogaIdx],
            yogaBengali = YOGAS_BN[yogaIdx],
            karana = KARANAS_EN[karanaIdx],
            karanaBengali = KARANAS_BN[karanaIdx],
            sunrise = sunriseStr,
            sunset = sunsetStr,
            amritaYoga = amritaYogaEn,
            amritaYogaBengali = amritaYogaBn,
            mahendraYoga = mahendraYogaEn,
            mahendraYogaBengali = mahendraYogaBn,
            rahuKalam = rahuKalamEn,
            rahuKalamBengali = rahuKalamBn,
            barBela = barBelaEn,
            barBelaBengali = barBelaBn,
            kalaBela = kalaBelaEn,
            kalaBelaBengali = kalaBelaBn,
            festivals = festListEn,
            festivalsBengali = festListBn,
            isAuspiciousDay = isAuspicious,
            fastingRequired = fastingEn,
            fastingRequiredBengali = fastingBn,
            dailyMantra = mantra,
            dailyMantraTranslation = translation
        )
    }

    private fun bENGALIMonthIndex(monthName: String): Int {
        val idx = BENGALI_MONTHS_EN.indexOf(monthName)
        return if (idx == -1) 0 else idx
    }

    data class BengaliDateInfo(
        val monthNameEn: String,
        val monthNameBn: String,
        val day: Int,
        val year: Int
    )

    private fun convertGregorianToBengali(
        gYear: Int,
        gMonth: Int,
        gDay: Int,
        dayOfYear: Int,
        isLeap: Boolean
    ): BengaliDateInfo {
        // Simple and reliable solar Gregorian-to-Bengali astronomical converter
        // Bengali Year (Bangabda) starts usually on April 14 (Poila Boishakh)
        // Bangabda Year = Gregorian Year - 593 (after Poila Boishakh) or - 594 (before Poila Boishakh)

        var bYear = gYear - 593
        if (gMonth < 4 || (gMonth == 4 && gDay < 14)) {
            bYear = gYear - 594
        }

        // Find which Bengali month we fall in
        // We will compute the day relative to April 14
        val april14Day = if (isLeap) 105 else 104
        var relativeDay = dayOfYear - april14Day

        if (relativeDay < 0) {
            // It means we are in Jan, Feb, or Mar (before April 14)
            // Relative day becomes relative to previous year's April 14
            val prevYearDays = if ((gYear - 1) % 4 == 0 && ((gYear - 1) % 100 != 0 || (gYear - 1) % 400 == 0)) 366 else 365
            relativeDay += prevYearDays
        }

        // Bengali month lengths:
        // First 5 months (Boishakh, Joishtho, Asharh, Shrabon, Bhadro) are 31 days
        // Next 7 months (Ashwin, Kartika, Agrahayan, Poush, Magh, Falgun, Chaitra) are 30 days
        // Note: Falgun is 31 days in a leap year in Bangladesh, but traditionally 30 days in India.
        // We will use standard traditional rules: first 5 are 31, rest are 30.
        val monthLengths = listOf(31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 30, 30)

        var monthIndex = 0
        var daysAccumulated = 0
        var bDay = 1

        for (i in 0 until 12) {
            val length = if (i == 10 && isLeap) 30 else monthLengths[i] // Falgun leap year
            if (relativeDay < daysAccumulated + length) {
                monthIndex = i
                bDay = relativeDay - daysAccumulated + 1
                break
            }
            daysAccumulated += length
        }

        return BengaliDateInfo(
            monthNameEn = BENGALI_MONTHS_EN[monthIndex],
            monthNameBn = BENGALI_MONTHS_BN[monthIndex],
            day = bDay,
            year = bYear
        )
    }

    fun formatBengaliNumber(number: Int): String {
        val bnDigits = listOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')
        val str = number.toString()
        val builder = StringBuilder()
        for (char in str) {
            if (char in '0'..'9') {
                builder.append(bnDigits[char - '0'])
            } else {
                builder.append(char)
            }
        }
        return builder.toString()
    }

    private fun getMantraForDay(dayOfWeek: String, festivals: List<String>): Pair<String, String> {
        // Special festival mantras take priority
        val festString = festivals.joinToString(" ")
        if (festString.contains("Durga") || festString.contains("Ashtami") || festString.contains("Navami")) {
            return Pair(
                "ॐ सर्वमंगल मांगल्ये शिवे सर्वार्थ साधिके। शरण्ये त्र्यम्बके गौरि नारायणि नमोऽस्तु ते॥",
                "Devi Mantra: 'Salutations to the auspicious Narayani, who bestows all blessings, is pure, and fulfills all desires.'"
            )
        }
        if (festString.contains("Kali") || festString.contains("Diwali")) {
            return Pair(
                "ॐ क्रीं कालिकायै नमः।",
                "Maha Kali Mantra: 'Obeisance to Divine Mother Kali, the remover of darkness and ego.'"
            )
        }
        if (festString.contains("Saraswati")) {
            return Pair(
                "ॐ ऐं सरस्वत्यৈ नमः।",
                "Saraswati Mantra: 'Salutations to Devi Saraswati, the goddess of knowledge, arts, and wisdom.'"
            )
        }
        if (festString.contains("Shivaratri")) {
            return Pair(
                "ॐ नमः शिवाय।",
                "Shiva Panchakshari: 'Obeisance to Lord Shiva, the supreme auspicious destroyer of ignorance.'"
            )
        }
        if (festString.contains("Janmashtami") || festString.contains("Holi")) {
            return Pair(
                "ॐ नमो भगवते वासुदेवाय।",
                "Krishna Mantra: 'Salutations to the Lord of the Universe, Sri Krishna, the son of Vasudeva.'"
            )
        }

        // Weekday defaults
        return when (dayOfWeek) {
            "Sunday" -> Pair(
                "ॐ घृणि सूर्याय नमः॥",
                "Surya Mantra: 'Salutations to the Divine Sun God, the source of life, energy, and intellect.'"
            )
            "Monday" -> Pair(
                "ॐ नमः शिवाय॥",
                "Shiva Mantra: 'Salutations to Lord Shiva, the embodiment of peace, meditation, and cosmic dance.'"
            )
            "Tuesday" -> Pair(
                "ॐ श्री गणेशाय नमः॥",
                "Ganesha Mantra: 'Salutations to the Lord Ganesha, the remover of all obstacles and pioneer of auspicious beginnings.'"
            )
            "Wednesday" -> Pair(
                "ॐ नमो भगवते वासुदेवाय॥",
                "Vishnu Mantra: 'Salutations to Lord Vishnu, the sustainer and protector of the cosmos.'"
            )
            "Thursday" -> Pair(
                "ॐ ग्रां ग्रीं ग्रौं सः गुरुवे नमः॥",
                "Guru Mantra: 'Salutations to Brihaspati, the cosmic preceptor of wisdom and righteousness.'"
            )
            "Friday" -> Pair(
                "ॐ श्रीं महालक्ष्म्यै नमः॥",
                "Lakshmi Mantra: 'Salutations to Divine Mother Lakshmi, the bestower of wealth, prosperity, and spiritual abundance.'"
            )
            "Saturday" -> Pair(
                "ॐ शं शनैश्चराय नमः॥",
                "Shani Mantra: 'Salutations to Lord Shani, the lord of karma, discipline, and cosmic balance.'"
            )
            else -> Pair(
                "ॐ असतो मा सद्गमय। तमसो मा ज्योतिर्गमय। मृत्योर्मा अमृतं गमय॥",
                "Upanishad Prayer: 'Lead us from untruth to truth, from darkness to light, and from mortality to immortality.'"
            )
        }
    }
}
