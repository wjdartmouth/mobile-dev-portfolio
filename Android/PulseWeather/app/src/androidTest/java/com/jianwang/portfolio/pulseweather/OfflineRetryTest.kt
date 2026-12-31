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

class OfflineRetryTest {
    @get:Rule val ui = createAndroidComposeRule<ComponentActivity>()

    @Test fun cachedCityRemainsVisibleUntilRetrySucceeds() {
        val app = ui.activity.application as PulseWeatherApp
        val cached = WeatherBundle("Osaka", 34.69, 135.5, 11.0, 5.0, 0, emptyList(), emptyList(), 1000)
        val files = app.cache.forecasts
        runBlocking { files.save(files.begin(Place(cached)), cached) }
        val api = object : WeatherService {
            private var attempts = 0
            override suspend fun searchCities(query: String) = emptyList<GeoResult>()
            override suspend fun forecast(lat: Double, lon: Double, placeName: String): WeatherBundle {
                check(placeName == cached.placeName)
                if (++attempts == 1) throw IOException("offline")
                return cached.copy(currentTempC = 19.0, fetchedAt = 2000)
            }
        }
        ui.setContent {
            val vm = androidx.compose.runtime.remember { WeatherViewModel(app, api) }
            WeatherRoot(vm)
        }
        val retry = app.getString(R.string.retry)
        val warning = app.getString(R.string.offline_cache)
        fun waitFor(text: String) {
            ui.waitUntil(15_000) { ui.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
        }
        waitFor("11°C")
        ui.onNodeWithContentDescription(app.getString(R.string.cd_refresh)).performClick()
        waitFor(retry)
        ui.onNodeWithText(warning).assertIsDisplayed()
        ui.onNodeWithText("Osaka").assertIsDisplayed()
        ui.onNodeWithText(retry).performClick()
        waitFor("19°C")
        ui.onNodeWithText(warning).assertDoesNotExist()
        ui.onNodeWithText(retry).assertDoesNotExist()
    }
}
