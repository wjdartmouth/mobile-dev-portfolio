package com.jianwang.portfolio.pulseweather

import androidx.activity.ComponentActivity
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import com.jianwang.portfolio.pulseweather.data.*
import com.jianwang.portfolio.pulseweather.ui.WeatherRoot
import com.jianwang.portfolio.pulseweather.ui.WeatherViewModel
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Rule
import org.junit.Test

class WeatherDemo {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun retry() {
        val app = ui.activity.application as PulseWeatherApp
        val hours = listOf(11, 12, 13, 15, 16, 17, 16, 15, 14, 13, 12, 11).mapIndexed { i, t ->
            HourlyPoint("2026-12-31T${i + 10}:00", t.toDouble(), 0)
        }
        val cached = WeatherBundle("大阪", 34.69, 135.5, 11.0, 5.0, 3, hours,
            listOf(DailyPoint("2026-12-31", 3, 17.0, 9.0)), System.currentTimeMillis() - 3600000)
        val files = app.cache.forecasts
        runBlocking { check(files.save(files.begin(Place(cached)), cached)) }
        val api = object : WeatherService {
            var requests = 0
            override suspend fun searchCities(query: String) = emptyList<GeoResult>()
            override suspend fun forecast(lat: Double, lon: Double, placeName: String): WeatherBundle {
                check(placeName == cached.placeName && lat == cached.latitude && lon == cached.longitude)
                kotlinx.coroutines.delay(500)
                if (++requests == 1) throw IOException("offline")
                return cached.copy(currentTempC = 19.0, weatherCode = 0, fetchedAt = System.currentTimeMillis(),
                    hourly = hours.map { it.copy(tempC = it.tempC + 8) },
                    daily = listOf(DailyPoint("2026-12-31", 0, 25.0, 17.0)))
            }
        }
        ui.setContent {
            val vm = androidx.compose.runtime.remember { WeatherViewModel(app, api) }
            WeatherRoot(vm)
        }
        fun show(text: String) {
            ui.waitUntil(15_000) { ui.onNodeWithText(text).isDisplayed() }
            android.util.Log.i("DemoCue", text)
            Thread.sleep(4300)
        }
        show("11°C")
        ui.onNodeWithContentDescription(app.getString(R.string.cd_refresh)).performClick()
        val retry = app.getString(R.string.retry)
        show(retry)
        ui.onNodeWithText("大阪").assertIsDisplayed()
        ui.onNodeWithText(app.getString(R.string.offline_cache)).assertIsDisplayed()
        ui.onNodeWithText(retry).performClick()
        show("19°C")
        ui.onNodeWithText(retry).assertDoesNotExist()
        check(api.requests == 2)
    }
}
