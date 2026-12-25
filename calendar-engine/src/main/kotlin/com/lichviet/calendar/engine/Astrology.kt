package com.lichviet.calendar.engine

/** Astrology profile of a birth year. */
data class AgeProfile(
    val lunarBirthYear: Int,
    val canChi: String,
    val animal: String,
    val napAm: String,
    val element: String,
    val tamHop: List<String>,
    val lucHop: String,
    val xung: String,
    val hai: String,
    val ageThisYear: Int,
) {
    /** List of years with the same Can Chi in the future (dung han). */
    fun sameCanChiYears(fromYear: Int, count: Int = 3): List<Int> =
        (fromYear until fromYear + 60).filter { (it - lunarBirthYear) % 60 == 0 }.take(count)
}

/**
 * Age and phong thuy helpers. The rules follow the standard Vietnamese
 * almanac: tam hop, luc hop, luc xung and luc hai groups over the 12 branches,
 * and nap am (five element) of the birth year.
 */
object Astrology {
    /** Lunar birth year for a solar birthday. People born before Tet belong to the previous lunar year. */
    fun lunarBirthYear(solarBirthday: SolarDate): Int = LunarCalendar.fromSolar(solarBirthday).year

    fun profile(lunarBirthYear: Int, currentLunarYear: Int): AgeProfile {
        val branch = Ganzhi.yearBranchIndex(lunarBirthYear)
        return AgeProfile(
            lunarBirthYear = lunarBirthYear,
            canChi = Ganzhi.yearCanChi(lunarBirthYear),
            animal = Ganzhi.yearAnimal(lunarBirthYear),
            napAm = Ganzhi.napAmName(lunarBirthYear),
            element = Ganzhi.napAmElement(lunarBirthYear),
            tamHop = Ganzhi.tamHop(branch),
            lucHop = Ganzhi.lucHop(branch),
            xung = Ganzhi.lucXung(branch),
            hai = Ganzhi.lucHai(branch),
            ageThisYear = currentLunarYear - lunarBirthYear + 1,
        )
    }
}
