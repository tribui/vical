package com.lichvannien.app.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.lichvannien.app.LichVanNienApp
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.EventRepository
import com.lichvannien.app.data.UserPreferences
import com.lichvannien.app.lunar.DayAlmanac
import com.lichvannien.app.lunar.VietnameseLunar
import com.lichvannien.app.reminders.ReminderScheduler
import com.lichvannien.app.widget.TodayLunarWidgetProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

enum class AppTab {
    MONTH, DAY, CONVERTER
}

data class CalendarUiState(
    val activeTab: AppTab = AppTab.MONTH,
    val displayedMonth: YearMonth = YearMonth.now(),
    val selectedDate: LocalDate = LocalDate.now(),
    val isEventSheetOpen: Boolean = false,
    val editingEvent: EventEntity? = null,
    val createSheetDefaultLunar: Boolean = true,
)

class CalendarViewModel(application: Application) : AndroidViewModel(application) {
    private val app = application as LichVanNienApp
    private val repository = app.repository
    private val userPrefs = app.userPrefs

    private val _uiState = MutableStateFlow(CalendarUiState())
    val uiState: StateFlow<CalendarUiState> = _uiState.asStateFlow()

    val events: StateFlow<List<EventEntity>> = repository.observeAllEvents()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val prefs: StateFlow<UserPreferences> = userPrefs.preferences
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), UserPreferences())

    fun selectTab(tab: AppTab) {
        _uiState.update { it.copy(activeTab = tab) }
    }

    fun selectDate(date: LocalDate, openDayIfAlreadySelected: Boolean = false) {
        _uiState.update { current ->
            val goDay = openDayIfAlreadySelected && current.selectedDate == date
            current.copy(
                selectedDate = date,
                displayedMonth = YearMonth.from(date),
                activeTab = if (goDay) AppTab.DAY else current.activeTab,
            )
        }
    }

    fun jumpToDateAndOpenDay(date: LocalDate) {
        _uiState.update {
            it.copy(
                selectedDate = date,
                displayedMonth = YearMonth.from(date),
                activeTab = AppTab.DAY,
            )
        }
    }

    fun goToday() {
        val today = LocalDate.now()
        _uiState.update {
            it.copy(
                selectedDate = today,
                displayedMonth = YearMonth.from(today),
            )
        }
    }

    fun stepMonth(delta: Long) {
        _uiState.update { current ->
            val next = current.displayedMonth.plusMonths(delta)
            val clampedDay = current.selectedDate.dayOfMonth.coerceAtMost(next.lengthOfMonth())
            current.copy(
                displayedMonth = next,
                selectedDate = next.atDay(clampedDay),
            )
        }
    }

    fun stepDay(delta: Long) {
        _uiState.update { current ->
            val next = current.selectedDate.plusDays(delta)
            current.copy(
                selectedDate = next,
                displayedMonth = YearMonth.from(next),
            )
        }
    }

    fun openCreateEvent(forDate: LocalDate? = null, lunarDefault: Boolean = true) {
        _uiState.update { current ->
            val targetDate = forDate ?: current.selectedDate
            current.copy(
                selectedDate = targetDate,
                displayedMonth = YearMonth.from(targetDate),
                editingEvent = null,
                isEventSheetOpen = true,
                createSheetDefaultLunar = lunarDefault,
            )
        }
    }

    fun openEditEvent(event: EventEntity) {
        _uiState.update {
            it.copy(
                editingEvent = event,
                isEventSheetOpen = true,
            )
        }
    }

    fun dismissEventSheet() {
        _uiState.update { it.copy(isEventSheetOpen = false, editingEvent = null) }
    }

    fun saveEvent(event: EventEntity, targetSolarDate: LocalDate?) {
        viewModelScope.launch {
            val saved = repository.upsertEvent(event)
            ReminderScheduler.schedule(app, saved)
            TodayLunarWidgetProvider.updateAllWidgets(app)
            _uiState.update { current ->
                val date = targetSolarDate ?: current.selectedDate
                current.copy(
                    isEventSheetOpen = false,
                    editingEvent = null,
                    selectedDate = date,
                    displayedMonth = YearMonth.from(date),
                )
            }
        }
    }

    fun deleteEvent(event: EventEntity) {
        viewModelScope.launch {
            ReminderScheduler.cancel(app, event.id)
            repository.deleteEvent(event)
            TodayLunarWidgetProvider.updateAllWidgets(app)
            dismissEventSheet()
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (prefs.value.language == "vi") "en" else "vi"
            userPrefs.setLanguage(next)
        }
    }

    fun toggleWeekStart() {
        viewModelScope.launch {
            userPrefs.setStartWeekOnMonday(!prefs.value.startWeekOnMonday)
        }
    }

    fun getAlmanac(date: LocalDate): DayAlmanac = VietnameseLunar.getDayAlmanac(date)

    fun eventsFor(allEvents: List<EventEntity>, almanac: DayAlmanac): List<EventEntity> {
        return EventRepository.eventsForDate(allEvents, almanac)
    }
}
