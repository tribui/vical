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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.lichvannien.app.data.CalendarType
import com.lichvannien.app.data.EventCategory
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.RecurrenceType
import com.lichvannien.app.lunar.VietnameseLunar
import com.lichvannien.app.ui.strings.AppStrings
import com.lichvannien.app.ui.theme.LocalHeritageAccents
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateEventSheet(
    initialDate: LocalDate,
    editingEvent: EventEntity?,
    defaultLunar: Boolean,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (EventEntity, LocalDate?) -> Unit,
    onDelete: (EventEntity) -> Unit,
) {
    val accents = LocalHeritageAccents.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val initLunar = remember(initialDate) { VietnameseLunar.convertSolarToLunar(initialDate) }

    var title by remember { mutableStateOf(editingEvent?.title ?: "") }
    var calendarType by remember {
        mutableStateOf(
            editingEvent?.calendarType ?: if (defaultLunar) CalendarType.LUNAR else CalendarType.SOLAR
        )
    }

    var lunarDay by remember { mutableIntStateOf(editingEvent?.lunarDay ?: initLunar.day) }
    var lunarMonth by remember { mutableIntStateOf(editingEvent?.lunarMonth ?: initLunar.month) }
    var lunarYear by remember { mutableIntStateOf(editingEvent?.lunarYear ?: initLunar.year) }
    var lunarLeap by remember { mutableStateOf(editingEvent?.lunarLeap ?: initLunar.isLeap) }

    val initSolar = remember(editingEvent, initialDate) {
        editingEvent?.solarDateIso?.takeIf { it.isNotBlank() }?.let {
            runCatching { LocalDate.parse(it) }.getOrNull()
        } ?: initialDate
    }
    var solarDay by remember { mutableIntStateOf(initSolar.dayOfMonth) }
    var solarMonth by remember { mutableIntStateOf(initSolar.monthValue) }
    var solarYear by remember { mutableIntStateOf(initSolar.year) }

    var recurrence by remember { mutableStateOf(editingEvent?.recurrence ?: RecurrenceType.NONE) }
    var includeLeapMonth by remember { mutableStateOf(editingEvent?.includeLeapMonth ?: false) }
    var allDay by remember { mutableStateOf(editingEvent?.allDay ?: false) }
    var startHour by remember { mutableIntStateOf(editingEvent?.startHour ?: 9) }
    var startMinute by remember { mutableIntStateOf(editingEvent?.startMinute ?: 0) }
    var endHour by remember { mutableIntStateOf(editingEvent?.endHour ?: 10) }
    var endMinute by remember { mutableIntStateOf(editingEvent?.endMinute ?: 0) }
    var category by remember { mutableStateOf(editingEvent?.category ?: EventCategory.FAMILY) }
    var location by remember { mutableStateOf(editingEvent?.location ?: "") }
    var notes by remember { mutableStateOf(editingEvent?.notes ?: "") }
    var reminderEnabled by remember { mutableStateOf(editingEvent?.reminderEnabled ?: true) }
    var reminderDaysBefore by remember { mutableIntStateOf(editingEvent?.reminderDaysBefore ?: 0) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val leapMonthOfYear = remember(lunarYear) { VietnameseLunar.getLeapMonthOfYear(lunarYear) }
    val effectiveLeap = lunarLeap && leapMonthOfYear == lunarMonth
    val lunarPreviewConv = remember(lunarDay, lunarMonth, lunarYear, effectiveLeap) {
        VietnameseLunar.convertLunarToSolar(lunarDay, lunarMonth, lunarYear, effectiveLeap)
    }
    val solarPreviewDate = remember(solarYear, solarMonth, solarDay) {
        val maxD = LocalDate.of(solarYear, solarMonth, 1).lengthOfMonth()
        LocalDate.of(solarYear, solarMonth, solarDay.coerceAtMost(maxD))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 18.dp, end = 18.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            // Sheet Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = if (editingEvent == null) strings.addEvent else strings.editEvent,
                    style = MaterialTheme.typography.headlineSmall,
                )
                Button(
                    onClick = {
                        val trimmed = title.trim()
                        if (trimmed.isEmpty()) {
                            errorMsg = if (strings.isVi) "Vui lòng nhập tên sự kiện" else "Please enter an event title"
                            return@Button
                        }
                        if (calendarType == CalendarType.LUNAR && lunarPreviewConv.date == null) {
                            errorMsg = strings.invalidLunarDay(lunarPreviewConv.maxDaysInMonth)
                            return@Button
                        }
                        val entity = EventEntity(
                            id = editingEvent?.id ?: 0L,
                            title = trimmed,
                            calendarType = calendarType,
                            lunarDay = lunarDay,
                            lunarMonth = lunarMonth,
                            lunarYear = lunarYear,
                            lunarLeap = effectiveLeap,
                            solarDateIso = solarPreviewDate.toString(),
                            recurrence = recurrence,
                            includeLeapMonth = includeLeapMonth,
                            allDay = allDay,
                            startHour = startHour,
                            startMinute = startMinute,
                            endHour = endHour,
                            endMinute = endMinute,
                            category = category,
                            location = location.trim(),
                            notes = notes.trim(),
                            reminderEnabled = reminderEnabled,
                            reminderDaysBefore = reminderDaysBefore,
                        )
                        val target = if (calendarType == CalendarType.LUNAR) lunarPreviewConv.date else solarPreviewDate
                        onSave(entity, target)
                    },
                    shape = RoundedCornerShape(999.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                ) {
                    Text(strings.save, fontWeight = FontWeight.Bold)
                }
            }

            errorMsg?.let { msg ->
                SmallPillBadge(text = msg, textColor = accents.vermilion, bgColor = accents.vermilionSoft)
            }

            // Title input
            OutlinedTextField(
                value = title,
                onValueChange = { title = it; errorMsg = null },
                label = { Text(strings.eventTitle) },
                placeholder = { Text(strings.titleHint) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Calendar System Segmented Toggle (Lunar Default!)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                val isLunar = calendarType == CalendarType.LUNAR
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isLunar) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable {
                            if (!isLunar) {
                                val lu = VietnameseLunar.convertSolarToLunar(solarPreviewDate)
                                lunarDay = lu.day; lunarMonth = lu.month; lunarYear = lu.year; lunarLeap = lu.isLeap
                                calendarType = CalendarType.LUNAR
                                recurrence = when (recurrence) {
                                    RecurrenceType.YEARLY_SOLAR -> RecurrenceType.YEARLY_LUNAR
                                    RecurrenceType.MONTHLY_SOLAR -> RecurrenceType.MONTHLY_LUNAR
                                    else -> RecurrenceType.NONE
                                }
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "☾ ${strings.lunarLabel}",
                        fontWeight = if (isLunar) FontWeight.Bold else FontWeight.Medium,
                        color = if (isLunar) accents.vermilion else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (!isLunar) MaterialTheme.colorScheme.surface else androidx.compose.ui.graphics.Color.Transparent)
                        .clickable {
                            if (isLunar) {
                                lunarPreviewConv.date?.let { d ->
                                    solarDay = d.dayOfMonth; solarMonth = d.monthValue; solarYear = d.year
                                }
                                calendarType = CalendarType.SOLAR
                                recurrence = when (recurrence) {
                                    RecurrenceType.YEARLY_LUNAR -> RecurrenceType.YEARLY_SOLAR
                                    RecurrenceType.MONTHLY_LUNAR -> RecurrenceType.MONTHLY_SOLAR
                                    else -> RecurrenceType.NONE
                                }
                            }
                        }
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        "☀ ${strings.solarLabel}",
                        fontWeight = if (!isLunar) FontWeight.Bold else FontWeight.Medium,
                        color = if (!isLunar) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 13.sp,
                    )
                }
            }

            // Date Picker Section + Live Conversion Preview
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                    .border(1.dp, accents.border, RoundedCornerShape(16.dp))
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (calendarType == CalendarType.LUNAR) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberDropdown(
                            label = strings.lunarDay,
                            value = lunarDay,
                            options = (1..30).toList(),
                            onSelect = { lunarDay = it; errorMsg = null },
                            modifier = Modifier.weight(0.9f),
                        )
                        NumberDropdown(
                            label = strings.lunarMonth,
                            value = lunarMonth,
                            options = (1..12).toList(),
                            labelMapper = { m ->
                                if (strings.isVi) "$m (${VietnameseLunar.LUNAR_MONTH_NAMES_VI[m]})"
                                else "M.$m"
                            },
                            onSelect = { lunarMonth = it; errorMsg = null },
                            modifier = Modifier.weight(1.2f),
                        )
                        NumberDropdown(
                            label = strings.lunarYear,
                            value = lunarYear,
                            options = (1950..2100).toList(),
                            onSelect = { lunarYear = it; errorMsg = null },
                            modifier = Modifier.weight(1f),
                        )
                    }

                    if (leapMonthOfYear == lunarMonth) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(strings.leapMonth, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = accents.vermilion)
                            Switch(
                                checked = lunarLeap,
                                onCheckedChange = { lunarLeap = it },
                                colors = SwitchDefaults.colors(checkedTrackColor = accents.vermilion),
                            )
                        }
                    }

                    val previewText = if (lunarPreviewConv.date != null) {
                        val dayLenNote = "${lunarPreviewConv.maxDaysInMonth} " + (if (strings.isVi) "ngày" else "days")
                        "→ ${strings.solarLabel}: ${strings.formatSolarFull(lunarPreviewConv.date)} ($dayLenNote)"
                    } else {
                        strings.invalidLunarDay(lunarPreviewConv.maxDaysInMonth)
                    }
                    SmallPillBadge(
                        text = previewText,
                        textColor = if (lunarPreviewConv.date != null) accents.jade else accents.vermilion,
                        bgColor = if (lunarPreviewConv.date != null) accents.jadeSoft else accents.vermilionSoft,
                    )
                } else {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberDropdown(
                            label = if (strings.isVi) "Ngày" else "Day",
                            value = solarDay,
                            options = (1..LocalDate.of(solarYear, solarMonth, 1).lengthOfMonth()).toList(),
                            onSelect = { solarDay = it },
                            modifier = Modifier.weight(1f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Tháng" else "Month",
                            value = solarMonth,
                            options = (1..12).toList(),
                            onSelect = { solarMonth = it },
                            modifier = Modifier.weight(1f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Năm" else "Year",
                            value = solarYear,
                            options = (1950..2100).toList(),
                            onSelect = { solarYear = it },
                            modifier = Modifier.weight(1.2f),
                        )
                    }
                    val convLunar = VietnameseLunar.convertSolarToLunar(solarPreviewDate)
                    SmallPillBadge(
                        text = "→ ${strings.lunarLabel}: ${strings.formatLunarFull(convLunar)}",
                        textColor = accents.vermilion,
                        bgColor = accents.vermilionSoft,
                    )
                }
            }

            // All-day & Time
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(strings.allDay, style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = allDay,
                    onCheckedChange = { allDay = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = accents.vermilion),
                )
            }
            if (!allDay) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NumberDropdown(
                        label = strings.start,
                        value = startHour,
                        options = (0..23).toList(),
                        labelMapper = { h -> String.format("%02d:%02d", h, startMinute) },
                        onSelect = { h -> startHour = h; endHour = ((h + 1) % 24) },
                        modifier = Modifier.weight(1f),
                    )
                    NumberDropdown(
                        label = if (strings.isVi) "Phút" else "Min",
                        value = startMinute,
                        options = listOf(0, 15, 30, 45),
                        labelMapper = { m -> String.format(":%02d", m) },
                        onSelect = { startMinute = it },
                        modifier = Modifier.weight(0.75f),
                    )
                    NumberDropdown(
                        label = strings.end,
                        value = endHour,
                        options = (0..23).toList(),
                        labelMapper = { h -> String.format("%02d:%02d", h, endMinute) },
                        onSelect = { endHour = it },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Recurrence selector
            val recOptions = if (calendarType == CalendarType.LUNAR) {
                listOf(RecurrenceType.NONE, RecurrenceType.YEARLY_LUNAR, RecurrenceType.MONTHLY_LUNAR)
            } else {
                listOf(RecurrenceType.NONE, RecurrenceType.YEARLY_SOLAR, RecurrenceType.MONTHLY_SOLAR)
            }
            Text(strings.repeat, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                recOptions.forEach { rec ->
                    FilterChip(
                        selected = recurrence == rec,
                        onClick = { recurrence = rec },
                        label = { Text(strings.recurrenceLabel(rec), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = accents.vermilionSoft,
                            selectedLabelColor = accents.vermilion,
                        ),
                    )
                }
            }

            if (calendarType == CalendarType.LUNAR && recurrence == RecurrenceType.YEARLY_LUNAR) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(strings.includeLeapRule, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                    Switch(
                        checked = includeLeapMonth,
                        onCheckedChange = { includeLeapMonth = it },
                        colors = SwitchDefaults.colors(checkedTrackColor = accents.vermilion),
                    )
                }
            }

            // Reminder Notification
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text("🔔 ${strings.reminder}", style = MaterialTheme.typography.titleSmall)
                Switch(
                    checked = reminderEnabled,
                    onCheckedChange = { reminderEnabled = it },
                    colors = SwitchDefaults.colors(checkedTrackColor = accents.jade),
                )
            }
            if (reminderEnabled) {
                var leadExpanded by remember { mutableStateOf(false) }
                Box {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(MaterialTheme.colorScheme.surfaceVariant)
                            .clickable { leadExpanded = true }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                    ) {
                        Text("${strings.reminderOptionLabel(reminderDaysBefore)} ▾", fontSize = 13.sp, fontWeight = FontWeight.Medium)
                    }
                    DropdownMenu(
                        expanded = leadExpanded,
                        onDismissRequest = { leadExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface),
                    ) {
                        listOf(0, 1, 3, 7).forEach { days ->
                            DropdownMenuItem(
                                text = { Text(strings.reminderOptionLabel(days)) },
                                onClick = { reminderDaysBefore = days; leadExpanded = false },
                            )
                        }
                    }
                }
            }

            // Category Chips
            Text(strings.category, style = MaterialTheme.typography.titleSmall)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                EventCategory.all.forEach { cat ->
                    val (fg, bg) = categoryAccentColor(cat)
                    FilterChip(
                        selected = category == cat,
                        onClick = { category = cat },
                        label = { Text(strings.categoryLabel(cat), fontSize = 12.sp) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = bg,
                            selectedLabelColor = fg,
                        ),
                    )
                }
            }

            // Location & Notes
            OutlinedTextField(
                value = location,
                onValueChange = { location = it },
                label = { Text(strings.location) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )
            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text(strings.notes) },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth(),
            )

            // Delete button when editing
            if (editingEvent != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = { onDelete(editingEvent) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    border = BorderStroke(1.dp, accents.vermilion),
                ) {
                    Text(strings.delete, color = accents.vermilion, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
