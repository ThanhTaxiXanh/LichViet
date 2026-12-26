package com.lichviet.calendar.engine

/** Everything the UI needs for one day. */
data class DayInfo(
    val solar: SolarDate,
    val lunar: LunarDate,
    val dayOfWeek: Int,
    val weekdayLabel: String,
    val yearCanChi: String,
    val monthCanChi: String,
    val dayCanChi: String,
    val dayStem: String,
    val dayBranch: String,
    val solarTerm: String,
    val monthLength: Int,
    val isFirstDayOfLunarMonth: Boolean,
    val isFullMoon: Boolean,
    val isLeapMonth: Boolean,
    val hours: List<HourBranch>,
    val currentHour: HourBranch?,
    val nextAuspiciousHour: HourBranch?,
    val animal: String,
)

/** Facade for the calendar model. Stateless and Android free. */
object VietnameseCalendar {
    val weekdayLabels = listOf(
        "Chủ nhật", "Thứ hai", "Thứ ba", "Thứ tư", "Thứ năm", "Thứ sáu", "Thứ bảy",
    )

    fun dayInfo(solar: SolarDate, hourOfDay: Int? = null): DayInfo {
        val lunar = LunarCalendar.fromSolar(solar)
        val jd = solar.julianDay
        val dayBranchIndex = Ganzhi.dayBranchIndex(jd)
        val hours = AuspiciousHours.hoursOfDay(dayBranchIndex)
        val current = hourOfDay?.let { AuspiciousHours.hourAt(dayBranchIndex, it) }
        return DayInfo(
            solar = solar,
            lunar = lunar,
            dayOfWeek = solar.dayOfWeek,
            weekdayLabel = weekdayLabels[solar.dayOfWeek],
            yearCanChi = Ganzhi.yearCanChi(lunar.year),
            monthCanChi = Ganzhi.monthCanChi(lunar.month, lunar.year),
            dayCanChi = Ganzhi.dayCanChi(jd),
            dayStem = Ganzhi.stems[Ganzhi.dayStemIndex(jd)],
            dayBranch = Ganzhi.branches[dayBranchIndex],
            solarTerm = SolarTerm.of(solar),
            monthLength = LunarCalendar.monthLength(lunar.month, lunar.year, lunar.isLeapMonth),
            isFirstDayOfLunarMonth = lunar.day == 1,
            isFullMoon = lunar.day == 15,
            isLeapMonth = lunar.isLeapMonth,
            hours = hours,
            currentHour = current,
            nextAuspiciousHour = hourOfDay?.let { AuspiciousHours.nextAuspiciousHour(dayBranchIndex, it) },
            animal = Ganzhi.yearAnimal(lunar.year),
        )
    }

    /** Lunar month grid rows for a solar month: each cell is a solar date. */
    fun monthGrid(year: Int, month: Int, weekStartsOnMonday: Boolean): List<List<SolarDate>> {
        val first = SolarDate(year, month, 1)
        val lastDay = solarMonthLength(year, month)
        val last = SolarDate(year, month, lastDay)
        val firstOffset = if (weekStartsOnMonday) {
            (first.dayOfWeek + 6) % 7
        } else {
            first.dayOfWeek
        }
        val cells = ArrayList<SolarDate>(42)
        for (i in firstOffset downTo 1) cells.add(first.plusDays(-i))
        var day = first
        while (day <= last) {
            cells.add(day)
            day = day.plusDays(1)
        }
        val remaining = (7 - cells.size % 7) % 7
        var next = last.plusDays(1)
        repeat(remaining) {
            cells.add(next)
            next = next.plusDays(1)
        }
        return cells.chunked(7)
    }

    fun solarMonthLength(year: Int, month: Int): Int {
        val firstOfNext = if (month == 12) SolarDate(year + 1, 1, 1) else SolarDate(year, month + 1, 1)
        return firstOfNext.julianDay - SolarDate(year, month, 1).julianDay
    }
}
