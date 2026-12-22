package com.lichamviet.app.notification

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.lichamviet.app.MainActivity
import com.lichamviet.app.R
import com.lichamviet.app.data.EventRepository
import com.lichamviet.app.lunar.VietnameseCalendarEngine
import com.lichamviet.app.widget.LichAmWidgetUpdater
import java.util.Calendar

object ReminderScheduler {
    const val CHANNEL_ID = "lich_am_events_channel"
    private const val DAILY_CHECK_REQUEST_CODE = 1001
    private const val MIDNIGHT_WIDGET_REQUEST_CODE = 1002

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Nhắc sự kiện Lịch Âm",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Thông báo nhắc ngày giỗ, sinh nhật, sự kiện âm & dương lịch"
            }
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            manager.createNotificationChannel(channel)
        }
    }

    fun scheduleDailyChecks(context: Context) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // 1. Nhắc sự kiện vào 07:30 sáng mỗi ngày
        val eventIntent = Intent(context, DailyEventReminderReceiver::class.java)
        val eventPending = PendingIntent.getBroadcast(
            context,
            DAILY_CHECK_REQUEST_CODE,
            eventIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextReminder = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 7)
            set(Calendar.MINUTE, 30)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
            if (timeInMillis <= System.currentTimeMillis()) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC_WAKEUP,
            nextReminder.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            eventPending
        )

        // 2. Cập nhật widget lúc 00:05 mỗi ngày
        val widgetIntent = Intent(context, MidnightWidgetReceiver::class.java)
        val widgetPending = PendingIntent.getBroadcast(
            context,
            MIDNIGHT_WIDGET_REQUEST_CODE,
            widgetIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val nextMidnight = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 5)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        alarmManager.setInexactRepeating(
            AlarmManager.RTC,
            nextMidnight.timeInMillis,
            AlarmManager.INTERVAL_DAY,
            widgetPending
        )
    }
}

class DailyEventReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderScheduler.ensureNotificationChannel(context)
        val today = VietnameseCalendarEngine.getTodayDetail()
        val repo = EventRepository(context)
        val todayEvents = repo.eventsForDate(
            today.solarDay,
            today.solarMonth,
            today.solarYear,
            today.lunar
        )

        val notifications = mutableListOf<String>()
        todayEvents.forEach { notifications.add(it.title) }
        today.lunarHoliday?.let { notifications.add(it) }
        today.solarHoliday?.let { notifications.add(it) }

        if (notifications.isEmpty()) return

        val openIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            openIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val title = "Hôm nay: ${today.solarDay}/${today.solarMonth} (Âm ${today.lunar.day}/${today.lunar.month})"
        val body = notifications.joinToString(" • ")

        val notification = NotificationCompat.Builder(context, ReminderScheduler.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_calendar_notify)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText("$body\n${today.quality.label} • Ngày ${today.canChiDay}"))
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        runCatching {
            NotificationManagerCompat.from(context).notify(2026, notification)
        }
    }
}

class MidnightWidgetReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        LichAmWidgetUpdater.updateAllWidgets(context)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val action = intent?.action ?: return
        if (action == Intent.ACTION_BOOT_COMPLETED ||
            action == Intent.ACTION_DATE_CHANGED ||
            action == Intent.ACTION_TIME_CHANGED ||
            action == Intent.ACTION_TIMEZONE_CHANGED
        ) {
            ReminderScheduler.scheduleDailyChecks(context)
            LichAmWidgetUpdater.updateAllWidgets(context)
        }
    }
}
