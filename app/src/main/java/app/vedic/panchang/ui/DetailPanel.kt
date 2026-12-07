@file:OptIn(ExperimentalLayoutApi::class)

package app.vedic.panchang.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsBottomHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vedic.panchang.core.Astro
import app.vedic.panchang.core.DayLore
import app.vedic.panchang.core.Event
import app.vedic.panchang.core.Location
import app.vedic.panchang.core.Lang
import app.vedic.panchang.core.Names
import app.vedic.panchang.core.Seg
import app.vedic.panchang.data.DayInfo
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val TF = DateTimeFormatter.ofPattern("h:mm a", Locale.US)
private val DF = DateTimeFormatter.ofPattern("d MMM", Locale.US)

private fun fmt(jd: Double?, zone: ZoneId, base: LocalDate): String {
    if (jd == null) return "—"
    val z = Astro.zdt(jd, zone)
    val tm = z.format(TF)
    return if (z.toLocalDate() == base) tm else "$tm, ${z.format(DF)}"
}

private fun range(r: Pair<Double, Double>, zone: ZoneId): String {
    val a = Astro.zdt(r.first, zone).format(TF)
    val b = Astro.zdt(r.second, zone).format(TF)
    return "$a – $b"
}

@Composable
private fun Card(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(VC.Cream)
            .padding(14.dp),
    ) { content() }
}

@Composable
private fun SectionTitle(text: String) {
    Row(Modifier.padding(top = 18.dp, bottom = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 4.dp, height = 16.dp).clip(RoundedCornerShape(2.dp)).background(VC.Saffron))
        Spacer(Modifier.width(8.dp))
        Text(text, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = VC.Maroon, fontFamily = FontFamily.Serif)
    }
}

@Composable
private fun LimbRow(badge: String, color: Color, label: String, segs: List<Pair<String, String>>, last: Boolean = false) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.Top) {
        Box(
            Modifier.size(34.dp).clip(CircleShape).background(color.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) { Text(badge, color = color, fontWeight = FontWeight.Bold, fontSize = 15.sp) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(label.uppercase(), fontSize = 10.sp, letterSpacing = 1.sp, color = VC.InkSoft, fontWeight = FontWeight.SemiBold)
            segs.forEachIndexed { i, (name, until) ->
                Row(Modifier.fillMaxWidth().padding(top = if (i == 0) 1.dp else 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        if (i == 0) name else "→ $name",
                        fontSize = if (i == 0) 15.sp else 12.5.sp,
                        fontWeight = if (i == 0) FontWeight.Bold else FontWeight.Normal,
                        color = if (i == 0) VC.Ink else VC.InkSoft,
                        modifier = Modifier.weight(1f),
                    )
                    if (until.isNotEmpty()) {
                        Text(until, fontSize = 11.5.sp, color = VC.InkSoft, modifier = Modifier.padding(start = 8.dp))
                    }
                }
            }
        }
    }
    if (!last) Box(Modifier.fillMaxWidth().height(1.dp).background(VC.Line))
}

@Composable
private fun Tile(emoji: String, label: String, value: String, modifier: Modifier) {
    Column(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .background(VC.Parchment)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(emoji, fontSize = 20.sp)
        Text(label, fontSize = 10.sp, color = VC.InkSoft, fontWeight = FontWeight.Medium)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = VC.Ink)
    }
}

@Composable
private fun KeyValue(k: String, v: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
        Text(k, fontSize = 13.sp, color = VC.InkSoft, modifier = Modifier.weight(0.42f))
        Text(v, fontSize = 13.sp, color = VC.Ink, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(0.58f))
    }
}

@Composable
private fun MuhurtaRow(name: String, time: String, color: Color, hint: String) {
    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(width = 5.dp, height = 34.dp).clip(RoundedCornerShape(3.dp)).background(color))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(name, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VC.Ink)
            Text(hint, fontSize = 11.sp, color = VC.InkSoft)
        }
        Text(time, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = color)
    }
}

