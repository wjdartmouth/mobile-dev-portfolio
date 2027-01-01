package com.jianwang.portfolio.syncnotes.ui

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jianwang.portfolio.syncnotes.R
import com.jianwang.portfolio.syncnotes.data.NoteEntity
import com.jianwang.portfolio.syncnotes.sync.SyncMode
import java.text.DateFormat
import java.util.Date
import java.util.Locale

@Composable
fun NotesRoot(vm: NotesViewModel = viewModel()) {
    val nav = rememberNavController()
    val notes by vm.notes.collectAsState()
    val mode by vm.mode.collectAsState()
    val status by vm.status.collectAsState()
    val message by vm.message.collectAsState()
    val snack = remember { SnackbarHostState() }

    LaunchedEffect(message) {
        message?.let {
            snack.showSnackbar(it)
            vm.clearMessage()
        }
    }

    if (mode == SyncMode.FIRESTORE && status == com.jianwang.portfolio.syncnotes.sync.AccountSyncStatus.NO_ACCOUNT) {
        val email = remember { androidx.compose.runtime.mutableStateOf("") }
        val password = remember { androidx.compose.runtime.mutableStateOf("") }
        androidx.compose.material3.AlertDialog(
            onDismissRequest = { vm.setMode(SyncMode.LOCAL_ONLY) },
            title = { Text(stringResource(R.string.status_no_account)) },
            text = {
                Column {
                    OutlinedTextField(email.value, { email.value = it }, label = { Text(stringResource(R.string.email)) })
                    OutlinedTextField(password.value, { password.value = it },
                        visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                        label = { Text(stringResource(R.string.password)) })
                    message?.let { Text(it) }
                }
            },
            confirmButton = { TextButton(onClick = { vm.signIn(email.value, password.value) }) {
                Text(stringResource(R.string.sign_in))
            } },
            dismissButton = { TextButton(onClick = { vm.setMode(SyncMode.LOCAL_ONLY) }) {
                Text(stringResource(R.string.status_disabled))
            } }
        )
    }
    Scaffold(snackbarHost = { SnackbarHost(snack) }) { padding ->
        NavHost(nav, startDestination = "list", modifier = Modifier.padding(padding)) {
            composable("list") {
                ListScreen(
                    notes, mode, stringResource(status.labelRes),
                    onMode = vm::setMode,
                    onSync = vm::syncNow,
                    onAdd = { vm.startNew(); nav.navigate("edit") },
                    onOpen = { vm.edit(it); nav.navigate("edit") },
                    onDelete = vm::delete,
                    onPin = vm::togglePin
                )
            }
            composable("edit") {
                EditorScreen(vm, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ListScreen(
    notes: List<NoteEntity>,
    mode: SyncMode,
    statusTitle: String,
    onMode: (SyncMode) -> Unit,
    onSync: () -> Unit,
    onAdd: () -> Unit,
    onOpen: (NoteEntity) -> Unit,
    onDelete: (NoteEntity) -> Unit,
    onPin: (NoteEntity) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onSync) {
                        Icon(Icons.Default.Sync, contentDescription = stringResource(R.string.cd_sync))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_new))
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            Card(Modifier.fillMaxWidth().padding(16.dp)) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(
                            if (mode == SyncMode.LOCAL_ONLY) Icons.Default.CloudOff else Icons.Default.Cloud,
                            contentDescription = stringResource(
                                if (mode == SyncMode.LOCAL_ONLY) R.string.cd_local else R.string.cd_cloud
                            )
                        )
                        val statusLabel = stringResource(R.string.cd_status, statusTitle)
                        Text(statusTitle, fontWeight = FontWeight.Medium,
                            modifier = Modifier.semantics { contentDescription = statusLabel })
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = mode == SyncMode.LOCAL_ONLY,
                            onClick = { onMode(SyncMode.LOCAL_ONLY) },
                            label = { Text(stringResource(R.string.mode_local)) }
                        )
                        FilterChip(
                            selected = mode == SyncMode.FIRESTORE,
                            onClick = { onMode(SyncMode.FIRESTORE) },
                            label = { Text(stringResource(R.string.mode_firestore)) }
                        )
                    }
                    Text(
                        stringResource(R.string.mode_explainer),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (notes.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(stringResource(R.string.empty), color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(notes, key = { it.id }) { note ->
                        NoteCard(note, onOpen, onDelete, onPin)
                    }
                }
            }
        }
    }
}

@Composable
private fun NoteCard(
    note: NoteEntity,
    onOpen: (NoteEntity) -> Unit,
    onDelete: (NoteEntity) -> Unit,
    onPin: (NoteEntity) -> Unit
) {
    val fmt = remember { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, java.util.Locale.getDefault()) }
    Card(Modifier.fillMaxWidth().clickable { onOpen(note) }) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(note.title, fontWeight = FontWeight.SemiBold)
                Text(note.body.take(80), style = MaterialTheme.typography.bodySmall, maxLines = 2)
                Text(
                    stringResource(R.string.rev_line, note.revision, fmt.format(Date(note.updatedAt))),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            IconButton(onClick = { onPin(note) }) {
                Icon(Icons.Default.PushPin, contentDescription = stringResource(if (note.isPinned) R.string.cd_unpin else R.string.cd_pin),
                    tint = if (note.isPinned) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant)
            }
            IconButton(onClick = { onDelete(note) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete, note.title))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditorScreen(vm: NotesViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val editor by vm.editor.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TopAppBar(
            title = { Text(stringResource(if (editor.id == null) R.string.new_note else R.string.edit_note)) },
            navigationIcon = { TextButton(onClick = onBack) { Text(stringResource(R.string.close)) } },
            actions = {
                TextButton(onClick = vm::togglePinEditor) { Text(stringResource(if (editor.pinned) R.string.cd_unpin else R.string.cd_pin)) }
                TextButton(onClick = { vm.save(onSaved) }) { Text(stringResource(R.string.save)) }
            }
        )
        OutlinedTextField(editor.title, vm::updateTitle, label = { Text(stringResource(R.string.field_title)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        OutlinedTextField(
            editor.body,
            vm::updateBody,
            label = { Text(stringResource(R.string.field_body)) },
            modifier = Modifier.fillMaxWidth(),
            minLines = 6
        )
    }
}
