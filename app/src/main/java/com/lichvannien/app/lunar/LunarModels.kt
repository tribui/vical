package com.lichvannien.app.lunar

import java.time.LocalDate

data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
)

data class SolarConversionResult(
    val date: LocalDate?,
    val maxDaysInMonth: Int,
    val isInvalidDay: Boolean = false,
)

data class DayStar(
    val vi: String,
    val en: String,
    val isAuspicious: Boolean,
)

data class AuspiciousHour(
    val index: Int,
    val branch: String,
    val can: String,
    val timeRange: String,
    val isAuspicious: Boolean,
)

data class SolarTerm(
    val vi: String,
    val en: String,
)

data class HolidayInfo(
    val vi: String,
    val en: String,
    val isLunar: Boolean,
    val isMajor: Boolean,
)

data class CanChi(
    val canIndex: Int,
    val chiIndex: Int,
    val text: String,
)

data class DayAlmanac(
    val solar: LocalDate,
    val jd: Long,
    val lunar: LunarDate,
    val yearCanChi: CanChi,
    val monthCanChi: CanChi,
    val dayCanChi: CanChi,
    val zodiacIcon: String,
    val zodiacEn: String,
    val star: DayStar,
    val solarTermStart: SolarTerm?,
    val solarTermCurrent: SolarTerm,
    val holidays: List<HolidayInfo>,
    val auspiciousHours: List<AuspiciousHour>,
) {
    val isMung1: Boolean get() = lunar.day == 1
    val isRam: Boolean get() = lunar.day == 15
}
