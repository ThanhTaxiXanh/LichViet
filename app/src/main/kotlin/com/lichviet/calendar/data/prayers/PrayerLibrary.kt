package com.lichviet.calendar.data.prayers

import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.engine.VietnameseCalendar

/** Placeholders: {chu_le} (officiant), {dia_chi} (address), {ngay_am}, {nam_can_chi}. */
data class Prayer(
    val id: String,
    val title: String,
    val description: String,
    val whenToUse: String,
    val body: String,
    val category: PrayerCategory,
)

enum class PrayerCategory(val label: String) {
    GIA_TIEN("Gia tiên"),
    LE_TET("Lễ Tết"),
    KHAC("Khác"),
}

/**
 * Vietnamese prayer texts (van khan) for common ceremonies.
 *
 * The texts are traditional folk prayers edited for this app (structure,
 * headings and placeholders). They are stored as data, not inside screens,
 * so they can be searched, printed and updated independently.
 */
object PrayerLibrary {

    private val items: List<Prayer> = listOf(
        Prayer(
            id = "gia_tien_mung_1_ram",
            title = "Văn khấn gia tiên mùng 1 và ngày rằm",
            description = "Bài khấn dâng hương gia tiên vào mùng 1 và ngày rằm hằng tháng.",
            whenToUse = "Mùng 1 và ngày rằm hằng tháng",
            category = PrayerCategory.GIA_TIEN,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
                Kính lạy ngài Bản cảnh Thành hoàng, ngài Bản xứ Thổ địa, ngài Bản gia Táo quân cùng chư vị Tôn thần.
                Kính lạy tổ tiên, ông bà, cha mẹ, hương hồn gia tộc họ {ho}.

                Hôm nay là ngày {ngay_am} năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Thành tâm sửa biện hương hoa phẩm vật, xiêm trà trân soạn, dâng lên trước án.
                Cúi xin chư vị Tôn thần và gia tiên tiền tổ thương xót con cháu, chứng giám lòng thành, thụ hưởng lễ vật, phù hộ độ trì cho toàn gia mạnh khỏe, bình an, vạn sự tốt lành, làm ăn phát đạt, trong nhà êm ấm, ngoài ngõ yên vui.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "gia_tien_gio",
            title = "Văn khấn ngày giỗ",
            description = "Bài khấn dâng lễ ngày giỗ ông bà, cha mẹ trong gia đình.",
            whenToUse = "Ngày giỗ âm lịch của người đã khuất",
            category = PrayerCategory.GIA_TIEN,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy chư vị Tôn thần, ngài Bản cảnh Thành hoàng, ngài Bản gia Táo quân.
                Kính lạy hương hồn ông bà, cha mẹ và các vị gia tiên tiền tổ họ {ho}.

                Hôm nay là ngày {ngay_am} năm {nam_can_chi}, nhằm ngày giỗ của {nguoi_gio}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Nhớ ơn sinh thành dưỡng dục, con cháu sửa biện hương hoa, lễ vật, cơm canh, rượu trà dâng lên trước án.
                Cúi xin hương hồn chứng giám lòng thành, thụ hưởng lễ vật, phù hộ độ trì con cháu bình an, khỏe mạnh, thuận hòa, học hành tiến bộ, làm ăn hanh thông.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "ong_cong_ong_tao",
            title = "Văn khấn ông Công ông Táo",
            description = "Bài khấn tiễn ông Công ông Táo về trời ngày 23 tháng Chạp.",
            whenToUse = "Ngày 23 tháng Chạp âm lịch",
            category = PrayerCategory.LE_TET,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy ngài Đông Trù Tư Mệnh Táo Phủ Thần quân.
                Kính lạy ngài Bản gia Thổ địa, ngài Bản cảnh Thành hoàng cùng chư vị Tôn thần.

                Hôm nay là ngày 23 tháng Chạp năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Sắm sửa hương hoa, cá chép, trầu cau, rượu trà, lễ vật dâng lên trước án.
                Cúi xin ngài thương xót gia chủ, chứng giám lòng thành, thụ hưởng lễ vật, lên chầu Thượng đế, tâu báo việc lành, xin cho gia đình một năm mới an khang, thịnh vượng, trong nhà yên ổn, ngoài ngõ hanh thông.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "giao_thua_ngoai_troi",
            title = "Văn khấn giao thừa ngoài trời",
            description = "Bài khấn giao thừa dâng hương ngoài trời, tiễn năm cũ đón năm mới.",
            whenToUse = "Đêm giao thừa, khấn ngoài trời",
            category = PrayerCategory.LE_TET,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy Đức Hoàng thiên Hậu Thổ chư vị Tôn thần.
                Kính lạy các ngài Ngũ phương, Ngũ hổ, Long mạch, Táo quân và chư vị Tôn thần cai quản trong khu vực này.
                Kính lạy cửu huyền thất tổ, ông bà, cha mẹ, hương hồn gia tộc họ {ho}.

                Hôm nay là đêm giao thừa, thời khắc chuyển sang năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Sửa biện hương hoa, lễ vật, trà rượu, trầu cau dâng lên trước án, cúi xin chư vị Tôn thần và gia tiên chứng giám lòng thành.
                Cúi xin phù hộ cho toàn gia: năm mới bình an, sức khỏe dồi dào, vạn sự cát tường, công việc thuận lợi, gia đạo yên vui, con cháu đoàn tụ.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "gia_tien_mung_1_tet",
            title = "Văn khấn gia tiên mùng 1 Tết",
            description = "Bài khấn gia tiên sáng mùng 1 Tết, cầu năm mới bình an.",
            whenToUse = "Sáng mùng 1 Tết Nguyên Đán",
            category = PrayerCategory.LE_TET,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
                Kính lạy ngài Bản cảnh Thành hoàng, ngài Bản gia Táo quân, ngài Thần linh cai quản trong nhà.
                Kính lạy tổ tiên, ông bà, cha mẹ, hương hồn gia tộc họ {ho}.

                Hôm nay là mùng 1 Tết năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Nhân ngày đầu năm, con cháu dâng nén hương thơm, mâm cỗ, trầu cau, rượu trà lên trước án, kính mời chư vị Tôn thần và gia tiên về dự.
                Cúi xin chứng giám lòng thành, ban cho gia đình một năm mới an khang, thịnh vượng, sức khỏe, đoàn tụ, mọi việc được như ý.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "ram_thang_gieng",
            title = "Văn khấn Rằm tháng Giêng",
            description = "Bài khấn lễ Rằm tháng Giêng, cầu an cho cả năm.",
            whenToUse = "Ngày 15 tháng Giêng âm lịch",
            category = PrayerCategory.LE_TET,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy Hoàng thiên Hậu Thổ chư vị Tôn thần.
                Kính lạy ngài Bản cảnh Thành hoàng, ngài Bản gia Táo quân cùng chư vị Tôn thần.
                Kính lạy tổ tiên, ông bà, cha mẹ, hương hồn gia tộc họ {ho}.

                Hôm nay là ngày Rằm tháng Giêng năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Sắm sửa hương hoa, lễ vật, cơm canh, trầu cau kính dâng trước án.
                Cúi xin chư vị Phật thánh, Tôn thần và gia tiên chứng giám, phù hộ cho toàn gia một năm mới bình an, mạnh khỏe, làm ăn phát đạt, trong nhà hòa thuận, ngoài ngõ hanh thông.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "ram_thang_bay",
            title = "Văn khấn Rằm tháng Bảy (Vu Lan)",
            description = "Bài khấn lễ Vu Lan và cúng cô hồn Rằm tháng Bảy.",
            whenToUse = "Ngày 15 tháng Bảy âm lịch",
            category = PrayerCategory.KHAC,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy Đức Địa Tạng Vương Bồ Tát, Đức Mục Kiền Liên Tôn giả.
                Kính lạy chư vị Tôn thần, ngài Bản gia Táo quân, ngài Bản cảnh Thành hoàng.
                Kính lạy tổ tiên, ông bà, cha mẹ, hương hồn gia tộc họ {ho} và các vong linh cô hồn không nơi nương tựa.

                Hôm nay là ngày Rằm tháng Bảy năm {nam_can_chi}.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Nhân mùa Vu Lan báo hiếu, sắm sửa hương hoa, lễ vật, cháo trắng, gạo, muối dâng lên trước án.
                Cúi xin chư Phật, chư vị Tôn thần và gia tiên chứng giám lòng thành, phù hộ cho cha mẹ hiện tiền khỏe mạnh, người đã khuất được siêu thoát, gia đình bình an, thuận hòa.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
        Prayer(
            id = "thanh_minh",
            title = "Văn khấn Thanh minh",
            description = "Bài khấn khi tảo mộ và sửa sang mộ phần trong tiết Thanh minh.",
            whenToUse = "Tiết Thanh minh (tháng 3 âm lịch)",
            category = PrayerCategory.GIA_TIEN,
            body = """
                Nam mô a di đà Phật (3 lần)

                Kính lạy chín phương trời, mười phương chư Phật, chư Phật mười phương.
                Kính lạy chư vị Tôn thần, ngài Bản cảnh Thành hoàng, ngài Thổ địa cai quản khu mộ.
                Kính lạy tổ tiên, ông bà, cha mẹ, hương hồn gia tộc họ {ho}.

                Hôm nay là ngày {ngay_am} năm {nam_can_chi}, tiết Thanh minh.
                Tín chủ con là {chu_le}, ngụ tại {dia_chi}.
                Con cháu sắm sửa hương hoa, lễ vật, trầu cau ra thăm và sửa sang mộ phần, dâng lên trước mộ.
                Cúi xin chư vị Tôn thần và hương hồn phần mộ chứng giám lòng thành, thụ hưởng lễ vật, phù hộ độ trì con cháu bình an, khỏe mạnh, trong nhà thuận hòa, ngoài đường may mắn.

                Nam mô a di đà Phật (3 lần)
            """.trimIndent(),
        ),
    )

    fun all(): List<Prayer> = items

    fun byId(id: String): Prayer? = items.firstOrNull { it.id == id }

    fun search(query: String): List<Prayer> {
        val q = query.trim()
        if (q.isEmpty()) return items
        return items.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.description.contains(q, ignoreCase = true) ||
                it.body.contains(q, ignoreCase = true) ||
                it.whenToUse.contains(q, ignoreCase = true)
        }
    }

