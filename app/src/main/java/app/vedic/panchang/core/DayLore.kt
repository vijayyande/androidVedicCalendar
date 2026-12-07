package app.vedic.panchang.core

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.time.temporal.IsoFields
import kotlin.math.cos
import kotlin.math.roundToInt

/** Traditional background information for a day: deities, rulers, quality of tithi/yoga, moon phase, calendar facts. */
object DayLore {
    /** English / Hindi pair. */
    class B(val en: String, val hi: String)

    private fun b(en: String, hi: String) = B(en, hi)
    private fun B.s(lang: Lang) = when (lang) {
        Lang.EN -> en
        Lang.HI, Lang.MR -> hi
        else -> Translit.to(hi, lang)
    }

    private val PLANET = mapOf(
        "Sun" to b("Sun", "सूर्य"), "Moon" to b("Moon", "चंद्र"), "Mars" to b("Mars", "मंगल"),
        "Mercury" to b("Mercury", "बुध"), "Jupiter" to b("Jupiter", "गुरु"), "Venus" to b("Venus", "शुक्र"),
        "Saturn" to b("Saturn", "शनि"), "Rahu" to b("Rahu", "राहु"), "Ketu" to b("Ketu", "केतु"),
    )
    private fun planet(k: String) = PLANET.getValue(k)

    // ---- Weekday (Sunday = 0)
    private val VARA_LORD = listOf("Sun", "Moon", "Mars", "Mercury", "Jupiter", "Venus", "Saturn")
    private val VARA_DEITY = listOf(
        b("Surya", "सूर्य देव"), b("Shiva & Parvati", "शिव-पार्वती"), b("Hanuman & Kartikeya", "हनुमान व कार्तिकेय"),
        b("Vishnu & Ganesha", "विष्णु व गणेश"), b("Brihaspati & Vishnu", "बृहस्पति व विष्णु"),
        b("Lakshmi & Santoshi Mata", "लक्ष्मी व संतोषी माता"), b("Shani Dev & Hanuman", "शनि देव व हनुमान"),
    )
    private val VARA_COLOR = listOf(
        b("Red or orange", "लाल या नारंगी"), b("White", "सफ़ेद"), b("Red", "लाल"), b("Green", "हरा"),
        b("Yellow", "पीला"), b("White or pink", "सफ़ेद या गुलाबी"), b("Black or dark blue", "काला या गहरा नीला"),
    )
    private val VARA_GOOD = listOf(
        "Leadership, government work, health matters and Surya worship (Aditya Hridayam, arghya to the Sun).",
        "Travel, agriculture, water-related work, mental peace and Shiva worship (Somvar vrat).",
        "Courage, property, sports and repairs; Hanuman worship. Less favourable for peaceful new starts.",
        "Learning, business, writing, communication and trade; Ganesha and Vishnu worship.",
        "Education, teaching, spiritual work, weddings and charity; Guruvar vrat for Vishnu / Brihaspati.",
        "Arts, music, relationships, luxury and vehicle or jewellery purchases; Lakshmi worship (Shukravar vrat).",
        "Discipline, service, iron/oil/sesame charity and Shani-Hanuman worship. Avoid starting new ventures.",
    )

    // ---- Tithi
    private val TITHI_DEITY = listOf(
        b("Agni", "अग्नि"), b("Brahma", "ब्रह्मा"), b("Gauri", "गौरी"), b("Ganesha", "गणेश"), b("Nagas (serpent deities)", "नाग देवता"),
        b("Kartikeya", "कार्तिकेय"), b("Surya", "सूर्य"), b("Rudra (Shiva)", "रुद्र (शिव)"), b("Durga", "दुर्गा"),
        b("Yama (Dharmaraja)", "यम (धर्मराज)"), b("Vishvedevas", "विश्वेदेव"), b("Vishnu", "विष्णु"), b("Kamadeva", "कामदेव"),
        b("Shiva", "शिव"), b("Chandra (Moon)", "चंद्र"),
    )
    private val PITRIS = b("Pitris (ancestors)", "पितर")

