package com.lichvannien.app.ui.strings

import com.lichvannien.app.data.EventCategory
import com.lichvannien.app.data.RecurrenceType
import com.lichvannien.app.lunar.LunarDate
import com.lichvannien.app.lunar.VietnameseLunar
import java.time.DayOfWeek
import java.time.LocalDate

class AppStrings(val isVi: Boolean) {
    val appTitle: String get() = if (isVi) "Lịch Vạn Niên" else "Vietnamese Calendar"
    val tabMonth: String get() = if (isVi) "Tháng" else "Month"
    val tabDay: String get() = if (isVi) "Ngày" else "Day"
    val tabConvert: String get() = if (isVi) "Đổi ngày" else "Convert"
    val today: String get() = if (isVi) "Hôm nay" else "Today"
    val addEvent: String get() = if (isVi) "Thêm sự kiện" else "New Event"
    val addLunarEvent: String get() = if (isVi) "Thêm sự kiện Âm lịch" else "Add Lunar Event"
    val editEvent: String get() = if (isVi) "Sửa sự kiện" else "Edit Event"
    val save: String get() = if (isVi) "Lưu" else "Save"
    val cancel: String get() = if (isVi) "Hủy" else "Cancel"
    val delete: String get() = if (isVi) "Xóa" else "Delete"
    val eventTitle: String get() = if (isVi) "Tên sự kiện" else "Event Title"
    val titleHint: String get() = if (isVi) "VD: Giỗ bà nội, Cúng Rằm, Sinh nhật..." else "e.g., Grandma's Memorial, Rằm Offering..."
    val calendarSystem: String get() = if (isVi) "Loại lịch" else "Calendar System"
    val lunarLabel: String get() = if (isVi) "Âm lịch" else "Lunar"
    val solarLabel: String get() = if (isVi) "Dương lịch" else "Solar"
    val lunarDay: String get() = if (isVi) "Ngày âm" else "Lunar Day"
    val lunarMonth: String get() = if (isVi) "Tháng âm" else "Lunar Month"
    val lunarYear: String get() = if (isVi) "Năm âm" else "Lunar Year"
    val solarDate: String get() = if (isVi) "Ngày dương" else "Solar Date"
    val leapMonth: String get() = if (isVi) "Tháng nhuận" else "Leap month"
    val allDay: String get() = if (isVi) "Cả ngày" else "All day"
    val time: String get() = if (isVi) "Thời gian" else "Time"
    val start: String get() = if (isVi) "Bắt đầu" else "Start"
    val end: String get() = if (isVi) "Kết thúc" else "End"
    val repeat: String get() = if (isVi) "Lặp lại" else "Repeat"
    val category: String get() = if (isVi) "Phân loại" else "Category"
    val location: String get() = if (isVi) "Địa điểm (tùy chọn)" else "Location (optional)"
    val notes: String get() = if (isVi) "Ghi chú (tùy chọn)" else "Notes (optional)"
    val reminder: String get() = if (isVi) "Nhắc nhở thông báo" else "Reminder Notification"
    val includeLeapRule: String get() = if (isVi) "Lặp cả vào tháng nhuận nếu năm đó có" else "Also observe on leap month if present"
    val auspiciousDay: String get() = if (isVi) "Ngày Hoàng Đạo" else "Auspicious Day"
    val inauspiciousDay: String get() = if (isVi) "Ngày Hắc Đạo" else "Inauspicious Day"
    val auspiciousHours: String get() = if (isVi) "Giờ Hoàng Đạo" else "Auspicious Hours"
    val solarTerm: String get() = if (isVi) "Tiết khí" else "Solar Term"
    val yearCC: String get() = if (isVi) "Năm" else "Year"
    val monthCC: String get() = if (isVi) "Tháng" else "Month"
    val dayCC: String get() = if (isVi) "Ngày" else "Day"
    val schedule: String get() = if (isVi) "Sự kiện & Lịch trình" else "Events & Schedule"
    val noEvents: String get() = if (isVi) "Chưa có sự kiện nào trong ngày này." else "No events scheduled for this day."
    val noEventsHint: String get() = if (isVi) "Nhấn nút bên dưới để tạo ngày giỗ, lịch cúng hoặc sự kiện theo Âm lịch." else "Tap below to create a memorial, offering, or reminder using the Lunar calendar."
    val openDayView: String get() = if (isVi) "Mở lịch ngày" else "Open Day View"
    val converterTitle: String get() = if (isVi) "Đổi ngày Âm – Dương" else "Lunar ↔ Solar Converter"
    val converterSubtitle: String get() = if (isVi) "Tra cứu nhanh theo lịch Việt Nam (UTC+7)" else "Instant conversion (Vietnamese UTC+7)"
    val jumpToDay: String get() = if (isVi) "Xem ngày này" else "Open on Calendar"
    val createHere: String get() = if (isVi) "Tạo sự kiện" else "Create Event"
    val weekStartMon: String get() = if (isVi) "Tuần bắt đầu: T2" else "Week starts: Mon"
    val weekStartSun: String get() = if (isVi) "Tuần bắt đầu: CN" else "Week starts: Sun"

    fun invalidLunarDay(maxDays: Int): String = if (isVi) {
        "Tháng âm lịch này chỉ có $maxDays ngày (tháng thiếu). Vui lòng chọn ngày $maxDays trở xuống."
    } else {
        "This lunar month only has $maxDays days. Please select day $maxDays or earlier."
    }

