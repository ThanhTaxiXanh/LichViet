package com.lichviet.calendar.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AuspiciousHoursTest {

    @Test
    fun `ty day auspicious hours match the almanac`() {
        val ty = Ganzhi.branchIndex("Tý")
        val good = AuspiciousHours.hoursOfDay(ty).filter { it.isAuspicious }.map { it.branchName }
        assertEquals(listOf("Tý", "Sửu", "Mão", "Ngọ", "Thân", "Dậu"), good)
    }

    @Test
    fun `every day has six auspicious hours`() {
        for (branch in 0..11) {
            val hours = AuspiciousHours.hoursOfDay(branch)
            assertEquals(12, hours.size)
            assertEquals(6, hours.count { it.isAuspicious })
            assertEquals(Ganzhi.branches.toSet(), hours.map { it.branchName }.toSet())
        }
    }

    @Test
    fun `hour ranges follow the double hour rule`() {
        val hours = AuspiciousHours.hoursOfDay(0)
        assertEquals(23, hours.first().startHour)
        assertEquals(1, hours.first().endHour)
        assertEquals("23:00 - 01:00", hours.first().rangeLabel)
        assertEquals(1, hours[1].startHour)
        assertEquals(21, hours.last().startHour)
    }

    @Test
    fun `hour branch of a clock time`() {
        assertEquals(0, AuspiciousHours.branchOfHour(23))
        assertEquals(0, AuspiciousHours.branchOfHour(0))
        assertEquals(1, AuspiciousHours.branchOfHour(1))
        assertEquals(1, AuspiciousHours.branchOfHour(2))
        assertEquals(6, AuspiciousHours.branchOfHour(12))
        assertEquals(11, AuspiciousHours.branchOfHour(22))
    }

    @Test
    fun `hour at a time is in the day list`() {
        val ty = Ganzhi.branchIndex("Tý")
        val noon = AuspiciousHours.hourAt(ty, 12)
        assertEquals("Ngọ", noon.branchName)
        assertTrue(noon.isAuspicious)
    }

    @Test
    fun `next auspicious hour skips bad hours`() {
        val ty = Ganzhi.branchIndex("Tý")
        // On a Ty day the hours after Than (15:00) are Dau (good) then Tuat (bad).
        val next = AuspiciousHours.nextAuspiciousHour(ty, 15)
        assertEquals("Dậu", next.branchName)
        assertTrue(next.isAuspicious)
    }

    @Test
    fun `date has no other auspicious flags`() {
        val hours = AuspiciousHours.hoursOfDay(Ganzhi.branchIndex("Ngọ"))
        assertFalse(hours.isEmpty())
        assertEquals(6, hours.count { it.isAuspicious })
    }
}