    private val TITHI_KIND = listOf(
        b("Nanda (joyful)", "नंदा (आनंददायक)"), b("Bhadra (auspicious)", "भद्रा (शुभ)"), b("Jaya (victorious)", "जया (विजयकारी)"),
        b("Rikta (empty)", "रिक्ता (रिक्त)"), b("Purna (complete)", "पूर्णा (पूर्ण)"),
    )
    private val TITHI_KIND_GOOD = listOf(
        "Good for celebrations, festivities, arts and starting construction.",
        "Good for medical treatment, travel, trade and fulfilling duties.",
        "Good for contests, legal matters, purchases of tools and overcoming obstacles.",
        "Traditionally avoided for auspicious beginnings; better for removing, clearing or finishing tasks.",
        "Good for most auspicious work, completion of projects and spiritual practice.",
    )

    // ---- Nakshatra: deity, ruling planet, symbol, nature
    private class Nak(val deity: B, val lord: String, val symbol: String, val nature: String)
    private val NAK = listOf(
        Nak(b("Ashwini Kumaras", "अश्विनी कुमार"), "Ketu", "Horse's head", "Light and swift (Kshipra)"),
        Nak(b("Yama", "यम"), "Venus", "Yoni", "Fierce (Ugra)"),
        Nak(b("Agni", "अग्नि"), "Sun", "Razor or flame", "Mixed (Mishra)"),
        Nak(b("Brahma (Prajapati)", "ब्रह्मा (प्रजापति)"), "Moon", "Chariot or cart", "Fixed (Dhruva)"),
        Nak(b("Soma", "सोम"), "Mars", "Deer's head", "Soft (Mridu)"),
        Nak(b("Rudra", "रुद्र"), "Rahu", "Teardrop", "Sharp (Tikshna)"),
        Nak(b("Aditi", "अदिति"), "Jupiter", "Bow and quiver", "Movable (Chara)"),
        Nak(b("Brihaspati", "बृहस्पति"), "Saturn", "Flower or cow's udder", "Light and swift (Kshipra)"),
        Nak(b("Nagas (Sarpa)", "नाग (सर्प)"), "Mercury", "Coiled serpent", "Sharp (Tikshna)"),
        Nak(b("Pitris (ancestors)", "पितर"), "Ketu", "Royal throne", "Fierce (Ugra)"),
        Nak(b("Bhaga", "भग"), "Venus", "Front legs of a bed", "Fierce (Ugra)"),
        Nak(b("Aryaman", "अर्यमा"), "Sun", "Back legs of a bed", "Fixed (Dhruva)"),
        Nak(b("Savitar (Surya)", "सविता (सूर्य)"), "Moon", "Hand", "Light and swift (Kshipra)"),
        Nak(b("Tvashtar (Vishvakarma)", "त्वष्टा (विश्वकर्मा)"), "Mars", "Pearl or jewel", "Soft (Mridu)"),
        Nak(b("Vayu", "वायु"), "Rahu", "Young shoot swaying in wind", "Movable (Chara)"),
        Nak(b("Indra and Agni", "इंद्र व अग्नि"), "Jupiter", "Triumphal arch", "Mixed (Mishra)"),
        Nak(b("Mitra", "मित्र"), "Saturn", "Lotus", "Soft (Mridu)"),
        Nak(b("Indra", "इंद्र"), "Mercury", "Circular amulet", "Sharp (Tikshna)"),
        Nak(b("Nirriti", "निरृति"), "Ketu", "Bunch of roots", "Sharp (Tikshna)"),
        Nak(b("Apas (Water)", "आपः (जल)"), "Venus", "Winnowing fan", "Fierce (Ugra)"),
        Nak(b("Vishvedevas", "विश्वेदेव"), "Sun", "Elephant's tusk", "Fixed (Dhruva)"),
        Nak(b("Vishnu", "विष्णु"), "Moon", "Ear or three footprints", "Movable (Chara)"),
        Nak(b("The eight Vasus", "अष्ट वसु"), "Mars", "Drum", "Movable (Chara)"),
        Nak(b("Varuna", "वरुण"), "Rahu", "Empty circle of 100 stars", "Movable (Chara)"),
        Nak(b("Aja Ekapada", "अज एकपाद"), "Jupiter", "Front of a funeral cot", "Fierce (Ugra)"),
        Nak(b("Ahirbudhnya", "अहिर्बुध्न्य"), "Saturn", "Back of a funeral cot", "Fixed (Dhruva)"),
        Nak(b("Pushan", "पूषा"), "Mercury", "Fish or drum", "Soft (Mridu)"),
    )

