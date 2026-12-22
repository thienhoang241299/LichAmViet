package com.lichamviet.app.data

import java.util.UUID

data class CalendarEvent(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val note: String = "",
    val day: Int,
    val month: Int,
    val year: Int,
    val isLunar: Boolean,
    val isLeapMonth: Boolean = false,
    val repeatYearly: Boolean = true,
    val reminderHour: Int = 7,
    val reminderMinute: Int = 30
) {
    fun matchesSolarDate(
        solarDay: Int,
        solarMonth: Int,
        solarYear: Int,
        lunarDay: Int,
        lunarMonth: Int,
        lunarYear: Int,
        lunarIsLeap: Boolean
    ): Boolean {
        return if (isLunar) {
            val dateMatches = day == lunarDay && month == lunarMonth && isLeapMonth == lunarIsLeap
            if (repeatYearly) dateMatches else dateMatches && year == lunarYear
        } else {
            val dateMatches = day == solarDay && month == solarMonth
            if (repeatYearly) dateMatches else dateMatches && year == solarYear
        }
    }

    fun formattedDateLabel(): String {
        val type = if (isLunar) "ÂL" else "DL"
        val leap = if (isLunar && isLeapMonth) " (nhuận)" else ""
        return if (repeatYearly) {
            "%02d/%02d %s%s • Hàng năm".format(day, month, type, leap)
        } else {
            "%02d/%02d/%04d %s%s".format(day, month, year, type, leap)
        }
    }
}
