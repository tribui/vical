package com.lichvannien.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.lichvannien.app.lunar.VietnameseLunar
import java.time.LocalDate

@Database(entities = [EventEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun eventDao(): EventDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lich_van_nien.db"
                ).fallbackToDestructiveMigration().build().also { INSTANCE = it }
            }
        }

        suspend fun seedDefaultsIfEmpty(db: AppDatabase) {
            val dao = db.eventDao()
            if (dao.count() > 0) return

            val today = LocalDate.now()
            val todayLunar = VietnameseLunar.convertSolarToLunar(today)

            dao.insertAll(
                listOf(
                    EventEntity(
                        title = "Cúng Rằm (Lễ rằm hàng tháng)",
                        calendarType = CalendarType.LUNAR,
                        lunarDay = 15,
                        lunarMonth = todayLunar.month,
                        lunarYear = todayLunar.year,
                        recurrence = RecurrenceType.MONTHLY_LUNAR,
                        allDay = false,
                        startHour = 7,
                        startMinute = 30,
                        endHour = 8,
                        endMinute = 30,
                        category = EventCategory.WORSHIP,
                        location = "Bàn thờ gia tiên",
                        notes = "Hoa tươi, trái cây, hương đèn, mâm cơm chay.",
                        reminderEnabled = true,
                        reminderDaysBefore = 1,
                    ),
                    EventEntity(
                        title = "Ăn chay Mùng 1",
                        calendarType = CalendarType.LUNAR,
                        lunarDay = 1,
                        lunarMonth = todayLunar.month,
                        lunarYear = todayLunar.year,
                        recurrence = RecurrenceType.MONTHLY_LUNAR,
                        allDay = true,
                        category = EventCategory.PERSONAL,
                        notes = "Mùng 1 âm lịch hàng tháng.",
                        reminderEnabled = true,
                        reminderDaysBefore = 0,
                    ),
                    EventEntity(
                        title = "Cúng Ông Công Ông Táo",
                        calendarType = CalendarType.LUNAR,
                        lunarDay = 23,
                        lunarMonth = 12,
                        lunarYear = todayLunar.year,
                        recurrence = RecurrenceType.YEARLY_LUNAR,
                        allDay = false,
                        startHour = 10,
                        startMinute = 0,
                        endHour = 11,
                        endMinute = 30,
                        category = EventCategory.WORSHIP,
                        location = "Nhà riêng",
                        notes = "Tiễn Táo Quân về trời trước Tết Nguyên Đán.",
                        reminderEnabled = true,
                        reminderDaysBefore = 3,
                    ),
                    EventEntity(
                        title = "Sum họp gia đình",
                        calendarType = CalendarType.LUNAR,
                        lunarDay = todayLunar.day,
                        lunarMonth = todayLunar.month,
                        lunarYear = todayLunar.year,
                        lunarLeap = todayLunar.isLeap,
                        recurrence = RecurrenceType.NONE,
                        allDay = false,
                        startHour = 18,
                        startMinute = 30,
                        endHour = 20,
                        endMinute = 30,
                        category = EventCategory.FAMILY,
                        location = "Nhà bố mẹ",
                        notes = "Sự kiện mẫu tạo theo Âm lịch — nhấn để chỉnh sửa hoặc xóa.",
                        reminderEnabled = true,
                        reminderDaysBefore = 0,
                    ),
                )
            )
        }
    }
}
