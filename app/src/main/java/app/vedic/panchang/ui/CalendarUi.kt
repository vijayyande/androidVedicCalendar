package app.vedic.panchang.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.vedic.panchang.core.Cat
import app.vedic.panchang.core.Lang
import app.vedic.panchang.core.Names
import app.vedic.panchang.data.DayInfo
import app.vedic.panchang.data.MonthData
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

val CELL_HEIGHT = 68.dp

private val HI_MONTHS = listOf(
    "जनवरी", "फ़रवरी", "मार्च", "अप्रैल", "मई", "जून", "जुलाई", "अगस्त", "सितंबर", "अक्टूबर", "नवंबर", "दिसंबर",
)
private val HI_WEEK = listOf("रवि", "सोम", "मंगल", "बुध", "गुरु", "शुक्र", "शनि")

fun gregMonthName(ym: YearMonth, hi: Lang) = when (hi) {
    Lang.EN -> ym.month.getDisplayName(TextStyle.FULL, Locale.US)
    Lang.HI -> HI_MONTHS[ym.monthValue - 1]
    else -> ym.month.getDisplayName(TextStyle.FULL_STANDALONE, hi.locale)
}

@Composable
fun Header(
    ym: YearMonth,
    hinduSpan: String,
    hi: Lang,
    cityName: String,
    showToday: Boolean,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onToday: () -> Unit,
    onToggleLang: () -> Unit,
    onCity: () -> Unit,
) {
    Box(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 30.dp, bottomEnd = 30.dp))
            .background(Brush.linearGradient(listOf(VC.MaroonDeep, VC.Maroon, Color(0xFFD6452B), VC.Saffron))),
    ) {
        Canvas(Modifier.matchParentSize()) {
            val c = Offset(size.width * 0.86f, size.height * 0.2f)
            val r0 = size.height * 0.42f
            for (i in 0 until 24) {
                val a = Math.toRadians(i * 15.0)
                drawLine(
                    Color.White.copy(alpha = 0.07f),
                    Offset(c.x + (r0 * 1.15f * cos(a)).toFloat(), c.y + (r0 * 1.15f * sin(a)).toFloat()),
                    Offset(c.x + (r0 * 2.3f * cos(a)).toFloat(), c.y + (r0 * 2.3f * sin(a)).toFloat()),
                    strokeWidth = 3f,
                )
            }
            drawCircle(Color.White.copy(alpha = 0.10f), r0, c)
            drawCircle(Color.White.copy(alpha = 0.10f), r0 * 1.12f, c, style = Stroke(2f))
            drawCircle(Color(0xFFFFD27A).copy(alpha = 0.18f), r0 * 0.62f, c)
        }
        Column(Modifier.statusBarsPadding().padding(start = 14.dp, end = 14.dp, top = 4.dp, bottom = 12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(
                        t(hi, "SSS Vedic Calendar", "एसएसएस वैदिक कैलेंडर"),
                        color = Color.White,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        letterSpacing = 0.6.sp,
                    )
                }
                if (showToday) {
                    Pill(t(hi, "Today", "आज"), onToday)
                    Spacer(Modifier.width(6.dp))
                }
                Pill(hi.label, onToggleLang)
                Spacer(Modifier.width(6.dp))
                Pill("📍 $cityName", onCity)
            }
            Spacer(Modifier.height(2.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                ArrowButton("‹", onPrev)
                Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        "${gregMonthName(ym, hi)} ${ym.year}",
                        color = Color.White,
                        fontSize = 28.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                    )
                    Text(
                        hinduSpan,
                        color = Color(0xFFFFE2B0),
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                ArrowButton("›", onNext)
            }
        }
    }
}

@Composable
private fun Pill(text: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = Color.White.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
    ) {
        Text(
            text,
            color = Color.White,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp),
        )
    }
}

@Composable
private fun ArrowButton(glyph: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(38.dp)
            .clip(CircleShape)
            .background(Color.White.copy(alpha = 0.16f))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(glyph, color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 3.dp))
    }
}

@Composable
fun WeekdayRow(hi: Lang) {
    val en = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 8.dp)) {
        for (i in 0..6) {
            Text(
                when (hi) {
                    Lang.EN -> en[i]
                    Lang.HI -> HI_WEEK[i]
                    else -> java.time.DayOfWeek.of(if (i == 0) 7 else i).getDisplayName(TextStyle.SHORT, hi.locale)
                },
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (i == 0) VC.SundayRed else VC.Maroon,
            )
        }
    }
}

@Composable
fun MoonGlyph(full: Boolean, size: androidx.compose.ui.unit.Dp = 11.dp) {
    Canvas(Modifier.size(size)) {
        val r = this.size.minDimension / 2f
        if (full) {
            drawCircle(Color(0xFFFFF0B8), r)
            drawCircle(VC.GoldDeep, r, style = Stroke(1.6f))
        } else {
            drawCircle(VC.Ink, r)
            drawCircle(Color(0xFF8D7B6B), r, style = Stroke(1.2f))
        }
    }
}

