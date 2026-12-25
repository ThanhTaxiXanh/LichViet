package com.lichviet.calendar.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.preferences.StartTab
import com.lichviet.calendar.data.preferences.ThemeMode
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.engine.AgeProfile
import com.lichviet.calendar.engine.Astrology
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.notifications.ReminderScheduler
import com.lichviet.calendar.ui.theme.ThemeColorKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private val _ageProfile = MutableStateFlow<AgeProfile?>(null)
    val ageProfile: StateFlow<AgeProfile?> = _ageProfile.asStateFlow()

    init {
        viewModelScope.launch {
            container.preferences.settings.collect { settings ->
                _settings.value = settings
                _ageProfile.value = settings.takeIf { it.hasBirthday }?.let { current ->
                    val lunarYear = Astrology.lunarBirthYear(
                        SolarDate(current.birthYear, current.birthMonth, current.birthDay),
                    )
                    val lunarToday = LunarCalendar.fromSolar(ReminderScheduler.today())
                    Astrology.profile(lunarYear, lunarToday.year)
                }
            }
        }
    }

    fun setThemeColor(key: ThemeColorKey) {
        viewModelScope.launch { container.preferences.setThemeColor(key) }
    }

    fun setThemeMode(mode: ThemeMode) {
        viewModelScope.launch { container.preferences.setThemeMode(mode) }
    }

    fun setWeekStartsOnMonday(value: Boolean) {
        viewModelScope.launch { container.preferences.setWeekStartsOnMonday(value) }
    }

    fun setTraditionalMonthNames(value: Boolean) {
        viewModelScope.launch { container.preferences.setTraditionalMonthNames(value) }
    }

    fun setStartTab(tab: StartTab) {
        viewModelScope.launch { container.preferences.setStartTab(tab) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            container.preferences.setReminderTime(hour, minute)
            container.notificationScheduler.rescheduleAll()
        }
    }

    fun setNotifyFirstDay(value: Boolean) {
        viewModelScope.launch {
            container.preferences.setNotifyFirstDay(value)
            container.notificationScheduler.rescheduleAll()
        }
    }

    fun setNotifyFullMoon(value: Boolean) {
        viewModelScope.launch {
            container.preferences.setNotifyFullMoon(value)
            container.notificationScheduler.rescheduleAll()
        }
    }

    fun setNotifyNewYear(value: Boolean) {
        viewModelScope.launch {
            container.preferences.setNotifyNewYear(value)
            container.notificationScheduler.rescheduleAll()
        }
    }

    /** Save a birthday. Returns an error message, or null when the date is valid. */
    fun setBirthday(day: Int, month: Int, year: Int): String? {
        if (day !in 1..31) return "Ngày sinh không hợp lệ."
        if (month !in 1..12) return "Tháng sinh không hợp lệ."
        if (year !in 1900..2100) return "Năm sinh không hợp lệ."
        val maxDay = com.lichviet.calendar.engine.VietnameseCalendar.solarMonthLength(year, month)
        if (day > maxDay) return "Ngày sinh không có trong tháng đã chọn."
        viewModelScope.launch { container.preferences.setBirthday(day, month, year) }
        return null
    }

    fun setPrayerInfo(officiant: String, address: String) {
        viewModelScope.launch { container.preferences.setPrayerInfo(officiant, address) }
    }

    fun exactAlarmsAllowed(): Boolean = container.notificationScheduler.canScheduleExactAlarms()

    fun rescheduleAll() {
        viewModelScope.launch { container.notificationScheduler.rescheduleAll() }
    }
}
