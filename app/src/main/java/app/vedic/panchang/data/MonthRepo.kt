package app.vedic.panchang.data

import android.content.Context
import app.vedic.panchang.core.Cities
import app.vedic.panchang.core.DayPanchang
import app.vedic.panchang.core.Event
import app.vedic.panchang.core.FestivalEngine
import app.vedic.panchang.core.Location
import app.vedic.panchang.core.PanchangCalc
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class DayInfo(val date: LocalDate, val p: DayPanchang, val events: List<Event>)

class MonthData(val ym: YearMonth, val gridStart: LocalDate, val rows: Int, val days: List<DayInfo>) {
    val byDate: Map<LocalDate, DayInfo> = days.associateBy { it.date }
}

object MonthRepo {
    private val cache = object : LinkedHashMap<String, MonthData>(16, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, MonthData>?) = size > 18
    }
    private val mutex = Mutex()

    private fun key(ym: YearMonth, loc: Location) = "${loc.id}:$ym"

    fun gridRows(ym: YearMonth): Int {
        val offset = ym.atDay(1).dayOfWeek.value % 7
        return (offset + ym.lengthOfMonth() + 6) / 7
    }

    fun peek(ym: YearMonth, loc: Location): MonthData? = synchronized(cache) { cache[key(ym, loc)] }

    suspend fun load(ym: YearMonth, loc: Location): MonthData = withContext(Dispatchers.Default) {
        mutex.withLock {
            peek(ym, loc) ?: compute(ym, loc).also { synchronized(cache) { cache[key(ym, loc)] = it } }
        }
    }

    private fun compute(ym: YearMonth, loc: Location): MonthData {
        val offset = ym.atDay(1).dayOfWeek.value % 7
        val rows = gridRows(ym)
        val start = ym.atDay(1).minusDays(offset.toLong())
        val end = start.plusDays((rows * 7 - 1).toLong())
        val panCache = HashMap<LocalDate, DayPanchang>()
        val pan: (LocalDate) -> DayPanchang = { d -> panCache.getOrPut(d) { PanchangCalc.compute(d, loc) } }
        val events = FestivalEngine.compute(start, end, pan)
        val days = (0 until rows * 7).map { i ->
            val d = start.plusDays(i.toLong())
            DayInfo(d, pan(d), events[d] ?: emptyList())
        }
        return MonthData(ym, start, rows, days)
    }
}

class Prefs(context: Context) {
    private val sp = context.getSharedPreferences("vedic_prefs", Context.MODE_PRIVATE)
    var cityId: String
        get() = sp.getString("city", Cities.all[0].id) ?: Cities.all[0].id
        set(v) = sp.edit().putString("city", v).apply()
    /** true = Purnimanta (month ends on full moon), false = Amanta (month ends on new moon) */
    var purnimanta: Boolean
        get() = sp.getBoolean("purnimanta", false)
        set(v) = sp.edit().putBoolean("purnimanta", v).apply()
    /** Calendar grid zoom factor (0.8 – 1.5) */
    var zoom: Float
        get() = sp.getFloat("zoom", 1f).coerceIn(0.8f, 1.5f)
        set(v) = sp.edit().putFloat("zoom", v).apply()
    var langCode: String
        get() = sp.getString("lang", if (sp.getBoolean("hindi", false)) "hi" else "en") ?: "en"
        set(v) = sp.edit().putString("lang", v).apply()
}
