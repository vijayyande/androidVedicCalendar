package app.vedic.panchang.core

import java.time.DayOfWeek
import java.time.LocalDate
import kotlin.math.floor

enum class Cat(val en: String, val hi: String, val argb: Long, val priority: Int) {
    HINDU("Hindu festival", "हिन्दू पर्व", 0xFFE4572E, 0),
    OTHER("Sikh / Jain / Buddhist", "सिख / जैन / बौद्ध", 0xFFC2417E, 1),
    NATIONAL("National", "राष्ट्रीय", 0xFF2E8B57, 2),
    ISLAMIC("Islamic", "इस्लामी", 0xFF138A8A, 3),
    CHRISTIAN("Christian", "ईसाई", 0xFF3F6FD1, 4),
    VRAT("Vrat & Sankranti", "व्रत / संक्रांति", 0xFFC58F00, 5),
    INTERNATIONAL("International", "अंतरराष्ट्रीय", 0xFF7E57C2, 6);

    fun label(lang: Lang) = when (lang) {
        Lang.EN -> en
        Lang.HI, Lang.MR -> hi
        else -> Translit.to(hi, lang)
    }
}

data class Event(
    val en: String,
    val hi: String,
    val cat: Cat,
    val note: String? = null,
    /** Minor observances are hidden on days that already carry a major festival. */
    val minor: Boolean = false,
) {
    fun name(lang: Lang): String = when (lang) {
        Lang.EN -> en
        Lang.HI, Lang.MR -> hi
        else -> Translit.to(hi, lang)
    }

    fun shortName(lang: Lang): String {
        val n = name(lang)
        return n.substringBefore(" / ").substringBefore(" (").substringBefore(" · ")
    }
}

data class State(val tithi: Int, val month: Int, val adhika: Boolean)

class Rule(val month: Int, val tithi: Int, val kala: Kala, val make: (State) -> Event)

private fun r(month: Int, tithi: Int, kala: Kala, en: String, hi: String, cat: Cat, note: String? = null) =
    Rule(month, tithi, kala) { Event(en, hi, cat, note) }

private const val CH = 0
private const val VA = 1
private const val JY = 2
private const val AS = 3
private const val SH = 4
private const val BH = 5
private const val AW = 6
private const val KA = 7
private const val MA = 8
private const val PA = 9
private const val MG = 10
private const val PH = 11

// Krishna paksha tithi numbers (16 = Pratipada ... 30 = Amavasya)
private const val K4 = 19
private const val K5 = 20
private const val K8 = 23
private const val K13 = 28
private const val K14 = 29

private val S = Kala.SUNRISE
private val MD = Kala.MADHYAHNA
private val AP = Kala.APARAHNA
private val PR = Kala.PRADOSH
private val NI = Kala.NISHITHA
private val MR = Kala.MOONRISE

