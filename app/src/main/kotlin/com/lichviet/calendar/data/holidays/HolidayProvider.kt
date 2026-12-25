package com.lichviet.calendar.data.holidays

import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate

/** A public or traditional Vietnamese day. */
data class Holiday(
    val name: String,
    val date: SolarDate,
    val isOfficialDayOff: Boolean = false,
    val isLunarBased: Boolean = false,
)

/**
 * Holidays are computed from the calendar engine, never stored in a database,
 * so they stay correct for every year without an update.
 */
class HolidayProvider {

    private data class SolarRule(val month: Int, val day: Int, val name: String, val dayOff: Boolean = false)
    private data class LunarRule(val month: Int, val day: Int, val name: String, val dayOff: Boolean = false)

    private val solarRules = listOf(
        SolarRule(1, 1, "Tết Dương lịch", true),
        SolarRule(2, 3, "Ngày thành lập Đảng"),
        SolarRule(3, 8, "Quốc tế Phụ nữ"),
        SolarRule(4, 30, "Ngày Giải phóng miền Nam", true),
        SolarRule(5, 1, "Quốc tế Lao động", true),
        SolarRule(5, 19, "Ngày sinh Chủ tịch Hồ Chí Minh"),
        SolarRule(6, 1, "Quốc tế Thiếu nhi"),
        SolarRule(7, 27, "Ngày Thương binh Liệt sĩ"),
        SolarRule(9, 2, "Quốc khánh", true),
        SolarRule(10, 20, "Ngày Phụ nữ Việt Nam"),
        SolarRule(11, 20, "Ngày Nhà giáo Việt Nam"),
        SolarRule(12, 22, "Ngày thành lập Quân đội Nhân dân"),
    )

    private val lunarRules = listOf(
        LunarRule(1, 1, "Tết Nguyên Đán", true),
        LunarRule(1, 2, "Mùng 2 Tết", true),
        LunarRule(1, 3, "Mùng 3 Tết", true),
        LunarRule(1, 15, "Tết Nguyên Tiêu"),
        LunarRule(2, 2, "Tết Long Đầu"),
        LunarRule(3, 3, "Tết Hàn Thực"),
        LunarRule(3, 10, "Giỗ Tổ Hùng Vương", true),
        LunarRule(4, 8, "Lễ Phật Đản"),
        LunarRule(5, 5, "Tết Đoan Ngọ"),
        LunarRule(7, 15, "Lễ Vu Lan"),
        LunarRule(8, 15, "Tết Trung Thu"),
        LunarRule(10, 1, "Tết Hạ Nguyên"),
        LunarRule(12, 23, "Ông Công Ông Táo"),
        LunarRule(12, 30, "Giao thừa"),
    )

    /** Names of the holidays on a solar date. */
    fun holidaysOn(date: SolarDate): List<String> {
        val names = ArrayList<String>()
        solarRules.filter { it.month == date.month && it.day == date.day }.forEach { names.add(it.name) }
        val lunar = LunarCalendar.fromSolar(date)
        lunarRules
            .filter { it.name != "Giao thừa" && it.month == lunar.month && it.day == lunar.day }
            .forEach { names.add(it.name) }
        if (isLunarNewYearEve(lunar)) names.add("Giao thừa")
        return names.distinct()
    }

    private fun isLunarNewYearEve(lunar: LunarDate): Boolean {
        if (lunar.month != 12) return false
        val length = LunarCalendar.monthLength(12, lunar.year)
        return length > 0 && lunar.day == length
    }

    /** All holidays of a solar year, resolved to solar dates. */
    fun holidaysOfYear(year: Int): List<Holiday> {
        val result = ArrayList<Holiday>()
        solarRules.forEach { rule ->
            result.add(Holiday(rule.name, SolarDate(year, rule.month, rule.day), rule.dayOff))
        }
        val lunarYear = LunarCalendar.fromSolar(SolarDate(year, 6, 1)).year
        for (ly in intArrayOf(lunarYear - 1, lunarYear, lunarYear + 1)) {
            lunarRules.forEach { rule ->
                if (rule.name == "Giao thừa") return@forEach
                val date = LunarCalendar.toSolar(LunarDate(rule.day, rule.month, ly, false)) ?: return@forEach
                if (date.year == year) {
                    result.add(Holiday(rule.name, date, rule.dayOff, isLunarBased = true))
                }
            }
        }
        // Giao thua is the last day of lunar month 12, in January or February of the next solar year.
        for (solarYear in intArrayOf(year, year + 1)) {
            var date = SolarDate(solarYear, 1, 1)
            val end = SolarDate(solarYear, 3, 1)
            while (date < end) {
                if (isLunarNewYearEve(LunarCalendar.fromSolar(date)) && date.year == year) {
                    result.add(Holiday("Giao thừa", date, false, isLunarBased = true))
                }
                date = date.plusDays(1)
            }
        }
        return result.distinctBy { it.name to it.date.julianDay }.sortedBy { it.date.julianDay }
    }

    /** Holidays in the next [days] days, starting at [from]. */
    fun upcoming(from: SolarDate, days: Int = 90): List<Holiday> {
        val horizon = from.plusDays(days)
        val result = ArrayList<Holiday>()
        var date = from
        while (date <= horizon) {
            holidaysOn(date).forEach { name ->
                result.add(Holiday(name, date, isOfficialDayOff = false))
            }
            date = date.plusDays(1)
        }
        return result
    }

    /** Tet (mung 1 thang Gieng) of a lunar year. */
    fun tetDate(lunarYear: Int): SolarDate? =
        LunarCalendar.toSolar(LunarDate(1, 1, lunarYear, false))

}