    private val BAD_YOGAS = setOf(0, 5, 8, 9, 12, 14, 16, 18, 26)

    /** Name of the tithi's presiding deity. */
    fun tithiDeity(tithi: Int, lang: Lang): String =
        (if (tithi == 30) PITRIS else TITHI_DEITY[(tithi - 1) % 15]).s(lang)

    fun isBhadraKarana(k: Int) = k in 1..56 && (k - 1) % 7 == 6

    data class Row(val label: String, val value: String)

    /** Rows that are shown for every day. [fmt] formats a Julian day in local time. */
    fun rows(p: DayPanchang, d: LocalDate, lang: Lang, fmt: (Double) -> String): List<Row> {
        fun l(en: String, hi: String) = tr(lang, en, hi)
        val out = ArrayList<Row>()
        val v = p.vara

        // Weekday
        out += Row(l("Ruling planet", "ग्रह स्वामी"), planet(VARA_LORD[v]).s(lang))
        out += Row(l("Day's deity", "दिन के देवता"), VARA_DEITY[v].s(lang))
        out += Row(l("Lucky colour", "शुभ रंग"), VARA_COLOR[v].s(lang))

        // Tithi
        val tk = if (p.tithi == 30) 5 else (p.tithi - 1) % 5
        out += Row(l("Tithi deity", "तिथि देवता"), tithiDeity(p.tithi, lang))
        if (p.tithi == 30) {
            out += Row(l("Tithi nature", "तिथि प्रकृति"), l("Amavasya (new moon)", "अमावस्या"))
        } else {
            out += Row(l("Tithi nature", "तिथि प्रकृति"), TITHI_KIND[tk].s(lang))
        }

        // Nakshatra
        val n = NAK[p.nakshatra % 27]
        out += Row(l("Nakshatra deity", "नक्षत्र देवता"), n.deity.s(lang))
        out += Row(l("Nakshatra lord", "नक्षत्र स्वामी"), planet(n.lord).s(lang))
        if (lang == Lang.EN) {
            out += Row("Nakshatra symbol", n.symbol)
            out += Row("Nakshatra nature", n.nature)
        }

        // Yoga quality
        val y = p.yogas[0].idx % 27
        out += Row(
            l("Yoga quality", "योग फल"),
            if (y in BAD_YOGAS) l("Inauspicious (avoid new beginnings)", "अशुभ (नए कार्य टालें)")
            else l("Auspicious", "शुभ"),
        )

        // Bhadra (Vishti) karana
        var prev = p.sunriseJd
        for (s in p.karanas) {
            if (isBhadraKarana(s.idx)) {
                out += Row(
                    l("Bhadra (Vishti)", "भद्रा (विष्टि)"),
                    fmt(prev) + " – " + fmt(s.endJd) + "  " + l("(avoid auspicious starts)", "(शुभ कार्य वर्जित)"),
                )
            }
            prev = s.endJd
        }

        // Moon phase at sunrise
        val e = Astro.elongation(p.sunriseJd)
        val illum = ((1 - cos(Math.toRadians(e))) / 2 * 100).roundToInt()
        val waxing = e < 180
        val phase = when {
            p.tithi == 15 -> l("Full moon", "पूर्ण चंद्र")
            p.tithi == 30 -> l("New moon", "अमावस्या का चाँद")
            waxing && illum < 50 -> l("Waxing crescent", "शुक्ल पक्ष का बढ़ता चाँद")
            waxing -> l("Waxing gibbous", "शुक्ल पक्ष का बढ़ता चाँद")
            illum >= 50 -> l("Waning gibbous", "कृष्ण पक्ष का घटता चाँद")
            else -> l("Waning crescent", "कृष्ण पक्ष का घटता चाँद")
        }
        out += Row(l("Moon phase", "चंद्र कला"), "$phase · $illum%")

        // Day length
        val dl = p.dayLen * 24
        val h = dl.toInt()
        val m = ((dl - h) * 60).roundToInt()
        out += Row(l("Day length (Dinamana)", "दिनमान"), "${h}h ${m}m")

        // Calendar facts
        val doy = d.dayOfYear
        val left = ChronoUnit.DAYS.between(d, LocalDate.of(d.year, 12, 31)).toInt()
        out += Row(l("Day of year", "वर्ष का दिन"), "$doy · " + l("$left days left", "$left दिन शेष") + if (d.isLeapYear) l(" · leap year", " · लीप वर्ष") else "")
        out += Row(l("ISO week", "सप्ताह"), "${d.get(IsoFields.WEEK_OF_WEEK_BASED_YEAR)}")
        return out
    }