object FestivalRules {
    val rules: List<Rule> = listOf(
        // ---- Chaitra
        r(CH, 1, S, "Ugadi / Gudi Padwa", "उगादी / गुड़ी पड़वा", Cat.HINDU, "Hindu New Year: Chaitra Shukla Pratipada. Begins Chaitra Navaratri."),
        r(CH, 3, S, "Gangaur", "गणगौर", Cat.HINDU, "Worship of Goddess Gauri by women, celebrated especially in Rajasthan."),
        r(CH, 9, MD, "Ram Navami", "राम नवमी", Cat.HINDU, "Birth anniversary of Lord Rama, observed at midday."),
        r(CH, 13, S, "Mahavir Jayanti", "महावीर जयंती", Cat.OTHER, "Birth anniversary of Lord Mahavira, 24th Jain Tirthankara."),
        r(CH, 15, S, "Hanuman Jayanti", "हनुमान जयंती", Cat.HINDU, "Birth anniversary of Lord Hanuman."),
        // ---- Vaishakha
        r(VA, 3, MD, "Akshaya Tritiya", "अक्षय तृतीया", Cat.HINDU, "An ever-auspicious day for new beginnings, gold and charity."),
        r(VA, 9, MD, "Sita Navami", "सीता नवमी", Cat.HINDU, "Appearance day of Goddess Sita."),
        r(VA, 14, PR, "Narasimha Jayanti", "नृसिंह जयंती", Cat.HINDU, "Appearance of Lord Vishnu as Narasimha."),
        r(VA, 30, S, "Vat Savitri Vrat / Shani Jayanti", "वट सावित्री व्रत / शनि जयंती", Cat.HINDU, "Married women fast for their husbands' long life; also the birth of Lord Shani."),
        r(VA, 15, S, "Buddha Purnima", "बुद्ध पूर्णिमा", Cat.OTHER, "Birth, enlightenment and nirvana of Gautama Buddha."),
        // ---- Jyeshtha
        r(JY, 10, S, "Ganga Dussehra", "गंगा दशहरा", Cat.HINDU, "Descent of the river Ganga to earth."),
        // ---- Ashadha
        r(AS, 2, S, "Jagannath Rath Yatra", "जगन्नाथ रथ यात्रा", Cat.HINDU, "Grand chariot festival of Lord Jagannath at Puri."),
        r(AS, 15, S, "Guru Purnima", "गुरु पूर्णिमा", Cat.HINDU, "Honouring teachers and Sage Vyasa."),
        // ---- Shravana
        r(SH, 3, S, "Hariyali Teej", "हरियाली तीज", Cat.HINDU, "Monsoon festival dedicated to Shiva and Parvati."),
        r(SH, 5, S, "Nag Panchami", "नाग पंचमी", Cat.HINDU, "Worship of serpent deities."),
        r(SH, 15, S, "Raksha Bandhan", "रक्षा बंधन", Cat.HINDU, "Sisters tie rakhi on brothers' wrists, celebrating their bond."),
        r(SH, K8, MD, "Krishna Janmashtami", "कृष्ण जन्माष्टमी", Cat.HINDU, "Birth of Lord Krishna at midnight."),
        // ---- Bhadrapada
        r(BH, 3, S, "Hartalika Teej", "हरतालिका तीज", Cat.HINDU, "Women fast for marital bliss, honouring Parvati."),
        r(BH, 4, MD, "Ganesh Chaturthi", "गणेश चतुर्थी", Cat.HINDU, "Birth of Lord Ganesha; ten-day festival begins."),
        r(BH, 8, MD, "Radha Ashtami", "राधा अष्टमी", Cat.HINDU, "Appearance day of Goddess Radha."),
        r(BH, 14, S, "Anant Chaturdashi", "अनंत चतुर्दशी", Cat.HINDU, "Ganesh Visarjan; worship of Lord Anant Vishnu."),
        r(BH, 30, S, "Mahalaya Amavasya (Sarva Pitru)", "महालय अमावस्या (सर्वपितृ)", Cat.HINDU, "Offerings to all ancestors, ending Pitru Paksha."),
        // ---- Ashvin
        r(AW, 1, S, "Sharad Navaratri begins", "शारदीय नवरात्रि प्रारंभ", Cat.HINDU, "Nine nights of Goddess Durga. Ghatasthapana."),
        r(AW, 6, S, "Durga Puja begins (Shashthi)", "दुर्गा पूजा आरंभ (षष्ठी)", Cat.HINDU, "Bodhon of Goddess Durga."),
        r(AW, 8, S, "Durga Ashtami", "दुर्गा अष्टमी", Cat.HINDU, "Maha Ashtami; Kanya Pujan."),
        r(AW, 9, S, "Maha Navami", "महा नवमी", Cat.HINDU, "Ninth night of Navaratri; Ayudha Puja."),
        r(AW, 10, AP, "Vijayadashami (Dussehra)", "विजयादशमी (दशहरा)", Cat.HINDU, "Victory of good over evil: Rama over Ravana and Durga over Mahishasura."),
        r(AW, 15, PR, "Sharad Purnima (Kojagari)", "शरद पूर्णिमा (कोजागरी)", Cat.HINDU, "Brightest full moon of the year; Lakshmi worship."),
        r(AW, K4, MR, "Karva Chauth", "करवा चौथ", Cat.HINDU, "Married women fast from sunrise until moonrise."),
        r(AW, K8, PR, "Ahoi Ashtami", "अहोई अष्टमी", Cat.HINDU, "Mothers fast for the wellbeing of their children."),
        r(AW, K13, PR, "Dhanteras", "धनतेरस", Cat.HINDU, "First day of Diwali: worship of Dhanvantari and Lakshmi."),
        r(AW, K14, S, "Naraka Chaturdashi (Choti Diwali)", "नरक चतुर्दशी (छोटी दिवाली)", Cat.HINDU, "Victory of Krishna over Narakasura."),
        r(AW, 30, PR, "Diwali (Lakshmi Puja)", "दीवाली (लक्ष्मी पूजा)", Cat.HINDU, "Festival of lights; worship of Goddess Lakshmi on Amavasya evening."),
        // ---- Kartika
        r(KA, 1, S, "Govardhan Puja / Gujarati New Year", "गोवर्धन पूजा / गुजराती नव वर्ष", Cat.HINDU, "Annakut offering; start of the Vikram Samvat year in Gujarat."),
        r(KA, 2, AP, "Bhai Dooj", "भाई दूज", Cat.HINDU, "Sisters pray for their brothers' long life."),
        r(KA, 6, PR, "Chhath Puja", "छठ पूजा", Cat.HINDU, "Sandhya Arghya to the setting Sun."),
        r(KA, 12, S, "Tulsi Vivah", "तुलसी विवाह", Cat.HINDU, "Ceremonial marriage of Tulsi with Lord Vishnu."),
        r(KA, 15, S, "Kartik Purnima / Dev Diwali", "कार्तिक पूर्णिमा / देव दीपावली", Cat.HINDU, "Festival of lights of the gods; holy dip in the Ganga."),
        r(KA, 15, S, "Guru Nanak Jayanti", "गुरु नानक जयंती", Cat.OTHER, "Birth anniversary of Guru Nanak Dev, first Sikh Guru (Gurpurab)."),
        // ---- Margashirsha
        r(MA, 5, S, "Vivah Panchami", "विवाह पंचमी", Cat.HINDU, "Wedding anniversary of Lord Rama and Sita."),
        r(MA, 15, PR, "Dattatreya Jayanti", "दत्तात्रेय जयंती", Cat.HINDU, "Birth of Lord Dattatreya."),
        // ---- Pausha
        r(PA, 30, S, "Mauni Amavasya", "मौनी अमावस्या", Cat.HINDU, "Silent observance and holy bath (Magha Amavasya in the Purnimanta calendar)."),
        r(PA, 7, S, "Guru Gobind Singh Jayanti", "गुरु गोबिंद सिंह जयंती", Cat.OTHER, "Birth anniversary of the tenth Sikh Guru."),
        // ---- Magha
        r(MG, 4, MD, "Ganesh Jayanti (Magha)", "गणेश जयंती (माघ)", Cat.HINDU, "Appearance day of Lord Ganesha, also called Tilkund Chaturthi."),
        r(MG, 5, S, "Vasant Panchami", "वसंत पंचमी", Cat.HINDU, "Saraswati Puja; arrival of spring."),
        r(MG, 7, S, "Ratha Saptami", "रथ सप्तमी", Cat.HINDU, "Worship of the Sun God."),
        r(MG, K14, NI, "Maha Shivaratri", "महा शिवरात्रि", Cat.HINDU, "Great night of Lord Shiva; night-long vigil."),
        // ---- Phalguna
        r(PH, 15, PR, "Holika Dahan", "होलिका दहन", Cat.HINDU, "Bonfire marking the victory of devotion over evil."),
        r(PH, K5, S, "Rang Panchami", "रंग पंचमी", Cat.HINDU, "Colour festival after Holi."),
        r(PH, K8, S, "Sheetala Ashtami", "शीतला अष्टमी", Cat.HINDU, "Worship of Goddess Sheetala (Basoda)."),
        // ---- Generic recurring observances (any month)
        Rule(-1, 11, S) { s ->
            val n = Names.ekadashi(s.month, true, s.adhika)
            Event("$n Ekadashi", "${Names.ekadashiHi(n)} एकादशी", Cat.VRAT, "Shukla Paksha Ekadashi: fasting day dedicated to Lord Vishnu.")
        },
        Rule(-1, 26, S) { s ->
            val n = Names.ekadashi((s.month + 1) % 12, false, s.adhika)
            Event("$n Ekadashi", "${Names.ekadashiHi(n)} एकादशी", Cat.VRAT, "Krishna Paksha Ekadashi: fasting day dedicated to Lord Vishnu.")
        },
        Rule(-1, 15, PR) { Event("Purnima", "पूर्णिमा", Cat.VRAT, "Full moon day.", minor = true) },
        Rule(-1, 30, MD) { Event("Amavasya", "अमावस्या", Cat.VRAT, "New moon day; offerings to ancestors.", minor = true) },
        Rule(-1, K4, MR) { Event("Sankashti Chaturthi", "संकष्टी चतुर्थी", Cat.VRAT, "Fast for Lord Ganesha, broken after moonrise.", minor = true) },
        Rule(-1, 13, PR) { Event("Pradosh Vrat", "प्रदोष व्रत", Cat.VRAT, "Evening fast dedicated to Lord Shiva.", minor = true) },
        Rule(-1, K13, PR) { Event("Pradosh Vrat", "प्रदोष व्रत", Cat.VRAT, "Evening fast dedicated to Lord Shiva.", minor = true) },
        Rule(-1, K14, NI) { Event("Masik Shivaratri", "मासिक शिवरात्रि", Cat.VRAT, "Monthly night of Lord Shiva.", minor = true) },
    )
}

