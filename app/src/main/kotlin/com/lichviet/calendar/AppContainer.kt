package com.lichviet.calendar

import android.content.Context
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import com.lichviet.calendar.data.events.EventRepository
import com.lichviet.calendar.data.holidays.HolidayProvider
import com.lichviet.calendar.data.local.LichVietDatabase
import com.lichviet.calendar.data.location.LocationProvider
import com.lichviet.calendar.data.preferences.UserPreferencesRepository
import com.lichviet.calendar.data.weather.WeatherApi
import com.lichviet.calendar.data.weather.WeatherRepository
import com.lichviet.calendar.notifications.ReminderScheduler
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Manual dependency injection: explicit, testable and free of code generation
 * for the object graph (Room still uses KSP for its DAOs).
 */
class AppContainer(private val context: Context) {

    val json: Json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        explicitNulls = false
    }

    private val database by lazy { LichVietDatabase.get(context) }

    val preferences by lazy { UserPreferencesRepository(context) }
    val eventRepository by lazy { EventRepository(database.eventDao()) }
    val holidayProvider by lazy { HolidayProvider() }
    val locationProvider by lazy { LocationProvider(context) }

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .callTimeout(30, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(
                HttpLoggingInterceptor().apply {
                    level = if (BuildConfig.DEBUG) {
                        HttpLoggingInterceptor.Level.BASIC
                    } else {
                        HttpLoggingInterceptor.Level.NONE
                    }
                },
            )
            .build()
    }

    private val weatherApi: WeatherApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.open-meteo.com/")
            .client(httpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(WeatherApi::class.java)
    }

    val weatherRepository: WeatherRepository by lazy {
        WeatherRepository(weatherApi, database.weatherCacheDao(), json)
    }

    val notificationScheduler: ReminderScheduler by lazy {
        ReminderScheduler(context, database.eventDao(), preferences)
    }
}
