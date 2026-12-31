package com.lichvannien.app.lunar

import java.time.LocalDate
import kotlin.math.PI
import kotlin.math.floor
import kotlin.math.sin

/**
 * Vietnamese Lunar Calendar engine using Hồ Ngọc Đức's astronomical algorithm (UTC+7).
 * Handles leap months, Can Chi, 24 Solar Terms (Tiết khí), Ngày/Giờ Hoàng Đạo, and Vietnamese holidays.
 */
object VietnameseLunar {
    const val VN_TZ = 7.0

    val CAN = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val CHI = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    val ZODIAC_EN = listOf("Rat", "Buffalo", "Tiger", "Cat", "Dragon", "Snake", "Horse", "Goat", "Monkey", "Rooster", "Dog", "Pig")
    val ZODIAC_ICON = listOf("🐀", "🐃", "🐅", "🐈", "🐉", "🐍", "🐎", "🐐", "🐒", "🐓", "🐕", "🐖")
    val HOUR_RANGES = listOf("23–01", "01–03", "03–05", "05–07", "07–09", "09–11", "11–13", "13–15", "15–17", "17–19", "19–21", "21–23")

    val LUNAR_MONTH_NAMES_VI = listOf(
        "", "Giêng", "Hai", "Ba", "Tư", "Năm", "Sáu", "Bảy", "Tám", "Chín", "Mười", "Một", "Chạp"
    )

    private val DAY_STARS = listOf(
        DayStar("Thanh Long", "Azure Dragon", true),
        DayStar("Minh Đường", "Bright Hall", true),
        DayStar("Thiên Hình", "Heavenly Punisher", false),
        DayStar("Chu Tước", "Vermilion Bird", false),
        DayStar("Kim Quỹ", "Golden Coffer", true),
        DayStar("Thiên Đức", "Heavenly Virtue", true),
        DayStar("Bạch Hổ", "White Tiger", false),
        DayStar("Ngọc Đường", "Jade Hall", true),
        DayStar("Thiên Lao", "Heavenly Prison", false),
        DayStar("Huyền Vũ", "Black Tortoise", false),
        DayStar("Tư Mệnh", "Life Keeper", true),
        DayStar("Câu Trận", "Hooked Array", false),
    )

    // Auspicious hours mask indexed by dayChi % 6
    private val GIO_HD_TABLE = listOf(
        intArrayOf(1, 1, 0, 1, 0, 0, 1, 0, 1, 1, 0, 0), // Tý, Ngọ
        intArrayOf(0, 0, 1, 1, 0, 1, 0, 0, 1, 0, 1, 1), // Sửu, Mùi
        intArrayOf(1, 1, 0, 0, 1, 1, 0, 1, 0, 0, 1, 0), // Dần, Thân
        intArrayOf(1, 0, 1, 1, 0, 0, 1, 1, 0, 1, 0, 0), // Mão, Dậu
        intArrayOf(0, 0, 1, 0, 1, 1, 0, 0, 1, 1, 0, 1), // Thìn, Tuất
        intArrayOf(0, 1, 0, 0, 1, 0, 1, 1, 0, 0, 1, 1), // Tỵ, Hợi
    )

    private val TIET_KHI = listOf(
        SolarTerm("Xuân phân", "Spring Equinox"),
        SolarTerm("Thanh minh", "Pure Brightness"),
        SolarTerm("Cốc vũ", "Grain Rain"),
        SolarTerm("Lập hạ", "Start of Summer"),
        SolarTerm("Tiểu mãn", "Grain Buds"),
        SolarTerm("Mang chủng", "Grain in Ear"),
        SolarTerm("Hạ chí", "Summer Solstice"),
        SolarTerm("Tiểu thử", "Minor Heat"),
        SolarTerm("Đại thử", "Major Heat"),
        SolarTerm("Lập thu", "Start of Autumn"),
        SolarTerm("Xử thử", "End of Heat"),
        SolarTerm("Bạch lộ", "White Dew"),
        SolarTerm("Thu phân", "Autumn Equinox"),
        SolarTerm("Hàn lộ", "Cold Dew"),
        SolarTerm("Sương giáng", "Frost's Descent"),
        SolarTerm("Lập đông", "Start of Winter"),
        SolarTerm("Tiểu tuyết", "Minor Snow"),
        SolarTerm("Đại tuyết", "Major Snow"),
        SolarTerm("Đông chí", "Winter Solstice"),
        SolarTerm("Tiểu hàn", "Minor Cold"),
        SolarTerm("Đại hàn", "Major Cold"),
        SolarTerm("Lập xuân", "Start of Spring"),
        SolarTerm("Vũ thủy", "Rain Water"),
        SolarTerm("Kinh trập", "Awakening of Insects"),
    )