private val RASHI_SANKRANTI = listOf(
    "Mesha", "Vrishabha", "Mithuna", "Karka", "Simha", "Kanya", "Tula", "Vrischika", "Dhanu", "Makara", "Kumbha", "Meena",
)
private val RASHI_SANKRANTI_HI = listOf(
    "मेष", "वृषभ", "मिथुन", "कर्क", "सिंह", "कन्या", "तुला", "वृश्चिक", "धनु", "मकर", "कुम्भ", "मीन",
)

private class Fixed(val m: Int, val d: Int, val en: String, val hi: String, val cat: Cat, val note: String? = null)

private val FIXED = listOf(
    Fixed(1, 1, "New Year's Day", "नव वर्ष", Cat.INTERNATIONAL, "First day of the Gregorian year."),
    Fixed(1, 12, "National Youth Day", "राष्ट्रीय युवा दिवस", Cat.NATIONAL, "Swami Vivekananda's birth anniversary."),
    Fixed(1, 13, "Lohri", "लोहड़ी", Cat.HINDU, "Punjabi bonfire harvest festival, eve of Makar Sankranti."),
    Fixed(1, 23, "Netaji Jayanti", "नेताजी जयंती", Cat.NATIONAL, "Birth anniversary of Netaji Subhas Chandra Bose."),
    Fixed(1, 26, "Republic Day", "गणतंत्र दिवस", Cat.NATIONAL, "Constitution of India came into effect in 1950."),
    Fixed(1, 30, "Martyrs' Day", "शहीद दिवस", Cat.NATIONAL, "Remembering Mahatma Gandhi and all martyrs."),
    Fixed(2, 14, "Valentine's Day", "वैलेंटाइन डे", Cat.INTERNATIONAL),
    Fixed(2, 28, "National Science Day", "राष्ट्रीय विज्ञान दिवस", Cat.NATIONAL),
    Fixed(3, 8, "International Women's Day", "अंतरराष्ट्रीय महिला दिवस", Cat.INTERNATIONAL),
    Fixed(3, 17, "St. Patrick's Day", "सेंट पैट्रिक डे", Cat.INTERNATIONAL),
    Fixed(3, 22, "World Water Day", "विश्व जल दिवस", Cat.INTERNATIONAL),
    Fixed(4, 1, "April Fools' Day", "अप्रैल फूल दिवस", Cat.INTERNATIONAL),
    Fixed(4, 7, "World Health Day", "विश्व स्वास्थ्य दिवस", Cat.INTERNATIONAL),
    Fixed(4, 14, "Ambedkar Jayanti", "अंबेडकर जयंती", Cat.NATIONAL, "Birth anniversary of Dr. B. R. Ambedkar."),
    Fixed(4, 22, "Earth Day", "पृथ्वी दिवस", Cat.INTERNATIONAL),
    Fixed(5, 1, "Labour Day", "मजदूर दिवस", Cat.INTERNATIONAL, "International Workers' Day; Maharashtra and Gujarat Day."),
    Fixed(6, 5, "World Environment Day", "विश्व पर्यावरण दिवस", Cat.INTERNATIONAL),
    Fixed(6, 21, "International Yoga Day", "अंतरराष्ट्रीय योग दिवस", Cat.INTERNATIONAL, "Also the summer solstice."),
    Fixed(8, 15, "Independence Day", "स्वतंत्रता दिवस", Cat.NATIONAL, "India became independent in 1947."),
    Fixed(8, 29, "National Sports Day", "राष्ट्रीय खेल दिवस", Cat.NATIONAL),
    Fixed(9, 5, "Teachers' Day", "शिक्षक दिवस", Cat.NATIONAL, "Birth anniversary of Dr. S. Radhakrishnan."),
    Fixed(9, 14, "Hindi Diwas", "हिंदी दिवस", Cat.NATIONAL),
    Fixed(10, 2, "Gandhi Jayanti", "गांधी जयंती", Cat.NATIONAL, "Birth anniversary of Mahatma Gandhi; International Day of Non-Violence."),
    Fixed(10, 24, "United Nations Day", "संयुक्त राष्ट्र दिवस", Cat.INTERNATIONAL),
    Fixed(10, 31, "Halloween / National Unity Day", "हैलोवीन / राष्ट्रीय एकता दिवस", Cat.INTERNATIONAL, "National Unity Day marks Sardar Patel's birth anniversary."),
    Fixed(11, 14, "Children's Day", "बाल दिवस", Cat.NATIONAL, "Birth anniversary of Pt. Jawaharlal Nehru."),
    Fixed(11, 26, "Constitution Day", "संविधान दिवस", Cat.NATIONAL),
    Fixed(12, 1, "World AIDS Day", "विश्व एड्स दिवस", Cat.INTERNATIONAL),
    Fixed(12, 10, "Human Rights Day", "मानवाधिकार दिवस", Cat.INTERNATIONAL),
    Fixed(12, 24, "Christmas Eve", "क्रिसमस की पूर्व संध्या", Cat.CHRISTIAN),
    Fixed(12, 25, "Christmas", "क्रिसमस", Cat.CHRISTIAN, "Birth of Jesus Christ."),
    Fixed(12, 31, "New Year's Eve", "नव वर्ष की पूर्व संध्या", Cat.INTERNATIONAL),
    // ---- More international and UN days
    Fixed(1, 4, "World Braille Day", "विश्व ब्रेल दिवस", Cat.INTERNATIONAL, "Honours Louis Braille, inventor of the reading system for the blind."),
    Fixed(1, 27, "Holocaust Remembrance Day", "होलोकॉस्ट स्मरण दिवस", Cat.INTERNATIONAL, "UN day remembering the victims of the Holocaust."),
    Fixed(2, 4, "World Cancer Day", "विश्व कैंसर दिवस", Cat.INTERNATIONAL, "Raises awareness of cancer prevention and treatment."),
    Fixed(2, 21, "International Mother Language Day", "अंतरराष्ट्रीय मातृभाषा दिवस", Cat.INTERNATIONAL, "Promotes linguistic and cultural diversity."),
    Fixed(3, 3, "World Wildlife Day", "विश्व वन्यजीव दिवस", Cat.INTERNATIONAL, "Celebrates wild fauna and flora."),
    Fixed(3, 14, "Pi Day", "पाई दिवस", Cat.INTERNATIONAL, "Celebrates the mathematical constant 3.14."),
    Fixed(3, 15, "World Consumer Rights Day", "विश्व उपभोक्ता अधिकार दिवस", Cat.INTERNATIONAL),
    Fixed(3, 20, "International Day of Happiness", "अंतरराष्ट्रीय प्रसन्नता दिवस", Cat.INTERNATIONAL, "Declared by the United Nations in 2012."),
    Fixed(3, 21, "World Poetry Day", "विश्व कविता दिवस", Cat.INTERNATIONAL, "Also World Forestry Day and the spring equinox."),
    Fixed(3, 23, "Shaheed Diwas", "शहीद दिवस", Cat.NATIONAL, "Martyrdom of Bhagat Singh, Rajguru and Sukhdev (1931)."),
    Fixed(3, 24, "World Tuberculosis Day", "विश्व क्षय रोग दिवस", Cat.INTERNATIONAL),
    Fixed(3, 27, "World Theatre Day", "विश्व रंगमंच दिवस", Cat.INTERNATIONAL),
    Fixed(4, 2, "World Autism Awareness Day", "विश्व आत्मकेंद्रित जागरूकता दिवस", Cat.INTERNATIONAL),
    Fixed(4, 18, "World Heritage Day", "विश्व धरोहर दिवस", Cat.INTERNATIONAL, "Promotes conservation of cultural heritage sites."),
    Fixed(4, 21, "Civil Services Day", "सिविल सेवा दिवस", Cat.NATIONAL),
    Fixed(4, 23, "World Book Day", "विश्व पुस्तक दिवस", Cat.INTERNATIONAL, "UNESCO day for books, reading and copyright."),
    Fixed(4, 30, "International Jazz Day", "अंतरराष्ट्रीय जैज़ दिवस", Cat.INTERNATIONAL),
    Fixed(5, 3, "World Press Freedom Day", "विश्व प्रेस स्वतंत्रता दिवस", Cat.INTERNATIONAL),
    Fixed(5, 8, "World Red Cross Day", "विश्व रेड क्रॉस दिवस", Cat.INTERNATIONAL),
    Fixed(5, 11, "National Technology Day", "राष्ट्रीय प्रौद्योगिकी दिवस", Cat.NATIONAL, "Marks the 1998 Pokhran nuclear tests."),
    Fixed(5, 12, "International Nurses Day", "अंतरराष्ट्रीय नर्स दिवस", Cat.INTERNATIONAL, "Florence Nightingale's birth anniversary."),
    Fixed(5, 15, "International Day of Families", "अंतरराष्ट्रीय परिवार दिवस", Cat.INTERNATIONAL),
    Fixed(5, 17, "World Telecommunication Day", "विश्व दूरसंचार दिवस", Cat.INTERNATIONAL),
    Fixed(5, 18, "International Museum Day", "अंतरराष्ट्रीय संग्रहालय दिवस", Cat.INTERNATIONAL),
    Fixed(5, 21, "Anti-Terrorism Day", "आतंकवाद विरोधी दिवस", Cat.NATIONAL, "Remembers Rajiv Gandhi; also International Tea Day."),
    Fixed(5, 31, "World No Tobacco Day", "विश्व तंबाकू निषेध दिवस", Cat.INTERNATIONAL),
    Fixed(6, 1, "World Milk Day", "विश्व दुग्ध दिवस", Cat.INTERNATIONAL),
    Fixed(6, 8, "World Oceans Day", "विश्व महासागर दिवस", Cat.INTERNATIONAL),
    Fixed(6, 12, "World Day Against Child Labour", "बाल श्रम निषेध दिवस", Cat.INTERNATIONAL),
    Fixed(6, 14, "World Blood Donor Day", "विश्व रक्तदाता दिवस", Cat.INTERNATIONAL, "Thanks voluntary blood donors; Karl Landsteiner's birthday."),
    Fixed(6, 20, "World Refugee Day", "विश्व शरणार्थी दिवस", Cat.INTERNATIONAL),
    Fixed(6, 23, "International Olympic Day", "अंतरराष्ट्रीय ओलंपिक दिवस", Cat.INTERNATIONAL),
    Fixed(6, 26, "International Day Against Drug Abuse", "अंतरराष्ट्रीय नशा निषेध दिवस", Cat.INTERNATIONAL),
    Fixed(7, 1, "National Doctors' Day", "राष्ट्रीय चिकित्सक दिवस", Cat.NATIONAL, "Birth and death anniversary of Dr. B. C. Roy."),
    Fixed(7, 11, "World Population Day", "विश्व जनसंख्या दिवस", Cat.INTERNATIONAL),
    Fixed(7, 18, "Nelson Mandela Day", "नेल्सन मंडेला दिवस", Cat.INTERNATIONAL),
    Fixed(7, 26, "Kargil Vijay Diwas", "कारगिल विजय दिवस", Cat.NATIONAL, "Victory in the 1999 Kargil War."),
    Fixed(7, 28, "World Nature Conservation Day", "विश्व प्रकृति संरक्षण दिवस", Cat.INTERNATIONAL),
    Fixed(8, 6, "Hiroshima Day", "हिरोशिमा दिवस", Cat.INTERNATIONAL, "Remembers the 1945 atomic bombing; a call for peace."),
    Fixed(8, 9, "Quit India Day", "भारत छोड़ो आंदोलन दिवस", Cat.NATIONAL, "Anniversary of the 1942 Quit India Movement; also World Indigenous Peoples Day."),
    Fixed(8, 12, "International Youth Day", "अंतरराष्ट्रीय युवा दिवस", Cat.INTERNATIONAL),
    Fixed(8, 19, "World Photography Day", "विश्व फोटोग्राफी दिवस", Cat.INTERNATIONAL, "Also World Humanitarian Day."),
    Fixed(8, 20, "Sadbhavana Diwas", "सद्भावना दिवस", Cat.NATIONAL, "Birth anniversary of Rajiv Gandhi."),
    Fixed(9, 8, "International Literacy Day", "अंतरराष्ट्रीय साक्षरता दिवस", Cat.INTERNATIONAL),
    Fixed(9, 15, "Engineers' Day", "अभियंता दिवस", Cat.NATIONAL, "Birth anniversary of Sir M. Visvesvaraya."),
    Fixed(9, 16, "World Ozone Day", "विश्व ओजोन दिवस", Cat.INTERNATIONAL),
    Fixed(9, 21, "International Day of Peace", "अंतरराष्ट्रीय शांति दिवस", Cat.INTERNATIONAL),
    Fixed(9, 27, "World Tourism Day", "विश्व पर्यटन दिवस", Cat.INTERNATIONAL),
    Fixed(10, 1, "International Day of Older Persons", "अंतरराष्ट्रीय वरिष्ठ नागरिक दिवस", Cat.INTERNATIONAL),
    Fixed(10, 4, "World Animal Day", "विश्व पशु दिवस", Cat.INTERNATIONAL),
    Fixed(10, 5, "World Teachers' Day", "विश्व शिक्षक दिवस", Cat.INTERNATIONAL),
    Fixed(10, 8, "Indian Air Force Day", "भारतीय वायु सेना दिवस", Cat.NATIONAL),
    Fixed(10, 10, "World Mental Health Day", "विश्व मानसिक स्वास्थ्य दिवस", Cat.INTERNATIONAL),
    Fixed(10, 15, "World Students' Day", "विश्व विद्यार्थी दिवस", Cat.INTERNATIONAL, "Birth anniversary of Dr. A. P. J. Abdul Kalam; also Global Handwashing Day."),
    Fixed(10, 16, "World Food Day", "विश्व खाद्य दिवस", Cat.INTERNATIONAL),
    Fixed(11, 11, "National Education Day", "राष्ट्रीय शिक्षा दिवस", Cat.NATIONAL, "Birth anniversary of Maulana Abul Kalam Azad."),
    Fixed(11, 14, "World Diabetes Day", "विश्व मधुमेह दिवस", Cat.INTERNATIONAL),
    Fixed(11, 19, "International Men's Day", "अंतरराष्ट्रीय पुरुष दिवस", Cat.INTERNATIONAL, "Also World Toilet Day."),
    Fixed(11, 20, "Universal Children's Day", "विश्व बाल दिवस", Cat.INTERNATIONAL),
    Fixed(11, 25, "Day to End Violence Against Women", "महिलाओं के विरुद्ध हिंसा उन्मूलन दिवस", Cat.INTERNATIONAL),
    Fixed(12, 3, "International Day of Persons with Disabilities", "अंतरराष्ट्रीय दिव्यांग दिवस", Cat.INTERNATIONAL),
    Fixed(12, 4, "Indian Navy Day", "भारतीय नौसेना दिवस", Cat.NATIONAL),
    Fixed(12, 7, "Armed Forces Flag Day", "सशस्त्र सेना झंडा दिवस", Cat.NATIONAL),
    Fixed(12, 9, "International Anti-Corruption Day", "अंतरराष्ट्रीय भ्रष्टाचार विरोधी दिवस", Cat.INTERNATIONAL),
    Fixed(12, 18, "Minorities Rights Day", "अल्पसंख्यक अधिकार दिवस", Cat.NATIONAL, "Also International Migrants Day."),
    Fixed(12, 23, "Kisan Diwas", "किसान दिवस", Cat.NATIONAL, "Birth anniversary of Chaudhary Charan Singh."),
)

