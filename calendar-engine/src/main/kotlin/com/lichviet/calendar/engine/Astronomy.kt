package com.lichviet.calendar.engine

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/**
 * Astronomy used by the Vietnamese lunisolar calendar.
 *
 * Time zone: Vietnam (UTC+7) by default. The engine never uses
 * `java.time` or `java.util.Calendar` so it can be reused by the future
 * iOS app. Julian Day Numbers are used everywhere.
 *
 * Verified against reference calendars in [com.lichviet.calendar.engine.LunarCalendarTest].
 */
internal object Astronomy {
    const val DEFAULT_TIME_ZONE_HOURS = 7.0
    const val SYNODIC_MONTH = 29.530588853

    private const val DEG = Math.PI / 180.0

    /** Espenak-Meeus polynomial for Delta T, result in days. */
    internal fun deltaTDays(year: Double): Double {
        val y = year
        return when {
            y < 1900.0 -> {
                val t = y - 1860.0
                (7.62 + 0.5737 * t - 0.251754 * t * t + 0.01680668 * t * t * t -
                    0.0004473624 * t * t * t * t + t * t * t * t * t / 233174.0) / 86400.0
            }
            y < 1920.0 -> {
                val t = y - 1900.0
                (-2.79 + 1.494119 * t - 0.0598939 * t * t + 0.0061966 * t * t * t -
                    0.000197 * t * t * t * t) / 86400.0
            }
            y < 1941.0 -> {
                val t = y - 1920.0
                (21.20 + 0.84493 * t - 0.076100 * t * t + 0.0020936 * t * t * t) / 86400.0
            }
            y < 1961.0 -> {
                val t = y - 1950.0
                (29.07 + 0.407 * t - t * t / 233.0 + t * t * t / 2547.0) / 86400.0
            }
            y < 1986.0 -> {
                val t = y - 1975.0
                (45.45 + 1.067 * t - t * t / 260.0 - t * t * t / 718.0) / 86400.0
            }
            y < 2005.0 -> {
                val t = y - 2000.0
                (63.86 + 0.3345 * t - 0.060374 * t * t + 0.0017275 * t * t * t +
                    0.000651814 * t * t * t * t + 0.00002373599 * t * t * t * t * t) / 86400.0
            }
            y < 2050.0 -> {
                val t = y - 2000.0
                (62.92 + 0.32217 * t + 0.005589 * t * t) / 86400.0
            }
            else -> {
                val u = (y - 1820.0) / 100.0
                (-20.0 + 32.0 * u * u - 0.5628 * (2150.0 - y)) / 86400.0
            }
        }
    }

    /** Julian Ephemeris Day of the k-th new moon (Meeus, chapter 49). */
    internal fun newMoonEphemerisDay(k: Int): Double {
        val t = k / 1236.85
        val t2 = t * t
        val t3 = t2 * t
        val t4 = t3 * t
        var jde = 2451550.09766 + 29.530588861 * k + 0.00015437 * t2 -
            0.000000150 * t3 + 0.00000000073 * t4

        val e = 1.0 - 0.002516 * t - 0.0000074 * t2
        val m = 2.5534 + 29.10535670 * k - 0.0000014 * t2 - 0.00000011 * t3
        val mp = 201.5643 + 385.81693528 * k + 0.0107582 * t2 + 0.00001238 * t3 - 0.000000058 * t4
        val f = 160.7108 + 390.67050284 * k - 0.0016118 * t2 - 0.00000227 * t3 + 0.000000011 * t4
        val om = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3

        var c = -0.40720 * sin(mp * DEG)
        c += 0.17241 * e * sin(m * DEG)
        c += 0.01608 * sin(2 * mp * DEG)
        c += 0.01039 * sin(2 * f * DEG)
        c += 0.00739 * e * sin((mp - m) * DEG)
        c -= 0.00514 * e * sin((mp + m) * DEG)
        c += 0.00208 * e * e * sin(2 * m * DEG)
        c -= 0.00111 * sin((mp - 2 * f) * DEG)
        c -= 0.00057 * sin((mp + 2 * f) * DEG)
        c += 0.00056 * e * sin((2 * mp + m) * DEG)
        c -= 0.00042 * sin(3 * mp * DEG)
        c += 0.00042 * e * sin((m + 2 * f) * DEG)
        c += 0.00038 * e * sin((m - 2 * f) * DEG)
        c -= 0.00024 * e * sin((2 * mp - m) * DEG)
        c -= 0.00017 * sin(om * DEG)
        c -= 0.00007 * sin((mp + 2 * m) * DEG)
        c += 0.00004 * sin((2 * mp - 2 * f) * DEG)
        c += 0.00004 * sin(3 * m * DEG)
        c += 0.00003 * sin((mp + m - 2 * f) * DEG)
        c += 0.00003 * sin((2 * mp + 2 * f) * DEG)
        c -= 0.00003 * sin((mp + m + 2 * f) * DEG)
        c += 0.00003 * sin((mp - m + 2 * f) * DEG)
        c -= 0.00002 * sin((mp - m - 2 * f) * DEG)
        c -= 0.00002 * sin((3 * mp + m) * DEG)
        c += 0.00002 * sin(4 * mp * DEG)

        val angles = doubleArrayOf(
            299.77 + 0.107408 * k - 0.009173 * t2,
            251.88 + 0.016321 * k,
            251.83 + 26.651886 * k,
            349.42 + 36.412478 * k,
            84.66 + 18.206239 * k,
            141.74 + 53.303771 * k,
            207.14 + 2.453732 * k,
            154.84 + 7.306860 * k,
            34.52 + 27.261239 * k,
            207.19 + 0.121824 * k,
            291.34 + 1.844379 * k,
            161.72 + 24.198154 * k,
            239.56 + 25.513099 * k,
            331.55 + 3.592518 * k,
        )
        val coefficients = doubleArrayOf(
            0.000325, 0.000165, 0.000164, 0.000126, 0.000110, 0.000062, 0.000060,
            0.000056, 0.000047, 0.000042, 0.000040, 0.000037, 0.000035, 0.000023,
        )
        for (i in angles.indices) {
            c += coefficients[i] * sin(angles[i] * DEG)
        }
        jde += c
        return jde
    }