    /** Fill placeholders for a given date and user data. */
    fun render(
        prayer: Prayer,
        officiant: String,
        address: String,
        date: SolarDate,
    ): String {
        val lunar = LunarCalendar.fromSolar(date)
        val dayLabel = "ngày ${lunar.day} tháng ${lunar.month}" +
            if (lunar.isLeapMonth) " nhuận" else ""
        val familyName = officiant.trim().split(" ")
            .lastOrNull { it.isNotBlank() && it[0].isUpperCase() }
            ?.takeIf { it.length > 1 }
            ?: "gia đình"
        return prayer.body
            .replace("{chu_le}", officiant.ifBlank { "................................" })
            .replace("{dia_chi}", address.ifBlank { "................................" })
            .replace("{ngay_am}", dayLabel)
            .replace("{nam_can_chi}", com.lichviet.calendar.engine.Ganzhi.yearCanChi(lunar.year))
            .replace("{ho}", familyName)
            .replace("{nguoi_gio}", "người đã khuất")
    }

    /** Title of a lunar date used in prayers. */
    fun lunarDayLabel(date: SolarDate): String {
        val lunar: LunarDate = LunarCalendar.fromSolar(date)
        return "${lunar.day}/${lunar.month}" + if (lunar.isLeapMonth) " nhuận" else ""
    }

    fun weekdayLabel(date: SolarDate): String = VietnameseCalendar.weekdayLabels[date.dayOfWeek]
}