    private val LUNAR_HOLIDAYS = mapOf(
        (1 to 1) to HolidayInfo("Tết Nguyên Đán (Mùng 1)", "Lunar New Year (Tết Day 1)", isLunar = true, isMajor = true),
        (2 to 1) to HolidayInfo("Mùng 2 Tết", "Tết Day 2", isLunar = true, isMajor = true),
        (3 to 1) to HolidayInfo("Mùng 3 Tết", "Tết Day 3", isLunar = true, isMajor = true),
        (15 to 1) to HolidayInfo("Tết Nguyên Tiêu", "Lantern Festival", isLunar = true, isMajor = true),
        (3 to 3) to HolidayInfo("Tết Hàn Thực", "Cold Food Festival", isLunar = true, isMajor = false),
        (10 to 3) to HolidayInfo("Giỗ Tổ Hùng Vương", "Hung Kings' Commemoration", isLunar = true, isMajor = true),
        (15 to 4) to HolidayInfo("Lễ Phật Đản", "Buddha's Birthday", isLunar = true, isMajor = true),
        (5 to 5) to HolidayInfo("Tết Đoan Ngọ", "Dragon Boat Festival", isLunar = true, isMajor = true),
        (15 to 7) to HolidayInfo("Lễ Vu Lan", "Vu Lan (Parents' Day)", isLunar = true, isMajor = true),
        (15 to 8) to HolidayInfo("Tết Trung Thu", "Mid-Autumn Festival", isLunar = true, isMajor = true),
        (9 to 9) to HolidayInfo("Tết Trùng Cửu", "Double Ninth Festival", isLunar = true, isMajor = false),
        (10 to 10) to HolidayInfo("Tết Cơm Mới", "New Rice Festival", isLunar = true, isMajor = false),
        (23 to 12) to HolidayInfo("Ông Công Ông Táo", "Kitchen Gods' Day", isLunar = true, isMajor = true),
    )

    private val SOLAR_HOLIDAYS = mapOf(
        (1 to 1) to HolidayInfo("Tết Dương Lịch", "New Year's Day", isLunar = false, isMajor = true),
        (14 to 2) to HolidayInfo("Lễ Tình Nhân", "Valentine's Day", isLunar = false, isMajor = false),
        (8 to 3) to HolidayInfo("Quốc tế Phụ nữ", "Int'l Women's Day", isLunar = false, isMajor = false),
        (30 to 4) to HolidayInfo("Giải phóng miền Nam", "Reunification Day", isLunar = false, isMajor = true),
        (1 to 5) to HolidayInfo("Quốc tế Lao động", "Labour Day", isLunar = false, isMajor = true),
        (1 to 6) to HolidayInfo("Quốc tế Thiếu nhi", "Children's Day", isLunar = false, isMajor = false),
        (2 to 9) to HolidayInfo("Quốc khánh Việt Nam", "Vietnam National Day", isLunar = false, isMajor = true),
        (20 to 10) to HolidayInfo("Phụ nữ Việt Nam", "Vietnamese Women's Day", isLunar = false, isMajor = false),
        (20 to 11) to HolidayInfo("Nhà giáo Việt Nam", "Teachers' Day", isLunar = false, isMajor = false),
        (24 to 12) to HolidayInfo("Đêm Giáng Sinh", "Christmas Eve", isLunar = false, isMajor = false),
        (25 to 12) to HolidayInfo("Lễ Giáng Sinh", "Christmas Day", isLunar = false, isMajor = false),
    )

    private val leapMonthCache = HashMap<Int, Int>()

    private fun intFloor(d: Double): Long = floor(d).toLong()

