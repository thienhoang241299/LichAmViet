package com.lichamviet.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.widget.RemoteViews
import com.lichamviet.app.MainActivity
import com.lichamviet.app.R
import com.lichamviet.app.lunar.DayQuality
import com.lichamviet.app.lunar.VietnameseCalendarEngine

object LichAmWidgetUpdater {
    fun updateAllWidgets(context: Context) {
        val manager = AppWidgetManager.getInstance(context)

        val miniComponent = ComponentName(context, LichAmMiniWidget::class.java)
        val miniIds = manager.getAppWidgetIds(miniComponent)
        miniIds.forEach { updateMiniWidget(context, manager, it) }

        val compactComponent = ComponentName(context, LichAmCompactWidget::class.java)
        val compactIds = manager.getAppWidgetIds(compactComponent)
        compactIds.forEach { updateCompactWidget(context, manager, it) }

        val detailComponent = ComponentName(context, LichAmDetailWidget::class.java)
        val detailIds = manager.getAppWidgetIds(detailComponent)
        detailIds.forEach { updateDetailWidget(context, manager, it) }
    }

    private fun openAppPendingIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    fun updateMiniWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val detail = VietnameseCalendarEngine.getTodayDetail()
        val isGood = detail.quality == DayQuality.HOANG_DAO
        val shortDow = if (detail.dayOfWeek == 1) "CN" else "T${detail.dayOfWeek}"
        val views = RemoteViews(context.packageName, R.layout.widget_mini)

        views.setTextViewText(R.id.tv_mini_solar_day, "%02d".format(detail.solarDay))
        views.setTextViewText(R.id.tv_mini_dow, "$shortDow • T${detail.solarMonth}")
        views.setTextViewText(
            R.id.tv_mini_lunar,
            "Âm ${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) "N" else ""}"
        )
        views.setTextViewText(R.id.tv_mini_canchi, detail.canChiDay)
        views.setTextViewText(R.id.tv_mini_quality, if (isGood) "Hoàng đạo" else "Hắc đạo")
        views.setTextColor(
            R.id.tv_mini_quality,
            Color.parseColor(if (isGood) "#1B6B52" else "#5C626E")
        )
        views.setOnClickPendingIntent(R.id.widget_mini_root, openAppPendingIntent(context))

        manager.updateAppWidget(widgetId, views)
    }

    fun updateCompactWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val detail = VietnameseCalendarEngine.getTodayDetail()
        val isGood = detail.quality == DayQuality.HOANG_DAO
        val views = RemoteViews(context.packageName, R.layout.widget_compact)

        views.setTextViewText(R.id.tv_widget_dow, "${detail.dayOfWeekName} • T${detail.solarMonth}")
        views.setTextViewText(R.id.tv_widget_solar_day, "%02d".format(detail.solarDay))
        views.setTextViewText(
            R.id.tv_widget_lunar_day,
            "Âm ${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) "N" else ""}"
        )
        views.setTextViewText(R.id.tv_widget_canchi, detail.canChiDay)
        views.setTextViewText(R.id.tv_widget_quality, if (isGood) "Hoàng đạo" else "Hắc đạo")
        views.setTextColor(
            R.id.tv_widget_quality,
            Color.parseColor(if (isGood) "#1B6B52" else "#5C626E")
        )
        views.setOnClickPendingIntent(R.id.widget_compact_root, openAppPendingIntent(context))

        manager.updateAppWidget(widgetId, views)
    }

    fun updateDetailWidget(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val detail = VietnameseCalendarEngine.getTodayDetail()
        val isGood = detail.quality == DayQuality.HOANG_DAO
        val views = RemoteViews(context.packageName, R.layout.widget_detail)

        views.setTextViewText(R.id.tv_detail_header, "${detail.dayOfWeekName}, ${detail.solarDay}/${detail.solarMonth}/${detail.solarYear}")
        views.setTextViewText(R.id.tv_detail_solar_day, "%02d".format(detail.solarDay))
        views.setTextViewText(
            R.id.tv_detail_lunar,
            "Âm lịch: ${detail.lunar.day}/${detail.lunar.month}${if (detail.lunar.isLeapMonth) " (nhuận)" else ""} • ${detail.canChiYear}"
        )
        views.setTextViewText(
            R.id.tv_detail_canchi,
            "Ngày ${detail.canChiDay} • Tháng ${detail.canChiMonth}"
        )
        views.setTextViewText(
            R.id.tv_detail_quality,
            "${if (isGood) "Hoàng đạo" else "Hắc đạo"} • Trực ${detail.trucName} • ${detail.solarTerm}"
        )
        views.setTextColor(
            R.id.tv_detail_quality,
            Color.parseColor(if (isGood) "#1B6B52" else "#5C626E")
        )

        val goodHoursText = detail.auspiciousHours
            .filter { it.isAuspicious }
            .joinToString("  ") { "${it.branchName}(${it.timeRange.substringBefore('-')})" }
        views.setTextViewText(R.id.tv_detail_hours, "Giờ tốt: $goodHoursText")

        val noteText = listOfNotNull(detail.lunarHoliday, detail.solarHoliday, detail.specialNote).firstOrNull()
            ?: "Hỷ thần: ${detail.hyThanDirection} • Tài thần: ${detail.taiThanDirection}"
        views.setTextViewText(R.id.tv_detail_note, noteText)

        views.setOnClickPendingIntent(R.id.widget_detail_root, openAppPendingIntent(context))

        manager.updateAppWidget(widgetId, views)
    }
}

class LichAmMiniWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { LichAmWidgetUpdater.updateMiniWidget(context, appWidgetManager, it) }
    }
}

class LichAmCompactWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { LichAmWidgetUpdater.updateCompactWidget(context, appWidgetManager, it) }
    }
}

class LichAmDetailWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, appWidgetManager: AppWidgetManager, appWidgetIds: IntArray) {
        appWidgetIds.forEach { LichAmWidgetUpdater.updateDetailWidget(context, appWidgetManager, it) }
    }
}
