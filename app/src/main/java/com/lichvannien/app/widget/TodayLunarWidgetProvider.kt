package com.lichvannien.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.lichvannien.app.MainActivity
import com.lichvannien.app.R
import com.lichvannien.app.lunar.VietnameseLunar
import java.time.DayOfWeek
import java.time.LocalDate

class TodayLunarWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { widgetId ->
            updateWidget(context, appWidgetManager, widgetId)
        }
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        if (intent.action == Intent.ACTION_DATE_CHANGED || intent.action == Intent.ACTION_TIMEZONE_CHANGED) {
            updateAllWidgets(context)
        }
    }

    companion object {
        fun updateAllWidgets(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, TodayLunarWidgetProvider::class.java))
            ids.forEach { updateWidget(context, manager, it) }
        }

        private fun vietnameseWeekday(dow: DayOfWeek): String = when (dow) {
            DayOfWeek.MONDAY -> "Thứ Hai"
            DayOfWeek.TUESDAY -> "Thứ Ba"
            DayOfWeek.WEDNESDAY -> "Thứ Tư"
            DayOfWeek.THURSDAY -> "Thứ Năm"
            DayOfWeek.FRIDAY -> "Thứ Sáu"
            DayOfWeek.SATURDAY -> "Thứ Bảy"
            DayOfWeek.SUNDAY -> "Chủ Nhật"
        }

        private fun updateWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
            val today = LocalDate.now()
            val almanac = VietnameseLunar.getDayAlmanac(today)
            val leapSuffix = if (almanac.lunar.isLeap) "N" else ""

            val status = when {
                almanac.holidays.isNotEmpty() -> almanac.holidays.first().vi
                almanac.solarTermStart != null -> "Tiết ${almanac.solarTermStart.vi}"
                almanac.isMung1 -> "Mùng 1 đầu tháng"
                almanac.isRam -> "Ngày Rằm"
                almanac.star.isAuspicious -> "Hoàng Đạo · ${almanac.star.vi}"
                else -> "Hắc Đạo · ${almanac.star.vi}"
            }

            val views = RemoteViews(context.packageName, R.layout.widget_today_lunar).apply {
                setTextViewText(R.id.widget_solar_month_year, "THÁNG ${today.monthValue} · ${today.year}")
                setTextViewText(R.id.widget_solar_day, today.dayOfMonth.toString())
                setTextViewText(R.id.widget_weekday, vietnameseWeekday(today.dayOfWeek))
                setTextViewText(
                    R.id.widget_lunar_date,
                    "Âm lịch: ${almanac.lunar.day}/${almanac.lunar.month}$leapSuffix"
                )
                setTextViewText(
                    R.id.widget_can_chi,
                    "Ngày ${almanac.dayCanChi.text} · ${almanac.yearCanChi.text}"
                )
                setTextViewText(R.id.widget_status, status)

                val openIntent = Intent(context, MainActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                    putExtra("open_view", "day")
                }
                val pending = PendingIntent.getActivity(
                    context,
                    widgetId,
                    openIntent,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                )
                setOnClickPendingIntent(R.id.widget_root, pending)
            }

            manager.updateAppWidget(widgetId, views)
        }
    }
}