    fun reminderOptionLabel(daysBefore: Int): String = when (daysBefore) {
        0 -> if (isVi) "Đúng ngày" else "On the day"
        1 -> if (isVi) "Trước 1 ngày" else "1 day before"
        3 -> if (isVi) "Trước 3 ngày" else "3 days before"
        7 -> if (isVi) "Trước 1 tuần" else "1 week before"
        else -> if (isVi) "Trước $daysBefore ngày" else "$daysBefore days before"
    }

    fun recurrenceLabel(rec: String): String = when (rec) {
        RecurrenceType.YEARLY_LUNAR -> if (isVi) "Hàng năm (Âm lịch)" else "Yearly (Lunar)"
        RecurrenceType.MONTHLY_LUNAR -> if (isVi) "Hàng tháng (Âm lịch)" else "Monthly (Lunar)"
        RecurrenceType.YEARLY_SOLAR -> if (isVi) "Hàng năm (Dương lịch)" else "Yearly (Solar)"
        RecurrenceType.MONTHLY_SOLAR -> if (isVi) "Hàng tháng (Dương lịch)" else "Monthly (Solar)"
        else -> if (isVi) "Không lặp lại" else "Does not repeat"
    }

    fun categoryLabel(cat: String): String = when (cat) {
        EventCategory.FAMILY -> if (isVi) "Gia đình & Giỗ" else "Family & Giỗ"
        EventCategory.WORSHIP -> if (isVi) "Lễ & Cúng" else "Worship"
        EventCategory.BIRTHDAY -> if (isVi) "Sinh nhật" else "Birthday"
        EventCategory.WORK -> if (isVi) "Công việc" else "Work"
        else -> if (isVi) "Cá nhân" else "Personal"
    }

    fun weekdayShort(dow: DayOfWeek): String = if (isVi) {
        when (dow) {
            DayOfWeek.MONDAY -> "T2"
            DayOfWeek.TUESDAY -> "T3"
            DayOfWeek.WEDNESDAY -> "T4"
            DayOfWeek.THURSDAY -> "T5"
            DayOfWeek.FRIDAY -> "T6"
            DayOfWeek.SATURDAY -> "T7"
            DayOfWeek.SUNDAY -> "CN"
        }
    } else {
        when (dow) {
            DayOfWeek.MONDAY -> "Mon"
            DayOfWeek.TUESDAY -> "Tue"
            DayOfWeek.WEDNESDAY -> "Wed"
            DayOfWeek.THURSDAY -> "Thu"
            DayOfWeek.FRIDAY -> "Fri"
            DayOfWeek.SATURDAY -> "Sat"
            DayOfWeek.SUNDAY -> "Sun"
        }
    }

    fun weekdayFull(dow: DayOfWeek): String = if (isVi) {
        when (dow) {
            DayOfWeek.MONDAY -> "Thứ Hai"
            DayOfWeek.TUESDAY -> "Thứ Ba"
            DayOfWeek.WEDNESDAY -> "Thứ Tư"
            DayOfWeek.THURSDAY -> "Thứ Năm"
            DayOfWeek.FRIDAY -> "Thứ Sáu"
            DayOfWeek.SATURDAY -> "Thứ Bảy"
            DayOfWeek.SUNDAY -> "Chủ Nhật"
        }
    } else {
        when (dow) {
            DayOfWeek.MONDAY -> "Monday"
            DayOfWeek.TUESDAY -> "Tuesday"
            DayOfWeek.WEDNESDAY -> "Wednesday"
            DayOfWeek.THURSDAY -> "Thursday"
            DayOfWeek.FRIDAY -> "Friday"
            DayOfWeek.SATURDAY -> "Saturday"
            DayOfWeek.SUNDAY -> "Sunday"
        }
    }

    fun solarMonthTitle(month: Int, year: Int): String = if (isVi) {
        "Tháng $month, $year"
    } else {
        val names = listOf("", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        "${names[month]} $year"
    }

    fun solarMonthShort(month: Int): String = if (isVi) {
        "Tháng $month"
    } else {
        val names = listOf("", "January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
        names[month]
    }

    fun formatSolarFull(date: LocalDate): String = if (isVi) {
        "${weekdayFull(date.dayOfWeek)}, ${date.dayOfMonth} tháng ${date.monthValue}, ${date.year}"
    } else {
        "${weekdayFull(date.dayOfWeek)}, ${solarMonthShort(date.monthValue)} ${date.dayOfMonth}, ${date.year}"
    }

    fun formatLunarFull(lunar: LunarDate): String {
        val ycc = VietnameseLunar.getYearCanChi(lunar.year).text
        return if (isVi) {
            val dayTxt = if (lunar.day <= 10) "Mùng ${lunar.day}" else "Ngày ${lunar.day}"
            val leapTxt = if (lunar.isLeap) " nhuận" else ""
            "$dayTxt tháng ${VietnameseLunar.LUNAR_MONTH_NAMES_VI[lunar.month]}$leapTxt năm $ycc"
        } else {
            val leapTxt = if (lunar.isLeap) " (leap)" else ""
            "Day ${lunar.day}, Month ${lunar.month}$leapTxt · $ycc"
        }
    }
}
