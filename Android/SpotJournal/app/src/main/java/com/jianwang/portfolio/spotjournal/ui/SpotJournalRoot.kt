package com.jianwang.portfolio.spotjournal.ui

import android.Manifest
import android.net.Uri
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.MyLocation
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import coil.compose.AsyncImage
import com.jianwang.portfolio.spotjournal.R
import com.jianwang.portfolio.spotjournal.data.JournalEntry
import com.jianwang.portfolio.spotjournal.domain.JournalPin
import java.io.File
import java.util.Locale
import java.util.TimeZone
import org.json.JSONArray
import org.json.JSONObject

@Composable
fun SpotJournalRoot(vm: JournalViewModel = viewModel()) {
    val nav = rememberNavController()
    val back by nav.currentBackStackEntryAsState()
    val route = back?.destination?.route ?: "list"
    val locale = LocalConfiguration.current.locales[0]
    val zone = TimeZone.getDefault()
    val rows by remember(vm, locale, zone) { vm.rows(locale, zone) }
        .collectAsState(initial = emptyList())
    val query by vm.searchQuery.collectAsState()

    Scaffold(
        bottomBar = {
            if (route == "list" || route == "map") {
                NavigationBar {
                    NavigationBarItem(
                        selected = route == "list",
                        onClick = { nav.navigate("list") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.List, contentDescription = stringResource(R.string.tab_list)) },
                        label = { Text(stringResource(R.string.tab_list)) }
                    )
                    NavigationBarItem(
                        selected = route == "map",
                        onClick = { nav.navigate("map") { launchSingleTop = true } },
                        icon = { Icon(Icons.Default.Map, contentDescription = stringResource(R.string.tab_map)) },
                        label = { Text(stringResource(R.string.tab_map)) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (route == "list" || route == "map") {
                FloatingActionButton(onClick = {
                    vm.startNew()
                    nav.navigate("edit/new")
                }) { Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_new_entry)) }
            }
        }
    ) { padding ->
        NavHost(nav, startDestination = "list", modifier = Modifier.padding(padding)) {
            composable("list") {
                ListScreen(rows, query, onQuery = vm::setQuery, onOpen = {
                    vm.edit(it); nav.navigate("edit/${it.id}")
                }, onDelete = vm::delete)
            }
            composable("map") {
                MapScreen(remember(rows) { rows.map { it.entry } }) { entry ->
                    vm.edit(entry); nav.navigate("edit/${entry.id}")
                }
            }
            composable(
                "edit/{id}",
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) {
                EditorScreen(vm, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListScreen(
    rows: List<JournalRow>,
    query: String,
    onQuery: (String) -> Unit,
    onOpen: (JournalEntry) -> Unit,
    onDelete: (JournalEntry) -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        TopAppBar(title = { Text(stringResource(R.string.app_name)) })
        OutlinedTextField(
            value = query,
            onValueChange = onQuery,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            placeholder = { Text(stringResource(R.string.search_hint)) },
            singleLine = true
        )
        if (rows.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.empty_spots), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rows, key = { it.entry.id }, contentType = { it.entry.photoPath != null }) { row ->
                    EntryCard(row, onOpen, onDelete)
                }
            }
        }
    }
}

@Composable
private fun EntryCard(row: JournalRow, onOpen: (JournalEntry) -> Unit, onDelete: (JournalEntry) -> Unit) {
    val entry = row.entry
    // Only the background needs rounded corners. Avoid clipping every child as the list moves.
    val colors = CardDefaults.cardColors()
    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
        Row(
            Modifier.fillMaxWidth().clickable { onOpen(entry) }
                .background(colors.containerColor, CardDefaults.shape)
                .semantics { isTraversalGroup = true }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (entry.photoPath != null) {
                AsyncImage(
                    model = File(entry.photoPath),
                    contentDescription = stringResource(R.string.cd_photo, entry.title),
                    modifier = Modifier.size(72.dp).clip(RoundedCornerShape(8.dp)),
                    contentScale = ContentScale.Crop
                )
                Spacer(Modifier.width(12.dp))
            }
            Column(Modifier.weight(1f)) {
                Text(entry.title, fontWeight = FontWeight.SemiBold)
                if (entry.placeLabel != null) Text(entry.placeLabel!!, style = MaterialTheme.typography.bodySmall)
                Text(row.date, style = MaterialTheme.typography.bodySmall)
            }
            IconButton(onClick = { onDelete(entry) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete, entry.title))
            }
        }
    }
}

