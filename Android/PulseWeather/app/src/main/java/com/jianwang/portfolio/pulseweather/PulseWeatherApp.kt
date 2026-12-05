package com.jianwang.portfolio.pulseweather

import android.app.Application
import androidx.work.BackoffPolicy
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.jianwang.portfolio.pulseweather.data.WeatherCache
import java.util.concurrent.TimeUnit

class PulseWeatherApp : Application() {
    lateinit var cache: WeatherCache
        private set

    override fun onCreate() {
        super.onCreate()
        cache = WeatherCache(this)
        scheduleWeatherRefresh()
    }

    private fun scheduleWeatherRefresh() {
        val constraints = Constraints.Builder()
            .setRequiredNetworkType(NetworkType.CONNECTED)
            .build()
        val request = PeriodicWorkRequestBuilder<WeatherRefreshWorker>(6, TimeUnit.HOURS)
            .setConstraints(constraints)
            .setBackoffCriteria(
                BackoffPolicy.EXPONENTIAL,
                15,
                TimeUnit.MINUTES
            )
            .build()
        WorkManager.getInstance(this).enqueueUniquePeriodicWork(
            WEATHER_REFRESH_WORK,
            ExistingPeriodicWorkPolicy.KEEP,
            request
        )
    }

    companion object {
        const val WEATHER_REFRESH_WORK = "pulse-weather-refresh"
    }
}