@Composable
private fun EventChip(e: Event, hi: Lang) {
    val c = Color(e.cat.argb)
    Row(
        Modifier
            .clip(RoundedCornerShape(50))
            .background(c.copy(alpha = 0.14f))
            .padding(horizontal = 11.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(Modifier.size(8.dp).clip(CircleShape).background(c))
        Spacer(Modifier.width(6.dp))
        Text(e.name(hi), fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(c.red * 0.7f, c.green * 0.7f, c.blue * 0.7f))
    }
}

@Composable
fun DetailPanel(
    info: DayInfo?,
    monthLabel: String,
    monthEvents: List<Pair<LocalDate, Event>>,
    loc: Location,
    hi: Lang,
    purnimanta: Boolean,
    onPickDate: (LocalDate) -> Unit,
) {
    Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        if (info == null) {
            Box(Modifier.fillMaxWidth().height(160.dp), contentAlignment = Alignment.Center) {
                Text(t(hi, "Calculating panchang…", "पंचांग की गणना हो रही है…"), color = VC.InkSoft)
            }
            return@Column
        }
        val p = info.p
        val zone = p.zone
        val d = info.date
        untilWord = t(hi, "until", "तक")

        // ---- Day heading
        Spacer(Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "${d.dayOfMonth} ${gregMonthName(java.time.YearMonth.from(d), hi)} ${d.year}",
                    fontSize = 22.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif, color = VC.Maroon,
                )
                Text(
                    if (hi != Lang.EN) Names.vara(p.vara, hi) else "${Names.vara(p.vara, hi)} · ${Names.varaSanskrit(p.vara, hi)}",
                    fontSize = 13.sp, color = VC.InkSoft,
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (p.tithi == 15 || p.tithi == 30) {
                        MoonGlyph(p.tithi == 15, 14.dp)
                        Spacer(Modifier.width(5.dp))
                    }
                    Text(Names.tithi(p.tithi, hi), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = VC.Ink)
                }
                Text(Names.paksha(p.shukla, hi), fontSize = 12.sp, color = VC.InkSoft)
            }
        }

        if (info.events.isNotEmpty()) {
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                info.events.forEach { EventChip(it, hi) }
            }
            if (hi == Lang.EN) {
                info.events.take(4).forEach { e ->
                    val text = DayLore.story(e.en) ?: e.note
                    if (text != null) {
                        Column(Modifier.padding(top = 8.dp)) {
                            Text(e.shortName(hi), fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = VC.Ink)
                            Text(text, fontSize = 12.5.sp, color = VC.InkSoft, lineHeight = 17.sp)
                            if (DayLore.story(e.en) != null && e.note != null && e.cat == app.vedic.panchang.core.Cat.ISLAMIC) {
                                Text(e.note, fontSize = 11.5.sp, color = VC.InkSoft, modifier = Modifier.padding(top = 2.dp))
                            }
                        }
                    }
                }
            }
        }

        // ---- Sun and Moon
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Tile("🌅", t(hi, "Sunrise", "सूर्योदय"), fmt(p.sunriseJd, zone, d), Modifier.weight(1f))
            Tile("🌇", t(hi, "Sunset", "सूर्यास्त"), fmt(p.sunsetJd, zone, d), Modifier.weight(1f))
            Tile("🌙", t(hi, "Moonrise", "चंद्रोदय"), fmt(p.moonriseJd, zone, d), Modifier.weight(1f))
            Tile("🌘", t(hi, "Moonset", "चंद्रास्त"), fmt(p.moonsetJd, zone, d), Modifier.weight(1f))
        }

        // ---- Five limbs
        SectionTitle(t(hi, "Panchang · Five Limbs", "पंचांग · पाँच अंग"))
        Card {
            Column {
                LimbRow(app.vedic.panchang.core.Translit.to("त", hi), VC.Vermilion, t(hi, "Tithi", "तिथि"), segLines(p.tithis, zone, d) {
                    Names.tithi(it + 1, hi) + " (" + Names.paksha(it < 15, hi).substringBefore(" ") + ")"
                })
                LimbRow(app.vedic.panchang.core.Translit.to("न", hi), VC.Maroon, t(hi, "Nakshatra", "नक्षत्र"), segLines(p.nakshatras, zone, d) { Names.nakshatra(it, hi) }.mapIndexed { i, s ->
                    if (i == 0) (s.first + " (" + t(hi, "Pada ", "चरण ") + padaAt(p.nakshatras[0], p) + ")") to s.second else s
                })
                LimbRow(app.vedic.panchang.core.Translit.to("य", hi), VC.GoldDeep, t(hi, "Yoga", "योग"), segLines(p.yogas, zone, d) { Names.yoga(it, hi) })
                LimbRow(app.vedic.panchang.core.Translit.to("क", hi), Color(0xFF138A8A), t(hi, "Karana", "करण"), segLines(p.karanas, zone, d) { Names.karana(it, hi) })
                LimbRow(
                    app.vedic.panchang.core.Translit.to("व", hi), Color(0xFF3F6FD1), t(hi, "Vara", "वार"),
                    listOf((if (hi != Lang.EN) Names.vara(p.vara, hi) else "${Names.vara(p.vara, hi)} (${Names.varaSanskrit(p.vara, hi)})") to ""),
                    last = true,
                )
            }
        }

        // ---- Hindu calendar
        SectionTitle(t(hi, "Hindu Calendar", "हिन्दू पंचांग"))
        Card {
            Column {
                val civilYear = d.year
                val vs = Names.vikramSamvat(p.month.idx, civilYear, d.monthValue)
                val shaka = vs - 135
                val am = t(hi, "Month (Amanta)", "मास (अमान्त)") to Names.month(p.month.idx, hi, p.month.adhika)
                val pu = t(hi, "Month (Purnimanta)", "मास (पूर्णिमान्त)") to Names.month(p.purnimantaIdx, hi, p.month.adhika)
                val (first, second) = if (purnimanta) pu to am else am to pu
                KeyValue(first.first + " ★", first.second)
                KeyValue(second.first, second.second)
                KeyValue(t(hi, "Paksha", "पक्ष"), Names.paksha(p.shukla, hi))
                KeyValue(t(hi, "Vikram Samvat", "विक्रम संवत"), "$vs")
                KeyValue(t(hi, "Shaka Samvat", "शक संवत"), if (hi == Lang.EN) "$shaka · ${Names.samvatsara(shaka)}" else "$shaka")
                KeyValue(t(hi, "Ritu (season)", "ऋतु"), Names.ritu(p.month.idx, hi))
                KeyValue(t(hi, "Ayana", "अयन"), Names.ayana(p.sunRashi, hi))
                KeyValue(t(hi, "Sun sign", "सूर्य राशि"), Names.rashi(p.sunRashi, hi))
                KeyValue(
                    t(hi, "Moon sign", "चंद्र राशि"),
                    Names.rashi(p.moonRashi, hi) + "  ·  " + t(hi, "until", "तक") + " " + fmt(p.moonRashiEndJd, zone, d),
                )
            }
        }

        // ---- Day insight
        SectionTitle(t(hi, "About this day", "इस दिन के बारे में"))
        Card {
            Column {
                DayLore.rows(p, d, hi) { jd -> Astro.zdt(jd, zone).format(TF) }.forEach { KeyValue(it.label, it.value) }
                if (hi == Lang.EN) {
                    Spacer(Modifier.height(6.dp))
                    DayLore.guidance(p).forEach {
                        Text("• $it", fontSize = 12.5.sp, color = VC.InkSoft, lineHeight = 17.sp, modifier = Modifier.padding(vertical = 3.dp))
                    }
                }
            }
        }

        // ---- Muhurta
        SectionTitle(t(hi, "Auspicious & Inauspicious Times", "शुभ और अशुभ समय"))
        Card {
            Column {
                MuhurtaRow(t(hi, "Brahma Muhurta", "ब्रह्म मुहूर्त"), range(p.brahmaMuhurta, zone), VC.Good, t(hi, "Ideal for meditation & study", "साधना और अध्ययन हेतु उत्तम"))
                MuhurtaRow(t(hi, "Abhijit Muhurta", "अभिजित मुहूर्त"), range(p.abhijit, zone), VC.Good, t(hi, "Most auspicious window of the day", "दिन का सबसे शुभ समय"))
                MuhurtaRow(t(hi, "Rahu Kalam", "राहु काल"), range(p.rahuKalam, zone), VC.Bad, t(hi, "Avoid starting new ventures", "नए कार्य आरंभ करने से बचें"))
                MuhurtaRow(t(hi, "Yamaganda", "यमगण्ड"), range(p.yamaganda, zone), VC.Warn, t(hi, "Considered inauspicious", "अशुभ माना जाता है"))
                MuhurtaRow(t(hi, "Gulika Kalam", "गुलिक काल"), range(p.gulika, zone), VC.Warn, t(hi, "Considered inauspicious", "अशुभ माना जाता है"))
            }
        }

        // ---- Month festivals
        SectionTitle(t(hi, "Festivals", "पर्व") + " · $monthLabel")
        if (monthEvents.isEmpty()) {
            Text(t(hi, "No festivals this month.", "इस माह कोई पर्व नहीं।"), color = VC.InkSoft, fontSize = 13.sp)
        } else {
            Card {
                Column {
                    monthEvents.forEachIndexed { i, (date, e) ->
                        val c = Color(e.cat.argb)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onPickDate(date) }
                                .padding(vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(
                                Modifier.width(44.dp).clip(RoundedCornerShape(10.dp)).background(c.copy(alpha = 0.14f)).padding(vertical = 4.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text("${date.dayOfMonth}", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(c.red * 0.7f, c.green * 0.7f, c.blue * 0.7f))
                                Text(
                                    date.dayOfWeek.getDisplayName(java.time.format.TextStyle.SHORT, if (hi == Lang.EN) Locale.US else hi.locale),
                                    fontSize = 9.sp, color = VC.InkSoft,
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(e.name(hi), fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = VC.Ink)
                                Text(e.cat.label(hi), fontSize = 11.sp, color = c)
                            }
                        }
                        if (i < monthEvents.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(VC.Line))
                    }
                }
            }
        }

        // ---- Footer
        Spacer(Modifier.height(16.dp))
        Text(
            footerText(hi, loc.name),
            fontSize = 11.sp, color = VC.InkSoft, lineHeight = 15.sp,
        )
        Spacer(Modifier.height(14.dp))
        val uri = androidx.compose.ui.platform.LocalUriHandler.current
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Text("SSSSoft Technologies", fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = VC.Maroon)
            Text(
                "https://ssssoftapps.com/",
                fontSize = 12.sp,
                color = VC.Maroon,
                textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline,
                modifier = Modifier.clickable { runCatching { uri.openUri("https://ssssoftapps.com/") } }.padding(vertical = 4.dp),
            )
        }
        Spacer(Modifier.height(10.dp))
        Spacer(Modifier.windowInsetsBottomHeight(WindowInsets.navigationBars))
    }
}