    /** Julian Day (UT) of the k-th new moon. */
    internal fun newMoonJulianDay(k: Int, timeZoneHours: Double = DEFAULT_TIME_ZONE_HOURS): Double {
        val jde = newMoonEphemerisDay(k)
        val year = 2000.0 + (jde - 2451545.0) / 365.25
        return jde - deltaTDays(year) + timeZoneHours / 24.0
    }

    /**
     * Local (UTC+7) day number of the k-th new moon. The day number is the
     * Julian Day Number of the local calendar date.
     */
    internal fun newMoonDay(k: Int, timeZoneHours: Double = DEFAULT_TIME_ZONE_HOURS): Int {
        val jdLocal = newMoonJulianDay(k, timeZoneHours)
        return floor(jdLocal + 0.5).toInt()
    }

    /** Apparent solar longitude in radians, for a Julian Day in the local frame. */
    internal fun sunLongitude(jd: Double): Double {
        val t = (jd - 2451545.0) / 36525.0
        val t2 = t * t
        val m = 357.5291 + 35999.0503 * t - 0.0001559 * t2 - 0.00000048 * t * t2
        val l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
        var dl = (1.9146 - 0.004817 * t - 0.000014 * t2) * sin(m * DEG)
        dl += (0.019993 - 0.000101 * t) * sin(2 * m * DEG) + 0.00029 * sin(3 * m * DEG)
        var l = (l0 + dl) * DEG
        l -= 2 * Math.PI * floor(l / (2 * Math.PI))
        return l
    }

    /** Solar longitude at a local day number and local hour (0..24). */
    internal fun sunLongitudeLocal(
        dayNumber: Int,
        hour: Double = 12.0,
        timeZoneHours: Double = DEFAULT_TIME_ZONE_HOURS,
    ): Double = sunLongitude(dayNumber - 0.5 + hour / 24.0 - timeZoneHours / 24.0)

    /** 12 zhongqi sectors (30 degrees each); 0 = Xuan phan. */
    internal fun zhongqiIndex(dayNumber: Int): Int {
        val degrees = sunLongitudeLocal(dayNumber, 24.0) * 180.0 / Math.PI
        return (floor(degrees / 30.0).toInt()) % 12
    }

    /** 24 tiet khi sectors (15 degrees each); 0 = Xuan phan. */
    internal fun solarTermIndex(dayNumber: Int): Int {
        val degrees = sunLongitudeLocal(dayNumber, 24.0) * 180.0 / Math.PI
        return (floor(degrees / 15.0).toInt()) % 24
    }

    /** Local day on which the sun reaches 270 degrees (dong chi). */
    internal fun winterSolsticeDay(solarYear: Int): Int {
        val start = JulianDay.fromDate(solarYear, 12, 14)
        for (day in start until start + 14) {
            if (zhongqiIndex(day) == 9 && zhongqiIndex(day - 1) == 8) return day
        }
        return JulianDay.fromDate(solarYear, 12, 22)
    }

    /** True when a 30 degree term starts on one of the days of the month. */
    internal fun monthHasZhongqi(startDay: Int, endDay: Int): Boolean {
        var previous = zhongqiIndex(startDay - 1)
        for (day in startDay until endDay) {
            val current = zhongqiIndex(day)
            if (current != previous) return true
            previous = current
        }
        return false
    }

    internal fun julianCenturies(jd: Double): Double = (jd - 2451545.0) / 36525.0

    internal fun isClose(a: Double, b: Double, tolerance: Double): Boolean = abs(a - b) <= tolerance
}

/** Julian Day Number helpers. Day number 0 is 1 January 4713 BC (proleptic). */
object JulianDay {
    /** Day number for a Gregorian (or Julian before 1582-10-15) date. */
    fun fromDate(year: Int, month: Int, day: Int): Int {
        val a = (14 - month) / 12
        val y = year + 4800 - a
        val m = month + 12 * a - 3
        var jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        if (jd < 2299161) {
            jd = day + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
        }
        return jd
    }

    /** Calendar date for a day number. */
    fun toDate(jd: Int): Triple<Int, Int, Int> {
        var b = 0
        var c: Int
        if (jd > 2299160) {
            val a = jd + 32044
            b = (4 * a + 3) / 146097
            c = a - 146097 * b / 4
        } else {
            c = jd + 32082
        }
        val d = (4 * c + 3) / 1461
        val e = c - 1461 * d / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + m / 10
        return Triple(year, month, day)
    }

    /** Day of week, 0 = Sunday ... 6 = Saturday. */
    fun dayOfWeek(jd: Int): Int = (jd + 1) % 7
}