    /** Guidance sentences (English only) for the day, built from weekday and tithi qualities. */
    fun guidance(p: DayPanchang): List<String> {
        val out = ArrayList<String>()
        out += "Weekday: " + VARA_GOOD[p.vara]
        val tk = if (p.tithi == 30) -1 else (p.tithi - 1) % 5
        if (tk >= 0) out += "Tithi: " + TITHI_KIND_GOOD[tk]
        else out += "Amavasya: a day for remembering ancestors (tarpan), quiet reflection and charity; not used for auspicious beginnings."
        if (p.yogas[0].idx % 27 in BAD_YOGAS) out += "Yoga: today's opening yoga is considered inauspicious; postpone important launches if you can."
        return out
    }

    private fun tr(lang: Lang, en: String, hi: String) = when (lang) {
        Lang.EN -> en
        Lang.HI, Lang.MR -> hi
        else -> Translit.to(hi, lang)
    }

    /** English background stories for festivals and observances. */
    fun story(name: String): String? = STORY.entries.firstOrNull { name.startsWith(it.key) }?.value

    private val STORY: Map<String, String> = linkedMapOf(
        "Ugadi" to "Marks the Hindu lunar new year in Karnataka, Andhra Pradesh, Telangana and Maharashtra (Gudi Padwa). Homes are decorated with mango leaves, a gudi flag is raised, and a mix of six tastes (neem, jaggery, raw mango and more) symbolises life's joys and sorrows.",
        "Gangaur" to "Unmarried girls pray for a good husband and married women for their husband's well-being, worshipping clay images of Shiva (Gana) and Parvati (Gauri), especially in Rajasthan.",
        "Ram Navami" to "Celebrates the birth of Lord Rama, seventh avatar of Vishnu, at midday on Chaitra Shukla Navami. Devotees fast, read the Ramayana and hold processions and bhajans.",
        "Mahavir Jayanti" to "Marks the birth of Vardhamana Mahavira, the 24th Jain Tirthankara, who taught ahimsa (non-violence), truth and non-attachment. Jains hold processions and temple prayers.",
        "Hanuman Jayanti" to "Celebrates the birth of Hanuman, symbol of strength and devotion to Rama. Devotees recite the Hanuman Chalisa and visit temples at dawn.",
        "Akshaya Tritiya" to "Considered ever-auspicious: whatever is begun or given in charity on this day is said never to diminish. People buy gold, start ventures and perform dana. Traditionally the day Parashurama was born and the Ganga descended.",
        "Sita Navami" to "Observed as the day Goddess Sita appeared from the earth. Married women fast and pray for family harmony.",
        "Narasimha Jayanti" to "Lord Vishnu took the form of Narasimha, half man and half lion, at dusk to protect his devotee Prahlada from the demon Hiranyakashipu.",
        "Vat Savitri" to "Women tie threads around a banyan tree and fast for their husbands' long lives, recalling Savitri who won back her husband Satyavan from Yama.",
        "Buddha Purnima" to "Commemorates the birth, enlightenment and passing away of Gautama Buddha on the Vaishakha full moon. Observed with prayers, meditation, offerings and acts of kindness.",
        "Ganga Dussehra" to "Celebrates the descent of the Ganga to earth, released from Shiva's locks. A holy dip in the river is believed to cleanse sins.",
        "Jagannath Rath Yatra" to "The deities Jagannath, Balabhadra and Subhadra are taken in huge chariots from the Puri temple to the Gundicha temple, drawn by thousands of devotees.",
        "Guru Purnima" to "A day to honour spiritual and academic teachers and Sage Vyasa, compiler of the Vedas and author of the Mahabharata. Also sacred to Buddhists and Jains.",
        "Hariyali Teej" to "Celebrated in the green monsoon season. Women fast, wear green, sing and swing on decorated swings, praying for marital happiness in honour of Shiva and Parvati's reunion.",
        "Nag Panchami" to "Serpent deities are worshipped with milk and flowers on Shravana Shukla Panchami, seeking protection and harmony with nature.",
        "Raksha Bandhan" to "Sisters tie a rakhi on their brothers' wrists and pray for their well-being; brothers promise protection and give gifts. It falls on Shravana Purnima.",
        "Krishna Janmashtami" to "Celebrates the birth of Lord Krishna at midnight in Mathura. Devotees fast, sing bhajans, stage Krishna's life as plays, and in Maharashtra and Gujarat hold the Dahi Handi pot-breaking.",
        "Hartalika Teej" to "Women fast without water and worship Shiva and Parvati, recalling Parvati's penance to win Shiva as husband.",
        "Ganesh Chaturthi" to "Celebrates the birth of Lord Ganesha, remover of obstacles. Clay idols are installed in homes and public pandals for up to ten days and then immersed on Anant Chaturdashi.",
        "Radha Ashtami" to "Marks the appearance of Radha, Krishna's eternal beloved, fifteen days after Janmashtami.",
        "Anant Chaturdashi" to "Lord Vishnu as Ananta is worshipped with a sacred thread tied on the arm. The ten-day Ganesh festival ends with Visarjan processions.",
        "Mahalaya Amavasya" to "The last day of Pitru Paksha, the fortnight of remembering ancestors with tarpan and shraddha. In Bengal it also announces the coming of Goddess Durga.",
        "Sharad Navaratri" to "Nine nights devoted to the nine forms of Goddess Durga, observed with fasting, garba and dandiya in Gujarat, and Ramlila performances in the north. Begins with Ghatasthapana (installing the sacred pot).",
        "Durga Puja" to "In Bengal and eastern India the goddess is welcomed in elaborately crafted pandals over five days, from Shashthi to Dashami.",
        "Durga Ashtami" to "The most important day of Navaratri, marked by Kanya Pujan where young girls are worshipped as the goddess. In Bengal it includes the Sandhi Puja.",
        "Maha Navami" to "The ninth day of Navaratri: Siddhidatri is worshipped, and in the south Ayudha Puja honours tools, books and vehicles.",
        "Vijayadashami" to "Celebrates the victory of good over evil: Rama's defeat of Ravana and Durga's victory over Mahishasura. Effigies of Ravana are burnt and it is a favoured day for starting studies or new work.",
        "Sharad Purnima" to "The brightest full moon of the year, believed to shower nectar. Kheer is left in the moonlight and eaten the next morning; Lakshmi is worshipped (Kojagari).",
        "Karva Chauth" to "Married women fast from sunrise until moonrise for their husbands' long lives. The fast is broken after sighting the moon through a sieve, when the husband offers the first sip of water.",
        "Ahoi Ashtami" to "Mothers fast for their sons' and children's long life and welfare, breaking the fast after sighting stars.",
        "Dhanteras" to "First of the five days of Diwali. Lord Dhanvantari, the god of Ayurveda, is worshipped and people buy gold, silver or utensils and light lamps for Yama.",
        "Naraka Chaturdashi" to "Marks Krishna's victory over the demon Narakasura. People take an oil bath before dawn and light lamps. Called Choti Diwali.",
        "Diwali" to "The festival of lights celebrating the triumph of light over darkness. Homes are lit with diyas and rangolis, Lakshmi and Ganesha are worshipped in the evening and families share sweets and fireworks. For many it also recalls Rama's return to Ayodhya.",
        "Govardhan Puja" to "Remembers Krishna lifting Mount Govardhan to shelter villagers from Indra's rain. A mountain of food (Annakut) is offered. It is New Year in Gujarat.",
        "Bhai Dooj" to "Sisters apply tilak on their brothers' foreheads and pray for their long lives, as Yamuna did for Yama. The last of the five Diwali days.",
        "Chhath Puja" to "A four-day festival, mainly in Bihar, Jharkhand and eastern Uttar Pradesh, where devotees fast and offer arghya to the setting and rising Sun while standing in water.",
        "Tulsi Vivah" to "The ceremonial marriage of the Tulsi plant to Shaligram (Vishnu), opening the Hindu wedding season after Prabodhini Ekadashi.",
        "Kartik Purnima" to "Dev Diwali: gods are said to descend to Earth to bathe in the Ganga, and Varanasi's ghats are lit with lakhs of lamps. Also Guru Nanak's birth day.",
        "Guru Nanak Jayanti" to "Gurpurab celebrates the birth of Guru Nanak Dev, founder of Sikhism, with Akhand Path, Nagar Kirtan processions and langar.",
        "Vivah Panchami" to "Marks the wedding of Rama and Sita at Janakpur. Ramayana recitals are held; many avoid weddings on this day.",
        "Dattatreya Jayanti" to "Celebrates the birth of Dattatreya, the combined form of Brahma, Vishnu and Shiva, revered as the guru of yogis.",
        "Mauni Amavasya" to "A day of silence (mauna), meditation and holy bathing at Prayagraj and other rivers, considered especially powerful for spiritual merit.",
        "Guru Gobind Singh Jayanti" to "Birth anniversary of the tenth Sikh Guru, who founded the Khalsa in 1699.",
        "Ganesh Jayanti" to "Celebrates the day Lord Ganesha is believed to have appeared; observed with fasting and sesame sweets (til-ladoo).",
        "Vasant Panchami" to "Welcomes spring and honours Saraswati, goddess of learning and arts. People wear yellow, children are introduced to writing (Vidyarambh) and books and instruments are worshipped.",
        "Ratha Saptami" to "Surya's chariot turns north: devotees bathe at dawn with arka leaves and offer arghya to the Sun. Seen as the Sun's birthday.",
        "Maha Shivaratri" to "The great night of Shiva: devotees fast, keep an all-night vigil and bathe the lingam with milk, water and bel leaves, chanting Om Namah Shivaya.",
        "Holika Dahan" to "A bonfire recalls the burning of Holika while Prahlada, devoted to Vishnu, was saved. It marks the victory of devotion over arrogance and is held the evening before Holi, outside Bhadra.",
        "Rang Panchami" to "Colours are thrown into the air to purify the atmosphere, five days after Holika Dahan, mainly in Maharashtra and Madhya Pradesh.",
        "Sheetala Ashtami" to "Goddess Sheetala, protector from heat illnesses like smallpox, is worshipped with stale (basoda) food prepared the previous day.",
        "Makar Sankranti" to "The Sun enters Capricorn and begins its northward journey (Uttarayana). Celebrated with kite flying, til-gur sweets, Pongal in Tamil Nadu, Magh Bihu in Assam and holy dips in rivers.",
        "Baisakhi" to "Solar new year and spring harvest festival. For Sikhs it commemorates the founding of the Khalsa in 1699; also Vishu in Kerala and Puthandu in Tamil Nadu.",
        "Onam" to "Kerala's harvest festival, welcoming the legendary King Mahabali with flower carpets (pookalam), the Onam Sadhya feast, boat races and Kathakali.",
        "Lohri" to "Bonfire festival of Punjab marking the winter solstice harvest of sugarcane, with peanuts, popcorn, rewri and folk songs.",
        "Pradosh" to "Fast kept on the thirteenth tithi at twilight to honour Shiva; the best time for worship is about 1.5 hours around sunset.",
        "Sankashti" to "Devotees fast for Ganesha on the Krishna Chaturthi and break the fast after moonrise. When it falls on a Tuesday it is called Angaraki Sankashti.",
        "Masik Shivaratri" to "Monthly night of Shiva on Krishna Chaturdashi, observed with fasting and night prayers.",
        "Purnima" to "Full-moon day. Many keep Satyanarayan Puja and fast, and bathe in rivers.",
        "Amavasya" to "New-moon day: for tarpan and shraddha offerings to ancestors, charity and quiet reflection.",
        "Republic Day" to "Marks 26 January 1950 when the Constitution of India came into force, with the parade on Kartavya Path and the Beating Retreat.",
        "Independence Day" to "Celebrates India's independence from British rule on 15 August 1947. The Prime Minister hoists the flag at the Red Fort.",
        "Gandhi Jayanti" to "Birth anniversary of Mahatma Gandhi, apostle of non-violence. Also the UN International Day of Non-Violence.",
        "International Yoga Day" to "Declared by the UN in 2014 on India's proposal. 21 June is the summer solstice, the longest day in the northern hemisphere.",
        "Father's Day" to "Honours fathers and father figures. In many countries it is the third Sunday of June.",
        "Mother's Day" to "Honours mothers; celebrated on the second Sunday of May in India, the US and many other countries.",
        "Christmas" to "Celebrates the birth of Jesus Christ, with church services, carols, cribs, decorated trees, gifts and family feasts.",
        "Easter Sunday" to "Celebrates the resurrection of Jesus, the most important day of the Christian year, after the 40 days of Lent.",
        "Good Friday" to "Commemorates the crucifixion of Jesus, observed with fasting, prayer and church services.",
        "Eid ul-Fitr" to "Marks the end of Ramadan with special prayers, charity (zakat al-fitr), new clothes, feasts and visits to family.",
        "Eid ul-Adha" to "The festival of sacrifice honours Ibrahim's willingness to obey God. An animal is sacrificed and shared with family, neighbours and the poor.",
        "Muharram" to "Ashura, the tenth of Muharram, is a day of mourning for the martyrdom of Imam Hussain at Karbala.",
        "Valentine's Day" to "A day for expressing love and affection, named after Saint Valentine.",
        "International Women's Day" to "Celebrates women's achievements and calls for gender equality; observed since the early 1900s and recognised by the UN in 1977.",
        "Labour Day" to "International Workers' Day honours the labour movement. It is also Maharashtra Day and Gujarat Day.",
        "Teachers' Day" to "Celebrated on the birth anniversary of Dr Sarvepalli Radhakrishnan, scholar and second President of India.",
        "Children's Day" to "Observed on Jawaharlal Nehru's birth anniversary; children are celebrated with school events and activities.",
        "Earth Day" to "Since 1970 a global day of action for environmental protection.",
    )
}