    fun jdFromDate(dd: Int, mm: Int, yy: Int): Long {
        val a = ((14 - mm) / 12).toLong()
        val y = yy.toLong() + 4800L - a
        val m = mm.toLong() + 12L * a - 3L
        var jd = dd.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - y / 100L + y / 400L - 32045L
        if (jd < 2299161L) {
            jd = dd.toLong() + (153L * m + 2L) / 5L + 365L * y + y / 4L - 32083L
        }
        return jd
    }

    fun jdToDate(jd: Long): LocalDate {
        val a: Long
        val b: Long
        val c: Long
        if (jd > 2299160L) {
            a = jd + 32044L
            b = (4L * a + 3L) / 146097L
            c = a - (b * 146097L) / 4L
        } else {
            b = 0L
            c = jd + 32082L
        }
        val d = (4L * c + 3L) / 1461L
        val e = c - (1461L * d) / 4L
        val m = (5L * e + 2L) / 153L
        val day = (e - (153L * m + 2L) / 5L + 1L).toInt()
        val month = (m + 3L - 12L * (m / 10L)).toInt()
        val year = (b * 100L + d - 4800L + m / 10L).toInt()
        return LocalDate.of(year, month, day)
    }

    private fun getNewMoonDay(k: Long, timeZone: Double = VN_TZ): Long {
        val t = k.toDouble() / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val dr = PI / 180.0
        var jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
        jd1 += 0.00033 * sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
        val m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
        val mPr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
        val f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
        var c1 = (0.1734 - 0.000393 * t) * sin(m * dr) + 0.0021 * sin(2.0 * dr * m)
        c1 -= 0.4068 * sin(mPr * dr)
        c1 += 0.0161 * sin(dr * 2.0 * mPr)
        c1 -= 0.0004 * sin(dr * 3.0 * mPr)
        c1 += 0.0104 * sin(dr * 2.0 * f) - 0.0051 * sin(dr * (m + mPr))
        c1 -= 0.0074 * sin(dr * (m - mPr))
        c1 += 0.0004 * sin(dr * (2.0 * f + m))
        c1 -= 0.0004 * sin(dr * (2.0 * f - m)) - 0.0006 * sin(dr * (2.0 * f + mPr))
        c1 += 0.0010 * sin(dr * (2.0 * f - mPr)) + 0.0005 * sin(dr * (2.0 * mPr + m))
        val deltaT = if (t < -11.0) {
            0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
        } else {
            -0.000278 + 0.000265 * t + 0.000262 * t2
        }
        return intFloor(jd1 + c1 - deltaT + 0.5 + timeZone / 24.0)
    }

