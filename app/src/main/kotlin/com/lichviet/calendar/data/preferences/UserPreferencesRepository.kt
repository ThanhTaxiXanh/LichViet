package com.lichviet.calendar.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.lichviet.calendar.ui.theme.ThemeColorKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "lichviet_settings")

enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** Where the app opens. */
enum class StartTab(val index: Int, val label: String) {
    TODAY(0, "Hôm nay"),
    CALENDAR(1, "Lịch"),
    WEATHER(2, "Thời tiết"),
    EVENTS(3, "Sự kiện");
}

data class UserSettings(
    val themeColor: ThemeColorKey = ThemeColorKey.JADE,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val weekStartsOnMonday: Boolean = true,
    val useTraditionalMonthNames: Boolean = false,
    val startTab: StartTab = StartTab.TODAY,
    val notificationReminderHour: Int = 8,
    val notificationReminderMinute: Int = 0,
    val notifyFirstDay: Boolean = true,
    val notifyFullMoon: Boolean = true,
    val notifyNewYear: Boolean = true,
    val birthDay: Int = 0,
    val birthMonth: Int = 0,
    val birthYear: Int = 0,
    val prayerOfficiant: String = "",
    val prayerAddress: String = "",
    val weatherLocationName: String = "",
    val weatherLatitude: Double? = null,
    val weatherLongitude: Double? = null,
    val onboardingDone: Boolean = false,
) {
    val hasBirthday: Boolean get() = birthYear > 1900 && birthMonth in 1..12 && birthDay in 1..31
    val hasWeatherLocation: Boolean get() = weatherLatitude != null && weatherLongitude != null
}

class UserPreferencesRepository(private val context: Context) {

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            themeColor = prefs[KEY_THEME_COLOR]?.toThemeColorKey() ?: ThemeColorKey.JADE,
            themeMode = prefs[KEY_THEME_MODE]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() }
                ?: ThemeMode.SYSTEM,
            weekStartsOnMonday = prefs[KEY_WEEK_START] ?: true,
            useTraditionalMonthNames = prefs[KEY_TRADITIONAL_MONTHS] ?: false,
            startTab = prefs[KEY_START_TAB]?.let { name ->
                StartTab.entries.firstOrNull { it.name == name }
            } ?: StartTab.TODAY,
            notificationReminderHour = prefs[KEY_REMINDER_HOUR] ?: 8,
            notificationReminderMinute = prefs[KEY_REMINDER_MINUTE] ?: 0,
            notifyFirstDay = prefs[KEY_NOTIFY_FIRST_DAY] ?: true,
            notifyFullMoon = prefs[KEY_NOTIFY_FULL_MOON] ?: true,
            notifyNewYear = prefs[KEY_NOTIFY_NEW_YEAR] ?: true,
            birthDay = prefs[KEY_BIRTH_DAY] ?: 0,
            birthMonth = prefs[KEY_BIRTH_MONTH] ?: 0,
            birthYear = prefs[KEY_BIRTH_YEAR] ?: 0,
            prayerOfficiant = prefs[KEY_PRAYER_OFFICIANT] ?: "",
            prayerAddress = prefs[KEY_PRAYER_ADDRESS] ?: "",
            weatherLocationName = prefs[KEY_WEATHER_NAME] ?: "",
            weatherLatitude = prefs[KEY_WEATHER_LAT],
            weatherLongitude = prefs[KEY_WEATHER_LON],
            onboardingDone = prefs[KEY_ONBOARDING] ?: false,
        )
    }

    suspend fun setThemeColor(key: ThemeColorKey) = edit { it[KEY_THEME_COLOR] = key.name }
    suspend fun setThemeMode(mode: ThemeMode) = edit { it[KEY_THEME_MODE] = mode.name }
    suspend fun setWeekStartsOnMonday(value: Boolean) = edit { it[KEY_WEEK_START] = value }
    suspend fun setTraditionalMonthNames(value: Boolean) = edit { it[KEY_TRADITIONAL_MONTHS] = value }
    suspend fun setStartTab(tab: StartTab) = edit { it[KEY_START_TAB] = tab.name }
    suspend fun setReminderTime(hour: Int, minute: Int) = edit {
        it[KEY_REMINDER_HOUR] = hour.coerceIn(0, 23)
        it[KEY_REMINDER_MINUTE] = minute.coerceIn(0, 59)
    }

    suspend fun setNotifyFirstDay(value: Boolean) = edit { it[KEY_NOTIFY_FIRST_DAY] = value }
    suspend fun setNotifyFullMoon(value: Boolean) = edit { it[KEY_NOTIFY_FULL_MOON] = value }
    suspend fun setNotifyNewYear(value: Boolean) = edit { it[KEY_NOTIFY_NEW_YEAR] = value }

    suspend fun setBirthday(day: Int, month: Int, year: Int) = edit {
        it[KEY_BIRTH_DAY] = day
        it[KEY_BIRTH_MONTH] = month
        it[KEY_BIRTH_YEAR] = year
    }

    suspend fun setPrayerInfo(officiant: String, address: String) = edit {
        it[KEY_PRAYER_OFFICIANT] = officiant
        it[KEY_PRAYER_ADDRESS] = address
    }

    suspend fun setWeatherLocation(name: String, latitude: Double?, longitude: Double?) = edit {
        it[KEY_WEATHER_NAME] = name
        if (latitude == null || longitude == null) {
            it.remove(KEY_WEATHER_LAT)
            it.remove(KEY_WEATHER_LON)
        } else {
            it[KEY_WEATHER_LAT] = latitude
            it[KEY_WEATHER_LON] = longitude
        }
    }

    suspend fun setOnboardingDone() = edit { it[KEY_ONBOARDING] = true }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        context.dataStore.edit { block(it) }
    }

    private fun String.toThemeColorKey(): ThemeColorKey =
        ThemeColorKey.entries.firstOrNull { it.name == this } ?: ThemeColorKey.JADE

    private companion object {
        val KEY_THEME_COLOR = stringPreferencesKey("theme_color")
        val KEY_THEME_MODE = stringPreferencesKey("theme_mode")
        val KEY_WEEK_START = booleanPreferencesKey("week_starts_monday")
        val KEY_TRADITIONAL_MONTHS = booleanPreferencesKey("traditional_month_names")
        val KEY_START_TAB = stringPreferencesKey("start_tab")
        val KEY_REMINDER_HOUR = intPreferencesKey("reminder_hour")
        val KEY_REMINDER_MINUTE = intPreferencesKey("reminder_minute")
        val KEY_NOTIFY_FIRST_DAY = booleanPreferencesKey("notify_first_day")
        val KEY_NOTIFY_FULL_MOON = booleanPreferencesKey("notify_full_moon")
        val KEY_NOTIFY_NEW_YEAR = booleanPreferencesKey("notify_new_year")
        val KEY_BIRTH_DAY = intPreferencesKey("birth_day")
        val KEY_BIRTH_MONTH = intPreferencesKey("birth_month")
        val KEY_BIRTH_YEAR = intPreferencesKey("birth_year")
        val KEY_PRAYER_OFFICIANT = stringPreferencesKey("prayer_officiant")
        val KEY_PRAYER_ADDRESS = stringPreferencesKey("prayer_address")
        val KEY_WEATHER_NAME = stringPreferencesKey("weather_name")
        val KEY_WEATHER_LAT = doublePreferencesKey("weather_lat")
        val KEY_WEATHER_LON = doublePreferencesKey("weather_lon")
        val KEY_ONBOARDING = booleanPreferencesKey("onboarding_done")
    }
}
