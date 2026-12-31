package com.lichvannien.app

import com.lichvannien.app.data.CalendarType
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.EventRepository
import com.lichvannien.app.data.RecurrenceType
import com.lichvannien.app.lunar.VietnameseLunar
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.LocalDateTime

class VietnameseLunarTest {

    @Test
    fun roundTrip2000To2050HasZeroErrors() {
        var date = LocalDate.of(2000, 1, 1)
        val end = LocalDate.of(2050, 12, 31)
        while (!date.isAfter(end)) {
            val lunar = VietnameseLunar.convertSolarToLunar(date)
            val back = VietnameseLunar.convertLunarToSolar(lunar.day, lunar.month, lunar.year, lunar.isLeap)
            assertEquals("Failed round-trip for $date -> $lunar", date, back.date)
            date = date.plusDays(1)
        }
    }

    @Test
    fun vietnameseTetDatesAreAccurateAndDifferFromChinaWhenExpected() {
        assertEquals(LocalDate.of(2007, 2, 17), VietnameseLunar.convertLunarToSolar(1, 1, 2007, false, 7.0).date)
        assertEquals(LocalDate.of(2007, 2, 18), VietnameseLunar.convertLunarToSolar(1, 1, 2007, false, 8.0).date)
        assertEquals(LocalDate.of(2024, 2, 10), VietnameseLunar.convertLunarToSolar(1, 1, 2024).date)
        assertEquals(LocalDate.of(2025, 1, 29), VietnameseLunar.convertLunarToSolar(1, 1, 2025).date)
        assertEquals(LocalDate.of(2026, 2, 17), VietnameseLunar.convertLunarToSolar(1, 1, 2026).date)
        assertEquals(LocalDate.of(2027, 2, 6), VietnameseLunar.convertLunarToSolar(1, 1, 2027).date)
        assertEquals(LocalDate.of(2028, 1, 26), VietnameseLunar.convertLunarToSolar(1, 1, 2028).date)
        assertEquals(LocalDate.of(2030, 2, 2), VietnameseLunar.convertLunarToSolar(1, 1, 2030, false, 7.0).date)
        assertEquals(LocalDate.of(2030, 2, 3), VietnameseLunar.convertLunarToSolar(1, 1, 2030, false, 8.0).date)
    }

    @Test
    fun leapMonthsAndShortMonthValidationWork() {
        assertEquals(4, VietnameseLunar.getLeapMonthOfYear(2020))
        assertEquals(2, VietnameseLunar.getLeapMonthOfYear(2023))
        assertEquals(6, VietnameseLunar.getLeapMonthOfYear(2025))
        assertEquals(5, VietnameseLunar.getLeapMonthOfYear(2028))
        assertEquals(0, VietnameseLunar.getLeapMonthOfYear(2026))

        // Lunar month 12 of 2026 has 29 days (tháng thiếu)
        val invalid30 = VietnameseLunar.convertLunarToSolar(30, 12, 2026, false)
        assertTrue(invalid30.isInvalidDay)
        assertNull(invalid30.date)
        assertEquals(29, invalid30.maxDaysInMonth)
        assertEquals(LocalDate.of(2027, 1, 22), VietnameseLunar.convertLunarToSolar(15, 12, 2026, false).date)
    }

    @Test
    fun december2026AlmanacAndSolarTermAreAccurate() {
        val dec21 = VietnameseLunar.getDayAlmanac(LocalDate.of(2026, 12, 21))
        assertEquals(13, dec21.lunar.day)
        assertEquals(11, dec21.lunar.month)
        assertEquals("Bính Ngọ", dec21.yearCanChi.text)
        assertEquals("Canh Tý", dec21.monthCanChi.text)
        assertEquals("Kỷ Tỵ", dec21.dayCanChi.text)

        val dec22 = VietnameseLunar.getDayAlmanac(LocalDate.of(2026, 12, 22))
        assertNotNull(dec22.solarTermStart)
        assertEquals("Đông chí", dec22.solarTermStart?.vi)

        val dec23 = VietnameseLunar.getDayAlmanac(LocalDate.of(2026, 12, 23))
        assertTrue(dec23.isRam)
    }

    @Test
    fun recurringLunarEventsAndShortMonthClampingMatchCorrectly() {
        val monthlyDay30 = EventEntity(
            id = 1L,
            title = "Cuối tháng âm lịch",
            calendarType = CalendarType.LUNAR,
            lunarDay = 30,
            lunarMonth = 11,
            lunarYear = 2026,
            recurrence = RecurrenceType.MONTHLY_LUNAR,
        )
        // Lunar 29/12/2026 (last day of 29-day month 12) = Feb 5, 2027
        val eve2027 = VietnameseLunar.getDayAlmanac(LocalDate.of(2027, 2, 5))
        assertEquals(29, eve2027.lunar.day)
        assertEquals(12, eve2027.lunar.month)
        assertTrue(EventRepository.matchesDate(monthlyDay30, eve2027))

        val yearlyLeapExcluded = EventEntity(
            id = 2L,
            title = "Giỗ tháng 6",
            calendarType = CalendarType.LUNAR,
            lunarDay = 1,
            lunarMonth = 6,
            lunarYear = 2025,
            recurrence = RecurrenceType.YEARLY_LUNAR,
            includeLeapMonth = false,
        )
        val leapMonth6Start = VietnameseLunar.getDayAlmanac(LocalDate.of(2025, 7, 25))
        assertTrue(leapMonth6Start.lunar.isLeap)
        assertFalse(EventRepository.matchesDate(yearlyLeapExcluded, leapMonth6Start))
        assertTrue(EventRepository.matchesDate(yearlyLeapExcluded.copy(includeLeapMonth = true), leapMonth6Start))
    }

    @Test
    fun nextReminderSchedulesCorrectSolarDateForLunarEvent() {
        val ramOffering = EventEntity(
            id = 10L,
            title = "Cúng Rằm tháng 11",
            calendarType = CalendarType.LUNAR,
            lunarDay = 15,
            lunarMonth = 11,
            lunarYear = 2026,
            recurrence = RecurrenceType.MONTHLY_LUNAR,
            allDay = false,
            startHour = 7,
            startMinute = 30,
            reminderEnabled = true,
            reminderDaysBefore = 1,
        )
        val next = EventRepository.nextReminderDateTime(ramOffering, LocalDateTime.of(2026, 12, 21, 10, 0))
        // Rằm 15/11/2026 is Dec 23, 2026 -> 1 day before at 07:30 is Dec 22, 2026 07:30
        assertEquals(LocalDateTime.of(2026, 12, 22, 7, 30), next)
    }
}