object FestivalEngine {
    private fun nthWeekday(year: Int, month: Int, dow: DayOfWeek, n: Int): LocalDate {
        var d = LocalDate.of(year, month, 1)
        while (d.dayOfWeek != dow) d = d.plusDays(1)
        return d.plusWeeks((n - 1).toLong())
    }

    fun easter(y: Int): LocalDate {
        val a = y % 19
        val b = y / 100
        val c = y % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val month = (h + l - 7 * m + 114) / 31
        val day = (h + l - 7 * m + 114) % 31 + 1
        return LocalDate.of(y, month, day)
    }

    private class Ctx(val pan: (LocalDate) -> DayPanchang) {
        val states = HashMap<Pair<LocalDate, Kala>, State>()

        fun state(d: LocalDate, k: Kala): State = states.getOrPut(d to k) {
            val jd = pan(d).kalaJd(k)
            val tithi = floor(Astro.elongation(jd) / 12.0).toInt() + 1
            val m = Lunar.month(jd)
            State(tithi, m.idx, m.adhika)
        }

        fun monthOk(r: Rule, s: State) = r.month < 0 || (!s.adhika && s.month == r.month)

        fun matches(r: Rule, d: LocalDate): Boolean {
            val s = state(d, r.kala)
            if (s.tithi == r.tithi && monthOk(r, s)) return true
            // Tithi skipped (kshaya) between two consecutive observation instants.
            val prevT = if (r.tithi == 1) 30 else r.tithi - 1
            val nextT = if (r.tithi == 30) 1 else r.tithi + 1
            if (r.kala == Kala.MOONRISE) {
                // Moonrise observances (Karva Chauth...) fall on the day whose daytime holds the tithi.
                val p = state(d.minusDays(1), r.kala)
                if (p.tithi == prevT && s.tithi == nextT) return monthOk(r, if (r.tithi == 1) s else p)
            } else if (s.tithi == prevT) {
                val n = state(d.plusDays(1), r.kala)
                if (n.tithi == nextT) return monthOk(r, if (r.tithi == 1) n else s)
            }
            return false
        }
    }

