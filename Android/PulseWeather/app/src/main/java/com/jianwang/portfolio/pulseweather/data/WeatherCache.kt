package com.jianwang.portfolio.pulseweather.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("weather_prefs")

@kotlinx.serialization.Serializable
data class CachedWeather(
    val placeName: String,
    val latitude: Double,
    val longitude: Double,
    val currentTempC: Double,
    val windspeed: Double,
    val weatherCode: Int,
    val hourly: List<HourlyPoint>,
    val daily: List<DailyPoint>,
    val fetchedAt: Long
)

class WeatherCache(private val context: Context) {
    val forecasts = ForecastFiles(context.filesDir)
    private val useFahrenheit = booleanPreferencesKey("use_f")

    val preferFahrenheit: Flow<Boolean> = context.dataStore.data.map { it[useFahrenheit] ?: false }

    suspend fun setPreferFahrenheit(value: Boolean) {
        context.dataStore.edit { it[useFahrenheit] = value }
    }
}
