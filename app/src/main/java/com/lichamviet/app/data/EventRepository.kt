package com.lichamviet.app.data

import android.content.Context
import com.lichamviet.app.lunar.LunarConverter
import com.lichamviet.app.lunar.LunarDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONArray
import org.json.JSONObject

class EventRepository(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val _events = MutableStateFlow(loadEvents())
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    private fun loadEvents(): List<CalendarEvent> {
        val raw = prefs.getString(KEY_EVENTS, null) ?: return emptyList()
        return runCatching {
            val array = JSONArray(raw)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        CalendarEvent(
                            id = obj.getString("id"),
                            title = obj.getString("title"),
                            note = obj.optString("note", ""),
                            day = obj.getInt("day"),
                            month = obj.getInt("month"),
                            year = obj.getInt("year"),
                            isLunar = obj.getBoolean("isLunar"),
                            isLeapMonth = obj.optBoolean("isLeapMonth", false),
                            repeatYearly = obj.optBoolean("repeatYearly", true),
                            reminderHour = obj.optInt("reminderHour", 7),
                            reminderMinute = obj.optInt("reminderMinute", 30)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun saveEvents(list: List<CalendarEvent>) {
        val array = JSONArray()
        list.forEach { event ->
            val obj = JSONObject().apply {
                put("id", event.id)
                put("title", event.title)
                put("note", event.note)
                put("day", event.day)
                put("month", event.month)
                put("year", event.year)
                put("isLunar", event.isLunar)
                put("isLeapMonth", event.isLeapMonth)
                put("repeatYearly", event.repeatYearly)
                put("reminderHour", event.reminderHour)
                put("reminderMinute", event.reminderMinute)
            }
            array.put(obj)
        }
        prefs.edit().putString(KEY_EVENTS, array.toString()).apply()
        _events.value = list
    }

    fun addOrUpdate(event: CalendarEvent) {
        val current = _events.value.toMutableList()
        val existingIdx = current.indexOfFirst { it.id == event.id }
        if (existingIdx >= 0) {
            current[existingIdx] = event
        } else {
            current.add(event)
        }
        saveEvents(current.sortedWith(compareBy({ it.month }, { it.day }, { it.title })))
    }

    fun delete(eventId: String) {
        saveEvents(_events.value.filterNot { it.id == eventId })
    }

    fun eventsForDate(solarDay: Int, solarMonth: Int, solarYear: Int, lunar: LunarDate? = null): List<CalendarEvent> {
        val resolvedLunar = lunar ?: LunarConverter.convertSolar2Lunar(solarDay, solarMonth, solarYear)
        return _events.value.filter {
            it.matchesSolarDate(
                solarDay = solarDay,
                solarMonth = solarMonth,
                solarYear = solarYear,
                lunarDay = resolvedLunar.day,
                lunarMonth = resolvedLunar.month,
                lunarYear = resolvedLunar.year,
                lunarIsLeap = resolvedLunar.isLeapMonth
            )
        }
    }

    companion object {
        private const val PREFS_NAME = "lich_am_viet_prefs"
        private const val KEY_EVENTS = "saved_events_json"
    }
}
