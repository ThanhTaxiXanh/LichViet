#!/usr/bin/env python3
"""Reference implementation of the LichViet lunar calendar (UTC+7).

Used to validate the Kotlin engine in calendar-engine. Algorithm:
- New moon: Meeus "Astronomical Algorithms" ch. 49 (phases of the Moon) with
  the planetary correction terms, deltaT from a polynomial fit.
- Sun longitude: low precision solar position (mean elements + equation of center).
- Lunar month 11 anchors on the winter solstice (dong chi), as in the
  Vietnamese/Chinese lunisolar calendar rules.
- The leap month is the month without a trung khi (30 degree solar term) in a
  13 month lunar year.
"""
import math

PI = math.pi
TZ = 7.0
SYNODIC = 29.530588853

CAN = ["Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý"]
CHI = ["Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi"]

TERMS_24 = [
    "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
    "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
    "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
    "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập",
]


# ---------------------------------------------------------------- date <-> jd
def jd_from_date(dd, mm, yy):
    a = (14 - mm) // 12
    y = yy + 4800 - a
    m = mm + 12 * a - 3
    jd = dd + (153 * m + 2) // 5 + 365 * y + y // 4 - y // 100 + y // 400 - 32045
    if jd < 2299161:
        jd = dd + (153 * m + 2) // 5 + 365 * y + y // 4 - 32083
    return jd


def jd_to_date(jd):
    jd = int(math.floor(jd + 0.5))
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


# ------------------------------------------------------------------- astronomy
def delta_t_days(year):
    """Espenak-Meeus polynomial, returns days."""
    y = year
    if y < 1900:
        t = y - 1860
        return (7.62 + 0.5737 * t - 0.251754 * t ** 2 + 0.01680668 * t ** 3
                - 0.0004473624 * t ** 4 + t ** 5 / 233174.0) / 86400.0
    if y < 1920:
        t = y - 1900
        return (-2.79 + 1.494119 * t - 0.0598939 * t ** 2 + 0.0061966 * t ** 3
                - 0.000197 * t ** 4) / 86400.0
    if y < 1941:
        t = y - 1920
        return (21.20 + 0.84493 * t - 0.076100 * t ** 2 + 0.0020936 * t ** 3) / 86400.0
    if y < 1961:
        t = y - 1950
        return (29.07 + 0.407 * t - t ** 2 / 233.0 + t ** 3 / 2547.0) / 86400.0
    if y < 1986:
        t = y - 1975
        return (45.45 + 1.067 * t - t ** 2 / 260.0 - t ** 3 / 718.0) / 86400.0
    if y < 2005:
        t = y - 2000
        return (63.86 + 0.3345 * t - 0.060374 * t ** 2 + 0.0017275 * t ** 3
                + 0.000651814 * t ** 4 + 0.00002373599 * t ** 5) / 86400.0
    if y < 2050:
        t = y - 2000
        return (62.92 + 0.32217 * t + 0.005589 * t ** 2) / 86400.0
    u = (y - 1820) / 100.0
    return (-20.0 + 32.0 * u ** 2 - 0.5628 * (2150 - y)) / 86400.0


