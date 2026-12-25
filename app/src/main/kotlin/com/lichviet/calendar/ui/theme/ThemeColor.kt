package com.lichviet.calendar.ui.theme

import androidx.compose.ui.graphics.Color

/**
 * The eight theme colours of LichViet. Each colour is applied to the bottom
 * navigation, buttons, the selected date, cards, dialogs and the widget.
 */
enum class ThemeColorKey(
    val label: String,
    val lightPrimary: Long,
    val lightContainer: Long,
    val darkPrimary: Long,
    val darkContainer: Long,
) {
    RED("Đỏ son", 0xFFB3261E, 0xFFF9DEDC, 0xFFFFB4AB, 0xFF6E1812),
    AMBER("Hổ phách", 0xFF9A6100, 0xFFFFE0B2, 0xFFFFB95C, 0xFF5C3A00),
    LOTUS_PINK("Hồng sen", 0xFFB03A61, 0xFFFBD9E4, 0xFFFFB0C8, 0xFF6B1636),
    HUE_PURPLE("Tím Huế", 0xFF6A4C93, 0xFFE9DDFF, 0xFFCFBCFF, 0xFF3B2159),
    BLUE("Xanh lam", 0xFF1B5E9B, 0xFFD6E4F7, 0xFFA3C9F2, 0xFF0D3559),
    JADE("Xanh ngọc", 0xFF0F6B4F, 0xFFD2EBE0, 0xFF7CD6B4, 0xFF04382A),
    BAMBOO("Xanh trúc", 0xFF3F6B2E, 0xFFDDEBCF, 0xFFA7D68C, 0xFF1E3513),
    EARTH("Nâu trầm", 0xFF6B4B34, 0xFFF0E0D4, 0xFFD8B79E, 0xFF3A2418),
    ;

    val primary: Color
        get() = Color(lightPrimary)

    val container: Color
        get() = Color(lightContainer)
}

/** Accent colours that derive from the main colour so every screen stays consistent. */
object ThemePalette {
    fun primary(key: ThemeColorKey, dark: Boolean): Color =
        Color(if (dark) key.darkPrimary else key.lightPrimary)

    fun primaryContainer(key: ThemeColorKey, dark: Boolean): Color =
        Color(if (dark) key.darkContainer else key.lightContainer)

    fun onPrimaryContainer(key: ThemeColorKey, dark: Boolean): Color =
        Color(if (dark) key.darkPrimary else key.darkContainer)
}
