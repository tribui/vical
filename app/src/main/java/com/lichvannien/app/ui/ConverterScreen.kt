package com.lichvannien.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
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
import com.lichvannien.app.lunar.VietnameseLunar
import com.lichvannien.app.ui.strings.AppStrings
import com.lichvannien.app.ui.theme.LocalHeritageAccents
import java.time.LocalDate

@Composable
fun ConverterScreen(
    initialDate: LocalDate,
    strings: AppStrings,
    onJumpToDay: (LocalDate) -> Unit,
    onCreateEventOnDate: (LocalDate, Boolean) -> Unit,
    onToggleLanguage: () -> Unit,
) {
    val accents = LocalHeritageAccents.current
    val initialLunar = remember(initialDate) { VietnameseLunar.convertSolarToLunar(initialDate) }

    var solarDay by remember { mutableIntStateOf(initialDate.dayOfMonth) }
    var solarMonth by remember { mutableIntStateOf(initialDate.monthValue) }
    var solarYear by remember { mutableIntStateOf(initialDate.year) }

    var lunarDay by remember { mutableIntStateOf(initialLunar.day) }
    var lunarMonth by remember { mutableIntStateOf(initialLunar.month) }
    var lunarYear by remember { mutableIntStateOf(initialLunar.year) }
    var lunarLeap by remember { mutableStateOf(initialLunar.isLeap) }
    var invalidMsg by remember { mutableStateOf<String?>(null) }

    fun syncFromSolar(d: Int, m: Int, y: Int) {
        val safeM = m.coerceIn(1, 12)
        val safeY = y.coerceIn(1950, 2100)
        val maxD = LocalDate.of(safeY, safeM, 1).lengthOfMonth()
        val safeD = d.coerceIn(1, maxD)
        solarDay = safeD
        solarMonth = safeM
        solarYear = safeY
        val lunar = VietnameseLunar.convertSolarToLunar(LocalDate.of(safeY, safeM, safeD))
        lunarDay = lunar.day
        lunarMonth = lunar.month
        lunarYear = lunar.year
        lunarLeap = lunar.isLeap
        invalidMsg = null
    }

    fun syncFromLunar(d: Int, m: Int, y: Int, leap: Boolean) {
        lunarDay = d
        lunarMonth = m
        lunarYear = y
        val leapOfYear = VietnameseLunar.getLeapMonthOfYear(y)
        val safeLeap = leap && leapOfYear == m
        lunarLeap = safeLeap
        val conv = VietnameseLunar.convertLunarToSolar(d, m, y, safeLeap)
        if (conv.date == null) {
            invalidMsg = strings.invalidLunarDay(conv.maxDaysInMonth)
        } else {
            invalidMsg = null
            solarDay = conv.date.dayOfMonth
            solarMonth = conv.date.monthValue
            solarYear = conv.date.year
        }
    }

    val currentSolarDate = remember(solarYear, solarMonth, solarDay) {
        val maxD = LocalDate.of(solarYear, solarMonth, 1).lengthOfMonth()
        LocalDate.of(solarYear, solarMonth, solarDay.coerceAtMost(maxD))
    }
    val almanac = remember(currentSolarDate) { VietnameseLunar.getDayAlmanac(currentSolarDate) }
    val leapOfSelectedLunarYear = remember(lunarYear) { VietnameseLunar.getLeapMonthOfYear(lunarYear) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.converterTitle, style = MaterialTheme.typography.headlineSmall)
                    Text(
                        strings.converterSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                LanguageToggleChip(isVi = strings.isVi, onClick = onToggleLanguage)
            }
        }

        // Solar Input Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("☀ ${strings.solarLabel}", style = MaterialTheme.typography.titleSmall)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberDropdown(
                            label = if (strings.isVi) "Ngày" else "Day",
                            value = solarDay,
                            options = (1..LocalDate.of(solarYear, solarMonth, 1).lengthOfMonth()).toList(),
                            onSelect = { syncFromSolar(it, solarMonth, solarYear) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Tháng" else "Month",
                            value = solarMonth,
                            options = (1..12).toList(),
                            onSelect = { syncFromSolar(solarDay, it, solarYear) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Năm" else "Year",
                            value = solarYear,
                            options = (1950..2100).toList(),
                            onSelect = { syncFromSolar(solarDay, solarMonth, it) },
                            modifier = Modifier.weight(1.2f),
                        )
                    }
                }
            }
        }

        // Lunar Input Card
        item {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Text("☾ ${strings.lunarLabel}", style = MaterialTheme.typography.titleSmall, color = accents.vermilion)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        NumberDropdown(
                            label = if (strings.isVi) "Ngày" else "Day",
                            value = lunarDay,
                            options = (1..30).toList(),
                            onSelect = { syncFromLunar(it, lunarMonth, lunarYear, lunarLeap) },
                            modifier = Modifier.weight(1f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Tháng" else "Month",
                            value = lunarMonth,
                            options = (1..12).toList(),
                            labelMapper = { m ->
                                if (strings.isVi) "T.$m (${VietnameseLunar.LUNAR_MONTH_NAMES_VI[m]})"
                                else "$m"
                            },
                            onSelect = { syncFromLunar(lunarDay, it, lunarYear, lunarLeap) },
                            modifier = Modifier.weight(1.25f),
                        )
                        NumberDropdown(
                            label = if (strings.isVi) "Năm" else "Year",
                            value = lunarYear,
                            options = (1950..2100).toList(),
                            labelMapper = { yr -> "$yr" },
                            onSelect = { syncFromLunar(lunarDay, lunarMonth, it, lunarLeap) },
                            modifier = Modifier.weight(1.1f),
                        )
                    }

                    if (leapOfSelectedLunarYear == lunarMonth) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                "${strings.leapMonth} (${if (strings.isVi) "Năm $lunarYear có tháng $leapOfSelectedLunarYear nhuận" else "Leap month $leapOfSelectedLunarYear"})",
                                style = MaterialTheme.typography.bodySmall,
                                color = accents.vermilion,
                            )
                            Switch(
                                checked = lunarLeap,
                                onCheckedChange = { syncFromLunar(lunarDay, lunarMonth, lunarYear, it) },
                                colors = SwitchDefaults.colors(checkedTrackColor = accents.vermilion),
                            )
                        }
                    }

                    invalidMsg?.let { msg ->
                        SmallPillBadge(
                            text = msg,
                            textColor = accents.vermilion,
                            bgColor = accents.vermilionSoft,
                        )
                    }
                }
            }
        }

        // Result Summary Card
        item {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, accents.border),
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text(strings.formatSolarFull(almanac.solar), style = MaterialTheme.typography.titleMedium)
                    Text(
                        strings.formatLunarFull(almanac.lunar),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = accents.vermilion,
                    )
                    Text(
                        "${almanac.zodiacIcon} ${almanac.yearCanChi.text} · ${strings.monthCC} ${almanac.monthCanChi.text} · ${strings.dayCC} ${almanac.dayCanChi.text}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    SmallPillBadge(
                        text = if (almanac.star.isAuspicious) "✦ ${strings.auspiciousDay} · ${almanac.star.vi}" else "○ ${strings.inauspiciousDay} · ${almanac.star.vi}",
                        textColor = if (almanac.star.isAuspicious) accents.jade else MaterialTheme.colorScheme.onSurfaceVariant,
                        bgColor = if (almanac.star.isAuspicious) accents.jadeSoft else MaterialTheme.colorScheme.surfaceVariant,
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        OutlinedButton(
                            onClick = { onCreateEventOnDate(currentSolarDate, true) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accents.vermilion),
                        ) {
                            Text(strings.createHere, color = accents.vermilion, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Button(
                            onClick = { onJumpToDay(currentSolarDate) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        ) {
                            Text(strings.jumpToDay, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NumberDropdown(
    label: String,
    value: Int,
    options: List<Int>,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    labelMapper: (Int) -> String = { it.toString() },
) {
    var expanded by remember { mutableStateOf(false) }
    val accents = LocalHeritageAccents.current

    Box(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.surfaceVariant)
                .clickable { expanded = true }
                .padding(horizontal = 10.dp, vertical = 8.dp),
        ) {
            Text(label, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                text = "${labelMapper(value)} ▾",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
            )
        }
        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(MaterialTheme.colorScheme.surface),
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = labelMapper(opt),
                            fontWeight = if (opt == value) FontWeight.Bold else FontWeight.Normal,
                            color = if (opt == value) accents.vermilion else MaterialTheme.colorScheme.onSurface,
                        )
                    },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    },
                )
            }
        }
    }
}
