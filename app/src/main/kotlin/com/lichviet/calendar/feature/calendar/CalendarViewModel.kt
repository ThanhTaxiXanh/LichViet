package com.lichviet.calendar.feature.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.engine.DayInfo
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.engine.LunarDate
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.engine.VietnameseCalendar
import com.lichviet.calendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class CalendarDay(
    val date: SolarDate,
    val lunar: LunarDate,
    val inCurrentMonth: Boolean,
    val isToday: Boolean,
    val isSelected: Boolean,
    val isFirstLunarDay: Boolean,
    val isFullMoon: Boolean,
    val holidays: List<String>,
    val hasEvent: Boolean,
)

data class CalendarUiState(
    val year: Int,
    val month: Int,
    val weeks: List<List<CalendarDay>>,
    val selected: SolarDate,
    val selectedInfo: DayInfo,
    val selectedHolidays: List<String>,
    val selectedEvents: List<CalendarEvent>,
    val leapMonth: Int,
    val loading: Boolean = false,
)

class CalendarViewModel(private val container: AppContainer) : ViewModel() {

    private val today = ReminderScheduler.today()
    private val _state = MutableStateFlow(initialState(today))
    val state: StateFlow<CalendarUiState> = _state.asStateFlow()

    private var settings = UserSettings()

    init {
        viewModelScope.launch {
            settings = container.preferences.settings.first()
            _state.value = buildState(today.year, today.month, today)
            container.preferences.settings.collect { updated ->
                settings = updated
                _state.value = buildState(_state.value.year, _state.value.month, _state.value.selected)
            }
        }
    }

    /** Empty grid shown for the first frame, before the database is read. */
    private fun initialState(date: SolarDate): CalendarUiState = CalendarUiState(
        year = date.year,
        month = date.month,
        weeks = emptyList(),
        selected = date,
        selectedInfo = VietnameseCalendar.dayInfo(date),
        selectedHolidays = emptyList(),
        selectedEvents = emptyList(),
        leapMonth = LunarCalendar.leapMonthOf(LunarCalendar.fromSolar(date).year),
        loading = true,
    )

    fun previousMonth() {
        val year = if (_state.value.month == 1) _state.value.year - 1 else _state.value.year
        val month = if (_state.value.month == 1) 12 else _state.value.month - 1
        reload(year, month, SolarDate(year, month, 1))
    }

    fun nextMonth() {
        val year = if (_state.value.month == 12) _state.value.year + 1 else _state.value.year
        val month = if (_state.value.month == 12) 1 else _state.value.month + 1
        reload(year, month, SolarDate(year, month, 1))
    }

    fun selectDate(date: SolarDate) {
        reload(date.year, date.month, date)
    }

    fun goToToday() {
        val now = ReminderScheduler.today()
        reload(now.year, now.month, now)
    }

    private fun reload(year: Int, month: Int, selected: SolarDate) {
        viewModelScope.launch {
            _state.value = buildState(year, month, selected)
        }
    }

    private suspend fun buildState(year: Int, month: Int, selected: SolarDate): CalendarUiState {
        val weeks = VietnameseCalendar.monthGrid(year, month, settings.weekStartsOnMonday).map { week ->
            week.map { date ->
                val lunar = LunarCalendar.fromSolar(date)
                val holidays = container.holidayProvider.holidaysOn(date)
                CalendarDay(
                    date = date,
                    lunar = lunar,
                    inCurrentMonth = date.month == month && date.year == year,
                    isToday = date.julianDay == today.julianDay,
                    isSelected = date.julianDay == selected.julianDay,
                    isFirstLunarDay = lunar.day == 1,
                    isFullMoon = lunar.day == 15,
                    holidays = holidays,
                    hasEvent = false,
                )
            }
        }
        val occurrences = container.eventRepository.occurrencesBetween(
            firstGridDate(year, month),
            lastGridDate(year, month),
        )
        val eventDays = occurrences.map { it.second.julianDay }.toSet()
        val decorated = weeks.map { week ->
            week.map { day -> day.copy(hasEvent = day.date.julianDay in eventDays) }
        }
        val selectedLunar = LunarCalendar.fromSolar(selected)
        return CalendarUiState(
            year = year,
            month = month,
            weeks = decorated,
            selected = selected,
            selectedInfo = VietnameseCalendar.dayInfo(selected),
            selectedHolidays = container.holidayProvider.holidaysOn(selected),
            selectedEvents = container.eventRepository.occurrencesOn(selected),
            leapMonth = LunarCalendar.leapMonthOf(selectedLunar.year),
        )
    }

    private fun firstGridDate(year: Int, month: Int): SolarDate {
        val grid = VietnameseCalendar.monthGrid(year, month, settings.weekStartsOnMonday)
        return grid.first().first()
    }

    private fun lastGridDate(year: Int, month: Int): SolarDate {
        val grid = VietnameseCalendar.monthGrid(year, month, settings.weekStartsOnMonday)
        return grid.last().last()
    }
}
