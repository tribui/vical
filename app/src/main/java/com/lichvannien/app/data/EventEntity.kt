package com.lichvannien.app.data

import androidx.room.Entity
import androidx.room.PrimaryKey

object CalendarType {
    const val LUNAR = "lunar"
    const val SOLAR = "solar"
}

object RecurrenceType {
    const val NONE = "none"
    const val YEARLY_LUNAR = "yearly-lunar"
    const val MONTHLY_LUNAR = "monthly-lunar"
    const val YEARLY_SOLAR = "yearly-solar"
    const val MONTHLY_SOLAR = "monthly-solar"
}

object EventCategory {
    const val FAMILY = "family"
    const val WORSHIP = "worship"
    const val BIRTHDAY = "birthday"
    const val WORK = "work"
    const val PERSONAL = "personal"

    val all = listOf(FAMILY, WORSHIP, BIRTHDAY, WORK, PERSONAL)
}

@Entity(tableName = "calendar_events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val calendarType: String = CalendarType.LUNAR,
    // Lunar fields (used when calendarType == "lunar")
    val lunarDay: Int = 1,
    val lunarMonth: Int = 1,
    val lunarYear: Int = 2026,
    val lunarLeap: Boolean = false,
    // Solar date ISO yyyy-MM-dd (used when calendarType == "solar")
    val solarDateIso: String = "",
    // Recurrence
    val recurrence: String = RecurrenceType.NONE,
    val includeLeapMonth: Boolean = false,
    // Time
    val allDay: Boolean = false,
    val startHour: Int = 9,
    val startMinute: Int = 0,
    val endHour: Int = 10,
    val endMinute: Int = 0,
    // Metadata
    val category: String = EventCategory.FAMILY,
    val location: String = "",
    val notes: String = "",
    // Notification reminder
    val reminderEnabled: Boolean = true,
    val reminderDaysBefore: Int = 0, // 0 = same day, 1 = 1 day before, 3 = 3 days before, 7 = 1 week before
)
