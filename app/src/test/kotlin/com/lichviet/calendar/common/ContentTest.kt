package com.lichviet.calendar.common

import com.lichviet.calendar.data.holidays.HolidayProvider
import com.lichviet.calendar.data.prayers.PrayerLibrary
import com.lichviet.calendar.engine.SolarDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ContentTest {

    @Test
    fun `holidays are computed from the calendar`() {
        val provider = HolidayProvider()
        assertTrue(provider.holidaysOn(SolarDate(2024, 2, 10)).contains("Tết Nguyên Đán"))
        assertTrue(provider.holidaysOn(SolarDate(2024, 9, 2)).contains("Quốc khánh"))
        assertTrue(provider.holidaysOn(SolarDate(2024, 9, 17)).contains("Tết Trung Thu"))
        assertTrue(provider.holidaysOn(SolarDate(2024, 4, 18)).contains("Giỗ Tổ Hùng Vương"))
        assertEquals(0, provider.holidaysOn(SolarDate(2024, 7, 15)).size)
    }

    @Test
    fun `tet date is correct`() {
        val provider = HolidayProvider()
        assertEquals(SolarDate(2024, 2, 10), provider.tetDate(2024))
        assertEquals(SolarDate(2025, 1, 29), provider.tetDate(2025))
        assertEquals(SolarDate(2026, 2, 17), provider.tetDate(2026))
    }

    @Test
    fun `upcoming holidays are sorted`() {
        val provider = HolidayProvider()
        val upcoming = provider.upcoming(SolarDate(2024, 8, 25), days = 30)
        assertTrue(upcoming.isNotEmpty())
        assertTrue(upcoming.zipWithNext().all { (a, b) -> a.date <= b.date })
        assertTrue(upcoming.any { it.name == "Quốc khánh" })
    }

    @Test
    fun `prayer library is complete and searchable`() {
        assertEquals(8, PrayerLibrary.all().size)
        assertTrue(PrayerLibrary.search("Trung Thu").isEmpty())
        assertTrue(PrayerLibrary.search("Vu Lan").isNotEmpty())
        assertTrue(PrayerLibrary.search("giao thừa").isNotEmpty())
        assertTrue(PrayerLibrary.search("").size == 8)
    }

    @Test
    fun `prayer placeholders are replaced`() {
        val prayer = PrayerLibrary.all().first()
        val rendered = PrayerLibrary.render(
            prayer = prayer,
            officiant = "Nguyễn Văn An",
            address = "Hà Nội",
            date = SolarDate(2024, 2, 24),
        )
        assertFalse(rendered.contains("{chu_le}"))
        assertFalse(rendered.contains("{dia_chi}"))
        assertTrue(rendered.contains("Nguyễn Văn An"))
        assertTrue(rendered.contains("Hà Nội"))
        assertTrue(rendered.contains("Giáp Thìn"))
    }

    @Test
    fun `date formatters`() {
        val solar = SolarDate(2024, 2, 10)
        assertEquals("10/02/2024", Formatters.solarShort(solar))
        assertEquals("Thứ bảy", com.lichviet.calendar.engine.VietnameseCalendar.weekdayLabels[solar.dayOfWeek])
        assertEquals("Hôm nay", Formatters.countdown(solar, solar))
        assertEquals("Ngày mai", Formatters.countdown(solar.plusDays(1), solar))
        assertEquals("Còn 5 ngày", Formatters.countdown(solar.plusDays(5), solar))
        assertEquals("Hôm qua", Formatters.countdown(solar.plusDays(-1), solar))
    }
}
