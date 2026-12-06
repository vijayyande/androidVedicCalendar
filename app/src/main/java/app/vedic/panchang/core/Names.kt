package app.vedic.panchang.core

/** Bilingual (English transliteration / Hindi) names used throughout the panchang. */
object Names {
    private val TITHI_EN = listOf(
        "Pratipada", "Dwitiya", "Tritiya", "Chaturthi", "Panchami", "Shashthi", "Saptami", "Ashtami",
        "Navami", "Dashami", "Ekadashi", "Dwadashi", "Trayodashi", "Chaturdashi",
    )
    private val TITHI_HI = listOf(
        "प्रतिपदा", "द्वितीया", "तृतीया", "चतुर्थी", "पंचमी", "षष्ठी", "सप्तमी", "अष्टमी",
        "नवमी", "दशमी", "एकादशी", "द्वादशी", "त्रयोदशी", "चतुर्दशी",
    )

    /** [t] is 1..30 */
    private fun x(lang: Lang, en: String, hi: String) = when (lang) {
        Lang.EN -> en
        Lang.HI, Lang.MR -> hi
        else -> Translit.to(hi, lang)
    }

    fun tithi(t: Int, lang: Lang): String = when (t) {
        15 -> x(lang, "Purnima", "पूर्णिमा")
        30 -> x(lang, "Amavasya", "अमावस्या")
        else -> x(lang, TITHI_EN[(t - 1) % 15], TITHI_HI[(t - 1) % 15])
    }

    fun paksha(shukla: Boolean, lang: Lang) =
        if (shukla) x(lang, "Shukla Paksha", "शुक्ल पक्ष") else x(lang, "Krishna Paksha", "कृष्ण पक्ष")

    private val NAK_EN = listOf(
        "Ashwini", "Bharani", "Krittika", "Rohini", "Mrigashira", "Ardra", "Punarvasu", "Pushya", "Ashlesha",
        "Magha", "Purva Phalguni", "Uttara Phalguni", "Hasta", "Chitra", "Swati", "Vishakha", "Anuradha",
        "Jyeshtha", "Mula", "Purva Ashadha", "Uttara Ashadha", "Shravana", "Dhanishta", "Shatabhisha",
        "Purva Bhadrapada", "Uttara Bhadrapada", "Revati",
    )
    private val NAK_HI = listOf(
        "अश्विनी", "भरणी", "कृत्तिका", "रोहिणी", "मृगशिरा", "आर्द्रा", "पुनर्वसु", "पुष्य", "आश्लेषा",
        "मघा", "पूर्वा फाल्गुनी", "उत्तरा फाल्गुनी", "हस्त", "चित्रा", "स्वाति", "विशाखा", "अनुराधा",
        "ज्येष्ठा", "मूल", "पूर्वाषाढ़ा", "उत्तराषाढ़ा", "श्रवण", "धनिष्ठा", "शतभिषा",
        "पूर्वभाद्रपद", "उत्तरभाद्रपद", "रेवती",
    )

    fun nakshatra(i: Int, lang: Lang) = x(lang, NAK_EN[i % 27], NAK_HI[i % 27])

    private val YOGA_EN = listOf(
        "Vishkambha", "Priti", "Ayushman", "Saubhagya", "Shobhana", "Atiganda", "Sukarma", "Dhriti", "Shula",
        "Ganda", "Vriddhi", "Dhruva", "Vyaghata", "Harshana", "Vajra", "Siddhi", "Vyatipata", "Variyan",
        "Parigha", "Shiva", "Siddha", "Sadhya", "Shubha", "Shukla", "Brahma", "Indra", "Vaidhriti",
    )
    private val YOGA_HI = listOf(
        "विष्कुम्भ", "प्रीति", "आयुष्मान", "सौभाग्य", "शोभन", "अतिगण्ड", "सुकर्मा", "धृति", "शूल",
        "गण्ड", "वृद्धि", "ध्रुव", "व्याघात", "हर्षण", "वज्र", "सिद्धि", "व्यतीपात", "वरीयान",
        "परिघ", "शिव", "सिद्ध", "साध्य", "शुभ", "शुक्ल", "ब्रह्म", "ऐन्द्र", "वैधृति",
    )

