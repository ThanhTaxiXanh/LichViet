package com.lichviet.calendar.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class CalendarType { SOLAR, LUNAR }

enum class RecurrenceType { NONE, DAILY, WEEKLY, MONTHLY, YEARLY }

@Entity(tableName = "events")
data class EventEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val calendarType: String,
    /** Day of month: solar day or lunar day. */
    val day: Int,
    /** Month: solar month (1..12) or lunar month (1..12). */
    val month: Int,
    /** Year of the first occurrence. Null means "every year". */
    val year: Int?,
    /** Only for lunar events: the month is a leap month. */
    val isLeapMonth: Boolean = false,
    val recurrence: String = RecurrenceType.YEARLY.name,
    /** Days before the occurrence to remind; 0 means on the day. */
    val reminderDaysBefore: Int = 0,
    val reminderHour: Int = 8,
    val reminderMinute: Int = 0,
    val reminderEnabled: Boolean = true,
    val note: String = "",
    val createdAt: Long = System.currentTimeMillis(),
)

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
    @PrimaryKey val key: String,
    val payload: String,
    val savedAt: Long,
)
