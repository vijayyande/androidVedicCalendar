package app.vedic.panchang.core

import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.floor

class Location(
    val id: String,
    val name: String,
    val lat: Double,
    val lon: Double,
    val zoneId: String,
) {
    val zone: ZoneId get() = ZoneId.of(zoneId)
}

/** One element (tithi/nakshatra/...) running until [endJd]. */
class Seg(val idx: Int, val endJd: Double)

data class LunarMonth(val idx: Int, val adhika: Boolean, val startJd: Double, val endJd: Double)

object Lunar {
    private const val RATE = 12.19

    fun refineNewMoon(guess: Double): Double = Astro.solveAngle(guess, 0.0, RATE) { Astro.elongation(it) }

    /** Amanta lunar month containing [jd]. idx 0 = Chaitra ... 11 = Phalguna. */
    fun month(jd: Double): LunarMonth {
        val d = Astro.elongation(jd)
        var nm0 = refineNewMoon(jd - d / RATE)
        if (nm0 > jd) nm0 = refineNewMoon(nm0 - 29.5)
        val nm1 = refineNewMoon(nm0 + 29.53)
        val r0 = floor(Astro.sunSid(nm0) / 30.0).toInt()
        val r1 = floor(Astro.sunSid(nm1) / 30.0).toInt()
        return LunarMonth((r0 + 1) % 12, r0 == r1, nm0, nm1)
    }
}

class DayPanchang(
    val date: LocalDate,
    val zone: ZoneId,
    val sunriseJd: Double,
    val sunsetJd: Double,
    val nextSunriseJd: Double,
    val moonriseJd: Double?,
    val moonsetJd: Double?,
    val tithis: List<Seg>,
    val nakshatras: List<Seg>,
    val yogas: List<Seg>,
    val karanas: List<Seg>,
    val month: LunarMonth,
    val sunRashi: Int,
    val moonRashi: Int,
    val moonRashiEndJd: Double,
    val sankranti: Pair<Int, Double>?,
) {
    /** 0 = Sunday ... 6 = Saturday */
    val vara: Int get() = date.dayOfWeek.value % 7
    val tithi: Int get() = tithis[0].idx + 1 // 1..30 at sunrise
    val nakshatra: Int get() = nakshatras[0].idx
    val shukla: Boolean get() = tithi <= 15

    /** Purnimanta month index (Krishna paksha belongs to the following month). */
    val purnimantaIdx: Int get() = if (shukla) month.idx else (month.idx + 1) % 12

    val dayLen: Double get() = sunsetJd - sunriseJd

    private fun part(i: Int): Pair<Double, Double> {
        val p = dayLen / 8.0
        return Pair(sunriseJd + p * i, sunriseJd + p * (i + 1))
    }

    val rahuKalam: Pair<Double, Double> get() = part(intArrayOf(7, 1, 6, 4, 5, 3, 2)[vara])
    val yamaganda: Pair<Double, Double> get() = part(intArrayOf(4, 3, 2, 1, 0, 6, 5)[vara])
    val gulika: Pair<Double, Double> get() = part(intArrayOf(6, 5, 4, 3, 2, 1, 0)[vara])
    val abhijit: Pair<Double, Double>
        get() {
            val m = dayLen / 15.0
            return Pair(sunriseJd + 7 * m, sunriseJd + 8 * m)
        }
    val brahmaMuhurta: Pair<Double, Double>
        get() = Pair(sunriseJd - 96.0 / 1440.0, sunriseJd - 48.0 / 1440.0)

    fun kalaJd(k: Kala): Double = when (k) {
        Kala.SUNRISE -> sunriseJd
        Kala.MADHYAHNA -> (sunriseJd + sunsetJd) / 2
        Kala.APARAHNA -> sunriseJd + dayLen * 0.7
        Kala.PRADOSH -> sunsetJd + 45.0 / 1440.0
        Kala.NISHITHA -> sunsetJd + (nextSunriseJd - sunsetJd) / 2
        Kala.MOONRISE -> moonriseJd ?: (sunsetJd + 0.125)
    }
}

enum class Kala { SUNRISE, MADHYAHNA, APARAHNA, PRADOSH, NISHITHA, MOONRISE }

object PanchangCalc {
    private fun segments(
        startJd: Double, untilJd: Double, unit: Double, count: Int, rate: Double,
        angle: (Double) -> Double,
    ): List<Seg> {
        val out = ArrayList<Seg>(4)
        val a0 = angle(startJd)
        var k = floor(a0 / unit).toInt()
        var tPrev = startJd
        var curA = a0
        while (out.size < 6) {
            val b = (k + 1) * unit
            var t = tPrev + (b - curA) / rate
            repeat(8) { t += Astro.norm180(b - angle(t)) / rate }
            out.add(Seg(k % count, t))
            if (t >= untilJd) break
            k++
            tPrev = t
            curA = b
        }
        return out
    }

    fun sunTimes(date: LocalDate, loc: Location): Pair<Double, Double> {
        val zone = loc.zone
        val jd0 = Astro.jdFromMillis(date.atStartOfDay(zone).toInstant().toEpochMilli())
        val jd1 = Astro.jdFromMillis(date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
        val rs = Astro.riseSet(jd0, jd1, -0.833, 1.0 / 48.0) { Astro.sunAltitude(it, loc.lat, loc.lon) }
        val rise = rs.rises.firstOrNull() ?: (jd0 + 0.25)
        val set = rs.sets.firstOrNull() ?: (jd0 + 0.75)
        return Pair(rise, set)
    }

    fun compute(date: LocalDate, loc: Location): DayPanchang {
        val zone = loc.zone
        val (rise, set) = sunTimes(date, loc)
        val nextRise = sunTimes(date.plusDays(1), loc).first

        val jd0 = Astro.jdFromMillis(date.atStartOfDay(zone).toInstant().toEpochMilli())
        val jd1 = Astro.jdFromMillis(date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli())
        val mrs = Astro.riseSet(jd0, jd1, 0.125) { Astro.moonAltitude(it, loc.lat, loc.lon) }

        val tithis = segments(rise, nextRise, 12.0, 30, 12.19) { Astro.elongation(it) }
        val naks = segments(rise, nextRise, 360.0 / 27.0, 27, 13.18) { Astro.moonSid(it) }
        val yogas = segments(rise, nextRise, 360.0 / 27.0, 27, 14.16) {
            Astro.norm360(Astro.sunSid(it) + Astro.moonSid(it))
        }
        val karanas = segments(rise, nextRise, 6.0, 60, 12.19) { Astro.elongation(it) }

        val sunRashi = floor(Astro.sunSid(rise) / 30.0).toInt()
        val moonRashiSeg = segments(rise, nextRise, 30.0, 12, 13.18) { Astro.moonSid(it) }

        // Sankranti: Sun changes sidereal sign during this civil day
        val rA = floor(Astro.sunSid(jd0) / 30.0).toInt()
        val rB = floor(Astro.sunSid(jd1) / 30.0).toInt()
        var sank: Pair<Int, Double>? = null
        if (rA != rB) {
            val target = rB * 30.0
            val t = Astro.solveAngle((jd0 + jd1) / 2, target, 0.9856) { Astro.sunSid(it) }
            sank = Pair(rB, t)
        }

        return DayPanchang(
            date, zone, rise, set, nextRise,
            mrs.rises.firstOrNull(), mrs.sets.firstOrNull(),
            tithis, naks, yogas, karanas,
            Lunar.month(rise), sunRashi, moonRashiSeg[0].idx, moonRashiSeg[0].endJd, sank,
        )
    }
}