@Composable
fun MonthGrid(
    ym: YearMonth,
    today: LocalDate,
    selected: LocalDate,
    data: MonthData?,
    hi: Lang,
    zoom: Float = 1f,
    onSelect: (LocalDate) -> Unit,
) {
    val first = ym.atDay(1)
    val offset = first.dayOfWeek.value % 7
    val rows = (offset + ym.lengthOfMonth() + 6) / 7
    val start = first.minusDays(offset.toLong())
    Column(Modifier.fillMaxWidth().padding(horizontal = 6.dp)) {
        for (r in 0 until rows) {
            Row(Modifier.fillMaxWidth()) {
                for (c in 0..6) {
                    val date = start.plusDays((r * 7 + c).toLong())
                    Box(Modifier.weight(1f)) {
                        DayCell(
                            date = date,
                            inMonth = YearMonth.from(date) == ym,
                            isToday = date == today,
                            isSelected = date == selected,
                            info = data?.byDate?.get(date),
                            hi = hi,
                            z = zoom,
                            onClick = { onSelect(date) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DayCell(
    date: LocalDate,
    inMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    info: DayInfo?,
    hi: Lang,
    z: Float,
    onClick: () -> Unit,
) {
    // Zoom grows the cell height fully, but text only gently so it never gets wider than its column.
    val fz = 1f + (z - 1f) * 0.45f
    val eventLines = (2 + ((z - 1f) * 5f).toInt()).coerceIn(2, 4)
    val events = info?.events.orEmpty()
    val top = events.firstOrNull()
    val accent = top?.let { Color(it.cat.argb) }
    val isSunday = date.dayOfWeek.value == 7
    val shape = RoundedCornerShape(11.dp)
    val bg = when {
        isSelected -> Color.White
        accent != null -> accent.copy(alpha = if (top?.minor == true) 0.07f else 0.13f)
        else -> Color.Transparent
    }
    Box(
        Modifier
            .fillMaxWidth()
            .height(CELL_HEIGHT * z)
            .padding(1.5.dp)
            .alpha(if (inMonth) 1f else 0.38f)
            .clip(shape)
            .background(bg)
            .then(if (isSelected) Modifier.border(2.dp, VC.Maroon, shape) else Modifier.border(0.6.dp, VC.Line, shape))
            .clickable(onClick = onClick),
    ) {
        Column(Modifier.fillMaxSize().padding(horizontal = 3.dp, vertical = 3.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Box(
                    Modifier
                        .size(20.dp * fz)
                        .clip(CircleShape)
                        .background(if (isToday) VC.Saffron else Color.Transparent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "${date.dayOfMonth}",
                        fontSize = 13.sp * fz,
                        lineHeight = 15.sp * fz,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isToday -> Color.White
                            isSunday -> VC.SundayRed
                            else -> VC.Ink
                        },
                    )
                }
                if (info != null && (info.p.tithi == 15 || info.p.tithi == 30)) {
                    MoonGlyph(full = info.p.tithi == 15, size = 11.dp * fz)
                    Spacer(Modifier.width(1.dp))
                }
            }
            if (info != null) {
                Text(
                    Names.tithi(info.p.tithi, hi),
                    fontSize = 8.5.sp * fz,
                    lineHeight = 10.sp * fz,
                    color = VC.InkSoft,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.padding(start = 2.dp),
                )
            }
            if (top != null && accent != null) {
                val extra = if (events.size > 1) " +${events.size - 1}" else ""
                Text(
                    top.shortName(hi) + extra,
                    fontSize = 8.sp * fz,
                    lineHeight = 9.sp * fz,
                    fontWeight = FontWeight.SemiBold,
                    color = accent.darken(),
                    maxLines = eventLines,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(start = 2.dp, top = 1.dp),
                )
            }
        }
        if (accent != null) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 2.dp)
                    .width(22.dp)
                    .height(3.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(accent),
            )
        }
    }
}

private fun Color.darken(): Color = Color(red * 0.78f, green * 0.78f, blue * 0.78f, alpha)

@Composable
fun Legend(hi: Lang) {
    Row(
        Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        for (c in Cat.entries) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Color(c.argb)))
                Spacer(Modifier.width(4.dp))
                Text(c.label(hi), fontSize = 10.5.sp, color = VC.InkSoft, maxLines = 1)
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            MoonGlyph(true, 10.dp)
            Spacer(Modifier.width(3.dp))
            Text(t(hi, "Purnima", "पूर्णिमा"), fontSize = 10.5.sp, color = VC.InkSoft)
            Spacer(Modifier.width(8.dp))
            MoonGlyph(false, 10.dp)
            Spacer(Modifier.width(3.dp))
            Text(t(hi, "Amavasya", "अमावस्या"), fontSize = 10.5.sp, color = VC.InkSoft)
        }
    }
}