def new_moon_jde(k):
    """Julian Ephemeris Day of the k-th new moon, with Meeus corrections."""
    t = k / 1236.85
    t2, t3, t4 = t * t, t * t * t, t ** 4
    jde = (2451550.09766 + 29.530588861 * k + 0.00015437 * t2
           - 0.000000150 * t3 + 0.00000000073 * t4)
    e = 1.0 - 0.002516 * t - 0.0000074 * t2
    m = 2.5534 + 29.10535670 * k - 0.0000014 * t2 - 0.00000011 * t3
    mp = 201.5643 + 385.81693528 * k + 0.0107582 * t2 + 0.00001238 * t3 - 0.000000058 * t4
    f = 160.7108 + 390.67050284 * k - 0.0016118 * t2 - 0.00000227 * t3 + 0.000000011 * t4
    om = 124.7746 - 1.56375588 * k + 0.0020672 * t2 + 0.00000215 * t3
    dr = PI / 180.0

    c = -0.40720 * math.sin(mp * dr)
    c += 0.17241 * e * math.sin(m * dr)
    c += 0.01608 * math.sin(2 * mp * dr)
    c += 0.01039 * math.sin(2 * f * dr)
    c += 0.00739 * e * math.sin((mp - m) * dr)
    c -= 0.00514 * e * math.sin((mp + m) * dr)
    c += 0.00208 * e * e * math.sin(2 * m * dr)
    c -= 0.00111 * math.sin((mp - 2 * f) * dr)
    c -= 0.00057 * math.sin((mp + 2 * f) * dr)
    c += 0.00056 * e * math.sin((2 * mp + m) * dr)
    c -= 0.00042 * math.sin(3 * mp * dr)
    c += 0.00042 * e * math.sin((m + 2 * f) * dr)
    c += 0.00038 * e * math.sin((m - 2 * f) * dr)
    c -= 0.00024 * e * math.sin((2 * mp - m) * dr)
    c -= 0.00017 * math.sin(om * dr)
    c -= 0.00007 * math.sin((mp + 2 * m) * dr)
    c += 0.00004 * math.sin((2 * mp - 2 * f) * dr)
    c += 0.00004 * math.sin(3 * m * dr)
    c += 0.00003 * math.sin((mp + m - 2 * f) * dr)
    c += 0.00003 * math.sin((2 * mp + 2 * f) * dr)
    c -= 0.00003 * math.sin((mp + m + 2 * f) * dr)
    c += 0.00003 * math.sin((mp - m + 2 * f) * dr)
    c -= 0.00002 * math.sin((mp - m - 2 * f) * dr)
    c -= 0.00002 * math.sin((3 * mp + m) * dr)
    c += 0.00002 * math.sin(4 * mp * dr)

    a = [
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
    ]
    p = [0.000325, 0.000165, 0.000164, 0.000126, 0.000110, 0.000062, 0.000060,
         0.000056, 0.000047, 0.000042, 0.000040, 0.000037, 0.000035, 0.000023]
    for ang, coef in zip(a, p):
        c += coef * math.sin(ang * dr)
    return jde + c


def new_moon_jd(k):
    """Julian Day (UT) of the k-th new moon."""
    jde = new_moon_jde(k)
    # jde -> year for deltaT
    year = 2000.0 + (jde - 2451545.0) / 365.25
    return jde - delta_t_days(year)


def new_moon_day(k):
    """Local (UTC+7) day number of the k-th new moon; jd at 12:00 local."""
    jd_ut = new_moon_jd(k)
    return int(math.floor(jd_ut + 0.5 + TZ / 24.0))


def sun_longitude(jd):
    """Apparent solar longitude in radians at Julian Day jd (UT)."""
    t = (jd - 2451545.0) / 36525.0
    t2 = t * t
    dr = PI / 180.0
    m = 357.5291 + 35999.0503 * t - 0.0001559 * t2 - 0.00000048 * t * t2
    l0 = 280.46645 + 36000.76983 * t + 0.0003032 * t2
    dl = (1.9146 - 0.004817 * t - 0.000014 * t2) * math.sin(m * dr)
    dl += (0.019993 - 0.000101 * t) * math.sin(2 * m * dr) + 0.00029 * math.sin(3 * m * dr)
    l = (l0 + dl) * dr
    l -= 2 * PI * math.floor(l / (2 * PI))
    return l


def sun_longitude_local(day_number, hour=12.0):
    """Solar longitude at a local (UTC+7) day and hour."""
    return sun_longitude(day_number - 0.5 + hour / 24.0 - TZ / 24.0)


