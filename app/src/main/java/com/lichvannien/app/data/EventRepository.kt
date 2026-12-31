package com.lichvannien.app.data

import com.lichvannien.app.lunar.DayAlmanac
import com.lichvannien.app.lunar.VietnameseLunar
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

class EventRepository(private val dao: EventDao) {

    fun observeAllEvents(): Flow<List<EventEntity>> = dao.observeAll()

    suspend fun getAllEventsOnce(): List<EventEntity> = dao.getAllOnce()

    suspend fun getEventById(id: Long): EventEntity? = dao.getById(id)

    suspend fun upsertEvent(event: EventEntity): EventEntity {
        return if (event.id == 0L) {
            val newId = dao.insert(event)
            event.copy(id = newId)
        } else {
            dao.update(event)
            event
        }
    }

    suspend fun deleteEvent(event: EventEntity) {
        dao.delete(event)
    }

    companion object {
        /**
         * Determines whether [event] occurs on the given [almanac] day.
         * Handles 29-day short lunar months (clamping day 30 to day 29 for recurring events)
         * and optional leap month observance.
         */
        fun matchesDate(event: EventEntity, almanac: DayAlmanac): Boolean {
            val solar = almanac.solar
            val lunar = almanac.lunar

            return if (event.calendarType == CalendarType.LUNAR) {
                val monthLen = VietnameseLunar.getLunarMonthLength(lunar.month, lunar.year, lunar.isLeap)
                val effectiveDay = if (event.recurrence != RecurrenceType.NONE && event.lunarDay == 30 && monthLen == 29) {
                    29
                } else {
                    event.lunarDay
                }

                when (event.recurrence) {
                    RecurrenceType.NONE -> {
                        lunar.day == event.lunarDay &&
                            lunar.month == event.lunarMonth &&
                            lunar.year == event.lunarYear &&
                            lunar.isLeap == event.lunarLeap
                    }
                    RecurrenceType.MONTHLY_LUNAR -> lunar.day == effectiveDay
                    RecurrenceType.YEARLY_LUNAR -> {
                        if (lunar.day != effectiveDay || lunar.month != event.lunarMonth) return false
                        if (lunar.isLeap) event.includeLeapMonth || event.lunarLeap else true
                    }
                    else -> false
                }
            } else {
                val baseDate = runCatching { LocalDate.parse(event.solarDateIso) }.getOrNull() ?: return false
                when (event.recurrence) {
                    RecurrenceType.NONE -> baseDate == solar
                    RecurrenceType.MONTHLY_SOLAR -> {
                        val effDay = baseDate.dayOfMonth.coerceAtMost(solar.lengthOfMonth())
                        solar.dayOfMonth == effDay
                    }
                    RecurrenceType.YEARLY_SOLAR -> {
                        val effDay = baseDate.dayOfMonth.coerceAtMost(solar.lengthOfMonth())
                        solar.monthValue == baseDate.monthValue && solar.dayOfMonth == effDay
                    }
                    else -> false
                }
            }
        }

        fun eventsForDate(events: List<EventEntity>, almanac: DayAlmanac): List<EventEntity> {
            return events
                .filter { matchesDate(it, almanac) }
                .sortedWith(
                    compareByDescending<EventEntity> { it.allDay }
                        .thenBy { it.startHour }
                        .thenBy { it.startMinute }
                )
        }

        /**
         * Finds the next solar LocalDateTime trigger strictly after [after] for reminder scheduling.
         * Searches up to 400 days forward (enough to always catch yearly lunar events & leap years).
         */
        fun nextReminderDateTime(
            event: EventEntity,
            after: LocalDateTime = LocalDateTime.now(),
        ): LocalDateTime? {
            if (!event.reminderEnabled) return null
            val alarmTime = if (event.allDay) LocalTime.of(8, 0) else LocalTime.of(event.startHour, event.startMinute)
            val startDate = after.toLocalDate()
            val maxDays = if (event.recurrence == RecurrenceType.NONE) 730 else 410

            for (offset in 0..maxDays) {
                val candidateSolar = startDate.plusDays(offset.toLong())
                val almanac = VietnameseLunar.getDayAlmanac(candidateSolar)
                if (matchesDate(event, almanac)) {
                    val triggerDate = candidateSolar.minusDays(event.reminderDaysBefore.toLong().coerceAtLeast(0L))
                    val triggerDateTime = LocalDateTime.of(triggerDate, alarmTime)
                    if (triggerDateTime.isAfter(after.plusSeconds(5))) {
                        return triggerDateTime
                    }
                    if (event.recurrence == RecurrenceType.NONE) return null
                }
            }
            return null
        }
    }
}
