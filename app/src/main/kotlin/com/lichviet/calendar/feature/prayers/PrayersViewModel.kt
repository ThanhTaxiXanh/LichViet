package com.lichviet.calendar.feature.prayers

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.prayers.Prayer
import com.lichviet.calendar.data.prayers.PrayerLibrary
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.engine.SolarDate
import com.lichviet.calendar.notifications.ReminderScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class PrayersViewModel(private val container: AppContainer) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _results = MutableStateFlow(PrayerLibrary.all())
    val results: StateFlow<List<Prayer>> = _results.asStateFlow()

    private val _settings = MutableStateFlow(UserSettings())
    val settings: StateFlow<UserSettings> = _settings.asStateFlow()

    init {
        viewModelScope.launch { container.preferences.settings.collect { _settings.value = it } }
    }

    fun updateQuery(query: String) {
        _query.value = query
        _results.value = PrayerLibrary.search(query)
    }

    fun render(prayer: Prayer, date: SolarDate = ReminderScheduler.today()): String {
        val settings = _settings.value
        return PrayerLibrary.render(prayer, settings.prayerOfficiant, settings.prayerAddress, date)
    }

    suspend fun currentSettings(): UserSettings = container.preferences.settings.first()
}