def next_term_jd(day_number):
    """Julian Day (local) of the next 30 degree solar term after local midnight."""
    start = day_number - 0.5 - TZ / 24.0
    l0 = sun_longitude(start) * 180.0 / PI
    target = (math.floor(l0 / 30.0) + 1) * 30.0

    def unwrapped(jd):
        deg = sun_longitude(jd) * 180.0 / PI
        while deg < l0 - 180.0:
            deg += 360.0
        while deg > l0 + 180.0:
            deg -= 360.0
        return deg

    lo, hi = start, start + 35.0
    for _ in range(64):
        mid = (lo + hi) / 2.0
        if unwrapped(mid) < target:
            lo = mid
        else:
            hi = mid
    return hi


def term_index_24(day_number):
    """24 tiet khi index for a local day (0 = Xuan phan)."""
    l = sun_longitude_local(day_number, 24.0) * 180.0 / PI
    return int(math.floor(l / 15.0)) % 24


def zhongqi_index(day_number):
    """12 zhongqi index for a local day (0 = Xuan phan, every 30 degrees)."""
    l = sun_longitude_local(day_number, 24.0) * 180.0 / PI
    return int(math.floor(l / 30.0)) % 12


def month_has_zhongqi(start_day, end_day):
    """True when a 30 degree solar term starts on one of the days of the month."""
    prev = zhongqi_index(start_day - 1)
    for day in range(start_day, end_day):
        cur = zhongqi_index(day)
        if cur != prev:
            return True
        prev = cur
    return False


# --------------------------------------------------------------- lunar months
def dong_chi_day(solar_year):
    """Local day on which the sun reaches 270 degrees (December solstice)."""
    start = jd_from_date(14, 12, solar_year)
    for day in range(start, start + 14):
        if zhongqi_index(day) == 9 and zhongqi_index(day - 1) == 8:
            return day
    return jd_from_date(22, 12, solar_year)


def month11_start(solar_year):
    """New moon day that starts the month containing the December solstice."""
    solstice = dong_chi_day(solar_year)
    k = int(math.floor((solstice - 2451550.09766) / SYNODIC))
    nm = new_moon_day(k)
    while nm > solstice:
        k -= 1
        nm = new_moon_day(k)
    while new_moon_day(k + 1) <= solstice:
        k += 1
        nm = new_moon_day(k)
    return nm



_cache = {}


def build_year(lunar_year):
    """Months of a lunar year, from month 11 of year-1 to month 11 of year."""
    if lunar_year in _cache:
        return _cache[lunar_year]
    start = month11_start(lunar_year - 1)
    end = month11_start(lunar_year)
    starts = []
    jd = start
    while jd < end:
        starts.append(jd)
        k = int(round((jd - 2451550.09766) / SYNODIC))
        while new_moon_day(k + 1) <= jd:
            k += 1
        while new_moon_day(k) > jd:
            k -= 1
        jd = new_moon_day(k + 1)
    starts.append(end)

    months = []
    count = len(starts) - 1
    leap_index = -1
    if count == 13:
        for i in range(13):
            if not month_has_zhongqi(starts[i], starts[i + 1]):
                leap_index = i
                break
    number = 11
    for i in range(count):
        is_leap = (i == leap_index)
        if i > 0:
            if is_leap:
                pass  # repeats the previous number
            else:
                number = number % 12 + 1
        months.append({
            "start": starts[i],
            "end": starts[i + 1],
            "month": number,
            "leap": is_leap,
        })
    # a leap month keeps the number of the month before it
    if leap_index > 0:
        months[leap_index]["month"] = months[leap_index - 1]["month"]
    # months before the month numbered 1 belong to the previous lunar year
    first_one = 0
    for i, mo in enumerate(months):
        if mo["month"] == 1 and not mo["leap"]:
            first_one = i
            break
    for i, mo in enumerate(months):
        mo["year"] = lunar_year - 1 if i < first_one else lunar_year
    _cache[lunar_year] = months
    return months


