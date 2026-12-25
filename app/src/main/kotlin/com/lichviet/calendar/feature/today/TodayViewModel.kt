package com.lichviet.calendar.feature.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.holidays.Holiday
import com.lichviet.calendar.data.location.LocationProvider
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.data.weather.WeatherResult
import com.lichviet.calendar.data.weather.WeatherSnapshot
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.engine.DayInfo
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.engine.VietnameseCalendar
import com.lichviet.calendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

sealed interface WeatherUiState {
    data object Loading : WeatherUiState
    data class Ready(val snapshot: WeatherSnapshot) : WeatherUiState
    data class Error(val message: String) : WeatherUiState
    data object Idle : WeatherUiState
}

data class UpcomingItem(
    val date: SolarDate,
    val title: String,
    val isHoliday: Boolean,
)

class TodayViewModel(private val container: AppContainer) : ViewModel() {

    private val _date = MutableStateFlow(ReminderScheduler.today())
    val date: StateFlow<SolarDate> = _date.asStateFlow()

    private val _dayInfo = MutableStateFlow(VietnameseCalendar.dayInfo(_date.value))
    val dayInfo: StateFlow<DayInfo> = _dayInfo.asStateFlow()

    private val _weather = MutableStateFlow<WeatherUiState>(WeatherUiState.Idle)
    val weather: StateFlow<WeatherUiState> = _weather.asStateFlow()

    private val _events = MutableStateFlow<List<CalendarEvent>>(emptyList())
    val events: StateFlow<List<CalendarEvent>> = _events.asStateFlow()

    private val _holidays = MutableStateFlow<List<String>>(emptyList())
    val holidays: StateFlow<List<String>> = _holidays.asStateFlow()

    private val _upcoming = MutableStateFlow<List<UpcomingItem>>(emptyList())
    val upcoming: StateFlow<List<UpcomingItem>> = _upcoming.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    private var loadedWeatherFor: String? = null

    init {
        viewModelScope.launch {
            container.preferences.settings.collect { settings ->
                _settings.value = settings
                if (loadedWeatherFor != locationKey(settings)) refreshWeather()
            }
        }
        viewModelScope.launch { refreshAll() }
    }

    fun previousDay() = selectDate(_date.value.plusDays(-1))

    fun nextDay() = selectDate(_date.value.plusDays(1))

    fun goToToday() = selectDate(ReminderScheduler.today())

    fun selectDate(date: SolarDate) {
        _date.value = date
        viewModelScope.launch { refreshAll() }
    }

    fun refreshAll() {
        viewModelScope.launch {
            val date = _date.value
            _dayInfo.value = VietnameseCalendar.dayInfo(date)
            _events.value = container.eventRepository.occurrencesOn(date)
            _holidays.value = container.holidayProvider.holidaysOn(date)
            _upcoming.value = buildUpcoming(date)
        }
    }

    fun refreshWeather() {
        viewModelScope.launch {
            _weather.value = WeatherUiState.Loading
            val settings = container.preferences.settings.first()
            loadedWeatherFor = locationKey(settings)
            val coordinates = when {
                settings.hasWeatherLocation ->
                    com.lichviet.calendar.data.location.Coordinates(
                        settings.weatherLatitude ?: 0.0,
                        settings.weatherLongitude ?: 0.0,
                    )
                container.locationProvider.hasPermission() -> container.locationProvider.currentCoordinates()
                else -> null
            } ?: LocationProvider.DEFAULT
            val name = settings.weatherLocationName.ifBlank {
                if (container.locationProvider.hasPermission()) "Vị trí hiện tại" else LocationProvider.DEFAULT_NAME
            }
            val result = container.weatherRepository.load(
                latitude = coordinates.latitude,
                longitude = coordinates.longitude,
                locationName = name,
            )
            _weather.value = when (result) {
                is WeatherResult.Success -> WeatherUiState.Ready(result.snapshot)
                is WeatherResult.Failure -> WeatherUiState.Error(result.message)
            }
        }
    }

    /** Next seven days launchers: holidays and personal events. */
    fun upcoming(limit: Int = 5): List<UpcomingItem> = _upcoming.value.take(limit)

    private suspend fun buildUpcoming(from: SolarDate): List<UpcomingItem> {
        val items = ArrayList<UpcomingItem>()
        val events = container.eventRepository.upcoming(from, days = 45)
        events.forEach { (event, date) -> items.add(UpcomingItem(date, event.title, false)) }
        container.holidayProvider.upcoming(from, days = 45).forEach { holiday: Holiday ->
            items.add(UpcomingItem(holiday.date, holiday.name, true))
        }
        val lunar = LunarCalendar.fromSolar(from)
        val firstDays = (0..2).mapNotNull { offset ->
            var month = lunar.month + offset
            var year = lunar.year
            while (month > 12) {
                month -= 12
                year += 1
            }
            LunarCalendar.toSolar(com.lichviet.calendar.engine.LunarDate(1, month, year, false))
                ?.let { UpcomingItem(it, "Mùng 1 tháng $month âm lịch", true) }
        }
        val fullMoons = (0..2).mapNotNull { offset ->
            var month = lunar.month + offset
            var year = lunar.year
            while (month > 12) {
                month -= 12
                year += 1
            }
            LunarCalendar.toSolar(com.lichviet.calendar.engine.LunarDate(15, month, year, false))
                ?.let { UpcomingItem(it, "Rằm tháng $month âm lịch", true) }
        }
        items.addAll(firstDays)
        items.addAll(fullMoons)
        return items
            .filter { it.date >= from }
            .distinctBy { it.title to it.date.julianDay }
            .sortedBy { it.date.julianDay }
    }

    private fun locationKey(settings: UserSettings): String =
        "${settings.weatherLatitude}_${settings.weatherLongitude}_${settings.weatherLocationName}"
}
