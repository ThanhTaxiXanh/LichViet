package com.lichviet.calendar.data.weather

import kotlinx.serialization.Serializable

@Serializable
data class WeatherSnapshot(
    val locationName: String,
    val latitude: Double,
    val longitude: Double,
    val temperature: Double?,
    val apparentTemperature: Double?,
    val humidity: Int?,
    val windSpeed: Double?,
    val weatherCode: Int?,
    val description: String,
    val icon: String,
    val high: Double?,
    val low: Double?,
    val uvIndex: Double?,
    val aqi: Int?,
    val aqiLabel: String?,
    val hourly: List<HourlyForecast> = emptyList(),
    val daily: List<DailyForecast> = emptyList(),
    val updatedAtMillis: Long,
    val fromCache: Boolean = false,
)

@Serializable
data class HourlyForecast(
    val time: String,
    val temperature: Double?,
    val weatherCode: Int?,
    val precipitation: Int?,
)

@Serializable
data class DailyForecast(
    val date: String,
    val weatherCode: Int?,
    val high: Double?,
    val low: Double?,
    val description: String,
    val icon: String,
)

/** WMO weather code to Vietnamese text and a simple glyph. */
object WeatherCode {
    fun describe(code: Int?): String = when (code ?: -1) {
        0 -> "Trời quang"
        1 -> "Ít mây"
        2 -> "Mây rải rác"
        3 -> "Nhiều mây"
        45, 48 -> "Sương mù"
        51, 53, 55 -> "Mưa phùn"
        56, 57 -> "Mưa phùn đóng băng"
        61 -> "Mưa nhỏ"
        63 -> "Mưa vừa"
        65 -> "Mưa to"
        66, 67 -> "Mưa đóng băng"
        71, 73, 75 -> "Mưa tuyết"
        77 -> "Hạt tuyết"
        80, 81 -> "Mưa rào"
        82 -> "Mưa rào lớn"
        85, 86 -> "Mưa tuyết rào"
        95 -> "Dông"
        96, 99 -> "Dông kèm mưa đá"
        else -> "Không rõ"
    }

    fun icon(code: Int?): String = when (code ?: -1) {
        0 -> "☀️"
        1, 2 -> "🌤️"
        3 -> "☁️"
        45, 48 -> "🌫️"
        51, 53, 55, 56, 57 -> "🌦️"
        61, 63, 65, 66, 67, 80, 81, 82 -> "🌧️"
        71, 73, 75, 77, 85, 86 -> "❄️"
        95, 96, 99 -> "⛈️"
        else -> "🌡️"
    }

    /** AQI label for the European AQI scale. */
    fun aqiLabel(aqi: Int?): String? = when {
        aqi == null -> null
        aqi <= 20 -> "Tốt"
        aqi <= 40 -> "Khá tốt"
        aqi <= 60 -> "Trung bình"
        aqi <= 80 -> "Kém"
        aqi <= 100 -> "Rất kém"
        else -> "Nguy hại"
    }
}
