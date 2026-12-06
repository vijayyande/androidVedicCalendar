package app.vedic.panchang.core

import java.time.Instant
import java.time.ZoneId
import java.time.ZonedDateTime
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.asin
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToLong
import kotlin.math.sin
import kotlin.math.tan

/**
 * Compact astronomy routines (Meeus, "Astronomical Algorithms") sufficient for
 * panchang work: tithi / nakshatra / yoga boundaries accurate to a couple of minutes.
 * All "jd" parameters are Julian Days in UT.
 */
object Astro {
    private const val D2R = PI / 180.0
    private const val J2000 = 2451545.0
    private const val DELTA_T_SEC = 69.0

    fun jdFromMillis(ms: Long): Double = ms / 86_400_000.0 + 2_440_587.5
    fun millisFromJd(jd: Double): Long = ((jd - 2_440_587.5) * 86_400_000.0).roundToLong()
    fun zdt(jd: Double, zone: ZoneId): ZonedDateTime =
        Instant.ofEpochMilli(millisFromJd(jd)).atZone(zone)

    fun norm360(x: Double): Double {
        val r = x % 360.0
        return if (r < 0) r + 360.0 else r
    }

    fun norm180(x: Double): Double {
        val r = norm360(x)
        return if (r > 180.0) r - 360.0 else r
    }

    private fun centuries(jd: Double) = (jd + DELTA_T_SEC / 86400.0 - J2000) / 36525.0

    /** Apparent tropical longitude of the Sun, degrees. */
    fun sunLon(jd: Double): Double {
        val t = centuries(jd)
        val l0 = 280.46646 + 36000.76983 * t + 0.0003032 * t * t
        val m = (357.52911 + 35999.05029 * t - 0.0001537 * t * t) * D2R
        val c = (1.914602 - 0.004817 * t - 0.000014 * t * t) * sin(m) +
            (0.019993 - 0.000101 * t) * sin(2 * m) + 0.000289 * sin(3 * m)
        val omega = (125.04 - 1934.136 * t) * D2R
        return norm360(l0 + c - 0.00569 - 0.00478 * sin(omega))
    }

    // D, M, M', F, coefficient (1e-6 degree) — Meeus table 47.A (longitude)
    private val MOON_LON = intArrayOf(
        0, 0, 1, 0, 6288774, 2, 0, -1, 0, 1274027, 2, 0, 0, 0, 658314, 0, 0, 2, 0, 213618,
        0, 1, 0, 0, -185116, 0, 0, 0, 2, -114332, 2, 0, -2, 0, 58793, 2, -1, -1, 0, 57066,
        2, 0, 1, 0, 53322, 2, -1, 0, 0, 45758, 0, 1, -1, 0, -40923, 1, 0, 0, 0, -34720,
        0, 1, 1, 0, -30383, 2, 0, 0, -2, 15327, 0, 0, 1, 2, -12528, 0, 0, 1, -2, 10980,
        4, 0, -1, 0, 10675, 0, 0, 3, 0, 10034, 4, 0, -2, 0, 8548, 2, 1, -1, 0, -7888,
        2, 1, 0, 0, -6766, 1, 0, -1, 0, -5163, 1, 1, 0, 0, 4987, 2, -1, 1, 0, 4036,
        2, 0, 2, 0, 3994, 4, 0, 0, 0, 3861, 2, 0, -3, 0, 3665, 0, 1, -2, 0, -2689,
        2, 0, -1, 2, -2602, 2, -1, -2, 0, 2390, 1, 0, 1, 0, -2348, 2, -2, 0, 0, 2236,
        0, 1, 2, 0, -2120, 0, 2, 0, 0, -2069, 2, -2, -1, 0, 2048, 2, 0, 1, -2, -1773,
        2, 0, 0, 2, -1595, 4, -1, -1, 0, 1215, 0, 0, 2, 2, -1110, 3, 0, -1, 0, -892,
        2, 1, 1, 0, -810, 4, -1, -2, 0, 759, 0, 2, -1, 0, -713, 2, 2, -1, 0, -700,
        2, 1, -2, 0, 691, 2, -1, 0, -2, 596, 4, 0, 1, 0, 549, 0, 0, 4, 0, 537,
        4, -1, 0, 0, 520, 1, 0, -2, 0, -487, 2, 1, 0, -2, -399, 0, 0, 2, -2, -381,
        1, 1, 1, 0, 351, 3, 0, -2, 0, -340, 4, 0, -3, 0, 330, 2, -1, 2, 0, 327,
        0, 2, 1, 0, -323, 1, 1, -1, 0, 299, 2, 0, 3, 0, 294,
    )

