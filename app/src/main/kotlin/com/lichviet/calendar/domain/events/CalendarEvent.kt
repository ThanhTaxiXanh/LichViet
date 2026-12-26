package com.lichviet.calendar.domain.events

import com.lichviet.calendar.data.local.CalendarType
import com.lichviet.calendar.data.local.EventEntity
import com.lichviet.calendar.data.local.RecurrenceType
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate

/** Domain model of a user event. Android free. */
data class CalendarEvent(
    val id: Long = 0,
    val title: String,
    val calendarType: CalendarType,
    val day: Int,
    val month: Int,
    val year: Int?,
    val isLeapMonth: Boolean = false,
    val recurrence: RecurrenceType = RecurrenceType.YEARLY,
    val reminderDaysBefore: Int = 0,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val reminderEnabled: Boolean = true,
    val note: String = "",
) {
    val startDate: SolarDate?
        get() {
            val startYear = year ?: return null
            return if (calendarType == CalendarType.LUNAR) {
                LunarCalendar.toSolar(LunarDate(day, month, startYear, isLeapMonth))
            } else {
                runCatching { SolarDate(startYear, month, day) }.getOrNull()
            }
        }
}

fun EventEntity.toDomain(): CalendarEvent = CalendarEvent(
    id = id,
    title = title,
    calendarType = runCatching { CalendarType.valueOf(calendarType) }.getOrDefault(CalendarType.SOLAR),
    day = day,
    month = month,
    year = year,
    isLeapMonth = isLeapMonth,
    recurrence = runCatching { RecurrenceType.valueOf(recurrence) }.getOrDefault(RecurrenceType.NONE),
    reminderDaysBefore = reminderDaysBefore,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    reminderEnabled = reminderEnabled,
    note = note,
)

fun CalendarEvent.toEntity(): EventEntity = EventEntity(
    id = id,
    title = title.trim(),
    calendarType = calendarType.name,
    day = day,
    month = month,
    year = year,
    isLeapMonth = isLeapMonth,
    recurrence = recurrence.name,
    reminderDaysBefore = reminderDaysBefore,
    reminderHour = reminderHour,
    reminderMinute = reminderMinute,
    reminderEnabled = reminderEnabled,
    note = note.trim(),
)

/** A concrete happening of an event on a solar date. */
data class EventOccurrence(
    val event: CalendarEvent,
    val date: SolarDate,
    val lunar: LunarDate,
)
