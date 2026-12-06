package app.vedic.panchang.core

import java.time.LocalDate

/**
 * Islamic (Hijri) dates for India, estimated astronomically: a month starts on the day after
 * the first evening on which the Moon is at least ~15 hours old at sunset. Actual observances
 * depend on moon sighting and may differ by a day.
 */
object IslamicCalendar {
    private val delhi = Location("delhi", "New Delhi", 28.6139, 77.2090, "Asia/Kolkata")

    private class Start(val date: LocalDate, val year: Int, val month: Int)

    private fun hijriFromJdn(jd: Long): IntArray {
        var l = jd - 1948440 + 10632
        val n = (l - 1) / 10631
        l = l - 10631 * n + 354
        val j = ((10985 - l) / 5316) * ((50 * l) / 17719) + (l / 5670) * ((43 * l) / 15238)
        l = l - ((30 - j) / 15) * ((17719 * j) / 50) - (j / 16) * ((15238 * j) / 43) + 29
        val m = (24 * l) / 709
        val y = 30 * n + j - 30
        return intArrayOf(y.toInt(), m.toInt())
    }

    private fun starts(from: LocalDate, to: LocalDate): List<Start> {
        val zone = delhi.zone
        val out = ArrayList<Start>()
        val jdFrom = Astro.jdFromMillis(from.minusDays(45).atStartOfDay(zone).toInstant().toEpochMilli())
        var nm = Lunar.refineNewMoon(jdFrom)
        val limit = to.plusDays(45)
        while (true) {
            val x = Astro.zdt(nm, zone).toLocalDate()
            var startDate = x.plusDays(1)
            for (k in 0..3) {
                val day = x.plusDays(k.toLong())
                val sunset = PanchangCalc.sunTimes(day, delhi).second
                if (sunset - nm >= 15.0 / 24.0) {
                    startDate = day.plusDays(1)
                    break
                }
            }
            val mid = startDate.plusDays(14)
            val h = hijriFromJdn(mid.toEpochDay() + 2440588L)
            out.add(Start(startDate, h[0], h[1]))
            if (startDate.isAfter(limit)) break
            nm = Lunar.refineNewMoon(nm + 29.53)
        }
        return out
    }

    fun events(from: LocalDate, to: LocalDate): Map<LocalDate, Event> {
        val out = HashMap<LocalDate, Event>()
        val st = starts(from, to)
        var d = from
        while (!d.isAfter(to)) {
            val s = st.lastOrNull { !it.date.isAfter(d) }
            if (s != null) {
                val day = (d.toEpochDay() - s.date.toEpochDay()).toInt() + 1
                val e: Event? = when {
                    s.month == 1 && day == 1 -> Event("Islamic New Year", "इस्लामी नव वर्ष", Cat.ISLAMIC, "1 Muharram. Date depends on moon sighting.")
                    s.month == 1 && day == 10 -> Event("Muharram (Ashura)", "मुहर्रम (आशूरा)", Cat.ISLAMIC, "Day of mourning for Imam Hussain. Date depends on moon sighting.")
                    s.month == 3 && day == 12 -> Event("Milad-un-Nabi", "ईद-ए-मिलाद", Cat.ISLAMIC, "Birth anniversary of Prophet Muhammad. Date depends on moon sighting.")
                    s.month == 8 && day == 15 -> Event("Shab-e-Barat", "शब-ए-बारात", Cat.ISLAMIC, "Night of forgiveness. Date depends on moon sighting.")
                    s.month == 9 && day == 1 -> Event("Ramadan begins", "रमज़ान प्रारंभ", Cat.ISLAMIC, "Holy month of fasting. Date depends on moon sighting.")
                    s.month == 9 && day == 27 -> Event("Shab-e-Qadr", "शब-ए-क़द्र", Cat.ISLAMIC, "Night of Power. Date depends on moon sighting.", minor = true)
                    s.month == 10 && day == 1 -> Event("Eid ul-Fitr", "ईद-उल-फ़ित्र", Cat.ISLAMIC, "Festival marking the end of Ramadan. Date depends on moon sighting.")
                    s.month == 12 && day == 10 -> Event("Eid ul-Adha (Bakrid)", "ईद-उल-अज़हा (बकरीद)", Cat.ISLAMIC, "Festival of sacrifice. Date depends on moon sighting.")
                    else -> null
                }
                if (e != null) out[d] = e
            }
            d = d.plusDays(1)
        }
        return out
    }
}
