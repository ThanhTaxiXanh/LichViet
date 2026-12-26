package com.lichviet.calendar.common

import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.engine.VietnameseCalendar
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Text formatting for Vietnamese dates. */
object Formatters {

    private val fullDateFormat = SimpleDateFormat("HH:mm, dd/MM/yyyy", Locale.forLanguageTag("vi-VN"))

    fun solarFull(solar: SolarDate): String =
        "${VietnameseCalendar.weekdayLabels[solar.dayOfWeek]}, ${solar.day} tháng ${solar.month}, ${solar.year}"

    fun solarShort(solar: SolarDate): String =
        "${solar.day.toString().padStart(2, '0')}/" +
            "${solar.month.toString().padStart(2, '0')}/${solar.year}"

    fun lunarFull(lunar: LunarDate): String =
        "${lunar.day} tháng ${lunar.month}" + (if (lunar.isLeapMonth) " nhuận" else "") + ", năm ${lunar.year}"

    fun lunarShort(lunar: LunarDate): String =
        "${lunar.day}/${lunar.month}" + (if (lunar.isLeapMonth) "n" else "")

    fun updatedAt(millis: Long): String = fullDateFormat.format(Date(millis))

    fun temperature(value: Double?): String =
        if (value == null) "--" else "${Math.round(value)}°"

    fun weekdayShort(dayOfWeek: Int): String = when (dayOfWeek) {
        0 -> "CN"
        1 -> "T2"
        2 -> "T3"
        3 -> "T4"
        4 -> "T5"
        5 -> "T6"
        else -> "T7"
    }

    fun hourMinute(hour: Int, minute: Int): String =
        "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"

    /** "3 ngày nữa" style label. */
    fun countdown(target: SolarDate, today: SolarDate): String {
        val days = target.julianDay - today.julianDay
        return when {
            days == 0 -> "Hôm nay"
            days == 1 -> "Ngày mai"
            days > 1 -> "Còn $days ngày"
            days == -1 -> "Hôm qua"
            else -> "${-days} ngày trước"
        }
    }
}
