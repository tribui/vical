package com.lichvannien.app

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.lichvannien.app.data.AppDatabase
import com.lichvannien.app.data.EventRepository
import com.lichvannien.app.data.UserPrefs
import com.lichvannien.app.reminders.ReminderScheduler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class LichVanNienApp : Application() {
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    lateinit var database: AppDatabase
        private set
    lateinit var repository: EventRepository
        private set
    lateinit var userPrefs: UserPrefs
        private set

    override fun onCreate() {
        super.onCreate()
        database = AppDatabase.getInstance(this)
        repository = EventRepository(database.eventDao())
        userPrefs = UserPrefs(this)
        createNotificationChannel()

        applicationScope.launch {
            AppDatabase.seedDefaultsIfEmpty(database)
            val all = repository.getAllEventsOnce()
            all.filter { it.reminderEnabled }.forEach { ReminderScheduler.schedule(this@LichVanNienApp, it) }
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                ReminderScheduler.CHANNEL_ID,
                "Nhắc lịch Âm & Sự kiện",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Thông báo nhắc ngày giỗ, Rằm, Mùng 1 và sự kiện âm lịch"
            }
            val nm = getSystemService(NotificationManager::class.java)
            nm?.createNotificationChannel(channel)
        }
    }
}
