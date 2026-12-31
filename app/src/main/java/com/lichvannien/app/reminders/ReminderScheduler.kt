package com.lichvannien.app.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.lichvannien.app.data.EventEntity
import com.lichvannien.app.data.EventRepository
import java.time.ZoneId

object ReminderScheduler {
    const val CHANNEL_ID = "lunar_event_reminders"
    const val EXTRA_EVENT_ID = "extra_event_id"
    const val EXTRA_TITLE = "extra_title"
    const val EXTRA_BODY = "extra_body"

    fun schedule(context: Context, event: EventEntity) {
        cancel(context, event.id)
        if (!event.reminderEnabled) return

        val triggerAt = EventRepository.nextReminderDateTime(event) ?: return
        val triggerMillis = triggerAt
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()

        val subtitle = if (event.calendarType == "lunar") {
            val leap = if (event.lunarLeap) " nhuận" else ""
            "Âm lịch ${event.lunarDay}/${event.lunarMonth}$leap" +
                if (event.reminderDaysBefore > 0) " · Còn ${event.reminderDaysBefore} ngày" else " · Hôm nay"
        } else {
            if (event.reminderDaysBefore > 0) "Sự kiện Dương lịch · Còn ${event.reminderDaysBefore} ngày" else "Sự kiện Dương lịch hôm nay"
        }

        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_EVENT_ID, event.id)
            putExtra(EXTRA_TITLE, event.title)
            putExtra(EXTRA_BODY, if (event.location.isNotBlank()) "$subtitle · ${event.location}" else subtitle)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            event.id.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && !alarmManager.canScheduleExactAlarms()) {
                alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            } else {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
            }
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerMillis, pendingIntent)
        }
    }

    fun cancel(context: Context, eventId: Long) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            eventId.toInt(),
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE,
        )
        if (pendingIntent != null) {
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }
    }
}
