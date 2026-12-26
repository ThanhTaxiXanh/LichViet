package com.lichviet.calendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class GanzhiTest {

    @Test
    fun `day can chi matches published almanacs`() {
        val cases = mapOf(
            SolarDate(2024, 2, 1) to "Ất Mùi",
            SolarDate(2024, 2, 9) to "Quý Mão",
            SolarDate(2024, 2, 10) to "Giáp Thìn",
            SolarDate(2000, 3, 1) to "Mậu Ngọ",
            SolarDate(2026, 12, 25) to "Quý Dậu",
            SolarDate(2026, 12, 26) to "Giáp Tuất",
        )
        for ((solar, expected) in cases) {
            assertEquals("day $solar", expected, Ganzhi.dayCanChi(solar.julianDay))
        }
    }

    @Test
    fun `day can chi repeats every 60 days`() {
        val jd = SolarDate(2024, 1, 1).julianDay
        assertEquals(Ganzhi.dayCanChi(jd), Ganzhi.dayCanChi(jd + 60))
        assertTrue(Ganzhi.dayCanChi(jd) != Ganzhi.dayCanChi(jd + 59))
    }

    @Test
    fun `year can chi`() {
        assertEquals("Giáp Thìn", Ganzhi.yearCanChi(2024))
        assertEquals("Ất Tỵ", Ganzhi.yearCanChi(2025))
        assertEquals("Bính Ngọ", Ganzhi.yearCanChi(2026))
        assertEquals("Canh Tý", Ganzhi.yearCanChi(2020))
        assertEquals("Quý Mão", Ganzhi.yearCanChi(2023))
    }

    @Test
    fun `month can chi follows the five tiger rule`() {
        assertEquals("Bính Dần", Ganzhi.monthCanChi(1, 2024))
        assertEquals("Đinh Mão", Ganzhi.monthCanChi(2, 2024))
        assertEquals("Bính Tý", Ganzhi.monthCanChi(11, 2024))
        assertEquals("Bính Dần", Ganzhi.monthCanChi(1, 2019))
        assertEquals("Bính Tý", Ganzhi.monthCanChi(11, 2024))
        assertEquals("Canh Tý", Ganzhi.monthCanChi(11, 2026))
    }

    @Test
    fun `hour can chi`() {
        // Giap day, Ty hour is Giap Ty.
        assertEquals("Giáp Tý", Ganzhi.hourCanChi(Ganzhi.dayStemIndex(SolarDate(2024, 2, 10).julianDay), 0))
        assertEquals("Ất Sửu", Ganzhi.hourCanChi(Ganzhi.dayStemIndex(SolarDate(2024, 2, 10).julianDay), 1))
    }

    @Test
    fun `nap am elements match the standard table`() {
        assertEquals("Phúc Đăng Hỏa", Ganzhi.napAmName(2024))
        assertEquals("Hỏa", Ganzhi.napAmElement(2024))
        assertEquals("Ốc Thượng Thổ", Ganzhi.napAmName(1946))
        assertEquals("Thiên Hà Thủy", Ganzhi.napAmName(2026))
        assertEquals("Kim Bạch Kim", Ganzhi.napAmName(2022))
        assertEquals("Đại Hải Thủy", Ganzhi.napAmName(1982))
        assertEquals(42, Ganzhi.yearCycleIndex(2026))
    }

    @Test
    fun `tam hop luc hop and xung groups`() {
        val ty = Ganzhi.branchIndex("Tý")
        assertEquals(listOf("Tý", "Thìn", "Thân"), Ganzhi.tamHop(ty))
        assertEquals(listOf("Sửu", "Tỵ", "Dậu"), Ganzhi.tamHop(Ganzhi.branchIndex("Sửu")))
        assertEquals(listOf("Dần", "Ngọ", "Tuất"), Ganzhi.tamHop(Ganzhi.branchIndex("Ngọ")))
        assertEquals(listOf("Mão", "Mùi", "Hợi"), Ganzhi.tamHop(Ganzhi.branchIndex("Hợi")))

        assertEquals("Sửu", Ganzhi.lucHop(ty))
        assertEquals("Hợi", Ganzhi.lucHop(Ganzhi.branchIndex("Dần")))
        assertEquals("Thân", Ganzhi.lucHop(Ganzhi.branchIndex("Tỵ")))

        assertEquals("Ngọ", Ganzhi.lucXung(ty))
        assertEquals("Thân", Ganzhi.lucXung(Ganzhi.branchIndex("Dần")))
        assertEquals("Mão", Ganzhi.lucXung(Ganzhi.branchIndex("Dậu")))

        assertEquals("Mùi", Ganzhi.lucHai(ty))
        assertEquals("Ngọ", Ganzhi.lucHai(Ganzhi.branchIndex("Sửu")))
        assertEquals("Hợi", Ganzhi.lucHai(Ganzhi.branchIndex("Thân")))
    }

    @Test
    fun `age profile for a birth year`() {
        val profile = Astrology.profile(1990, 2026)
        assertEquals("Canh Ngọ", profile.canChi)
        assertEquals("Ngựa", profile.animal)
        assertEquals("Lộ Bàng Thổ", profile.napAm)
        assertEquals("Thổ", profile.element)
        assertEquals(37, profile.ageThisYear)
        assertEquals(listOf("Dần", "Ngọ", "Tuất"), profile.tamHop)
        assertEquals("Mùi", profile.lucHop)
        assertEquals("Tý", profile.xung)
    }

    @Test
    fun `birthday before tet belongs to the previous lunar year`() {
        assertEquals(2023, Astrology.lunarBirthYear(SolarDate(2024, 1, 20)))
        assertEquals(2024, Astrology.lunarBirthYear(SolarDate(2024, 2, 20)))
    }
}
