package com.lichviet.calendar.engine

/** The 24 solar terms (tiet khi). */
object SolarTerm {
    /** Index 0 is Xuan phan (sun at 0 degrees). */
    val names = listOf(
        "Xuân phân", "Thanh minh", "Cốc vũ", "Lập hạ", "Tiểu mãn", "Mang chủng",
        "Hạ chí", "Tiểu thử", "Đại thử", "Lập thu", "Xử thử", "Bạch lộ",
        "Thu phân", "Hàn lộ", "Sương giáng", "Lập đông", "Tiểu tuyết", "Đại tuyết",
        "Đông chí", "Tiểu hàn", "Đại hàn", "Lập xuân", "Vũ thủy", "Kinh trập",
    )

    /** Solar term in effect on a solar date. */
    fun of(solar: SolarDate): String = names[Astronomy.solarTermIndex(solar.julianDay)]

    /** Solar term index (0..23) in effect on a solar date. */
    fun indexOf(solar: SolarDate): Int = Astronomy.solarTermIndex(solar.julianDay)

    /** Solar term index of a Julian Day Number. */
    fun indexOfJulianDay(julianDay: Int): Int = Astronomy.solarTermIndex(julianDay)
}
