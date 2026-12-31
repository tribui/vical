package com.lichvannien.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.app.data.CalendarType
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.EventRepository
import com.lichvannien.app.lunar.VietnameseLunar
import com.lichvannien.app.ui.strings.AppStrings
import com.lichvannien.app.ui.theme.DisplaySerif
import com.lichvannien.app.ui.theme.LocalHeritageAccents
import java.time.LocalDate

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DayScreen(
    selectedDate: LocalDate,
    events: List<EventEntity>,
    strings: AppStrings,
    onStepDay: (Long) -> Unit,
    onGoToday: () -> Unit,
    onBackToMonth: () -> Unit,
    onAddLunarEvent: () -> Unit,
    onEditEvent: (EventEntity) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val accents = LocalHeritageAccents.current
    val today = remember { LocalDate.now() }
    val almanac = remember(selectedDate) { VietnameseLunar.getDayAlmanac(selectedDate) }
    val dayEvents = remember(events, almanac) { EventRepository.eventsForDate(events, almanac) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 92.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        // Top Controls
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { onStepDay(-1) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.ChevronLeft, contentDescription = "Previous day")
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
                    IconButton(onClick = { onStepDay(1) }, modifier = Modifier.size(34.dp)) {
                        Icon(Icons.Rounded.ChevronRight, contentDescription = "Next day")
                    }
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(
                        text = "‹ ${strings.tabMonth}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = accents.vermilion,
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onBackToMonth)
                            .padding(horizontal = 6.dp, vertical = 4.dp),
                    )
                    LanguageToggleChip(isVi = strings.isVi, onClick = onToggleLanguage)
                }
            }
        }

        // Modernized Vietnamese Lịch Bloc Hero Card
        item {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Vermilion Tear-off Top Block
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(accents.heroStart, accents.heroEnd)))
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                        ) {
                            Text(
                                text = strings.solarMonthShort(almanac.solar.monthValue).uppercase(),
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = accents.heroText.copy(alpha = 0.9f),
                            )
                            Text(
                                text = "${almanac.solar.year}",
                                fontSize = 12.sp,
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                                color = accents.heroText.copy(alpha = 0.9f),
                            )
                        }
                        Text(
                            text = "${almanac.solar.dayOfMonth}",
                            style = MaterialTheme.typography.displayLarge,
                            color = accents.heroText,
                            modifier = Modifier.padding(vertical = 8.dp),
                        )
                        Text(
                            text = strings.weekdayFull(almanac.solar.dayOfWeek),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accents.heroText,
                        )
                        if (almanac.solar == today) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(999.dp))
                                    .background(accents.heroText.copy(alpha = 0.2f))
                                    .padding(horizontal = 10.dp, vertical = 2.dp),
                            ) {
                                Text(strings.today, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accents.heroText)
                            }
                        }
                    }

                    // Lower Almanac Details
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column {
                                Text(
                                    text = strings.lunarLabel.uppercase(),
                                    fontSize = 11.sp,
                                    letterSpacing = 1.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Row(
                                    verticalAlignment = Alignment.Bottom,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    Text(
                                        text = "${almanac.lunar.day}",
                                        fontFamily = DisplaySerif,
                                        fontSize = 36.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = accents.vermilion,
                                    )
                                    val mText = if (strings.isVi) {
                                        "Tháng ${VietnameseLunar.LUNAR_MONTH_NAMES_VI[almanac.lunar.month]}" +
                                            if (almanac.lunar.isLeap) " (nhuận)" else ""
                                    } else {
                                        "Month ${almanac.lunar.month}" +
                                            if (almanac.lunar.isLeap) " (leap)" else ""
                                    }
                                    Text(
                                        text = mText,
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(bottom = 6.dp),
                                    )
                                }
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(almanac.zodiacIcon, fontSize = 26.sp)
                                Text(almanac.yearCanChi.text, style = MaterialTheme.typography.titleSmall)
                                Text(
                                    text = if (strings.isVi) "${strings.solarTerm}: ${almanac.solarTermCurrent.vi}" else almanac.solarTermCurrent.en,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                        }

                        // Can Chi Trio
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            CanChiBox(strings.yearCC, almanac.yearCanChi.text, Modifier.weight(1f))
                            CanChiBox(strings.monthCC, almanac.monthCanChi.text, Modifier.weight(1f))
                            CanChiBox(strings.dayCC, almanac.dayCanChi.text, Modifier.weight(1f))
                        }

                        // Status Pills
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            SmallPillBadge(
                                text = (if (almanac.star.isAuspicious) "✦ ${strings.auspiciousDay}" else "○ ${strings.inauspiciousDay}") +
                                    " · ${if (strings.isVi) almanac.star.vi else almanac.star.en}",
                                textColor = if (almanac.star.isAuspicious) accents.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                                bgColor = if (almanac.star.isAuspicious) accents.jadeSoft else MaterialTheme.colorScheme.surfaceVariant,
                            )
                            almanac.solarTermStart?.let { term ->
                                SmallPillBadge(
                                    text = "🌿 ${if (strings.isVi) term.vi else term.en}",
                                    textColor = accents.gold,
                                    bgColor = accents.goldSoft,
                                )
                            }
                            almanac.holidays.forEach { h ->
                                SmallPillBadge(
                                    text = (if (h.isLunar) "🏮 " else "📅 ") + (if (strings.isVi) h.vi else h.en),
                                    textColor = accents.vermilion,
                                    bgColor = accents.vermilionSoft,
                                )
                            }
                        }
                    }
                }
            }
        }

        // Giờ Hoàng Đạo Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
            ) {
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
                            text = strings.auspiciousHours,
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = if (strings.isVi) "● Tốt (6 giờ)" else "● Auspicious (6)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = accents.jade,
                        )
                    }

                    val hourRows = almanac.auspiciousHours.chunked(4)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        hourRows.forEach { row ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                row.forEach { h ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(
                                                if (h.isAuspicious) accents.jadeSoft
                                                else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                                            )
                                            .padding(vertical = 6.dp, horizontal = 2.dp),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = h.branch,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (h.isAuspicious) accents.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                                            )
                                            Text(
                                                text = h.timeRange,
                                                fontSize = 10.sp,
                                                color = if (h.isAuspicious) accents.jade.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Daily Events Section
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
            ) {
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
                            text = "${strings.schedule} (${dayEvents.size})",
                            style = MaterialTheme.typography.titleMedium,
                        )
                        Text(
                            text = "+ ${strings.addEvent}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accents.vermilion,
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .clickable(onClick = onAddLunarEvent)
                                .padding(horizontal = 6.dp, vertical = 4.dp),
                        )
                    }
                    HorizontalDivider(color = accents.border, thickness = 0.5.dp)

                    if (dayEvents.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            Text("☾", fontSize = 26.sp, color = accents.vermilion)
                            Text(strings.noEvents, style = MaterialTheme.typography.titleSmall)
                            Text(
                                text = strings.noEventsHint,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Button(
                                onClick = onAddLunarEvent,
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                                shape = RoundedCornerShape(12.dp),
                            ) {
                                Text(strings.addLunarEvent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        dayEvents.forEach { ev ->
                            val (fg, bg) = categoryAccentColor(ev.category)
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .clickable { onEditEvent(ev) }
                                    .padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        EventRowTimeLabel(
                                            ev.allDay, ev.startHour, ev.startMinute, ev.endHour, ev.endMinute,
                                            strings.allDay, fg
                                        )
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = ev.title,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                        )
                                    }
                                    Icon(
                                        Icons.Rounded.Edit,
                                        contentDescription = strings.editEvent,
                                        tint = fg,
                                        modifier = Modifier.size(16.dp),
                                    )
                                }

                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    val recLabel = strings.recurrenceLabel(ev.recurrence)
                                    Text(
                                        text = (if (ev.calendarType == CalendarType.LUNAR) "☾ ${strings.lunarLabel}" else "☀ ${strings.solarLabel}") +
                                            " · $recLabel",
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    )
                                    if (ev.reminderEnabled) {
                                        Icon(
                                            Icons.Rounded.NotificationsActive,
                                            contentDescription = strings.reminder,
                                            tint = fg,
                                            modifier = Modifier.size(12.dp),
                                        )
                                    }
                                }
                                if (ev.location.isNotBlank()) {
                                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Icon(Icons.Rounded.LocationOn, contentDescription = null, modifier = Modifier.size(13.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
                                        Text(ev.location, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                                if (ev.notes.isNotBlank()) {
                                    Text(ev.notes, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CanChiBox(label: String, value: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}
