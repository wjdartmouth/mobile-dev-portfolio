package com.jianwang.portfolio.pulseweather.ui

import android.Manifest
import android.app.Application
import android.content.pm.PackageManager
import android.location.Geocoder
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource
import com.jianwang.portfolio.pulseweather.PulseWeatherApp
import com.jianwang.portfolio.pulseweather.R
import com.jianwang.portfolio.pulseweather.data.GeoResult
import com.jianwang.portfolio.pulseweather.data.WeatherApi
import com.jianwang.portfolio.pulseweather.data.WeatherBundle
import com.jianwang.portfolio.pulseweather.data.Place
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.util.Locale
import kotlin.coroutines.resume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine

sealed interface WeatherUi {
    data object Idle : WeatherUi
    data object Loading : WeatherUi
    data class Ready(val bundle: WeatherBundle, val useF: Boolean) : WeatherUi
    data class Error(val message: String, val cached: WeatherBundle? = null, val useF: Boolean = false) : WeatherUi
}

class WeatherViewModel(
    app: Application,
    private val api: com.jianwang.portfolio.pulseweather.data.WeatherService
) : AndroidViewModel(app) {
    constructor(app: Application) : this(app, WeatherApi())
    private val cache = (app as PulseWeatherApp).cache

    private val _ui = MutableStateFlow<WeatherUi>(WeatherUi.Idle)
    val ui: StateFlow<WeatherUi> = _ui.asStateFlow()

    private val _results = MutableStateFlow<List<GeoResult>>(emptyList())
    val results: StateFlow<List<GeoResult>> = _results.asStateFlow()

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private var useF = false
    private val files = cache.forecasts
    private var searchJob: Job? = null
    private var forecastJob: Job? = null
    private var target: Place? = null
    private var retrySearch = false
    private var retryLocation = false

    init {
        viewModelScope.launch {
            cache.preferFahrenheit.collect { f ->
                useF = f
                val cur = _ui.value
                if (cur is WeatherUi.Ready) _ui.value = cur.copy(useF = f)
                if (cur is WeatherUi.Error) _ui.value = cur.copy(useF = f)
            }
        }
        forecastJob = viewModelScope.launch {
            files.load()?.let {
                target = Place(it)
                _ui.value = WeatherUi.Ready(it, useF)
            }
        }
    }

    fun setQuery(q: String) {
        searchJob?.cancel()
        _results.value = emptyList()
        _query.value = q
    }

    fun search() {
        searchJob?.cancel()
        val query = _query.value.trim()
        searchJob = viewModelScope.launch {
            try {
                _results.value = api.searchCities(query)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                ensureActive()
                _results.value = emptyList()
                val message = if (query.isEmpty()) R.string.error_empty_query else R.string.error_search
                retrySearch = true
                _ui.value = WeatherUi.Error(getApplication<Application>().getString(message))
            }
        }
    }

    fun selectCity(geo: GeoResult) = request(Place(geo.latitude, geo.longitude, geo.display))

    fun refresh() {
        if (retrySearch) search() else request(if (retryLocation) null else target)
    }

    fun toggleUnit() {
        viewModelScope.launch { cache.setPreferFahrenheit(!useF) }
    }

    fun useDeviceLocation() = request(null)

    private fun request(requested: Place?) {
        forecastJob?.cancel()
        searchJob?.cancel()
        _results.value = emptyList()
        retrySearch = false
        retryLocation = requested == null
        forecastJob = viewModelScope.launch {
            val app = getApplication<Application>()
            _ui.value = WeatherUi.Loading
            val place = requested ?: run {
                val loc = currentLocation()
                if (loc == null) {
                    _ui.value = WeatherUi.Error(app.getString(R.string.error_location))
                    return@launch
                }
                val name = withContext(Dispatchers.IO) { reverseGeocode(loc.first, loc.second) }
                Place(loc.first, loc.second, name ?: app.getString(R.string.current_location))
            }
            target = place
            retryLocation = false
            val ticket = files.begin(place)
            val cached = files.load(place)
            if (cached != null) _ui.value = WeatherUi.Ready(cached, useF)
            try {
                val fresh = api.forecast(place.latitude, place.longitude, place.name)
                ensureActive()
                try {
                    if (!files.save(ticket, fresh)) {
                        val newer = files.load(place)
                        if (newer != null) {
                            _ui.value = WeatherUi.Ready(newer, useF)
                            return@launch
                        }
                    }
                } catch (_: java.io.IOException) {
                    // A cache write failure must not hide a fresh forecast.
                }
                ensureActive()
                _ui.value = WeatherUi.Ready(fresh, useF)
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                ensureActive()
                _ui.value = WeatherUi.Error(
                    app.getString(R.string.error_city, place.name), cached, useF
                )
            }
        }
    }

    private suspend fun currentLocation(): Pair<Double, Double>? {
        val ctx = getApplication<Application>()
        val fine = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
        val coarse = ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
        if (!fine && !coarse) return null
        return try {
            val client = LocationServices.getFusedLocationProviderClient(ctx)
            val cts = CancellationTokenSource()
            suspendCancellableCoroutine { cont ->
                client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cts.token)
                    .addOnSuccessListener { loc ->
                        cont.resume(loc?.let { it.latitude to it.longitude })
                    }
                    .addOnFailureListener { cont.resume(null) }
                cont.invokeOnCancellation { cts.cancel() }
            }
        } catch (cancelled: CancellationException) { throw cancelled }
          catch (_: Exception) { null }
    }

    private fun reverseGeocode(lat: Double, lon: Double): String? {
        return try {
            if (!Geocoder.isPresent()) return null
            val geo = Geocoder(getApplication(), Locale.getDefault())
            @Suppress("DEPRECATION")
            geo.getFromLocation(lat, lon, 1)?.firstOrNull()?.let {
                listOfNotNull(it.locality, it.adminArea, it.countryCode).joinToString(", ")
            }
        } catch (cancelled: CancellationException) { throw cancelled }
          catch (_: Exception) { null }
    }

    fun hasLocationPermission(): Boolean {
        val ctx = getApplication<Application>()
        return ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ||
            ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
    }
}
