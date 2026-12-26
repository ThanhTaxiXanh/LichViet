package com.lichviet.calendar.data.weather

import com.lichviet.calendar.data.local.WeatherCacheDao
import com.lichviet.calendar.data.local.WeatherCacheEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import java.io.IOException

sealed interface WeatherResult {
    data class Success(val snapshot: WeatherSnapshot) : WeatherResult
    data class Failure(val message: String, val cached: WeatherSnapshot? = null) : WeatherResult
}

/**
 * Weather data from Open-Meteo (free, no API key).
 * Every result is cached in Room so the app works offline.
 */
class WeatherRepository(
    private val api: WeatherApi,
    private val cacheDao: WeatherCacheDao,
    private val json: Json,
) {

    suspend fun load(
        latitude: Double,
        longitude: Double,
        locationName: String,
        forceRefresh: Boolean = false,
    ): WeatherResult = withContext(Dispatchers.IO) {
        val cacheKey = cacheKey(latitude, longitude)
        if (!forceRefresh) {
            cached(cacheKey, locationName)?.let { snapshot ->
                if (System.currentTimeMillis() - snapshot.updatedAtMillis < FRESH_MS) {
                    return@withContext WeatherResult.Success(snapshot)
                }
            }
        }

        var lastError: Throwable? = null
        repeat(MAX_ATTEMPTS) { attempt ->
            try {
                val forecast = api.forecast(latitude = latitude, longitude = longitude)
                val air = runCatching { api.airQuality(latitude, longitude) }.getOrNull()
                val snapshot = mapResponse(forecast, air, latitude, longitude, locationName)
                cacheDao.put(
                    WeatherCacheEntity(
                        key = cacheKey,
                        payload = json.encodeToString(WeatherSnapshot.serializer(), snapshot),
                        savedAt = snapshot.updatedAtMillis,
                    ),
                )
                return@withContext WeatherResult.Success(snapshot)
            } catch (error: Throwable) {
                lastError = error
                if (attempt < MAX_ATTEMPTS - 1) delay(600L * (attempt + 1))
            }
        }

        val cachedSnapshot = cached(cacheKey, locationName)
        if (cachedSnapshot != null) {
            WeatherResult.Success(cachedSnapshot.copy(fromCache = true))
        } else {
            WeatherResult.Failure(
                message = when (lastError) {
                    is IOException -> "Không có kết nối mạng và chưa có dữ liệu đã lưu."
                    else -> "Không tải được dữ liệu thời tiết. Vui lòng thử lại."
                },
            )
        }
    }

    suspend fun searchPlaces(query: String): List<GeocodingResult> = withContext(Dispatchers.IO) {
        if (query.isBlank()) return@withContext emptyList()
        runCatching { api.search(query).results }.getOrDefault(emptyList())
    }

    private suspend fun cached(cacheKey: String, locationName: String): WeatherSnapshot? {
        val entity = cacheDao.get(cacheKey) ?: return null
        return runCatching {
            val snapshot = json.decodeFromString(WeatherSnapshot.serializer(), entity.payload)
            if (locationName.isBlank()) snapshot else snapshot.copy(locationName = locationName)
        }.getOrNull()
    }

    private fun cacheKey(latitude: Double, longitude: Double): String =
        "${(latitude * 100).toInt()}_${(longitude * 100).toInt()}"

    private fun mapResponse(
        response: ForecastResponse,
        air: AirQualityResponse?,
        latitude: Double,
        longitude: Double,
        locationName: String,
    ): WeatherSnapshot {
        val daily = response.daily
        val hourly = response.hourly
        val current = response.current
        val aqiValue = air?.current?.europeanAqi?.toInt()
        val nowIndex = hourly?.time?.indexOfFirst { it >= (current?.time?.take(13) ?: "") } ?: -1
        val nextHours = if (hourly == null) emptyList() else {
            val start = if (nowIndex >= 0) nowIndex else 0
            (start until minOf(start + 24, hourly.time.size)).map { index ->
                HourlyForecast(
                    time = hourly.time[index],
                    temperature = hourly.temperature.getOrNull(index),
                    weatherCode = hourly.weatherCode.getOrNull(index),
                    precipitation = hourly.precipitation.getOrNull(index),
                )
            }
        }
        val dailyForecast = if (daily == null) emptyList() else {
            daily.time.indices.map { index ->
                val code = daily.weatherCode.getOrNull(index)
                DailyForecast(
                    date = daily.time[index],
                    weatherCode = code,
                    high = daily.temperatureMax.getOrNull(index),
                    low = daily.temperatureMin.getOrNull(index),
                    description = WeatherCode.describe(code),
                    icon = WeatherCode.icon(code),
                )
            }
        }
        return WeatherSnapshot(
            locationName = locationName.ifBlank { "Vị trí hiện tại" },
            latitude = latitude,
            longitude = longitude,
            temperature = current?.temperature,
            apparentTemperature = current?.apparentTemperature,
            humidity = current?.humidity,
            windSpeed = current?.windSpeed,
            weatherCode = current?.weatherCode,
            description = WeatherCode.describe(current?.weatherCode),
            icon = WeatherCode.icon(current?.weatherCode),
            high = dailyForecast.firstOrNull()?.high,
            low = dailyForecast.firstOrNull()?.low,
            uvIndex = daily?.uvIndexMax?.firstOrNull(),
            aqi = aqiValue,
            aqiLabel = WeatherCode.aqiLabel(aqiValue),
            hourly = nextHours,
            daily = dailyForecast,
            updatedAtMillis = System.currentTimeMillis(),
        )
    }

    private companion object {
        const val MAX_ATTEMPTS = 3
        const val FRESH_MS = 30 * 60 * 1000L
    }
}
