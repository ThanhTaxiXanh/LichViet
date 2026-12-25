package com.lichviet.calendar.engine

/** A date in the Gregorian calendar. */
data class SolarDate(val year: Int, val month: Int, val day: Int) : Comparable<SolarDate> {
    init {
        require(month in 1..12) { "month out of range: $month" }
        require(day in 1..31) { "day out of range: $day" }
    }

    val julianDay: Int get() = JulianDay.fromDate(year, month, day)

    /** 0 = Sunday ... 6 = Saturday. */
    val dayOfWeek: Int get() = JulianDay.dayOfWeek(julianDay)

    fun plusDays(days: Int): SolarDate {
        val (y, m, d) = JulianDay.toDate(julianDay + days)
        return SolarDate(y, m, d)
    }

    override fun compareTo(other: SolarDate): Int = julianDay.compareTo(other.julianDay)

    override fun toString(): String =
        "${day.toString().padStart(2, '0')}/${month.toString().padStart(2, '0')}/$year"
}

/** A date in the Vietnamese lunisolar calendar. */
data class LunarDate(
    val day: Int,
    val month: Int,
    val year: Int,
    val isLeapMonth: Boolean = false,
) {
    val monthLabel: String get() = if (isLeapMonth) "tháng $month nhuận" else "tháng $month"
}

/** One lunar month, bounded by two new moon days. */
data class LunarMonth(
    val startJulianDay: Int,
    val endJulianDay: Int,
    val month: Int,
    val year: Int,
    val isLeap: Boolean,
) {
    val length: Int get() = endJulianDay - startJulianDay
    val startDate: SolarDate get() = JulianDay.toDate(startJulianDay).let { SolarDate(it.first, it.second, it.third) }
}

/**
 * Vietnamese lunisolar calendar (Asia/Ho_Chi_Minh).
 *
 * The rules follow the Vietnamese calendar: months begin on the local day of
 * the astronomical new moon, month 11 is the month that contains the December
 * solstice, and the leap month is the month of a 13-month year that contains no
 * "trung khi" (30 degree solar term) day.
 *
 * Verified ranges and reference data are documented in docs/architecture/ARCHITECTURE.md.
 */
object LunarCalendar {
    private val cache = HashMap<Int, List<LunarMonth>>()

    /** Lunar months of [lunarYear], from month 11 of the previous year to month 11 of it. */
    @Synchronized
    fun monthsOf(lunarYear: Int): List<LunarMonth> {
        cache[lunarYear]?.let { return it }
        require(lunarYear in 1300..2399) { "year out of supported range: $lunarYear" }

        val start = month11Start(lunarYear - 1)
        val end = month11Start(lunarYear)

        val starts = ArrayList<Int>(14)
        var jd = start
        while (jd < end) {
            starts.add(jd)
            var k = Math.round((jd - 2451550.09766) / Astronomy.SYNODIC_MONTH).toInt()
            while (Astronomy.newMoonDay(k + 1) <= jd) k++
            while (Astronomy.newMoonDay(k) > jd) k--
            jd = Astronomy.newMoonDay(k + 1)
        }
        starts.add(end)

        val count = starts.size - 1
        var leapIndex = -1
        if (count == 13) {
            for (i in 0 until 13) {
                if (!Astronomy.monthHasZhongqi(starts[i], starts[i + 1])) {
                    leapIndex = i
                    break
                }
            }
        }

        var number = 11
        val months = ArrayList<LunarMonth>(count)
        for (i in 0 until count) {
            val isLeap = i == leapIndex
            if (i > 0 && !isLeap) number = number % 12 + 1
            months.add(
                LunarMonth(
                    startJulianDay = starts[i],
                    endJulianDay = starts[i + 1],
                    month = number,
                    year = lunarYear,
                    isLeap = isLeap,
                ),
            )
        }
        if (leapIndex > 0) {
            val before = months[leapIndex - 1]
            months[leapIndex] = months[leapIndex].copy(month = before.month)
        }

        var firstMonthOne = 0
        for (i in months.indices) {
            if (months[i].month == 1 && !months[i].isLeap) {
                firstMonthOne = i
                break
            }
        }
        for (i in months.indices) {
            if (i < firstMonthOne) months[i] = months[i].copy(year = lunarYear - 1)
        }

        val result = months.toList()
        cache[lunarYear] = result
        return result
    }

    /** New moon day that starts the month containing the December solstice of [solarYear]. */
    internal fun month11Start(solarYear: Int): Int {
        val solstice = Astronomy.winterSolsticeDay(solarYear)
        var k = Math.floor((solstice - 2451550.09766) / Astronomy.SYNODIC_MONTH).toInt()
        var nm = Astronomy.newMoonDay(k)
        while (nm > solstice) {
            k -= 1
            nm = Astronomy.newMoonDay(k)
        }
        while (Astronomy.newMoonDay(k + 1) <= solstice) {
            k += 1
            nm = Astronomy.newMoonDay(k)
        }
        return nm
    }

    /** Lunar date of a solar date. */
    fun fromSolar(solar: SolarDate): LunarDate {
        val jd = solar.julianDay
        val y = solar.year
        for (candidate in intArrayOf(y - 1, y, y + 1)) {
            val months = monthsOf(candidate)
            if (jd < months.first().startJulianDay || jd >= months.last().endJulianDay) continue
            for (month in months) {
                if (jd >= month.startJulianDay && jd < month.endJulianDay) {
                    return LunarDate(
                        day = jd - month.startJulianDay + 1,
                        month = month.month,
                        year = month.year,
                        isLeapMonth = month.isLeap,
                    )
                }
            }
        }
        error("cannot convert solar date $solar")
    }

    /** Solar date of a lunar date, or null when the date does not exist. */
    fun toSolar(lunar: LunarDate): SolarDate? {
        val month = findMonth(lunar.month, lunar.year, lunar.isLeapMonth) ?: return null
        if (lunar.day < 1 || month.startJulianDay + lunar.day - 1 >= month.endJulianDay) return null
        val (y, m, d) = JulianDay.toDate(month.startJulianDay + lunar.day - 1)
        return SolarDate(y, m, d)
    }

    /** Month record for a lunar month, or null when it does not exist in that year. */
    fun findMonth(month: Int, year: Int, isLeap: Boolean): LunarMonth? {
        for (candidate in intArrayOf(year, year + 1)) {
            for (record in monthsOf(candidate)) {
                if (record.month == month && record.year == year && record.isLeap == isLeap) {
                    return record
                }
            }
        }
        return null
    }

    /** 29 or 30. Returns 0 when the month does not exist. */
    fun monthLength(month: Int, year: Int, isLeap: Boolean = false): Int =
        findMonth(month, year, isLeap)?.length ?: 0

    /** Leap month number of a lunar year, 0 when the year has no leap month. */
    fun leapMonthOf(year: Int): Int {
        monthsOf(year).firstOrNull { it.isLeap && it.year == year }?.let { return it.month }
        monthsOf(year + 1).firstOrNull { it.isLeap && it.year == year }?.let { return it.month }
        return 0
    }

    /** All months of a lunar year in calendar order. */
    fun yearMonths(year: Int): List<LunarMonth> =
        monthsOf(year).filter { it.year == year } + monthsOf(year + 1).filter { it.year == year }

    /** Clears the internal cache. Tests use this. */
    @Synchronized
    fun clearCache() = cache.clear()
}
