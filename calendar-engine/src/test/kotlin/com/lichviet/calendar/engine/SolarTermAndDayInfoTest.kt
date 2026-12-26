package com.lichviet.calendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SolarTermAndDayInfoTest {

    @Test
    fun `solar term names match published dates`() {
        val cases = mapOf(
            SolarDate(2024, 2, 4) to "Lập xuân",
            SolarDate(2024, 2, 19) to "Vũ thủy",
            SolarDate(2024, 3, 20) to "Xuân phân",
            SolarDate(2024, 6, 21) to "Hạ chí",
            SolarDate(2024, 12, 21) to "Đông chí",
            SolarDate(2026, 12, 25) to "Đông chí",
        )
        for ((solar, expected) in cases) {
            assertEquals("term $solar", expected, SolarTerm.of(solar))
        }
    }

    @Test
    fun `solar term index is in range for every day of a year`() {
        var date = SolarDate(2024, 1, 1)
        val end = SolarDate(2025, 1, 1)
        var count = 0
        while (date < end) {
            val index = SolarTerm.indexOf(date)
            assertTrue("index $index for $date", index in 0..23)
            date = date.plusDays(1)
            count++
        }
        assertEquals(366, count)
    }

    @Test
    fun `day info combines lunar calendar can chi and hours`() {
        val info = VietnameseCalendar.dayInfo(SolarDate(2024, 2, 10), hourOfDay = 9)
        assertEquals(LunarDate(1, 1, 2024), info.lunar)
        assertEquals("Thứ bảy", info.weekdayLabel)
        assertEquals(6, info.dayOfWeek)
        assertEquals("Giáp Thìn", info.dayCanChi)
        assertEquals("Bính Dần", info.monthCanChi)
        assertEquals("Giáp Thìn", info.yearCanChi)
        assertEquals(29, info.monthLength)
        assertTrue(info.isFirstDayOfLunarMonth)
        assertEquals("Rồng", info.animal)
        assertEquals("Tỵ", info.currentHour?.branchName)
        assertEquals("Lập xuân", info.solarTerm)
    }

    @Test
    fun `full moon day is detected`() {
        val info = VietnameseCalendar.dayInfo(SolarDate(2024, 2, 24))
        assertTrue(info.isFullMoon)
        assertEquals(15, info.lunar.day)
    }

    @Test
    fun `solar month length handles leap years`() {
        assertEquals(28, VietnameseCalendar.solarMonthLength(2023, 2))
        assertEquals(29, VietnameseCalendar.solarMonthLength(2024, 2))
        assertEquals(31, VietnameseCalendar.solarMonthLength(2024, 12))
    }

    @Test
    fun `month grid for december covers six weeks when needed`() {
        val grid = VietnameseCalendar.monthGrid(2024, 12, weekStartsOnMonday = false)
        assertEquals(7, grid.first().size)
        assertTrue(grid.all { row -> row.all { it.dayOfWeek in 0..6 } })
        assertTrue(grid.flatten().contains(SolarDate(2024, 12, 31)))
    }
}
