package com.jianwang.portfolio.pulseweather.data

import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.roundToLong

data class Place(val latitude: Double, val longitude: Double, val name: String) {
    val key get() = "${(latitude * 10000).roundToLong()}_${(longitude * 10000).roundToLong()}"
    constructor(value: WeatherBundle) : this(value.latitude, value.longitude, value.placeName)
}

/** One instance shared by the foreground and WorkManager in PulseWeatherApp. */
class ForecastFiles(private val dir: File) {
    data class Ticket(val place: Place, val order: Long, val background: Boolean)
    private val json = Json { ignoreUnknownKeys = true }
    private var sequence = 0L
    private var selected = 0L
    private val committed = mutableMapOf<String, Long>()
    private val latest get() = File(dir, "weather_cache.json")
    private fun file(place: Place) = File(dir, "forecast_${place.key}.json")

    @Synchronized
    fun begin(place: Place, background: Boolean = false): Ticket {
        val order = ++sequence
        if (!background) selected = order
        return Ticket(place, order, background)
    }

    suspend fun load(place: Place? = null) = withContext(Dispatchers.IO) { read(place) }

    private fun read(place: Place?): WeatherBundle? {
        val file = place?.let(::file) ?: latest
        return try {
            val c = json.decodeFromString<CachedWeather>(file.readText())
            if (c.latitude !in -90.0..90.0 || c.longitude !in -180.0..180.0) return null
            if (place != null && Place(c.latitude, c.longitude, c.placeName).key != place.key) return null
            WeatherBundle(place?.name ?: c.placeName, c.latitude, c.longitude, c.currentTempC,
                c.windspeed, c.weatherCode, c.hourly, c.daily, c.fetchedAt, fromCache = true)
        } catch (_: java.io.IOException) { null }
          catch (_: IllegalArgumentException) { null }
    }

    private fun replace(file: File, data: String) {
        val temp = File(dir, file.name + ".tmp")
        temp.writeText(data)
        Files.move(temp.toPath(), file.toPath(), StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING)
    }

    suspend fun save(ticket: Ticket, value: WeatherBundle): Boolean = withContext(Dispatchers.IO) {
        val place = ticket.place
        val data = json.encodeToString(CachedWeather(place.name, place.latitude, place.longitude,
            value.currentTempC, value.windspeed, value.weatherCode, value.hourly, value.daily, value.fetchedAt))
        synchronized(this@ForecastFiles) {
            ensureActive()
            if (!ticket.background && selected != ticket.order) return@synchronized false
            if ((committed[place.key] ?: 0L) > ticket.order) return@synchronized false
            replace(file(place), data)
            committed[place.key] = ticket.order
            if (!ticket.background || read(null)?.let { Place(it).key } == place.key) replace(latest, data)
            true
        }
    }
}