def months_of_date(day_number):
    y = jd_to_date(day_number)[2]
    for ly in (y - 1, y, y + 1):
        months = build_year(ly)
        if months[0]["start"] <= day_number < months[-1]["end"]:
            return months
    raise ValueError("no month for jd %d" % day_number)


def solar_to_lunar(dd, mm, yy):
    jd = jd_from_date(dd, mm, yy)
    for mo in months_of_date(jd):
        if mo["start"] <= jd < mo["end"]:
            return jd - mo["start"] + 1, mo["month"], mo["year"], 1 if mo["leap"] else 0
    raise ValueError("no month")


def find_month(lunar_month, lunar_year, lunar_leap):
    for ly in (lunar_year, lunar_year + 1):
        for mo in build_year(ly):
            if (mo["month"] == lunar_month and mo["year"] == lunar_year
                    and bool(mo["leap"]) == bool(lunar_leap)):
                return mo
    return None


def lunar_to_solar(lunar_day, lunar_month, lunar_year, lunar_leap):
    mo = find_month(lunar_month, lunar_year, lunar_leap)
    if mo is None or lunar_day < 1 or mo["start"] + lunar_day - 1 >= mo["end"]:
        return None
    return jd_to_date(mo["start"] + lunar_day - 1)


def month_length(lunar_month, lunar_year, lunar_leap=0):
    mo = find_month(lunar_month, lunar_year, lunar_leap)
    return 0 if mo is None else mo["end"] - mo["start"]


def leap_month_of_year(lunar_year):
    for ly in (lunar_year, lunar_year + 1):
        for mo in build_year(ly):
            if mo["leap"] and mo["year"] == lunar_year:
                return mo["month"]
    return 0


# ------------------------------------------------------------------- can chi
def day_ganzhi(jd):
    return CAN[(jd + 9) % 10], CHI[(jd + 1) % 12]


def year_ganzhi(year):
    return CAN[(year + 6) % 10], CHI[(year + 8) % 12]


def month_ganzhi(lunar_month, lunar_year):
    can_year = (lunar_year + 6) % 10
    return CAN[(can_year * 2 + lunar_month + 1) % 10], CHI[(lunar_month + 1) % 12]


