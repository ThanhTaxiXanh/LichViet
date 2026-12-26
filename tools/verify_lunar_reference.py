#!/usr/bin/env python3
"""Reference port of the LichViet lunar calendar algorithm (Asia/Ho_Chi_Minh, UTC+7).

This script is used only to cross-check the Kotlin implementation in
calendar-engine against known Vietnamese lunar dates. It is not part of the app.
"""
import math

PI = math.pi
TZ = 7.0


def jd_from_date(dd, mm, yy):
    a = (14 - mm) // 12
    y = yy + 4800 - a
    m = mm + 12 * a - 3
    jd = dd + (153 * m + 2) // 5 + 365 * y + y // 4 - y // 100 + y // 400 - 32045
    if jd < 2299161:
        jd = dd + (153 * m + 2) // 5 + 365 * y + y // 4 - 32083
    return jd


def jd_to_date(jd):
    if jd > 2299160:
        a = jd + 32044
        b = (4 * a + 3) // 146097
        c = a - (146097 * b) // 4
    else:
        b = 0
        c = jd + 32082
    d = (4 * c + 3) // 1461
    e = c - (1461 * d) // 4
    m = (5 * e + 2) // 153
    dd = e - (153 * m + 2) // 5 + 1
    mm = m + 3 - 12 * (m // 10)
    yy = 100 * b + d - 4800 + m // 10
    return dd, mm, yy


def new_moon(k):
    t = k / 1236.85
    t2 = t * t
    t3 = t2 * t
    dr = PI / 180
    jd1 = 2415020.75933 + 29.53058868 * k + 0.0001178 * t2 - 0.000000155 * t3
    jd1 += 0.00033 * math.sin((166.56 + 132.87 * t - 0.009173 * t2) * dr)
    m = 359.2242 + 29.10535608 * k - 0.0000333 * t2 - 0.00000347 * t3
    mpr = 306.0253 + 385.81691806 * k + 0.0107306 * t2 + 0.00001236 * t3
    f = 21.2964 + 390.67050646 * k - 0.0016528 * t2 - 0.00000239 * t3
    c1 = (0.1734 - 0.000393 * t) * math.sin(dr * m) + 0.0021 * math.sin(2 * dr * m)
    c1 -= 0.4068 * math.sin(dr * mpr) + 0.0161 * math.sin(dr * 2 * mpr)
    c1 -= 0.0004 * math.sin(dr * 3 * mpr)
    c1 += 0.0104 * math.sin(dr * 2 * f) - 0.0051 * math.sin(dr * (m + mpr))
    c1 -= 0.0074 * math.sin(dr * (m - mpr)) + 0.0004 * math.sin(dr * (2 * f + m))
    c1 -= 0.0004 * math.sin(dr * (2 * f - m)) - 0.0006 * math.sin(dr * (2 * f + mpr))
    c1 += 0.0010 * math.sin(dr * (2 * f - mpr)) + 0.0005 * math.sin(dr * (2 * mpr + m))
    if t < -11:
        deltat = 0.001 + 0.000839 * t + 0.0002261 * t2 - 0.00000845 * t3 - 0.000000081 * t * t3
    else:
        deltat = -0.000278 + 0.000265 * t + 0.000262 * t2
    return jd1 + c1 - deltat


def sun_longitude(jdn):
    t = (jdn - 2451545.0) / 36525
    t2 = t * t
    dr = PI / 180
    m = 357.5291 + 35999.0503 * t - 0.0001559 * t2 - 0.00000048 * t * t2
    l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
    dl = (1.9146 - 0.004817 * t - 0.000014 * t2) * math.sin(dr * m)
    dl += (0.019993 - 0.000101 * t) * math.sin(dr * 2 * m) + 0.00029 * math.sin(dr * 3 * m)
    l = (l0 + dl) * dr
    l -= 2 * PI * math.floor(l / (2 * PI))
    return l


def sun_term_index(day_number, time_zone):
    """12 sectors of 30 degrees (trung khi), used by the lunar month rule."""
    return math.floor(sun_longitude(day_number - 0.5 - time_zone / 24) / PI * 6)


def solar_term_index_24(day_number, time_zone):
    """24 sectors of 15 degrees (tiet khi), 0 = Xuan phan at 0 degree."""
    return math.floor(sun_longitude(day_number - 0.5 - time_zone / 24) / PI * 12) % 24


def new_moon_day(k, time_zone):
    return math.floor(new_moon(k) + 0.5 + time_zone / 24)


def lunar_month_11(yy, time_zone):
    off = jd_from_date(31, 12, yy) - 2415021
    k = math.floor(off / 29.530588853)
    nm = new_moon_day(k, time_zone)
    if sun_term_index(nm, time_zone) >= 9:
        nm = new_moon_day(k - 1, time_zone)
    return nm


def leap_month_offset(a11, time_zone):
    k = math.floor((a11 - 2415021.076998695) / 29.530588853 + 0.5)
    last = 0
    i = 1
    arc = sun_term_index(new_moon_day(k + i, time_zone), time_zone)
    while True:
        last = arc
        i += 1
        arc = sun_term_index(new_moon_day(k + i, time_zone), time_zone)
        if not (arc != last and i < 14):
            break
    return i - 1


def solar_to_lunar(dd, mm, yy, time_zone=TZ):
    day_number = jd_from_date(dd, mm, yy)
    k = math.floor((day_number - 2415021.076998695) / 29.530588853)
    month_start = new_moon_day(k + 1, time_zone)
    if month_start > day_number:
        month_start = new_moon_day(k, time_zone)
    a11 = lunar_month_11(yy, time_zone)
    b11 = a11
    if a11 >= month_start:
        lunar_year = yy
        a11 = lunar_month_11(yy - 1, time_zone)
    else:
        lunar_year = yy + 1
        b11 = lunar_month_11(yy + 1, time_zone)
    lunar_day = day_number - month_start + 1
    diff = math.floor((month_start - a11) / 29)
    lunar_leap = 0
    lunar_month = diff + 11
    if b11 - a11 > 365:
        leap_off = leap_month_offset(a11, time_zone)
        if diff >= leap_off:
            lunar_month = diff + 10
            if diff == leap_off:
                lunar_leap = 1
    if lunar_month > 12:
        lunar_month -= 12
    if lunar_month >= 11 and diff < 4:
        lunar_year -= 1
    return lunar_day, lunar_month, lunar_year, lunar_leap


def lunar_to_solar(lunar_day, lunar_month, lunar_year, lunar_leap, time_zone=TZ):
    if lunar_month < 11:
        a11 = lunar_month_11(lunar_year - 1, time_zone)
        b11 = lunar_month_11(lunar_year, time_zone)
    else:
        a11 = lunar_month_11(lunar_year, time_zone)
        b11 = lunar_month_11(lunar_year + 1, time_zone)
    k = math.floor(0.5 + (a11 - 2415021.076998695) / 29.530588853)
    off = lunar_month - 11
    if off < 0:
        off += 12
    if b11 - a11 > 365:
        leap_off = leap_month_offset(a11, time_zone)
        leap_month = leap_off - 2
        if leap_month < 0:
            leap_month += 12
        if lunar_leap != 0 and lunar_month != leap_month:
            return None
        elif lunar_leap != 0 or off >= leap_off:
            off += 1
    month_start = new_moon_day(k + off, time_zone)
    return jd_to_date(month_start + lunar_day - 1)


CAN = ["Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"]
CHI = ["Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"]


def day_ganzhi(jd):
    return CAN[(jd + 9) % 10] + " " + CHI[(jd + 1) % 12]


def is_leap(lunar_month, lunar_leap):
    return lunar_leap == 1


def month_length(month_start_jd, time_zone=TZ):
    k = math.floor((month_start_jd - 2415021.076998695) / 29.530588853 + 0.5)
    nxt = new_moon_day(k + 1, time_zone)
    return nxt - month_start_jd


ANCHORS = [
    # (solar y, m, d, lunar day, lunar month, lunar year, leap)
    (2023, 1, 22, 1, 1, 2023, 0),
    (2024, 2, 10, 1, 1, 2024, 0),
    (2025, 1, 29, 1, 1, 2025, 0),
    (2026, 2, 17, 1, 1, 2026, 0),
    (2024, 9, 17, 15, 8, 2024, 0),   # Trung thu 2024
    (2023, 9, 29, 15, 8, 2023, 0),   # Trung thu 2023
    (2025, 10, 6, 15, 8, 2025, 0),   # Trung thu 2025
    (2024, 4, 18, 10, 3, 2024, 0),   # Giỗ Tổ 2024
    (2025, 4, 7, 10, 3, 2025, 0),    # Giỗ Tổ 2025
    (2024, 12, 31, 1, 12, 2024, 0),
    (2023, 1, 21, 30, 12, 2022, 0),  # last day of Quý Mão year 2022
    (2023, 3, 21, 1, 2, 2023, 0),    # 1/2/2023
    (2023, 4, 22, 3, 3, 2023, 0),    # Tết Hàn Thực 2023
    (2023, 5, 20, 1, 2, 2023, 1),    # 2023 has leap month 2
    (2023, 6, 22, 5, 5, 2023, 0),    # Tết Đoan Ngọ 2023
    (2025, 7, 25, 1, 6, 2025, 1),    # 2025 has leap month 6
    (2020, 5, 24, 1, 4, 2020, 1),    # 2020 has leap month 4
]


def main():
    failures = 0
    print("== Anchor check ==")
    for (y, m, d, ld, lm, ly, leap) in ANCHORS:
        got = solar_to_lunar(d, m, y)
        ok = got == (ld, lm, ly, leap)
        failures += 0 if ok else 1
        print(f"{d:02d}/{m:02d}/{y}: got {got} expect {(ld, lm, ly, leap)} {'OK' if ok else 'FAIL'}")

    print("\n== Round trip 1900-2100 ==")
    bad = 0
    total = 0
    for y in range(1900, 2101):
        for m in range(1, 13):
            for d in (1, 15, 28):
                total += 1
                ld, lm, ly, leap = solar_to_lunar(d, m, y)
                back = lunar_to_solar(ld, lm, ly, leap)
                if back != (d, m, y):
                    bad += 1
                    if bad < 10:
                        print("roundtrip fail", d, m, y, (ld, lm, ly, leap), back)
    print(f"roundtrip failures: {bad}/{total}")
    failures += bad

    print("\n== Month length / leap distribution ==")
    for y in (2023, 2025, 2020, 2033):
        for m, leap in ((1, 0), (2, 1), (6, 1), (12, 0)):
            r = lunar_to_solar(1, m, y, leap)
            if r is None:
                continue
            jd = jd_from_date(r[0], r[1], r[2])
            print(f"year {y} month {m}{' leap' if leap else ''}: start {r[0]:02d}/{r[1]:02d}/{r[2]} length {month_length(jd)}")

    print("\n== Day Can Chi spot check ==")
    for (y, m, d) in ((2024, 2, 10), (2025, 1, 29), (2000, 1, 1), (2026, 2, 17)):
        print(f"{d:02d}/{m:02d}/{y} = {day_ganzhi(jd_from_date(d, m, y))}")

    print("\n== Tiết khí spot check ==")
    TERMS = ["Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
             "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
             "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
             "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập"]
    for (y, m, d) in ((2024, 2, 5), (2024, 3, 20), (2024, 6, 21), (2024, 12, 22), (2025, 2, 4)):
        idx = solar_term_index_24(jd_from_date(d, m, y), TZ)
        print(f"{d:02d}/{m:02d}/{y} -> {TERMS[idx]}")

    print("\n== Known historic day Can Chi ==")
    for (y, m, d, expect) in ((1945, 9, 2, "Canh Thìn"),):
        got = day_ganzhi(jd_from_date(d, m, y))
        print(f"{d:02d}/{m:02d}/{y} -> {got} (expected {expect}) {'OK' if got == expect else 'FAIL'}")

    print("\nRESULT:", "PASS" if failures == 0 else f"{failures} FAILURES")


if __name__ == "__main__":
    main()