private var untilWord = "until"

private fun segLines(segs: List<Seg>, zone: ZoneId, base: LocalDate, name: (Int) -> String): List<Pair<String, String>> =
    segs.map { name(it.idx) to (untilWord + " " + fmt(it.endJd, zone, base)) }

/** Pada (quarter 1-4) of the nakshatra at sunrise. */
private fun padaAt(seg: Seg, p: app.vedic.panchang.core.DayPanchang): String {
    val moon = Astro.moonSid(p.sunriseJd)
    val within = moon - seg.idx * (360.0 / 27.0)
    return (((within / (360.0 / 108.0)).toInt()).coerceIn(0, 3) + 1).toString()
}

private fun footerText(lang: Lang, city: String): String = when (lang) {
    Lang.EN -> "Times are for $city and computed astronomically (Lahiri ayanamsa, sunrise-based Udaya tithi). Festival dates can differ by a day between regional traditions; Islamic dates depend on moon sighting."
    Lang.HI -> "समय $city के लिए हैं और खगोलीय गणना (लाहिड़ी अयनांश, उदय तिथि) पर आधारित हैं। क्षेत्रीय परंपराओं में पर्व की तिथि एक दिन भिन्न हो सकती है; इस्लामी तिथियाँ चाँद दिखने पर निर्भर हैं।"
    else -> t(lang, "FOOTER", "").replace("{city}", city)
}
