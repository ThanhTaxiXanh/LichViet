package com.lichviet.calendar.feature.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.location.Coordinates
import com.lichviet.calendar.data.location.LocationProvider
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.data.weather.GeocodingResult
import com.lichviet.calendar.data.weather.WeatherResult
import com.lichviet.calendar.data.weather.WeatherSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class WeatherScreenState(
    val loading: Boolean = false,
    val snapshot: WeatherSnapshot? = null,
    val error: String? = null,
    val locationName: String = "",
    val query: String = "",
    val searchResults: List<GeocodingResult> = emptyList(),
    val searching: Boolean = false,
    val hasLocationPermission: Boolean = false,
) {
    val isEmpty: Boolean get() = !loading && snapshot == null && error == null
}

class WeatherViewModel(private val container: AppContainer) : ViewModel() {

    private val _state = MutableStateFlow(WeatherScreenState())
    val state: StateFlow<WeatherScreenState> = _state.asStateFlow()

    init {
        _state.value = _state.value.copy(
            hasLocationPermission = container.locationProvider.hasPermission(),
        )
        loadSaved()
    }

    fun loadSaved(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val settings = container.preferences.settings.first()
            if (settings.hasWeatherLocation) {
                fetch(
                    Coordinates(settings.weatherLatitude ?: 0.0, settings.weatherLongitude ?: 0.0),
                    settings.weatherLocationName.ifBlank { "Địa điểm đã lưu" },
                    forceRefresh,
                )
            } else {
                useCurrentLocation(forceRefresh)
            }
        }
    }

    fun useCurrentLocation(forceRefresh: Boolean = false) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, error = null)
            val coordinates = if (container.locationProvider.hasPermission()) {
                container.locationProvider.currentCoordinates()
            } else {
                null
            } ?: LocationProvider.DEFAULT
            val name = if (container.locationProvider.hasPermission()) {
                "Vị trí hiện tại"
            } else {
                LocationProvider.DEFAULT_NAME
            }
            fetch(coordinates, name, forceRefresh)
        }
    }

    fun refresh() {
        val snapshot = _state.value.snapshot
        if (snapshot == null) {
            loadSaved(forceRefresh = true)
        } else {
            viewModelScope.launch {
                _state.value = _state.value.copy(loading = true, error = null)
                fetch(Coordinates(snapshot.latitude, snapshot.longitude), snapshot.locationName, true)
            }
        }
    }

    fun updateQuery(query: String) {
        _state.value = _state.value.copy(query = query)
        if (query.length < 2) {
            _state.value = _state.value.copy(searchResults = emptyList(), searching = false)
            return
        }
        viewModelScope.launch {
            _state.value = _state.value.copy(searching = true)
            val results = container.weatherRepository.searchPlaces(query)
            _state.value = _state.value.copy(searchResults = results, searching = false)
        }
    }

    fun selectPlace(result: GeocodingResult) {
        viewModelScope.launch {
            val label = listOfNotNull(result.name, result.admin1, result.country)
                .filter { it.isNotBlank() }
                .joinToString(", ")
            container.preferences.setWeatherLocation(label, result.latitude, result.longitude)
            _state.value = _state.value.copy(
                query = "",
                searchResults = emptyList(),
                loading = true,
                error = null,
            )
            fetch(Coordinates(result.latitude, result.longitude), label, forceRefresh = true)
        }
    }

    fun clearSavedLocation() {
        viewModelScope.launch {
            container.preferences.setWeatherLocation("", null, null)
            useCurrentLocation()
        }
    }

    private suspend fun fetch(coordinates: Coordinates, name: String, forceRefresh: Boolean) {
        when (val result = container.weatherRepository.load(
            latitude = coordinates.latitude,
            longitude = coordinates.longitude,
            locationName = name,
            forceRefresh = forceRefresh,
        )) {
            is WeatherResult.Success -> _state.value = _state.value.copy(
                loading = false,
                snapshot = result.snapshot,
                error = null,
                locationName = result.snapshot.locationName,
            )
            is WeatherResult.Failure -> _state.value = _state.value.copy(
                loading = false,
                error = result.message,
                snapshot = result.cached ?: _state.value.snapshot,
                locationName = name,
            )
        }
    }

    fun settings(): UserSettings = UserSettings()
}