    // Meeus table 47.B (latitude)
    private val MOON_LAT = intArrayOf(
        0, 0, 0, 1, 5128122, 0, 0, 1, 1, 280602, 0, 0, 1, -1, 277693, 2, 0, 0, -1, 173237,
        2, 0, -1, 1, 55413, 2, 0, -1, -1, 46271, 2, 0, 0, 1, 32573, 0, 0, 2, 1, 17198,
        2, 0, 1, -1, 9266, 0, 0, 2, -1, 8822, 2, -1, 0, -1, 8216, 2, 0, -2, -1, 4324,
        2, 0, 1, 1, 4200, 2, 1, 0, -1, -3359, 2, -1, -1, 1, 2463, 2, -1, 0, 1, 2211,
        2, -1, -1, -1, 2065, 0, 1, -1, -1, -1870, 4, 0, -1, -1, 1828, 0, 1, 0, 1, -1794,
        0, 0, 0, 3, -1749, 0, 1, -1, 1, -1565, 1, 0, 0, 1, -1491, 0, 1, 1, 1, -1475,
        0, 1, 1, -1, -1410, 0, 1, 0, -1, -1344, 1, 0, 0, -1, -1335, 0, 0, 3, 1, 1107,
        4, 0, 0, -1, 1021, 4, 0, -1, 1, 833,
    )

    /** Returns [apparent tropical longitude, ecliptic latitude] of the Moon in degrees. */
    fun moonPos(jd: Double, withLat: Boolean): DoubleArray {
        val t = centuries(jd)
        val lpDeg = norm360(218.3164477 + 481267.88123421 * t - 0.0015786 * t * t)
        val lp = lpDeg * D2R
        val d = norm360(297.8501921 + 445267.1114034 * t - 0.0018819 * t * t) * D2R
        val m = norm360(357.5291092 + 35999.0502909 * t - 0.0001536 * t * t) * D2R
        val mp = norm360(134.9633964 + 477198.8675055 * t + 0.0087414 * t * t) * D2R
        val f = norm360(93.2720950 + 483202.0175233 * t - 0.0036539 * t * t) * D2R
        val e = 1.0 - 0.002516 * t - 0.0000074 * t * t
        val a1 = norm360(119.75 + 131.849 * t) * D2R
        val a2 = norm360(53.09 + 479264.290 * t) * D2R
        val a3 = norm360(313.45 + 481266.484 * t) * D2R

        var sl = 0.0
        var i = 0
        while (i < MOON_LON.size) {
            val arg = MOON_LON[i] * d + MOON_LON[i + 1] * m + MOON_LON[i + 2] * mp + MOON_LON[i + 3] * f
            var c = MOON_LON[i + 4].toDouble()
            when (abs(MOON_LON[i + 1])) {
                1 -> c *= e
                2 -> c *= e * e
            }
            sl += c * sin(arg)
            i += 5
        }
        sl += 3958 * sin(a1) + 1962 * sin(lp - f) + 318 * sin(a2)
        val omega = (125.04 - 1934.136 * t) * D2R
        val lon = norm360(lpDeg + sl / 1e6 - 0.00478 * sin(omega))

        var lat = 0.0
        if (withLat) {
            var sb = 0.0
            i = 0
            while (i < MOON_LAT.size) {
                val arg = MOON_LAT[i] * d + MOON_LAT[i + 1] * m + MOON_LAT[i + 2] * mp + MOON_LAT[i + 3] * f
                var c = MOON_LAT[i + 4].toDouble()
                when (abs(MOON_LAT[i + 1])) {
                    1 -> c *= e
                    2 -> c *= e * e
                }
                sb += c * sin(arg)
                i += 5
            }
            sb += -2235 * sin(lp) + 382 * sin(a3) + 175 * sin(a1 - f) + 175 * sin(a1 + f) +
                127 * sin(lp - mp) - 115 * sin(lp + mp)
            lat = sb / 1e6
        }
        return doubleArrayOf(lon, lat)
    }

