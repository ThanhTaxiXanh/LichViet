package com.lichviet.calendar.domain.events

import com.lichviet.calendar.data.local.CalendarType
import com.lichviet.calendar.data.local.RecurrenceType
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate

/**
 * Expands events into concrete solar dates.
 *
 * Rules for lunar events (documented in docs/specifications/FEATURES.md):
 * - a yearly lunar event keeps its lunar month and day and is converted for
 *   every lunar year;
 * - when the event asks for a leap month and that year has no leap month with
 *   the same number, the non-leap month is used;
 * - when the lunar day does not exist in a month (day 30 of a 29 day month),
 *   the last day of the month is used.
 */
object RecurrenceEngine {

    fun occurrences(
        event: CalendarEvent,
        from: SolarDate,
        to: SolarDate,
        limit: Int = 400,
    ): List<EventOccurrence> {
        val result = ArrayList<EventOccurrence>()
        if (from > to) return result
        // An event without a year repeats for every year, so it has no lower bound.
        val start = event.startDate ?: from

        when (event.recurrence) {
            RecurrenceType.NONE -> addIfInRange(result, event, start, from, to)
            RecurrenceType.DAILY -> {
                var date = if (start < from) from else start
                while (date <= to && result.size < limit) {
                    addIfInRange(result, event, date, from, to)
                    date = date.plusDays(1)
                }
            }
            RecurrenceType.WEEKLY -> {
                var date = start
                if (date < from) {
                    val weeks = ((from.julianDay - start.julianDay) / 7)
                    date = start.plusDays(weeks.toInt() * 7)
                }
                while (date <= to && result.size < limit) {
                    addIfInRange(result, event, date, from, to)
                    date = date.plusDays(7)
                }
            }
            RecurrenceType.MONTHLY -> {
                var year = from.year - 1
                while (year <= to.year + 1 && result.size < limit) {
                    for (month in 1..12) {
                        val date = if (event.calendarType == CalendarType.LUNAR) {
                            lunarToSolarClamped(event.day, month, year, event.isLeapMonth)
                        } else {
                            solarClamped(year, month, event.day)
                        } ?: continue
                        if (date >= start) addIfInRange(result, event, date, from, to)
                    }
                    year++
                }
            }
            RecurrenceType.YEARLY -> {
                var year = from.year - 1
                while (year <= to.year + 1 && result.size < limit) {
                    val candidate = if (event.calendarType == CalendarType.LUNAR) {
                        yearlyLunarDate(event, year)
                    } else {
                        solarClamped(year, event.month, event.day)
                    }
                    if (candidate != null && candidate >= start) {
                        addIfInRange(result, event, candidate, from, to)
                    }
                    year++
                }
            }
        }
        return result.sortedBy { it.date.julianDay }
    }

    /** Next date of the event on or after [from], or null when it never happens again. */
    fun nextOccurrence(event: CalendarEvent, from: SolarDate): SolarDate? {
        val horizon = from.plusDays(400)
        occurrences(event, from, horizon, limit = 1).firstOrNull()?.let { return it.date }
        if (event.recurrence == RecurrenceType.NONE) return null
        return occurrences(event, horizon, horizon.plusDays(800), limit = 1).firstOrNull()?.date
    }

    fun occursOn(event: CalendarEvent, date: SolarDate): Boolean =
        occurrences(event, date, date, limit = 1).isNotEmpty()

    private fun addIfInRange(
        target: MutableList<EventOccurrence>,
        event: CalendarEvent,
        date: SolarDate,
        from: SolarDate,
        to: SolarDate,
    ) {
        if (date < from || date > to) return
        target.add(EventOccurrence(event, date, LunarCalendar.fromSolar(date)))
    }

    private fun yearlyLunarDate(event: CalendarEvent, lunarYear: Int): SolarDate? {
        val leap = event.isLeapMonth && LunarCalendar.leapMonthOf(lunarYear) == event.month
        return lunarToSolarClamped(event.day, event.month, lunarYear, leap)
    }

    private fun lunarToSolarClamped(
        day: Int,
        month: Int,
        lunarYear: Int,
        leap: Boolean,
    ): SolarDate? {
        val useLeap = leap && LunarCalendar.findMonth(month, lunarYear, true) != null
        val length = LunarCalendar.monthLength(month, lunarYear, useLeap)
        if (length == 0) return null
        val safeDay = day.coerceIn(1, length)
        return LunarCalendar.toSolar(LunarDate(safeDay, month, lunarYear, useLeap))
    }

    private fun solarClamped(year: Int, month: Int, day: Int): SolarDate? {
        val maxDay = com.lichviet.calendar.engine.VietnameseCalendar.solarMonthLength(year, month)
        return runCatching { SolarDate(year, month, day.coerceIn(1, maxDay)) }.getOrNull()
    }
}
