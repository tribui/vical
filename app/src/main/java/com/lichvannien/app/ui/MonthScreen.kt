package com.lichvannien.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.PlatformTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.app.data.CalendarType
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.EventRepository
import com.lichvannien.app.data.RecurrenceType
import com.lichvannien.app.lunar.DayAlmanac
import com.lichvannien.app.lunar.VietnameseLunar
import com.lichvannien.app.ui.strings.AppStrings
import com.lichvannien.app.ui.theme.DisplaySerif
import com.lichvannien.app.ui.theme.LocalHeritageAccents
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun MonthScreen(
    displayedMonth: YearMonth,
    selectedDate: LocalDate,
    events: List<EventEntity>,
    startWeekOnMonday: Boolean,
    strings: AppStrings,
    onSelectDate: (LocalDate) -> Unit,
    onStepMonth: (Long) -> Unit,
    onGoToday: () -> Unit,
    onOpenDayView: () -> Unit,
    onEditEvent: (EventEntity) -> Unit,
    onAddEvent: () -> Unit,
    onToggleLanguage: () -> Unit,
    onToggleWeekStart: () -> Unit,
) {
    val accents = LocalHeritageAccents.current
    val today = remember { LocalDate.now() }

    val firstOfMonth = displayedMonth.atDay(1)
    val lastOfMonth = displayedMonth.atEndOfMonth()
    val firstLunar = remember(firstOfMonth) { VietnameseLunar.convertSolarToLunar(firstOfMonth) }
    val lastLunar = remember(lastOfMonth) { VietnameseLunar.convertSolarToLunar(lastOfMonth) }

    val lunarSpanText = remember(firstLunar, lastLunar, strings.isVi) {
        val fYcc = VietnameseLunar.getYearCanChi(firstLunar.year).text
        val lYcc = VietnameseLunar.getYearCanChi(lastLunar.year).text
        val fLeap = if (firstLunar.isLeap) "N" else ""
        val lLeap = if (lastLunar.isLeap) "N" else ""
        if (firstLunar.month == lastLunar.month && firstLunar.isLeap == lastLunar.isLeap && firstLunar.year == lastLunar.year) {
            if (strings.isVi) "Tháng ${VietnameseLunar.LUNAR_MONTH_NAMES_VI[firstLunar.month]}${if (firstLunar.isLeap) " nhuận" else ""} · Năm $fYcc"
            else "Lunar Month ${firstLunar.month}${if (firstLunar.isLeap) " (leap)" else ""} · $fYcc"
        } else {
            val yrs = if (fYcc == lYcc) fYcc else "$fYcc – $lYcc"
            if (strings.isVi) "Tháng ${firstLunar.month}$fLeap – ${lastLunar.month}$lLeap âm lịch · $yrs"
            else "Lunar ${firstLunar.month}$fLeap – ${lastLunar.month}$lLeap · $yrs"
        }
    }

    val weekdayOrder = remember(startWeekOnMonday) {
        if (startWeekOnMonday) {
            listOf(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY, DayOfWeek.SUNDAY
            )
        } else {
            listOf(
                DayOfWeek.SUNDAY, DayOfWeek.MONDAY, DayOfWeek.TUESDAY,
                DayOfWeek.WEDNESDAY, DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
            )
        }
    }

    val gridDays = remember(displayedMonth, startWeekOnMonday) {
        val firstDow = firstOfMonth.dayOfWeek
        val leadIdx = weekdayOrder.indexOf(firstDow)
        val totalDays = displayedMonth.lengthOfMonth()
        val totalCells = ((leadIdx + totalDays + 6) / 7) * 7
        (0 until totalCells).map { i ->
            firstOfMonth.plusDays((i - leadIdx).toLong())
        }
    }

    val selectedAlmanac = remember(selectedDate) { VietnameseLunar.getDayAlmanac(selectedDate) }
    val selectedEvents = remember(events, selectedAlmanac) {
        EventRepository.eventsForDate(events, selectedAlmanac)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Header Bar
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.solarMonthTitle(displayedMonth.monthValue, displayedMonth.year),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        Text(
                            text = lunarSpanText,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    LanguageToggleChip(isVi = strings.isVi, onClick = onToggleLanguage)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { onStepMonth(-1) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous month")
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(999.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant)
                                .border(1.dp, accents.border, RoundedCornerShape(999.dp))
                                .clickable(onClick = onGoToday)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                        ) {
                            Text(strings.today, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                        IconButton(onClick = { onStepMonth(1) }, modifier = Modifier.size(34.dp)) {
                            Icon(Icons.Rounded.ChevronRight, contentDescription = "Next month")
                        }
                    }

                    Text(
                        text = if (startWeekOnMonday) strings.weekStartMon else strings.weekStartSun,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleWeekStart)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    )
                }
            }
        }

        // Heritage Hairline Month Grid Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, accents.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Weekday Header Strip
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .padding(vertical = 8.dp),
                    ) {
                        weekdayOrder.forEach { dow ->
                            val isWeekend = dow == DayOfWeek.SATURDAY || dow == DayOfWeek.SUNDAY
                            Text(
                                text = strings.weekdayShort(dow),
                                modifier = Modifier.weight(1f),
                                textAlign = TextAlign.Center,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isWeekend) accents.vermilion else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    HorizontalDivider(color = accents.border, thickness = 1.dp)

                    // Weeks
                    val rows = gridDays.chunked(7)
                    rows.forEachIndexed { rIdx, week ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            week.forEachIndexed { cIdx, date ->
                                val inMonth = date.monthValue == displayedMonth.monthValue && date.year == displayedMonth.year
                                val almanac = remember(date) { VietnameseLunar.getDayAlmanac(date) }
                                val dayEvents = remember(events, almanac) { EventRepository.eventsForDate(events, almanac) }
                                MonthDayCell(
                                    almanac = almanac,
                                    events = dayEvents,
                                    inMonth = inMonth,
                                    isToday = date == today,
                                    isSelected = date == selectedDate,
                                    isLastCol = cIdx == 6,
                                    isLastRow = rIdx == rows.lastIndex,
                                    onClick = { onSelectDate(date) },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }
            }
        }

        // Selected Day Summary Sheet Card
        item {
            SelectedDaySummaryCard(
                almanac = selectedAlmanac,
                events = selectedEvents,
                strings = strings,
                onOpenDayView = onOpenDayView,
                onAddEvent = onAddEvent,
                onEditEvent = onEditEvent,
            )
        }
    }
}

