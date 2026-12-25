package com.lichviet.calendar.domain.events

import com.lichviet.calendar.data.local.CalendarType
import com.lichviet.calendar.data.local.RecurrenceType
import com.lichviet.calendar.engine.SolarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RecurrenceEngineTest {

    private fun lunarEvent(
        day: Int,
        month: Int,
        recurrence: RecurrenceType = RecurrenceType.YEARLY,
        leap: Boolean = false,
        year: Int? = null,
    ) = CalendarEvent(
        id = 1,
        title = "Test",
        calendarType = CalendarType.LUNAR,
        day = day,
        month = month,
        year = year,
        isLeapMonth = leap,
        recurrence = recurrence,
    )

    @Test
    fun `yearly lunar event follows the lunar calendar`() {
        val event = lunarEvent(15, 8)
        val occurrences = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 1, 1),
            SolarDate(2024, 12, 31),
        )
        assertEquals(1, occurrences.size)
        assertEquals(SolarDate(2024, 9, 17), occurrences.first().date)
        assertEquals(15, occurrences.first().lunar.day)
    }

    @Test
    fun `yearly lunar event repeats in following years`() {
        val event = lunarEvent(1, 1)
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 1, 1),
            SolarDate(2026, 12, 31),
        ).map { it.date }
        assertEquals(
            listOf(SolarDate(2024, 2, 10), SolarDate(2025, 1, 29), SolarDate(2026, 2, 17)),
            dates,
        )
    }

    @Test
    fun `leap month event falls back to the normal month when there is no leap month`() {
        val event = lunarEvent(1, 2, leap = true)
        assertEquals(SolarDate(2023, 3, 22), RecurrenceEngine.nextOccurrence(event, SolarDate(2023, 1, 1)))
        assertEquals(SolarDate(2024, 3, 10), RecurrenceEngine.nextOccurrence(event, SolarDate(2023, 5, 1)))
    }

    @Test
    fun `day 30 of a 29 day month is clamped to the last day`() {
        val event = lunarEvent(30, 1)
        // thang 1/2024 co 29 ngay
        val occurrence = RecurrenceEngine.nextOccurrence(event, SolarDate(2024, 2, 1))
        assertEquals(SolarDate(2024, 3, 9), occurrence)
        assertEquals(29, occurrence?.let { com.lichviet.calendar.engine.LunarCalendar.fromSolar(it).day })
    }

    @Test
    fun `single solar event happens once`() {
        val event = CalendarEvent(
            id = 2,
            title = "Họp",
            calendarType = CalendarType.SOLAR,
            day = 20,
            month = 11,
            year = 2025,
            recurrence = RecurrenceType.NONE,
        )
        assertTrue(RecurrenceEngine.occursOn(event, SolarDate(2025, 11, 20)))
        assertFalse(RecurrenceEngine.occursOn(event, SolarDate(2026, 11, 20)))
        assertNull(RecurrenceEngine.nextOccurrence(event, SolarDate(2026, 1, 1)))
    }

    @Test
    fun `yearly solar event repeats every year`() {
        val event = CalendarEvent(
            id = 3,
            title = "Sinh nhật",
            calendarType = CalendarType.SOLAR,
            day = 31,
            month = 12,
            year = null,
            recurrence = RecurrenceType.YEARLY,
        )
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 1, 1),
            SolarDate(2025, 12, 31),
        ).map { it.date }
        assertEquals(listOf(SolarDate(2024, 12, 31), SolarDate(2025, 12, 31)), dates)
    }

    @Test
    fun `february 29 event in a common year uses february 28`() {
        val event = CalendarEvent(
            id = 4,
            title = "Ngày đặc biệt",
            calendarType = CalendarType.SOLAR,
            day = 29,
            month = 2,
            year = null,
            recurrence = RecurrenceType.YEARLY,
        )
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2023, 1, 1),
            SolarDate(2023, 12, 31),
        ).map { it.date }
        assertEquals(listOf(SolarDate(2023, 2, 28)), dates)
    }

    @Test
    fun `monthly lunar event repeats each lunar month`() {
        val event = lunarEvent(1, 1, recurrence = RecurrenceType.MONTHLY)
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 1, 1),
            SolarDate(2024, 6, 30),
        ).map { it.date }
        assertTrue(dates.contains(SolarDate(2024, 2, 10)))
        assertTrue(dates.contains(SolarDate(2024, 3, 10)))
        assertTrue(dates.size >= 4)
    }

    @Test
    fun `daily event produces one occurrence per day`() {
        val event = CalendarEvent(
            id = 5,
            title = "Uống thuốc",
            calendarType = CalendarType.SOLAR,
            day = 1,
            month = 1,
            year = 2024,
            recurrence = RecurrenceType.DAILY,
        )
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 1, 1),
            SolarDate(2024, 1, 10),
        )
        assertEquals(10, dates.size)
    }

    @Test
    fun `weekly event keeps the weekday`() {
        val event = CalendarEvent(
            id = 6,
            title = "Họp nhóm",
            calendarType = CalendarType.SOLAR,
            day = 5,
            month = 2,
            year = 2024,
            recurrence = RecurrenceType.WEEKLY,
        )
        val dates = RecurrenceEngine.occurrences(
            event,
            SolarDate(2024, 2, 1),
            SolarDate(2024, 3, 1),
        ).map { it.date }
        assertEquals(4, dates.size)
        assertTrue(dates.all { it.dayOfWeek == 1 })
    }
}
