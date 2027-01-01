package com.jianwang.portfolio.pulseweather.ui

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.jianwang.portfolio.pulseweather.R
import com.jianwang.portfolio.pulseweather.data.HourlyPoint
import com.jianwang.portfolio.pulseweather.data.WeatherBundle
import com.jianwang.portfolio.pulseweather.data.weatherLabelRes
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WeatherRoot(vm: WeatherViewModel = viewModel()) {
    val ui by vm.ui.collectAsState()
    val query by vm.query.collectAsState()
    val results by vm.results.collectAsState()
    val permission = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        vm.useDeviceLocation()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = vm::toggleUnit) {
                        Icon(Icons.Default.Thermostat, contentDescription = stringResource(R.string.cd_toggle_unit))
                    }
                    IconButton(onClick = {
                        if (vm.hasLocationPermission()) vm.useDeviceLocation()
                        else permission.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
                    }) { Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.cd_location)) }
                    IconButton(onClick = vm::refresh) { Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.cd_refresh)) }
                }
            )
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = query,
                    onValueChange = vm::setQuery,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.search_hint)) },
                    singleLine = true
                )
                IconButton(onClick = vm::search) { Icon(Icons.Default.Search, contentDescription = stringResource(R.string.cd_search)) }
            }
            if (results.isNotEmpty()) {
                LazyColumn(Modifier.height(160.dp)) {
                    items(results) { g ->
                        Text(
                            g.display,
                            modifier = Modifier.fillMaxWidth().clickable { vm.selectCity(g) }.padding(12.dp)
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            when (val state = ui) {
                WeatherUi.Idle -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.idle_prompt), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                WeatherUi.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    val loading = stringResource(R.string.cd_loading)
                    CircularProgressIndicator(Modifier.semantics { contentDescription = loading })
                }
                is WeatherUi.Error -> Column(Modifier.fillMaxSize()) {
                    Text(state.message, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                    androidx.compose.material3.TextButton(onClick = vm::refresh) {
                        Text(stringResource(R.string.retry))
                    }
                    state.cached?.let { WeatherDashboard(it, state.useF) }
                }
                is WeatherUi.Ready -> WeatherDashboard(state.bundle, state.useF)
            }
        }
    }
}

@Composable
private fun WeatherDashboard(bundle: WeatherBundle, useF: Boolean) {
    fun Double.display(): String {
        val v = if (useF) this * 9 / 5 + 32 else this
        val number = java.text.NumberFormat.getIntegerInstance(Locale.getDefault()).format(v.toInt())
        val unit = if (useF) "°F" else "°C"
        return number + unit
    }
    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(20.dp)) {
                    Text(bundle.placeName, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (bundle.fromCache) Text(stringResource(R.string.offline_cache), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.secondary)
                    val tempText = bundle.currentTempC.display()
                    val tempLabel = stringResource(R.string.cd_temperature, tempText)
                    Text(tempText, style = MaterialTheme.typography.displayLarge, fontWeight = FontWeight.Bold, maxLines = 1,
                        modifier = Modifier.semantics { contentDescription = tempLabel })
                    Text(stringResource(weatherLabelRes(bundle.weatherCode)), style = MaterialTheme.typography.titleMedium)
                    Text(
                        stringResource(
                            R.string.wind_updated,
                            bundle.windspeed.toInt(),
                            DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault()).format(Date(bundle.fetchedAt))
                        )
                    )
                }
            }
        }
        item {
            Text(stringResource(R.string.next_24), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            HourlyChart(bundle.hourly, useF)
        }
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(bundle.hourly.take(12)) { h ->
                    Card {
                        val hourLabel = formatHour(h.time)
                        val hourTemp = h.tempC.let { if (useF) it * 9 / 5 + 32 else it }.toInt().toString() + "°"
                        val hourDescription = stringResource(R.string.hour_temp, hourLabel, hourTemp)
                        Column(
                            Modifier
                                .padding(10.dp)
                                .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                                .semantics { contentDescription = hourDescription },
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(hourLabel, style = MaterialTheme.typography.bodyMedium)
                            Text(hourTemp, style = MaterialTheme.typography.bodyLarge)
                        }
                    }
                }
            }
        }
        item {
            Text(stringResource(R.string.forecast_7), style = MaterialTheme.typography.titleMedium, modifier = Modifier.semantics { heading() })
            bundle.daily.forEach { d ->
                val day = formatDay(d.date)
                val condition = stringResource(weatherLabelRes(d.code))
                val range = stringResource(
                    R.string.temp_range,
                    d.minC.let { if (useF) it * 9 / 5 + 32 else it }.toInt(),
                    d.maxC.let { if (useF) it * 9 / 5 + 32 else it }.toInt()
                )
                val rowLabel = stringResource(R.string.day_row, day, condition, range)
                Row(
                    Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).semantics { contentDescription = rowLabel },
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(day, style = MaterialTheme.typography.bodyLarge)
                    Text(condition, style = MaterialTheme.typography.bodyLarge)
                    Text(range, style = MaterialTheme.typography.bodyLarge)
                }
            }
        }
    }
}

@Composable
private fun HourlyChart(points: List<HourlyPoint>, useF: Boolean) {
    if (points.isEmpty()) return
    val temps = points.map { if (useF) it.tempC * 9 / 5 + 32 else it.tempC }
    val minT = temps.minOrNull() ?: 0.0
    val maxT = temps.maxOrNull() ?: 1.0
    val span = max(1.0, maxT - minT)
    val line = MaterialTheme.colorScheme.primary
    Card(Modifier.fillMaxWidth().height(140.dp)) {
        val chartLabel = stringResource(R.string.cd_hourly_chart)
        Canvas(Modifier.fillMaxSize().padding(12.dp).semantics { contentDescription = chartLabel }) {
            val path = Path()
            points.indices.forEach { i ->
                val x = size.width * i / max(1, points.lastIndex)
                val y = size.height * (1f - ((temps[i] - minT) / span).toFloat())
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            drawPath(path, color = line, style = Stroke(width = 4f, cap = StrokeCap.Round))
            points.indices.forEach { i ->
                val x = size.width * i / max(1, points.lastIndex)
                val y = size.height * (1f - ((temps[i] - minT) / span).toFloat())
                drawCircle(line, radius = 5f, center = Offset(x, y))
            }
        }
    }
}

private fun formatHour(iso: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd'T'HH:mm", Locale.US)
    val date = parser.parse(iso.take(16)) ?: return iso.takeLast(5)
    return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT, Locale.getDefault()).format(date)
}

private fun formatDay(iso: String): String {
    val parser = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    val date = parser.parse(iso) ?: return iso
    return DateFormat.getDateInstance(DateFormat.MEDIUM, Locale.getDefault()).format(date)
}
