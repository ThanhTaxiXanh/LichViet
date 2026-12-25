package com.lichviet.calendar.engine

/** Heavenly stem and earthly branch helpers (Can Chi). */
object Ganzhi {
    val stems = listOf("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
    val branches = listOf("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất", "Hợi")
    val animals = listOf(
        "Chuột", "Trâu", "Hổ", "Mèo", "Rồng", "Rắn",
        "Ngựa", "Dê", "Khỉ", "Gà", "Chó", "Lợn",
    )

    private val napAmNames = listOf(
        "Hải Trung Kim", "Lư Trung Hỏa", "Đại Lâm Mộc", "Lộ Bàng Thổ", "Kiếm Phong Kim",
        "Sơn Đầu Hỏa", "Giáng Hạ Thủy", "Thành Đầu Thổ", "Bạch Lạp Kim", "Dương Liễu Mộc",
        "Tuyền Trung Thủy", "Ốc Thượng Thổ", "Tích Lịch Hỏa", "Tùng Bách Mộc", "Trường Lưu Thủy",
        "Sa Trung Kim", "Sơn Hạ Hỏa", "Bình Địa Mộc", "Bích Thượng Thổ", "Kim Bạch Kim",
        "Phúc Đăng Hỏa", "Thiên Hà Thủy", "Đại Trạch Thổ", "Thoa Xuyến Kim", "Tang Đố Mộc",
        "Đại Khê Thủy", "Sa Trung Thổ", "Thiên Thượng Hỏa", "Thạch Lựu Mộc", "Đại Hải Thủy",
    )

    private val napAmElements = listOf(
        "Kim", "Hỏa", "Mộc", "Thổ", "Kim",
        "Hỏa", "Thủy", "Thổ", "Kim", "Mộc",
        "Thủy", "Thổ", "Hỏa", "Mộc", "Thủy",
        "Kim", "Hỏa", "Mộc", "Thổ", "Kim",
        "Hỏa", "Thủy", "Thổ", "Kim", "Mộc",
        "Thủy", "Thổ", "Hỏa", "Mộc", "Thủy",
    )

    private val sexagenaryIndex = IntArray(120) { -1 }.also { table ->
        for (i in 0 until 60) table[(i % 10) * 12 + (i % 12)] = i
    }

    /**
     * Index in the 60 year cycle for a stem/branch pair.
     * Yin stems pair with yin branches only; invalid pairs return -1.
     */
    fun sexagenaryIndex(stemIndex: Int, branchIndex: Int): Int =
        sexagenaryIndex[(stemIndex % 10) * 12 + (branchIndex % 12)]

    fun dayStemIndex(julianDay: Int): Int = (julianDay + 9) % 10
    fun dayBranchIndex(julianDay: Int): Int = (julianDay + 1) % 12

    fun dayCanChi(julianDay: Int): String =
        "${stems[dayStemIndex(julianDay)]} ${branches[dayBranchIndex(julianDay)]}"

    fun yearStemIndex(lunarYear: Int): Int = (lunarYear + 6) % 10
    fun yearBranchIndex(lunarYear: Int): Int = (lunarYear + 8) % 12

    fun yearCanChi(lunarYear: Int): String =
        "${stems[yearStemIndex(lunarYear)]} ${branches[yearBranchIndex(lunarYear)]}"

    fun yearAnimal(lunarYear: Int): String = animals[yearBranchIndex(lunarYear)]

    /** Month can chi: month 1 of a Giáp year is Bính Dần. */
    fun monthCanChi(lunarMonth: Int, lunarYear: Int): String {
        val stem = (yearStemIndex(lunarYear) * 2 + lunarMonth + 1) % 10
        val branch = (lunarMonth + 1) % 12
        return "${stems[stem]} ${branches[branch]}"
    }

    /** Hour can chi: hour branch index from 0 (Tý) to 11 (Hợi). */
    fun hourCanChi(dayStemIndex: Int, hourBranchIndex: Int): String {
        val stem = (dayStemIndex * 2 + hourBranchIndex) % 10
        return "${stems[stem]} ${branches[hourBranchIndex]}"
    }

    /** Sexagenary index of the lunar year (position in the 60 year cycle). */
    fun yearCycleIndex(lunarYear: Int): Int {
        var index = (lunarYear - 4) % 60
        if (index < 0) index += 60
        return index
    }

    fun napAmName(lunarYear: Int): String = napAmNames[yearCycleIndex(lunarYear) / 2]
    fun napAmElement(lunarYear: Int): String = napAmElements[yearCycleIndex(lunarYear) / 2]

    /** Tam hop group (4 groups of 3 branches: Ty-Thin-Than, Suu-Ty-Dau, Dan-Ngo-Tuat, Mao-Mui-Hoi). */
    fun tamHop(branchIndex: Int): List<String> {
        val group = branchIndex % 4
        return listOf(branches[group], branches[group + 4], branches[group + 8])
    }

    /** Luc hop pair (six harmonious pairs). */
    fun lucHop(branchIndex: Int): String = branches[(13 - branchIndex) % 12]

    /** Luc xung (opposite branch). */
    fun lucXung(branchIndex: Int): String = branches[(branchIndex + 6) % 12]

    /** Luc hai (six harming pairs). */
    fun lucHai(branchIndex: Int): String {
        val partner = intArrayOf(7, 6, 5, 4, 3, 2, 1, 0, 11, 10, 9, 8)
        return branches[partner[branchIndex % 12]]
    }

    fun branchIndex(name: String): Int = branches.indexOf(name)
}