    fun moonLon(jd: Double): Double = moonPos(jd, false)[0]

    /** Lahiri (Chitrapaksha) ayanamsa, degrees. */
    fun ayanamsa(jd: Double): Double = 23.8531 + 1.396971 * ((jd - J2000) / 36525.0)

    fun sunSid(jd: Double) = norm360(sunLon(jd) - ayanamsa(jd))
    fun moonSid(jd: Double) = norm360(moonLon(jd) - ayanamsa(jd))

    /** Moon-minus-Sun elongation, 0..360. 12 degrees = one tithi. */
    fun elongation(jd: Double) = norm360(moonLon(jd) - sunLon(jd))

    /** Altitude in degrees of a body at ecliptic (lon, lat) for an observer. */
    private fun altitude(jd: Double, lon: Double, lat: Double, obsLat: Double, obsLon: Double): Double {
        val t = centuries(jd)
        val eps = (23.439291 - 0.0130042 * t) * D2R
        val lam = lon * D2R
        val bet = lat * D2R
        val ra = atan2(sin(lam) * cos(eps) - tan(bet) * sin(eps), cos(lam))
        val dec = asin(sin(bet) * cos(eps) + cos(bet) * sin(eps) * sin(lam))
        val gmst = norm360(280.46061837 + 360.98564736629 * (jd - J2000) + 0.000387933 * t * t)
        val h = (gmst + obsLon) * D2R - ra
        val phi = obsLat * D2R
        return asin(sin(phi) * sin(dec) + cos(phi) * cos(dec) * cos(h)) / D2R
    }

    fun sunAltitude(jd: Double, lat: Double, lon: Double) = altitude(jd, sunLon(jd), 0.0, lat, lon)

    fun moonAltitude(jd: Double, lat: Double, lon: Double): Double {
        val p = moonPos(jd, true)
        return altitude(jd, p[0], p[1], lat, lon)
    }

    class RiseSet(val rises: List<Double>, val sets: List<Double>)

    /** Finds threshold crossings of [alt] between [jd0] and [jd1] (10 minute scan + bisection). */
    fun riseSet(
        jd0: Double, jd1: Double, threshold: Double, step: Double = 1.0 / 72.0, alt: (Double) -> Double,
    ): RiseSet {
        val rises = ArrayList<Double>(2)
        val sets = ArrayList<Double>(2)
        var a = jd0
        var fa = alt(a) - threshold
        while (a < jd1) {
            val b = minOf(a + step, jd1)
            val fb = alt(b) - threshold
            if ((fa < 0) != (fb < 0)) {
                var lo = a
                var hi = b
                var flo = fa
                repeat(18) {
                    val mid = (lo + hi) / 2
                    val fm = alt(mid) - threshold
                    if ((fm < 0) == (flo < 0)) {
                        lo = mid
                        flo = fm
                    } else {
                        hi = mid
                    }
                }
                val tc = (lo + hi) / 2
                if (fa < 0) rises.add(tc) else sets.add(tc)
            }
            a = b
            fa = fb
        }
        return RiseSet(rises, sets)
    }

    /**
     * Newton-style solve for the time when [angle] (deg, 0..360) reaches [target] (deg),
     * starting from [guess]; [rate] is the approximate angular speed in deg/day.
     */
    fun solveAngle(guess: Double, target: Double, rate: Double, angle: (Double) -> Double): Double {
        var t = guess
        repeat(10) { t += norm180(target - angle(t)) / rate }
        return t
    }
}
