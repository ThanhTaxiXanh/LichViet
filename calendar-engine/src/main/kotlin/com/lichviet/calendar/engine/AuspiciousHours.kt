package com.lichviet.calendar.engine

/** One of the 12 double hours (gio dia chi) of a day. */
data class HourBranch(
    val branchIndex: Int,
    val branchName: String,
    val startHour: Int,
    val endHour: Int,
    val deity: String,
    val isAuspicious: Boolean,
) {
    /** Hour range label, e.g. "23:00 - 01:00". */
    val rangeLabel: String
        get() = "${startHour.toString().padStart(2, '0')}:00 - ${endHour.toString().padStart(2, '0')}:00"
}

/**
 * Gio hoang dao (auspicious hours).
 *
 * Rule used (documented in docs/specifications/FEATURES.md): the 12 deities
 * rotate in the fixed order Thanh Long, Minh Duong, Thien Hinh, Chu Tuoc,
 * Kim Quy, Bao Quang, Bach Ho, Ngoc Duong, Thien Lao, Huyen Vu, Tu Menh,
 * Cau Tran. Thanh Long starts at branch (8 + 2 * (dayBranch mod 6)) mod 12.
 * The auspicious deities are Thanh Long, Minh Duong, Kim Quy, Bao Quang,
 * Ngoc Duong and Tu Menh.
 */
object AuspiciousHours {
    val deities = listOf(
        "Thanh Long", "Minh Đường", "Thiên Hình", "Chu Tước", "Kim Quỹ", "Bảo Quang",
        "Bạch Hổ", "Ngọc Đường", "Thiên Lao", "Huyền Vũ", "Tư Mệnh", "Câu Trần",
    )
    private val auspiciousDeityIndices = setOf(0, 1, 4, 5, 7, 10)

    /** Hour range of a branch: Ty 23-01, Suu 01-03, ... Hoi 21-23. */
    fun startHourOf(branchIndex: Int): Int = (branchIndex * 2 + 23) % 24
    fun endHourOf(branchIndex: Int): Int = (branchIndex * 2 + 1) % 24

    /** All 12 hours of a day, ordered from Ty to Hoi. */
    fun hoursOfDay(dayBranchIndex: Int): List<HourBranch> {
        val start = (8 + 2 * (dayBranchIndex % 6)) % 12
        return (0 until 12).map { branch ->
            val deityIndex = ((branch - start) % 12 + 12) % 12
            HourBranch(
                branchIndex = branch,
                branchName = Ganzhi.branches[branch],
                startHour = startHourOf(branch),
                endHour = endHourOf(branch),
                deity = deities[deityIndex],
                isAuspicious = deityIndex in auspiciousDeityIndices,
            )
        }
    }

    /** Branch index of a clock time. 23:00-00:59 is Ty. */
    fun branchOfHour(hour: Int): Int = ((hour + 1) / 2) % 12

    /** Hour branch that contains the given local time. */
    fun hourAt(dayBranchIndex: Int, hour: Int): HourBranch =
        hoursOfDay(dayBranchIndex).first { it.branchIndex == branchOfHour(hour) }

    /** Next auspicious hour strictly after [hour] (wraps to the next day). */
    fun nextAuspiciousHour(dayBranchIndex: Int, hour: Int): HourBranch {
        val hours = hoursOfDay(dayBranchIndex)
        val current = branchOfHour(hour)
        for (offset in 1..12) {
            val candidate = hours[(current + offset) % 12]
            if (candidate.isAuspicious) return candidate
        }
        return hours.first { it.isAuspicious }
    }
}