    /**
     * Computes every festival between [from] and [to] inclusive.
     * [pan] must be able to supply a DayPanchang for [from]-1 .. [to]+1.
     */
    fun compute(from: LocalDate, to: LocalDate, pan: (LocalDate) -> DayPanchang): Map<LocalDate, List<Event>> {
        val ctx = Ctx(pan)
        val out = HashMap<LocalDate, MutableList<Event>>()
        fun add(d: LocalDate, e: Event) {
            out.getOrPut(d) { ArrayList(3) }.add(e)
        }

        fun inRange(x: LocalDate) = !x.isBefore(from) && !x.isAfter(to)

        // Start a day early so that Holi (the day after Holika Dahan) is found on the first day.
        var d = from.minusDays(1)
        while (!d.isAfter(to)) {
            val prev = d.minusDays(1)
            for (rule in FestivalRules.rules) {
                if (ctx.matches(rule, d) && !ctx.matches(rule, prev)) {
                    val e = rule.make(ctx.state(d, rule.kala))
                    if (e.en == "Holika Dahan") {
                        // Bhadra (Vishti karana) at midnight pushes the bonfire to the next evening.
                        val k = floor(Astro.elongation(pan(d).kalaJd(Kala.NISHITHA)) / 6.0).toInt()
                        val vishti = k in 1..56 && (k - 1) % 7 == 6
                        val dahan = if (vishti) d.plusDays(1) else d
                        if (inRange(dahan)) add(dahan, e)
                        if (inRange(dahan.plusDays(1))) {
                            add(dahan.plusDays(1), Event("Holi (Rangwali)", "होली (रंगवाली)", Cat.HINDU, "Festival of colours, the day after Holika Dahan."))
                        }
                    } else if (inRange(d)) {
                        add(d, e)
                    }
                }
            }
            if (!inRange(d)) {
                d = d.plusDays(1)
                continue
            }
            val p = pan(d)
            // Sankranti
            p.sankranti?.let { (rashi, _) ->
                when (rashi) {
                    9 -> add(d, Event("Makar Sankranti / Pongal", "मकर संक्रांति / पोंगल", Cat.HINDU, "Sun enters Capricorn: Uttarayana begins. Pongal, Magh Bihu and Uttarayan harvest festivals."))
                    0 -> add(d, Event("Baisakhi / Vishu / Puthandu", "बैसाखी / विशु / पुथांडु", Cat.HINDU, "Sun enters Aries: solar new year and harvest festival (Punjab, Kerala, Tamil Nadu)."))
                    else -> add(d, Event("${RASHI_SANKRANTI[rashi]} Sankranti", "${RASHI_SANKRANTI_HI[rashi]} संक्रांति", Cat.VRAT, "Sun enters ${Names.rashi(rashi, Lang.EN)}.", minor = true))
                }
            }
            // Onam: Thiruvonam nakshatra in the Malayalam month of Chingam
            if (p.nakshatra == 21 && p.sunRashi == 4) {
                val q = pan(prev)
                if (!(q.nakshatra == 21 && q.sunRashi == 4)) {
                    add(d, Event("Onam (Thiruvonam)", "ओणम (थिरुवोणम)", Cat.HINDU, "Harvest festival of Kerala welcoming King Mahabali."))
                }
            }
            for (f in FIXED) if (f.m == d.monthValue && f.d == d.dayOfMonth) add(d, Event(f.en, f.hi, f.cat, f.note))
            d = d.plusDays(1)
        }

        // Weekday-based and Easter-based observances
        for (y in from.year..to.year) {
            val extra = listOf(
                nthWeekday(y, 5, DayOfWeek.SUNDAY, 2) to Event("Mother's Day", "मातृ दिवस", Cat.INTERNATIONAL, "Honours mothers; second Sunday of May."),
                nthWeekday(y, 6, DayOfWeek.SUNDAY, 3) to Event("Father's Day", "पितृ दिवस", Cat.INTERNATIONAL, "Honours fathers; third Sunday of June."),
                nthWeekday(y, 8, DayOfWeek.SUNDAY, 1) to Event("Friendship Day", "मित्रता दिवस", Cat.INTERNATIONAL, "First Sunday of August, as observed in India."),
                nthWeekday(y, 9, DayOfWeek.SUNDAY, 4) to Event("Daughters' Day", "बेटी दिवस", Cat.INTERNATIONAL, "Fourth Sunday of September."),
                nthWeekday(y, 10, DayOfWeek.THURSDAY, 2) to Event("World Sight Day", "विश्व दृष्टि दिवस", Cat.INTERNATIONAL, "Second Thursday of October."),
                nthWeekday(y, 11, DayOfWeek.THURSDAY, 4) to Event("Thanksgiving (US)", "थैंक्सगिविंग (अमेरिका)", Cat.INTERNATIONAL, "Fourth Thursday of November."),
                easter(y).minusDays(7) to Event("Palm Sunday", "पाम संडे", Cat.CHRISTIAN),
                easter(y).minusDays(2) to Event("Good Friday", "गुड फ्राइडे", Cat.CHRISTIAN, "Crucifixion of Jesus Christ."),
                easter(y) to Event("Easter Sunday", "ईस्टर संडे", Cat.CHRISTIAN, "Resurrection of Jesus Christ."),
            )
            for ((date, e) in extra) if (!date.isBefore(from) && !date.isAfter(to)) add(date, e)
        }

        for ((date, e) in IslamicCalendar.events(from, to)) add(date, e)

        // Tidy: drop minor observances where a major festival exists; order by priority
        val result = HashMap<LocalDate, List<Event>>()
        for ((date, list) in out) {
            val hasMajor = list.any { !it.minor && it.cat == Cat.HINDU }
            val kept = list.filter { !(it.minor && hasMajor) }.distinctBy { it.en }
            result[date] = kept.sortedWith(compareBy({ it.minor }, { it.cat.priority }, { it.en }))
        }
        return result
    }
}
