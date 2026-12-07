package app.vedic.panchang.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vedic.panchang.core.Cities
import app.vedic.panchang.core.Event
import app.vedic.panchang.core.Lang
import app.vedic.panchang.core.Names
import app.vedic.panchang.data.MonthData
import app.vedic.panchang.data.MonthRepo
import app.vedic.panchang.data.Prefs
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.ChronoUnit

private const val BASE = 1200
private const val PAGES = 2400

@Composable
fun App() {
    val context = LocalContext.current
    val prefs = remember { Prefs(context) }
    var city by remember { mutableStateOf(Cities.byId(prefs.cityId)) }
    var hi by remember { mutableStateOf(Lang.byCode(prefs.langCode)) }
    var showLangs by remember { mutableStateOf(false) }
    var pur by remember { mutableStateOf(prefs.purnimanta) }
    var showCities by remember { mutableStateOf(false) }
    var zoom by remember { mutableStateOf(prefs.zoom) }
    val zoomNow by rememberUpdatedState(zoom)
    val zoomAnim by androidx.compose.animation.core.animateFloatAsState(
        zoom,
        androidx.compose.animation.core.spring(stiffness = androidx.compose.animation.core.Spring.StiffnessMedium),
        label = "zoom",
    )

    val today = remember(city.id) { LocalDate.now(city.zone) }
    val baseYm = remember { YearMonth.from(LocalDate.now(Cities.byId(prefs.cityId).zone)) }
    var selected by remember { mutableStateOf(today) }
    val pager = rememberPagerState(initialPage = BASE) { PAGES }
    val scope = rememberCoroutineScope()

    fun ymOf(page: Int): YearMonth = baseYm.plusMonths((page - BASE).toLong())
    fun pageOf(ym: YearMonth): Int = BASE + ChronoUnit.MONTHS.between(baseYm, ym).toInt()

    val shownYm = ymOf(pager.currentPage)
    val shownData by produceState<MonthData?>(MonthRepo.peek(shownYm, city), shownYm, city.id) {
        value = MonthRepo.peek(shownYm, city)
        value = MonthRepo.load(shownYm, city)
    }

    // Keep the selected date inside the month being shown
    LaunchedEffect(pager.settledPage) {
        val ym = ymOf(pager.settledPage)
        if (YearMonth.from(selected) != ym) {
            selected = if (YearMonth.from(today) == ym) today else ym.atDay(minOf(selected.dayOfMonth, ym.lengthOfMonth()))
        }
    }

    val rowsDp by animateDpAsState(CELL_HEIGHT * zoomAnim * MonthRepo.gridRows(shownYm), label = "rows")

    val span = remember(shownData, hi, pur) { hinduSpan(shownData, shownYm, hi, pur) }
    val info = shownData?.byDate?.get(selected)
    val monthEvents: List<Pair<LocalDate, Event>> = remember(shownData) {
        shownData?.days?.filter { YearMonth.from(it.date) == shownData?.ym }
            ?.flatMap { d -> d.events.map { d.date to it } }.orEmpty()
    }

    Column(Modifier.fillMaxSize().background(VC.Cream)) {
        Header(
            ym = shownYm,
            hinduSpan = span,
            hi = hi,
            cityName = city.name,
            showToday = shownYm != YearMonth.from(today) || selected != today,
            onPrev = { scope.launch { pager.animateScrollToPage(pager.currentPage - 1) } },
            onNext = { scope.launch { pager.animateScrollToPage(pager.currentPage + 1) } },
            onToday = {
                selected = today
                scope.launch { pager.animateScrollToPage(pageOf(YearMonth.from(today))) }
            },
            onToggleLang = { showLangs = true },
            onCity = { showCities = true },
        )
        WeekdayRow(hi)
        HorizontalPager(
            state = pager,
            modifier = Modifier
                .fillMaxWidth()
                .height(rowsDp)
                .pointerInput(Unit) {
                    // Two-finger pinch zooms the grid; single-finger swipes still reach the pager.
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                            if (event.changes.size >= 2) {
                                val z = event.calculateZoom()
                                // Dampened so the grid grows smoothly instead of jumping.
                                if (z != 1f) zoom = (zoomNow * Math.pow(z.toDouble(), 0.7).toFloat()).coerceIn(0.8f, 1.5f)
                                event.changes.forEach { it.consume() }
                            }
                        } while (event.changes.any { it.pressed })
                        prefs.zoom = zoomNow
                    }
                },
            beyondViewportPageCount = 1,
            verticalAlignment = Alignment.Top,
        ) { page ->
            val ym = ymOf(page)
            val data by produceState<MonthData?>(MonthRepo.peek(ym, city), ym, city.id) {
                value = MonthRepo.load(ym, city)
            }
            MonthGrid(
                ym = ym,
                today = today,
                selected = selected,
                data = data,
                hi = hi,
                zoom = zoomAnim,
                onSelect = { d ->
                    selected = d
                    val target = YearMonth.from(d)
                    if (target != ym) scope.launch { pager.animateScrollToPage(pageOf(target)) }
                },
            )
        }
        Legend(hi)
        Box(
            Modifier
                .fillMaxWidth()
                .weight(1f)
                .shadow(10.dp, RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .clip(RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp))
                .background(Color.White),
        ) {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState(), enabled = true)) {
                DetailPanel(
                    info = info,
                    monthLabel = "${gregMonthName(shownYm, hi)} ${shownYm.year}",
                    monthEvents = monthEvents,
                    loc = city,
                    hi = hi,
                    purnimanta = pur,
                    onPickDate = { selected = it },
                )
            }
        }
    }

    if (showLangs) {
        AlertDialog(
            onDismissRequest = { showLangs = false },
            confirmButton = { TextButton(onClick = { showLangs = false }) { Text(t(hi, "Close", "बंद करें")) } },
            title = { Text("Language / " + t(hi, "Language", "भाषा"), fontWeight = FontWeight.Bold) },
            text = {
                LazyColumn(Modifier.height(380.dp)) {
                    items(Lang.entries.toList()) { l ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { hi = l; prefs.langCode = l.code; showLangs = false }
                                .padding(vertical = 13.dp, horizontal = 4.dp),
                        ) {
                            Text(
                                l.native,
                                fontSize = 17.sp,
                                fontWeight = if (l == hi) FontWeight.Bold else FontWeight.Normal,
                                color = if (l == hi) VC.Maroon else VC.Ink,
                            )
                        }
                    }
                }
            },
            containerColor = Color.White,
        )
    }

    if (showCities) {
        AlertDialog(
            onDismissRequest = { showCities = false },
            confirmButton = { TextButton(onClick = { showCities = false }) { Text(t(hi, "Close", "बंद करें")) } },
            title = { Text(t(hi, "Settings", "सेटिंग्स"), fontWeight = FontWeight.Bold) },
            text = {
                Column {
                Text(t(hi, "Lunar month system", "चंद्र मास पद्धति"), fontSize = 12.sp, color = VC.InkSoft, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp)) {
                    listOf(
                        false to t(hi, "Amanta\n(ends on new moon)", "अमान्त\n(अमावस्या पर समाप्त)"),
                        true to t(hi, "Purnimanta\n(ends on full moon)", "पूर्णिमान्त\n(पूर्णिमा पर समाप्त)"),
                    ).forEach { (value, label) ->
                        val on = pur == value
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(end = if (!value) 6.dp else 0.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (on) VC.Maroon else VC.Parchment)
                                .clickable { pur = value; prefs.purnimanta = value }
                                .padding(vertical = 10.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (on) Color.White else VC.Ink, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                        }
                    }
                }
                Text(t(hi, "Calendar size", "कैलेंडर आकार"), fontSize = 12.sp, color = VC.InkSoft, fontWeight = FontWeight.SemiBold)
                Row(Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    fun set(v: Float) { zoom = v.coerceIn(0.8f, 1.5f); prefs.zoom = zoom }
                    listOf("A−" to { set(zoom - 0.1f) }, "${(zoom * 100).toInt()}%" to { set(1f) }, "A+" to { set(zoom + 0.1f) }).forEachIndexed { i, (label, act) ->
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(end = if (i < 2) 6.dp else 0.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(VC.Parchment)
                                .clickable { act() }
                                .padding(vertical = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) { Text(label, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VC.Maroon) }
                    }
                }
                Text(t(hi, "Location", "स्थान"), fontSize = 12.sp, color = VC.InkSoft, fontWeight = FontWeight.SemiBold)
                LazyColumn(Modifier.height(230.dp)) {
                    items(Cities.all) { c ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    city = c
                                    prefs.cityId = c.id
                                    showCities = false
                                }
                                .padding(vertical = 12.dp, horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                c.name,
                                fontSize = 15.sp,
                                fontWeight = if (c.id == city.id) FontWeight.Bold else FontWeight.Normal,
                                color = if (c.id == city.id) VC.Maroon else VC.Ink,
                                modifier = Modifier.weight(1f),
                            )
                            Text(c.zoneId.substringAfter('/').replace('_', ' '), fontSize = 11.sp, color = VC.InkSoft)
                        }
                    }
                }
                }
            },
            containerColor = Color.White,
        )
    }
}

private fun hinduSpan(data: MonthData?, ym: YearMonth, hi: Lang, pur: Boolean): String {
    if (data == null) return t(hi, "Loading panchang…", "पंचांग लोड हो रहा है…")
    val inMonth = data.days.filter { YearMonth.from(it.date) == ym }
    val names = LinkedHashSet<String>()
    inMonth.forEach { names.add(Names.month(if (pur) it.p.purnimantaIdx else it.p.month.idx, hi, it.p.month.adhika)) }
    val mid = inMonth[inMonth.size / 2]
    val vs = Names.vikramSamvat(mid.p.month.idx, mid.date.year, mid.date.monthValue)
    return names.joinToString(" · ") + "  ·  " + t(hi, "VS", "वि.सं.") + " $vs"
}