    fun yoga(i: Int, lang: Lang) = x(lang, YOGA_EN[i % 27], YOGA_HI[i % 27])

    private val KARANA_EN = listOf(
        "Bava", "Balava", "Kaulava", "Taitila", "Gara", "Vanija", "Vishti (Bhadra)",
        "Shakuni", "Chatushpada", "Naga", "Kimstughna",
    )
    private val KARANA_HI = listOf(
        "बव", "बालव", "कौलव", "तैतिल", "गर", "वणिज", "विष्टि (भद्रा)",
        "शकुनि", "चतुष्पद", "नाग", "किंस्तुघ्न",
    )

    /** [k] is the half-tithi index 0..59 */
    fun karana(k: Int, lang: Lang): String {
        val i = when {
            k == 0 -> 10
            k >= 57 -> 7 + (k - 57)
            else -> (k - 1) % 7
        }
        return x(lang, KARANA_EN[i], KARANA_HI[i])
    }

    private val VARA_EN = listOf(
        "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday",
    )
    private val VARA_SA_EN = listOf(
        "Ravivara", "Somavara", "Mangalavara", "Budhavara", "Guruvara", "Shukravara", "Shanivara",
    )
    private val VARA_HI = listOf(
        "रविवार", "सोमवार", "मंगलवार", "बुधवार", "गुरुवार", "शुक्रवार", "शनिवार",
    )

    fun vara(i: Int, lang: Lang): String = when (lang) {
        Lang.EN -> VARA_EN[i]
        Lang.HI -> VARA_HI[i]
        else -> java.time.DayOfWeek.of(if (i == 0) 7 else i)
            .getDisplayName(java.time.format.TextStyle.FULL, lang.locale)
    }

    fun varaSanskrit(i: Int, lang: Lang) = if (lang == Lang.EN) VARA_SA_EN[i] else vara(i, lang)

    private val MONTH_EN = listOf(
        "Chaitra", "Vaishakha", "Jyeshtha", "Ashadha", "Shravana", "Bhadrapada",
        "Ashvin", "Kartika", "Margashirsha", "Pausha", "Magha", "Phalguna",
    )
    private val MONTH_HI = listOf(
        "चैत्र", "वैशाख", "ज्येष्ठ", "आषाढ़", "श्रावण", "भाद्रपद",
        "आश्विन", "कार्तिक", "मार्गशीर्ष", "पौष", "माघ", "फाल्गुन",
    )

    fun month(i: Int, lang: Lang, adhika: Boolean = false): String {
        val k = ((i % 12) + 12) % 12
        val n = x(lang, MONTH_EN[k], MONTH_HI[k])
        return if (adhika) x(lang, "Adhika ", "अधिक ").let { it + n } else n
    }

    private val RASHI_EN = listOf(
        "Mesha (Aries)", "Vrishabha (Taurus)", "Mithuna (Gemini)", "Karka (Cancer)", "Simha (Leo)",
        "Kanya (Virgo)", "Tula (Libra)", "Vrischika (Scorpio)", "Dhanu (Sagittarius)",
        "Makara (Capricorn)", "Kumbha (Aquarius)", "Meena (Pisces)",
    )
    private val RASHI_HI = listOf(
        "मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुम्भ", "मीन",
    )

    fun rashi(i: Int, lang: Lang) = x(lang, RASHI_EN[i % 12], RASHI_HI[i % 12])

    private val RITU_EN = listOf("Vasanta (Spring)", "Grishma (Summer)", "Varsha (Monsoon)", "Sharad (Autumn)", "Hemanta (Pre-winter)", "Shishira (Winter)")
    private val RITU_HI = listOf("वसंत", "ग्रीष्म", "वर्षा", "शरद", "हेमंत", "शिशिर")

    /** Season by lunar month index (0 = Chaitra). */
    fun ritu(monthIdx: Int, lang: Lang) = x(lang, RITU_EN[(monthIdx / 2) % 6], RITU_HI[(monthIdx / 2) % 6])

