package com.lichviet.calendar.data.events

import com.lichviet.calendar.data.local.EventDao
import com.lichviet.calendar.domain.events.CalendarEvent
import com.lichviet.calendar.domain.events.RecurrenceEngine
import com.lichviet.calendar.domain.events.toDomain
import com.lichviet.calendar.domain.events.toEntity
import com.lichviet.calendar.engine.SolarDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class EventRepository(private val dao: EventDao) {

    val events: Flow<List<CalendarEvent>> =
        dao.observeAll().map { list -> list.map { it.toDomain() } }

    suspend fun all(): List<CalendarEvent> = dao.getAll().map { it.toDomain() }

    suspend fun byId(id: Long): CalendarEvent? = dao.getById(id)?.toDomain()

    suspend fun save(event: CalendarEvent): Long {
        val entity = event.toEntity()
        return if (entity.id == 0L) {
            dao.insert(entity)
        } else {
            dao.update(entity)
            entity.id
        }
    }

    suspend fun delete(id: Long) = dao.deleteById(id)

    suspend fun occurrencesBetween(from: SolarDate, to: SolarDate): List<Pair<CalendarEvent, SolarDate>> =
        all().flatMap { event ->
            RecurrenceEngine.occurrences(event, from, to).map { event to it.date }
        }.sortedBy { it.second.julianDay }

    suspend fun occurrencesOn(date: SolarDate): List<CalendarEvent> =
        all().filter { RecurrenceEngine.occursOn(it, date) }

    suspend fun upcoming(from: SolarDate, days: Int = 60): List<Pair<CalendarEvent, SolarDate>> =
        occurrencesBetween(from, from.plusDays(days))

    suspend fun past(from: SolarDate, days: Int = 365): List<Pair<CalendarEvent, SolarDate>> =
        occurrencesBetween(from.plusDays(-days), from)
}
