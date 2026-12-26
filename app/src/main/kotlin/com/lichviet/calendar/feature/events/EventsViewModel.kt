package com.lichviet.calendar.feature.events

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.domain.events.EventOccurrence
import com.lichviet.calendar.domain.events.RecurrenceEngine
import com.lichviet.calendar.engine.LunarCalendar
import com.lichviet.calendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class EventsUiState(
    val loading: Boolean = true,
    val upcoming: List<EventOccurrence> = emptyList(),
    val past: List<EventOccurrence> = emptyList(),
    val message: String? = null,
)

class EventsViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(EventsUiState())
    val state: StateFlow<EventsUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            container.eventRepository.events.collect { refresh() }
        }
    }

    fun refresh() {
        viewModelScope.launch {
            val today = ReminderScheduler.today()
            val events = container.eventRepository.all()
            val upcoming = events
                .flatMap { event ->
                    RecurrenceEngine.occurrences(event, today, today.plusDays(365))
                        .map { occurrence ->
                            EventOccurrence(occurrence.event, occurrence.date, occurrence.lunar)
                        }
                }
                .sortedBy { it.date.julianDay }
            val past = events
                .flatMap { event ->
                    RecurrenceEngine.occurrences(event, today.plusDays(-365), today.plusDays(-1))
                        .map { EventOccurrence(it.event, it.date, it.lunar) }
                }
                .sortedByDescending { it.date.julianDay }
            _state.value = EventsUiState(
                loading = false,
                upcoming = upcoming,
                past = past,
            )
        }
    }

    fun save(event: CalendarEvent, onDone: (String?) -> Unit = {}) {
        viewModelScope.launch {
            val error = validate(event)
            if (error != null) {
                onDone(error)
                return@launch
            }
            runCatching {
                val id = container.eventRepository.save(event)
                val saved = if (event.id == 0L) event.copy(id = id) else event
                container.notificationScheduler.scheduleEvent(saved)
            }.onFailure {
                onDone("Không lưu được sự kiện. Vui lòng thử lại.")
                return@launch
            }
            refresh()
            onDone(null)
        }
    }

    fun delete(event: CalendarEvent, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            container.notificationScheduler.cancelEvent(event.id)
            container.eventRepository.delete(event.id)
            refresh()
            onDone()
        }
    }

    fun lunarDateOf(date: com.lichviet.calendar.engine.SolarDate) = LunarCalendar.fromSolar(date)

    private fun validate(event: CalendarEvent): String? = when {
        event.title.isBlank() -> "Vui lòng nhập tên sự kiện."
        event.day !in 1..31 -> "Ngày không hợp lệ."
        event.month !in 1..12 -> "Tháng không hợp lệ."
        event.recurrence == com.lichviet.calendar.data.local.RecurrenceType.NONE && event.year == null ->
            "Sự kiện không lặp cần có năm."
        event.year != null && event.year !in 1900..2200 -> "Năm không hợp lệ."
        event.reminderDaysBefore !in 0..30 -> "Số ngày nhắc phải từ 0 đến 30."
        event.reminderHour !in 0..23 || event.reminderMinute !in 0..59 -> "Giờ nhắc không hợp lệ."
        else -> null
    }
}
