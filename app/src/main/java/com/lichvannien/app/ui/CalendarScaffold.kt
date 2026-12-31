package com.lichvannien.app.ui

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.SwapHoriz
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.lichvannien.app.ui.strings.AppStrings
import com.lichvannien.app.ui.theme.LocalHeritageAccents

@Composable
fun CalendarApp(
    viewModel: CalendarViewModel = viewModel(),
    initialTab: AppTab? = null,
) {
    val uiState by viewModel.uiState.collectAsState()
    val events by viewModel.events.collectAsState()
    val prefs by viewModel.prefs.collectAsState()
    val strings = AppStrings(isVi = prefs.language == "vi")
    val accents = LocalHeritageAccents.current

    // Request POST_NOTIFICATIONS cleanly on Android 13+
    val notifLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { }
    )
    LaunchedEffect(Unit) {
        if (initialTab != null) {
            viewModel.selectTab(initialTab)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = accents.navBar,
                tonalElevation = 0.dp,
                modifier = Modifier.border(width = 0.5.dp, color = accents.border),
            ) {
                NavigationBarItem(
                    selected = uiState.activeTab == AppTab.MONTH,
                    onClick = { viewModel.selectTab(AppTab.MONTH) },
                    icon = { Icon(Icons.Outlined.CalendarMonth, contentDescription = strings.tabMonth) },
                    label = { Text(strings.tabMonth, fontWeight = if (uiState.activeTab == AppTab.MONTH) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accents.vermilion,
                        selectedTextColor = accents.vermilion,
                        indicatorColor = accents.vermilionSoft,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = uiState.activeTab == AppTab.DAY,
                    onClick = { viewModel.selectTab(AppTab.DAY) },
                    icon = { Icon(Icons.Outlined.Today, contentDescription = strings.tabDay) },
                    label = { Text(strings.tabDay, fontWeight = if (uiState.activeTab == AppTab.DAY) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accents.vermilion,
                        selectedTextColor = accents.vermilion,
                        indicatorColor = accents.vermilionSoft,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                NavigationBarItem(
                    selected = uiState.activeTab == AppTab.CONVERTER,
                    onClick = { viewModel.selectTab(AppTab.CONVERTER) },
                    icon = { Icon(Icons.Outlined.SwapHoriz, contentDescription = strings.tabConvert) },
                    label = { Text(strings.tabConvert, fontWeight = if (uiState.activeTab == AppTab.CONVERTER) FontWeight.Bold else FontWeight.Medium) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = accents.vermilion,
                        selectedTextColor = accents.vermilion,
                        indicatorColor = accents.vermilionSoft,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        },
        floatingActionButton = {
            if (uiState.activeTab != AppTab.CONVERTER) {
                FloatingActionButton(
                    onClick = { viewModel.openCreateEvent(uiState.selectedDate, lunarDefault = true) },
                    shape = CircleShape,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp),
                ) {
                    Icon(Icons.Rounded.Add, contentDescription = strings.addLunarEvent, modifier = Modifier.size(26.dp))
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (uiState.activeTab) {
                AppTab.MONTH -> MonthScreen(
                    displayedMonth = uiState.displayedMonth,
                    selectedDate = uiState.selectedDate,
                    events = events,
                    startWeekOnMonday = prefs.startWeekOnMonday,
                    strings = strings,
                    onSelectDate = { date -> viewModel.selectDate(date, openDayIfAlreadySelected = true) },
                    onStepMonth = { viewModel.stepMonth(it) },
                    onGoToday = { viewModel.goToday() },
                    onOpenDayView = { viewModel.selectTab(AppTab.DAY) },
                    onEditEvent = { viewModel.openEditEvent(it) },
                    onAddEvent = { viewModel.openCreateEvent(uiState.selectedDate, lunarDefault = true) },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                    onToggleWeekStart = { viewModel.toggleWeekStart() },
                )
                AppTab.DAY -> DayScreen(
                    selectedDate = uiState.selectedDate,
                    events = events,
                    strings = strings,
                    onStepDay = { viewModel.stepDay(it) },
                    onGoToday = { viewModel.goToday() },
                    onBackToMonth = { viewModel.selectTab(AppTab.MONTH) },
                    onAddLunarEvent = { viewModel.openCreateEvent(uiState.selectedDate, lunarDefault = true) },
                    onEditEvent = { viewModel.openEditEvent(it) },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                )
                AppTab.CONVERTER -> ConverterScreen(
                    initialDate = uiState.selectedDate,
                    strings = strings,
                    onJumpToDay = { viewModel.jumpToDateAndOpenDay(it) },
                    onCreateEventOnDate = { date, isLunar ->
                        viewModel.openCreateEvent(date, lunarDefault = isLunar)
                    },
                    onToggleLanguage = { viewModel.toggleLanguage() },
                )
            }
        }
    }

    if (uiState.isEventSheetOpen) {
        CreateEventSheet(
            initialDate = uiState.selectedDate,
            editingEvent = uiState.editingEvent,
            defaultLunar = uiState.createSheetDefaultLunar,
            strings = strings,
            onDismiss = { viewModel.dismissEventSheet() },
            onSave = { event, targetSolar -> viewModel.saveEvent(event, targetSolar) },
            onDelete = { event -> viewModel.deleteEvent(event) },
        )
    }
}

@Composable
fun LanguageToggleChip(isVi: Boolean, onClick: () -> Unit) {
    val accents = LocalHeritageAccents.current
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .border(1.dp, accents.border, RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        Text(
            text = "VI",
            fontSize = 11.sp,
            fontWeight = if (isVi) FontWeight.Bold else FontWeight.Normal,
            color = if (isVi) accents.vermilion else MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = " / ",
            fontSize = 10.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Text(
            text = "EN",
            fontSize = 11.sp,
            fontWeight = if (!isVi) FontWeight.Bold else FontWeight.Normal,
            color = if (!isVi) accents.vermilion else MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
fun categoryAccentColor(category: String): Pair<Color, Color> {
    val accents = LocalHeritageAccents.current
    return when (category) {
        "family" -> accents.vermilion to accents.vermilionSoft
        "worship" -> accents.gold to accents.goldSoft
        "birthday" -> accents.plum to accents.plumSoft
        "work" -> accents.indigo to accents.indigoSoft
        else -> accents.jade to accents.jadeSoft
    }
}

@Composable
fun SmallPillBadge(text: String, textColor: Color, bgColor: Color, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(999.dp))
            .background(bgColor)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = text,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = textColor,
            maxLines = 1,
        )
    }
}

@Composable
fun EventRowTimeLabel(allDay: Boolean, startHour: Int, startMinute: Int, endHour: Int, endMinute: Int, allDayText: String, color: Color) {
    if (allDay) {
        Text(allDayText, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = color)
    } else {
        Text(
            text = String.format("%02d:%02d", startHour, startMinute),
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        )
    }
}

@Composable
fun DotSpacer() {
    Spacer(modifier = Modifier.width(6.dp))
}