    fun ayana(sunRashi: Int, lang: Lang): String {
        val uttara = sunRashi >= 9 || sunRashi <= 2
        return if (uttara) x(lang, "Uttarayana", "उत्तरायण") else x(lang, "Dakshinayana", "दक्षिणायन")
    }

    private val SAMVATSARA = listOf(
        "Prabhava", "Vibhava", "Shukla", "Pramodoota", "Prajotpatti", "Angirasa", "Shrimukha", "Bhava",
        "Yuva", "Dhatri", "Ishvara", "Bahudhanya", "Pramathi", "Vikrama", "Vrisha", "Chitrabhanu",
        "Subhanu", "Tarana", "Parthiva", "Vyaya", "Sarvajit", "Sarvadhari", "Virodhi", "Vikriti",
        "Khara", "Nandana", "Vijaya", "Jaya", "Manmatha", "Durmukhi", "Hevilambi", "Vilambi", "Vikari",
        "Sharvari", "Plava", "Shubhakrit", "Shobhakrit", "Krodhi", "Vishvavasu", "Parabhava", "Plavanga",
        "Kilaka", "Saumya", "Sadharana", "Virodhikrit", "Paridhavi", "Pramadicha", "Ananda", "Rakshasa",
        "Nala", "Pingala", "Kalayukti", "Siddharthi", "Raudri", "Durmati", "Dundubhi", "Rudhirodgari",
        "Raktakshi", "Krodhana", "Akshaya",
    )

    fun samvatsara(shaka: Int) = SAMVATSARA[((shaka + 11) % 60 + 60) % 60]

    /** Vikram Samvat (Chaitra-based) for the given lunar month and civil date. */
    fun vikramSamvat(monthIdx: Int, year: Int, civilMonth: Int): Int =
        if (monthIdx >= 9 && civilMonth <= 4) year + 56 else year + 57

    // Ekadashi names by purnimanta month: (Krishna, Shukla)
    private val EKADASHI = listOf(
        "Papmochani" to "Kamada",
        "Varuthini" to "Mohini",
        "Apara" to "Nirjala",
        "Yogini" to "Devshayani",
        "Kamika" to "Shravana Putrada",
        "Aja" to "Parivartini",
        "Indira" to "Papankusha",
        "Rama" to "Prabodhini (Dev Uthani)",
        "Utpanna" to "Mokshada (Gita Jayanti)",
        "Saphala" to "Pausha Putrada (Vaikuntha)",
        "Shattila" to "Jaya",
        "Vijaya" to "Amalaki",
    )

    private val EKADASHI_HI = mapOf(
        "Papmochani" to "पापमोचिनी", "Kamada" to "कामदा", "Varuthini" to "वरूथिनी", "Mohini" to "मोहिनी",
        "Apara" to "अपरा", "Nirjala" to "निर्जला", "Yogini" to "योगिनी", "Devshayani" to "देवशयनी",
        "Kamika" to "कामिका", "Shravana Putrada" to "श्रावण पुत्रदा", "Aja" to "अजा", "Parivartini" to "परिवर्तिनी",
        "Indira" to "इंदिरा", "Papankusha" to "पापांकुशा", "Rama" to "रमा", "Prabodhini (Dev Uthani)" to "प्रबोधिनी (देव उठनी)",
        "Utpanna" to "उत्पन्ना", "Mokshada (Gita Jayanti)" to "मोक्षदा (गीता जयंती)", "Saphala" to "सफला",
        "Pausha Putrada (Vaikuntha)" to "पौष पुत्रदा (वैकुंठ)", "Shattila" to "षटतिला", "Jaya" to "जया",
        "Vijaya" to "विजया", "Amalaki" to "आमलकी", "Padmini" to "पद्मिनी", "Parama" to "परमा",
    )

    fun ekadashiHi(en: String) = EKADASHI_HI[en] ?: en

    fun ekadashi(purnimantaIdx: Int, shukla: Boolean, adhika: Boolean): String {
        if (adhika) return if (shukla) "Padmini" else "Parama"
        val p = EKADASHI[purnimantaIdx % 12]
        return if (shukla) p.second else p.first
    }
}