@Composable
private fun MapScreen(entries: List<JournalEntry>, onOpen: (JournalEntry) -> Unit) {
    val withCoords = entries.filter { JournalPin.hasCoordinate(it.latitude, it.longitude) }
    Column(Modifier.fillMaxSize()) {
        Text(
            stringResource(R.string.map_title),
            style = MaterialTheme.typography.headlineSmall,
            modifier = Modifier.padding(16.dp).semantics { heading() }
        )
        if (withCoords.isEmpty()) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(stringResource(R.string.map_empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            OsmMap(withCoords, Modifier.weight(1f).fillMaxWidth())
            LazyColumn(Modifier.height(160.dp), contentPadding = PaddingValues(8.dp)) {
                items(withCoords, key = { it.id }) { e ->
                    val place = e.placeLabel ?: "${e.latitude}, ${e.longitude}"
                    Text(
                        stringResource(R.string.map_row, e.title, place),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.fillMaxWidth().defaultMinSize(minHeight = 48.dp).clickable { onOpen(e) }.padding(vertical = 12.dp, horizontal = 8.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun OsmMap(entries: List<JournalEntry>, modifier: Modifier = Modifier) {
    val html = remember(entries) { buildLeafletHtml(entries) }
    val mapLabel = stringResource(R.string.cd_map, entries.size)
    AndroidView(
        modifier = modifier.semantics { contentDescription = mapLabel },
        factory = { ctx ->
            WebView(ctx).apply {
                settings.javaScriptEnabled = true
                settings.domStorageEnabled = true
                webViewClient = WebViewClient()
                loadDataWithBaseURL("https://leafletjs.com/", html, "text/html", "UTF-8", null)
            }
        },
        update = { it.loadDataWithBaseURL("https://leafletjs.com/", html, "text/html", "UTF-8", null) }
    )
}

private fun buildLeafletHtml(entries: List<JournalEntry>): String {
    val arr = JSONArray()
    entries.forEach { e ->
        arr.put(JSONObject().apply {
            put("lat", e.latitude)
            put("lng", e.longitude)
            put("title", e.title)
            put("label", e.placeLabel ?: "")
        })
    }
    val center = entries.first()
    return """
<!DOCTYPE html><html><head>
<meta name="viewport" content="width=device-width, initial-scale=1.0">
<link rel="stylesheet" href="https://unpkg.com/leaflet@1.9.4/dist/leaflet.css"/>
<script src="https://unpkg.com/leaflet@1.9.4/dist/leaflet.js"></script>
<style>html,body,#map{height:100%;margin:0}</style>
</head><body><div id="map"></div><script>
var map = L.map('map').setView([${center.latitude}, ${center.longitude}], 12);
L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
  maxZoom: 19, attribution: '&copy; OpenStreetMap'
}).addTo(map);
var pins = $arr;
pins.forEach(function(p){
  L.marker([p.lat,p.lng]).addTo(map).bindPopup('<b>'+p.title+'</b><br/>'+p.label);
});
if (pins.length > 1) {
  var g = pins.map(function(p){return [p.lat,p.lng];});
  map.fitBounds(g, {padding:[24,24]});
}
</script></body></html>
""".trimIndent()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScreen(vm: JournalViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val state by vm.editor.collectAsState()
    val context = LocalContext.current
    var capturePath by remember { mutableStateOf<String?>(null) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) vm.captureLocation()
    }
    val photoPicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) vm.onPickedPhoto(uri)
    }
    val takePicture = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        if (ok) capturePath?.let { vm.onCapturedPhoto(it) }
    }

    Column(Modifier.fillMaxSize()) {
        TopAppBar(
            title = { Text(stringResource(if (state.id == null) R.string.new_spot else R.string.edit_spot)) },
            navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.close)) } },
            actions = {
                TextButton(onClick = { vm.save(onSaved) }, enabled = !state.saving) {
                    Text(stringResource(if (state.saving) R.string.saving else R.string.save))
                }
            }
        )
        Column(Modifier.verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedTextField(state.title, vm::updateTitle, label = { Text(stringResource(R.string.title)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
            OutlinedTextField(
                state.note,
                vm::updateNote,
                label = { Text(stringResource(R.string.note)) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = { photoPicker.launch("image/*") }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Icon(Icons.Default.PhotoLibrary, contentDescription = stringResource(R.string.cd_gallery)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.gallery))
                }
                Button(onClick = {
                    val (file, uri) = vm.createCaptureUri()
                    capturePath = file.absolutePath
                    takePicture.launch(uri)
                }, modifier = Modifier.defaultMinSize(minHeight = 48.dp)) {
                    Icon(Icons.Default.CameraAlt, contentDescription = stringResource(R.string.cd_camera)); Spacer(Modifier.width(6.dp)); Text(stringResource(R.string.camera))
                }
            }
            if (state.photoPath != null) {
                AsyncImage(
                    model = File(state.photoPath!!),
                    contentDescription = stringResource(R.string.cd_selected_photo),
                    modifier = Modifier.fillMaxWidth().height(180.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = {
                    if (vm.hasLocationPermission()) vm.captureLocation()
                    else permissionLauncher.launch(arrayOf(
                        Manifest.permission.ACCESS_FINE_LOCATION,
                        Manifest.permission.ACCESS_COARSE_LOCATION
                    ))
                }) { Icon(Icons.Default.MyLocation, contentDescription = stringResource(R.string.cd_capture_location)) }
                if (state.locating) {
                    val locating = stringResource(R.string.cd_locating)
                    CircularProgressIndicator(
                        Modifier.size(24.dp).semantics { contentDescription = locating },
                        strokeWidth = 2.dp
                    )
                } else Text(
                    state.placeLabel ?: state.latitude?.let {
                        String.format(Locale.getDefault(), "%.4f, %.4f", it, state.longitude)
                    } ?: stringResource(R.string.no_location),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
        }
    }
}
