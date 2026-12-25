package com.lichviet.calendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

/**
 * Reference data comes from published Vietnamese calendars
 * (lichviet.app, thientue.vn, lichngaytot.com) and from the independent
 * reference implementation in tools/lunar_reference.py.
 */
class LunarCalendarTest {

    @Before
    fun setUp() = LunarCalendar.clearCache()

    @Test
    fun `solar to lunar matches reference sites`() {
        val cases = listOf(
            SolarDate(2024, 2, 1) to LunarDate(22, 12, 2023),
            SolarDate(2024, 2, 9) to LunarDate(30, 12, 2023),
            SolarDate(2024, 2, 10) to LunarDate(1, 1, 2024),
            SolarDate(2024, 2, 24) to LunarDate(15, 1, 2024),
            SolarDate(2024, 3, 10) to LunarDate(1, 2, 2024),
            SolarDate(2024, 4, 9) to LunarDate(1, 3, 2024),
            SolarDate(2024, 4, 11) to LunarDate(3, 3, 2024),
            SolarDate(2024, 9, 17) to LunarDate(15, 8, 2024),
            SolarDate(2026, 12, 25) to LunarDate(17, 11, 2026),
            SolarDate(2026, 12, 26) to LunarDate(18, 11, 2026),
        )
        for ((solar, expected) in cases) {
            assertEquals("solar $solar", expected, LunarCalendar.fromSolar(solar))
        }
    }

    @Test
    fun `tet dates match the published calendar`() {
        val tet = mapOf(
            2014 to SolarDate(2014, 1, 31),
            2015 to SolarDate(2015, 2, 19),
            2016 to SolarDate(2016, 2, 8),
            2017 to SolarDate(2017, 1, 28),
            2018 to SolarDate(2018, 2, 16),
            2019 to SolarDate(2019, 2, 5),
            2020 to SolarDate(2020, 1, 25),
            2021 to SolarDate(2021, 2, 12),
            2022 to SolarDate(2022, 2, 1),
            2023 to SolarDate(2023, 1, 22),
            2024 to SolarDate(2024, 2, 10),
            2025 to SolarDate(2025, 1, 29),
            2026 to SolarDate(2026, 2, 17),
            2027 to SolarDate(2027, 2, 6),
            2028 to SolarDate(2028, 1, 26),
            2029 to SolarDate(2029, 2, 13),
            // 2030 is a year where the Vietnamese and Chinese calendars differ:
            // the new moon falls at 23:07 local time on 2 February in Vietnam.
            2030 to SolarDate(2030, 2, 2),
        )
        for ((year, expected) in tet) {
            assertEquals("Tet $year", expected, LunarCalendar.toSolar(LunarDate(1, 1, year)))
        }
    }

    @Test
    fun `leap month numbers match the published calendar`() {
        val expected = mapOf(
            2012 to 4,
            2014 to 9,
            2017 to 6,
            2020 to 4,
            2023 to 2,
            2025 to 6,
            2028 to 5,
            2031 to 3,
        )
        for ((year, month) in expected) {
            assertEquals("leap month $year", month, LunarCalendar.leapMonthOf(year))
        }
        assertEquals(0, LunarCalendar.leapMonthOf(2024))
        assertEquals(0, LunarCalendar.leapMonthOf(2026))
    }

    @Test
    fun `leap month start dates are correct`() {
        assertEquals(SolarDate(2023, 3, 22), LunarCalendar.toSolar(LunarDate(1, 2, 2023, true)))
        assertEquals(SolarDate(2020, 5, 23), LunarCalendar.toSolar(LunarDate(1, 4, 2020, true)))
        assertEquals(SolarDate(2025, 7, 25), LunarCalendar.toSolar(LunarDate(1, 6, 2025, true)))
        assertEquals(SolarDate(2033, 12, 22), LunarCalendar.toSolar(LunarDate(1, 11, 2033, true)))
        // a leap month that does not exist in that year
        assertNull(LunarCalendar.toSolar(LunarDate(1, 3, 2024, true)))
    }

    @Test
    fun `month length is 29 or 30 and matches references`() {
        assertEquals(29, LunarCalendar.monthLength(1, 2024))
        assertEquals(30, LunarCalendar.monthLength(2, 2024))
        assertEquals(29, LunarCalendar.monthLength(12, 2024))
        assertEquals(30, LunarCalendar.monthLength(1, 2025))
        assertEquals(29, LunarCalendar.monthLength(6, 2025, true))
        for (year in 2015..2035) {
            for (month in 1..12) {
                val length = LunarCalendar.monthLength(month, year)
                assertTrue("month $month/$year length $length", length == 29 || length == 30)
            }
        }
    }

    @Test
    fun `solar and lunar conversion is symmetric for 1900 to 2100`() {
        var checked = 0
        for (year in 1900..2100) {
            for (month in 1..12) {
                for (day in intArrayOf(1, 10, 20, 28)) {
                    val solar = SolarDate(year, month, day)
                    val lunar = LunarCalendar.fromSolar(solar)
                    assertEquals("round trip $solar", solar, LunarCalendar.toSolar(lunar))
                    checked++
                }
            }
        }
        assertTrue(checked > 9000)
    }

    @Test
    fun `month grid starts on the correct weekday`() {
        // 1 February 2024 is a Thursday.
        val grid = VietnameseCalendar.monthGrid(2024, 2, weekStartsOnMonday = true)
        assertEquals(SolarDate(2024, 1, 29), grid.first().first())
        assertEquals(SolarDate(2024, 2, 1), grid.first()[3])
        assertTrue(grid.size >= 4)
        assertTrue(grid.all { it.size == 7 })
    }

    @Test
    fun `days of month are contiguous`() {
        val months = LunarCalendar.yearMonths(2024)
        assertEquals(12, months.size)
        for (i in 0 until months.size - 1) {
            assertEquals(months[i].endJulianDay, months[i + 1].startJulianDay)
        }
        assertFalse(months.any { it.isLeap })
    }

    @Test
    fun `year with leap month has 13 months`() {
        val months = LunarCalendar.yearMonths(2025)
        assertEquals(13, months.size)
        assertEquals(1, months.count { it.isLeap })
        assertEquals(6, months.first { it.isLeap }.month)
    }

    @Test
    fun `invalid lunar dates return null`() {
        // thang 1/2024 co 29 ngay
        assertNull(LunarCalendar.toSolar(LunarDate(30, 1, 2024)))
        assertNull(LunarCalendar.toSolar(LunarDate(0, 1, 2024)))
        assertNotNull(LunarCalendar.toSolar(LunarDate(29, 1, 2024)))
    }
}
