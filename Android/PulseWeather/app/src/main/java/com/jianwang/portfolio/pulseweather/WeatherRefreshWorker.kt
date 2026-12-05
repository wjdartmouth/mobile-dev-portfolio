package com.jianwang.portfolio.pulseweather

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.jianwang.portfolio.pulseweather.data.WeatherApi
import com.jianwang.portfolio.pulseweather.data.WeatherCache

class WeatherRefreshWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    override suspend fun doWork(): Result {
        val cached = WeatherCache(applicationContext).load()
            ?: return Result.success()

        return try {
            val fresh = WeatherApi().forecast(
                lat = cached.latitude,
                lon = cached.longitude,
                placeName = cached.placeName
            )
            WeatherCache(applicationContext).save(fresh)
            Result.success()
        } catch (_: Exception) {
            Result.retry()
        }
    }
}