@Composable
private fun MonthDayCell(
    almanac: DayAlmanac,
    events: List<EventEntity>,
    inMonth: Boolean,
    isToday: Boolean,
    isSelected: Boolean,
    isLastCol: Boolean,
    isLastRow: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accents = LocalHeritageAccents.current
    val isWeekend = almanac.solar.dayOfWeek == DayOfWeek.SATURDAY || almanac.solar.dayOfWeek == DayOfWeek.SUNDAY
    val showFullLunar = almanac.isMung1 || almanac.solar.dayOfMonth == 1
    val lunarLabel = if (showFullLunar) {
        "${almanac.lunar.day}/${almanac.lunar.month}${if (almanac.lunar.isLeap) "N" else ""}"
    } else {
        "${almanac.lunar.day}"
    }
    val lunarHighlight = almanac.isMung1 || almanac.isRam

    Box(
        modifier = modifier
            .height(64.dp)
            .alpha(if (inMonth) 1f else 0.36f)
            .background(if (isSelected) accents.vermilionSoft else Color.Transparent)
            .then(
                if (isSelected) Modifier.border(1.5.dp, accents.vermilion)
                else Modifier
            )
            .clickable(onClick = onClick),
    ) {
        // Hairline grid dividers
        if (!isLastCol) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(0.5.dp)
                    .fillMaxSize()
                    .background(accents.border)
            )
        }
        if (!isLastRow) {
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .height(0.5.dp)
                    .fillMaxWidth()
                    .background(accents.border)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 4.dp, vertical = 5.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val baseNumberStyle = TextStyle(
                    fontSize = 12.sp,
                    lineHeight = 12.sp,
                    textAlign = TextAlign.Center,
                    fontFeatureSettings = "tnum",
                    platformStyle = PlatformTextStyle(includeFontPadding = false),
                    lineHeightStyle = LineHeightStyle(
                        alignment = LineHeightStyle.Alignment.Center,
                        trim = LineHeightStyle.Trim.Both,
                    ),
                )
                if (isToday) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .background(accents.vermilion),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            text = "${almanac.solar.dayOfMonth}",
                            style = baseNumberStyle.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                            ),
                            maxLines = 1,
                            softWrap = false,
                        )
                    }
                } else {
                    Text(
                        text = "${almanac.solar.dayOfMonth}",
                        style = baseNumberStyle.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = if (isWeekend && inMonth) accents.vermilion else MaterialTheme.colorScheme.onSurface,
                        ),
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(start = 2.dp),
                    )
                }

                if (almanac.star.isAuspicious && inMonth) {
                    Box(
                        modifier = Modifier
                            .size(5.dp)
                            .clip(CircleShape)
                            .background(accents.jade)
                    )
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = lunarLabel,
                    fontSize = 10.sp,
                    fontWeight = if (lunarHighlight) FontWeight.Bold else FontWeight.Normal,
                    color = if (lunarHighlight) accents.vermilion else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                )

                // Indicators: Holiday / Solar term / Event dots
                Row(
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    if (almanac.holidays.isNotEmpty()) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(accents.vermilion)
                        )
                    } else if (almanac.solarTermStart != null) {
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(accents.jade)
                        )
                    }
                    events.take(3).forEach { ev ->
                        val (fg, _) = categoryAccentColor(ev.category)
                        Box(
                            modifier = Modifier
                                .size(5.dp)
                                .clip(CircleShape)
                                .background(fg)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SelectedDaySummaryCard(
    almanac: DayAlmanac,
    events: List<EventEntity>,
    strings: AppStrings,
    onOpenDayView: () -> Unit,
    onAddEvent: () -> Unit,
    onEditEvent: (EventEntity) -> Unit,
) {
    val accents = LocalHeritageAccents.current
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = androidx.compose.foundation.BorderStroke(1.dp, accents.border),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Mini Lịch Bloc banner
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Brush.linearGradient(listOf(accents.heroStart, accents.heroEnd)))
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.weekdayFull(almanac.solar.dayOfWeek).uppercase(),
                        fontSize = 11.sp,
                        letterSpacing = 1.sp,
                        fontWeight = FontWeight.Bold,
                        color = accents.heroText.copy(alpha = 0.88f),
                    )
                    Text(
                        text = strings.formatLunarFull(almanac.lunar),
                        fontSize = 12.sp,
                        color = accents.heroText,
                        fontWeight = FontWeight.Medium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${almanac.solar.dayOfMonth}",
                    fontFamily = DisplaySerif,
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = accents.heroText,
                )
            }

            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${almanac.zodiacIcon} ${almanac.yearCanChi.text} · ${strings.dayCC} ${almanac.dayCanChi.text}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SmallPillBadge(
                        text = if (almanac.star.isAuspicious) {
                            if (strings.isVi) "✦ ${almanac.star.vi}" else "✦ Auspicious"
                        } else {
                            if (strings.isVi) almanac.star.vi else almanac.star.en
                        },
                        textColor = if (almanac.star.isAuspicious) accents.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                        bgColor = if (almanac.star.isAuspicious) accents.jadeSoft else MaterialTheme.colorScheme.surfaceVariant,
                    )
                }

                almanac.holidays.forEach { holiday ->
                    SmallPillBadge(
                        text = (if (holiday.isLunar) "🏮 " else "📅 ") + (if (strings.isVi) holiday.vi else holiday.en),
                        textColor = accents.vermilion,
                        bgColor = accents.vermilionSoft,
                    )
                }

                almanac.solarTermStart?.let { term ->
                    SmallPillBadge(
                        text = "🌿 ${strings.solarTerm}: ${if (strings.isVi) term.vi else "${term.en} (${term.vi})"}",
                        textColor = accents.jade,
                        bgColor = accents.jadeSoft,
                    )
                }

                if (events.isEmpty()) {
                    Text(
                        text = strings.noEvents,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(vertical = 4.dp),
                    )
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        events.forEach { ev ->
                            val (fg, bg) = categoryAccentColor(ev.category)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(bg)
                                    .clickable { onEditEvent(ev) }
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(3.dp)
                                        .height(28.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(fg)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = ev.title,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                    val badge = if (ev.calendarType == CalendarType.LUNAR) {
                                        val leap = if (ev.lunarLeap) "N" else ""
                                        when (ev.recurrence) {
                                            RecurrenceType.MONTHLY_LUNAR -> "☾ ÂL ${ev.lunarDay}/tháng"
                                            RecurrenceType.YEARLY_LUNAR -> "☾ ÂL ${ev.lunarDay}/${ev.lunarMonth}$leap/năm"
                                            else -> "☾ ÂL ${ev.lunarDay}/${ev.lunarMonth}$leap/${ev.lunarYear}"
                                        }
                                    } else "☀ ${strings.solarLabel}"
                                    Text(
                                        text = badge,
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                }
                                EventRowTimeLabel(
                                    ev.allDay, ev.startHour, ev.startMinute, ev.endHour, ev.endMinute,
                                    strings.allDay, fg
                                )
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .border(1.dp, accents.border, RoundedCornerShape(12.dp))
                            .clickable(onClick = onOpenDayView)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(strings.openDayView, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    }
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(accents.vermilionSoft)
                            .border(1.dp, accents.vermilion.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                            .clickable(onClick = onAddEvent)
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text("+ ${strings.addLunarEvent}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = accents.vermilion, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }
            }
        }
    }
}
