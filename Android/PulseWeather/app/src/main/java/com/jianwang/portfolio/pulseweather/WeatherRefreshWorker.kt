package com.jianwang.portfolio.pulseweather

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jianwang.portfolio.pulseweather.data.WeatherApi

class WeatherRefreshWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val files = (applicationContext as PulseWeatherApp).cache.forecasts
        val cached = files.load()
            ?: return Result.success()

        return try {
            val ticket = files.begin(com.jianwang.portfolio.pulseweather.data.Place(cached), background = true)
            val fresh = WeatherApi().forecast(
                lat = cached.latitude,
                lon = cached.longitude,
                placeName = cached.placeName
            )
            files.save(ticket, fresh)
            Result.success()
        } catch (cancelled: kotlinx.coroutines.CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