def main():
    fails = 0

    def check(label, got, exp):
        nonlocal fails
        ok = got == exp
        if not ok:
            fails += 1
        print(f"{label:44s} got={got} exp={exp} {'OK' if ok else 'FAIL'}")

    print("== solar -> lunar (reference sites) ==")
    check("01/02/2024", solar_to_lunar(1, 2, 2024), (22, 12, 2023, 0))
    check("09/02/2024", solar_to_lunar(9, 2, 2024), (30, 12, 2023, 0))
    check("10/02/2024", solar_to_lunar(10, 2, 2024), (1, 1, 2024, 0))
    check("24/02/2024", solar_to_lunar(24, 2, 2024), (15, 1, 2024, 0))
    check("10/03/2024", solar_to_lunar(10, 3, 2024), (1, 2, 2024, 0))
    check("09/04/2024", solar_to_lunar(9, 4, 2024), (1, 3, 2024, 0))
    check("11/04/2024", solar_to_lunar(11, 4, 2024), (3, 3, 2024, 0))
    check("17/09/2024", solar_to_lunar(17, 9, 2024), (15, 8, 2024, 0))
    check("25/12/2026", solar_to_lunar(25, 12, 2026), (17, 11, 2026, 0))
    check("26/12/2026", solar_to_lunar(26, 12, 2026), (18, 11, 2026, 0))

    print("\n== Tet (mung 1 thang Gieng) ==")
    for y, d in [(2014, (31, 1)), (2015, (19, 2)), (2016, (8, 2)), (2017, (28, 1)),
                 (2018, (16, 2)), (2019, (5, 2)), (2020, (25, 1)), (2021, (12, 2)),
                 (2022, (1, 2)), (2023, (22, 1)), (2024, (10, 2)), (2025, (29, 1)),
                 (2026, (17, 2)), (2027, (6, 2)), (2028, (26, 1)), (2029, (13, 2)),
                 (2030, (2, 2))]:  # VN and CN diverge in 2030
        check(f"Tet {y}", lunar_to_solar(1, 1, y, 0), (d[0], d[1], y))

    print("\n== leap months ==")
    check("leap month 2020", leap_month_of_year(2020), 4)
    check("leap month 2023", leap_month_of_year(2023), 2)
    check("leap month 2025", leap_month_of_year(2025), 6)
    check("leap month 2017", leap_month_of_year(2017), 6)
    check("leap month 2014", leap_month_of_year(2014), 9)
    check("leap month 2012", leap_month_of_year(2012), 4)
    check("1/4 nhuan 2020", lunar_to_solar(1, 4, 2020, 1), (23, 5, 2020))
    check("1/2 nhuan 2023", lunar_to_solar(1, 2, 2023, 1), (22, 3, 2023))
    check("1/6 nhuan 2025", lunar_to_solar(1, 6, 2025, 1), (25, 7, 2025))
    check("1/2 2023", lunar_to_solar(1, 2, 2023, 0), (20, 2, 2023))

    print("\n== month lengths ==")
    for (m, y, lp, exp) in [(1, 2024, 0, 29), (2, 2024, 0, 30), (12, 2024, 0, 29),
                            (1, 2025, 0, 30), (6, 2025, 1, 29)]:
        check(f"len {m}{'n' if lp else ''}/{y}", month_length(m, y, lp), exp)

    print("\n== tiet khi (24) ==")
    for (y, m, d, exp) in [(2024, 2, 4, "Lập xuân"), (2024, 2, 19, "Vũ thủy"),
                           (2024, 3, 20, "Xuân phân"), (2024, 6, 21, "Hạ chí"),
                           (2024, 12, 21, "Đông chí"), (2026, 12, 25, "Đông chí")]:
        check(f"{d:02d}/{m:02d}/{y}", TERMS_24[term_index_24(jd_from_date(d, m, y))], exp)

    print("\n== day can chi ==")
    for (y, m, d, exp) in [(2024, 2, 10, ("Giáp", "Thìn")), (2026, 12, 25, ("Quý", "Dậu")),
                           (2026, 12, 26, ("Giáp", "Tuất")), (2000, 3, 1, ("Mậu", "Ngọ")),
                           (2024, 2, 1, ("Ất", "Mùi"))]:
        check(f"{d:02d}/{m:02d}/{y}", day_ganzhi(jd_from_date(d, m, y)), exp)

    print("\n== round trip 1900-2100 ==")
    bad = 0
    for y in range(1900, 2101):
        for m in range(1, 13):
            for d in (1, 13, 25):
                ld, lm, ly, lp = solar_to_lunar(d, m, y)
                if lunar_to_solar(ld, lm, ly, lp) != (d, m, y):
                    bad += 1
    check("round trip failures", bad, 0)

    print("\n== 13 month years ==")
    leap_years = [y for y in range(1900, 2101) if leap_month_of_year(y) > 0]
    print("leap years 1900-2100:", len(leap_years))
    check("leap months 1900-1930",
          [leap_month_of_year(y) for y in range(1900, 1931)],
          [8, 0, 0, 5, 0, 0, 4, 0, 0, 2, 0, 6, 0, 0, 5, 0, 0, 3, 0, 7, 0, 0, 6,
           0, 0, 4, 0, 0, 2, 0, 6])
    check("leap month 2033 starts", lunar_to_solar(1, 11, 2033, 1), (22, 12, 2033))

    print("\nRESULT:", "PASS" if fails == 0 else f"{fails} FAILURES")


if __name__ == "__main__":
    main()