    private fun getSunLongitude24(jdn: Long, timeZone: Double = VN_TZ): Int {
        val t = (jdn.toDouble() - 2451545.5 - timeZone / 24.0) / 36525.0
        val t2 = t * t
        val dr = PI / 180.0
        val m = 357.52910 + 35999.05030 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.914600 - 0.004817 * t - 0.000014 * t2) * sin(dr * m)
        dl += (0.019993 - 0.000101 * t) * sin(dr * 2.0 * m) + 0.000290 * sin(dr * 3.0 * m)
        var l = (l0 + dl) * dr
        l -= PI * 2.0 * floor(l / (PI * 2.0))
        return floor(l / PI * 12.0).toInt()
    }

    private fun getSunLongitude(jdn: Long, timeZone: Double = VN_TZ): Int {
        return getSunLongitude24(jdn, timeZone) / 2
    }

    private fun getLunarMonth11(yy: Int, timeZone: Double = VN_TZ): Long {
        val off = jdFromDate(31, 12, yy) - 2415021L
        val k = intFloor(off.toDouble() / 29.530588853)
        var nm = getNewMoonDay(k, timeZone)
        if (getSunLongitude(nm, timeZone) >= 9) {
            nm = getNewMoonDay(k - 1, timeZone)
        }
        return nm
    }

    private fun getLeapMonthOffset(a11: Long, timeZone: Double = VN_TZ): Int {
        val k = intFloor((a11.toDouble() - 2415021.076998695) / 29.530588853 + 0.5)
        var last: Int
        var i = 1L
        var arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        do {
            last = arc
            i++
            arc = getSunLongitude(getNewMoonDay(k + i, timeZone), timeZone)
        } while (arc != last && i < 14L)
        return (i - 1L).toInt()
    }

    fun convertSolarToLunar(date: LocalDate, timeZone: Double = VN_TZ): LunarDate {
        return convertSolarToLunar(date.dayOfMonth, date.monthValue, date.year, timeZone)
    }

    fun convertSolarToLunar(dd: Int, mm: Int, yy: Int, timeZone: Double = VN_TZ): LunarDate {
        val dayNumber = jdFromDate(dd, mm, yy)
        val k = intFloor((dayNumber.toDouble() - 2415021.076998695) / 29.530588853)
        var monthStart = getNewMoonDay(k + 1, timeZone)
        if (monthStart > dayNumber) {
            monthStart = getNewMoonDay(k, timeZone)
        }
        var a11 = getLunarMonth11(yy, timeZone)
        var b11 = a11
        var lunarYear: Int
        if (a11 >= monthStart) {
            lunarYear = yy
            a11 = getLunarMonth11(yy - 1, timeZone)
        } else {
            lunarYear = yy + 1
            b11 = getLunarMonth11(yy + 1, timeZone)
        }
        val lunarDay = (dayNumber - monthStart + 1L).toInt()
        val diff = ((monthStart - a11) / 29L).toInt()
        var lunarLeap = false
        var lunarMonth = diff + 11
        if (b11 - a11 > 365L) {
            val leapMonthDiff = getLeapMonthOffset(a11, timeZone)
            if (diff >= leapMonthDiff) {
                lunarMonth = diff + 10
                if (diff == leapMonthDiff) {
                    lunarLeap = true
                }
            }
        }
        if (lunarMonth > 12) lunarMonth -= 12
        if (lunarMonth >= 11 && diff < 4) lunarYear -= 1
        return LunarDate(day = lunarDay, month = lunarMonth, year = lunarYear, isLeap = lunarLeap)
    }

    fun convertLunarToSolar(
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        isLeap: Boolean = false,
        timeZone: Double = VN_TZ,
    ): SolarConversionResult {
        val a11: Long
        val b11: Long
        if (lunarMonth < 11) {
            a11 = getLunarMonth11(lunarYear - 1, timeZone)
            b11 = getLunarMonth11(lunarYear, timeZone)
        } else {
            a11 = getLunarMonth11(lunarYear, timeZone)
            b11 = getLunarMonth11(lunarYear + 1, timeZone)
        }
        val k = intFloor(0.5 + (a11.toDouble() - 2415021.076998695) / 29.530588853)
        var off = lunarMonth - 11
        if (off < 0) off += 12
        if (b11 - a11 > 365L) {
            val leapOff = getLeapMonthOffset(a11, timeZone)
            var leapMonth = leapOff - 2
            if (leapMonth <= 0) leapMonth += 12
            if (isLeap && lunarMonth != leapMonth) {
                return SolarConversionResult(date = null, maxDaysInMonth = 29, isInvalidDay = true)
            }
            if (isLeap || off >= leapOff) off += 1
        } else if (isLeap) {
            return SolarConversionResult(date = null, maxDaysInMonth = 29, isInvalidDay = true)
        }
        val monthStart = getNewMoonDay(k + off, timeZone)
        val nextMonthStart = getNewMoonDay(k + off + 1, timeZone)
        val maxDays = (nextMonthStart - monthStart).toInt()
        if (lunarDay < 1 || lunarDay > maxDays) {
            return SolarConversionResult(date = null, maxDaysInMonth = maxDays, isInvalidDay = true)
        }
        return SolarConversionResult(
            date = jdToDate(monthStart + lunarDay - 1L),
            maxDaysInMonth = maxDays,
            isInvalidDay = false,
        )
    }

    fun getLeapMonthOfYear(lunarYear: Int, timeZone: Double = VN_TZ): Int {
        if (timeZone == VN_TZ) {
            leapMonthCache[lunarYear]?.let { return it }
        }
        var found = 0
        for (m in 1..12) {
            val check = convertLunarToSolar(1, m, lunarYear, isLeap = true, timeZone = timeZone)
            if (check.date != null) {
                found = m
                break
            }
        }
        if (timeZone == VN_TZ) {
            leapMonthCache[lunarYear] = found
        }
        return found
    }

    fun getLunarMonthLength(lunarMonth: Int, lunarYear: Int, isLeap: Boolean = false, timeZone: Double = VN_TZ): Int {
        val check = convertLunarToSolar(1, lunarMonth, lunarYear, isLeap, timeZone)
        return check.maxDaysInMonth.coerceIn(29, 30)
    }

    fun getYearCanChi(lunarYear: Int): CanChi {
        val can = Math.floorMod(lunarYear + 6, 10)
        val chi = Math.floorMod(lunarYear + 8, 12)
        return CanChi(can, chi, "${CAN[can]} ${CHI[chi]}")
    }

    fun getMonthCanChi(lunarMonth: Int, lunarYear: Int): CanChi {
        val can = Math.floorMod(lunarYear * 12 + lunarMonth + 3, 10)
        val chi = Math.floorMod(lunarMonth + 1, 12)
        return CanChi(can, chi, "${CAN[can]} ${CHI[chi]}")
    }

    fun getDayCanChi(jd: Long): CanChi {
        val can = Math.floorMod(jd + 9L, 10L).toInt()
        val chi = Math.floorMod(jd + 1L, 12L).toInt()
        return CanChi(can, chi, "${CAN[can]} ${CHI[chi]}")
    }

    fun getDayStar(lunarMonth: Int, dayChi: Int): DayStar {
        val startBranch = ((lunarMonth - 1) % 6) * 2
        val idx = Math.floorMod(dayChi - startBranch, 12)
        return DAY_STARS[idx]
    }

    fun getAuspiciousHours(jd: Long): List<AuspiciousHour> {
        val dayCan = Math.floorMod(jd + 9L, 10L).toInt()
        val dayChi = Math.floorMod(jd + 1L, 12L).toInt()
        val mask = GIO_HD_TABLE[dayChi % 6]
        val startHourCan = (dayCan % 5) * 2
        return (0 until 12).map { i ->
            AuspiciousHour(
                index = i,
                branch = CHI[i],
                can = CAN[(startHourCan + i) % 10],
                timeRange = HOUR_RANGES[i],
                isAuspicious = mask[i] == 1,
            )
        }
    }

    fun getDayAlmanac(solar: LocalDate): DayAlmanac {
        val jd = jdFromDate(solar.dayOfMonth, solar.monthValue, solar.year)
        val lunar = convertSolarToLunar(solar, VN_TZ)
        val yearCC = getYearCanChi(lunar.year)
        val monthCC = getMonthCanChi(lunar.month, lunar.year)
        val dayCC = getDayCanChi(jd)
        val star = getDayStar(lunar.month, dayCC.chiIndex)
        val termNowIdx = getSunLongitude24(jd, VN_TZ)
        val termNextIdx = getSunLongitude24(jd + 1L, VN_TZ)
        val termStart = if (termNextIdx != termNowIdx) TIET_KHI[termNextIdx] else null

        val holidays = mutableListOf<HolidayInfo>()
        if (!lunar.isLeap) {
            LUNAR_HOLIDAYS[lunar.day to lunar.month]?.let { holidays.add(it) }
            if (lunar.month == 12 && lunar.day == getLunarMonthLength(12, lunar.year, false)) {
                holidays.add(
                    HolidayInfo("Giao thừa (Tất niên)", "Lunar New Year's Eve", isLunar = true, isMajor = true)
                )
            }
        }
        SOLAR_HOLIDAYS[solar.dayOfMonth to solar.monthValue]?.let { holidays.add(it) }

        return DayAlmanac(
            solar = solar,
            jd = jd,
            lunar = lunar,
            yearCanChi = yearCC,
            monthCanChi = monthCC,
            dayCanChi = dayCC,
            zodiacIcon = ZODIAC_ICON[yearCC.chiIndex],
            zodiacEn = ZODIAC_EN[yearCC.chiIndex],
            star = star,
            solarTermStart = termStart,
            solarTermCurrent = TIET_KHI[termNowIdx],
            holidays = holidays,
            auspiciousHours = getAuspiciousHours(jd),
        )
    }
}
