package com.jianwang.portfolio.ledgerlite.ui

import android.content.Context
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.isTraversalGroup
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.jianwang.portfolio.ledgerlite.R
import com.jianwang.portfolio.ledgerlite.data.CsvExporter
import com.jianwang.portfolio.ledgerlite.data.Expense
import com.jianwang.portfolio.ledgerlite.data.ExpenseCategory
import java.util.TimeZone

private val categoryColors = listOf(
    Color(0xFF4CAF50), Color(0xFF2196F3), Color(0xFF9C27B0),
    Color(0xFFFF9800), Color(0xFFE91E63), Color(0xFF00BCD4), Color(0xFF795548)
)

@Composable
fun LedgerRoot(vm: LedgerViewModel = viewModel()) {
    val nav = rememberNavController()
    val locale = LocalConfiguration.current.locales[0]
    val zone = TimeZone.getDefault()
    val ledger by remember(vm, locale, zone) { vm.ledger(locale, zone) }
        .collectAsState(initial = LedgerContent())
    val query by vm.searchQuery.collectAsState()
    val cat by vm.selectedCategory.collectAsState()
    val context = LocalContext.current

    NavHost(nav, startDestination = "home") {
        composable("home") {
            HomeScreen(
                ledger, query, cat,
                onQuery = vm::setQuery,
                onCategory = vm::setCategoryFilter,
                onDelete = vm::delete,
                onAdd = { vm.resetForm(); nav.navigate("add") },
                onShare = { CsvExporter.share(context, ledger.rows.map { it.expense }) }
            )
        }
        composable("add") {
            AddExpenseScreen(vm, onBack = { nav.popBackStack() }, onSaved = { nav.popBackStack() })
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeScreen(
    ledger: LedgerContent,
    query: String,
    category: ExpenseCategory?,
    onQuery: (String) -> Unit,
    onCategory: (ExpenseCategory?) -> Unit,
    onDelete: (Expense) -> Unit,
    onAdd: () -> Unit,
    onShare: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name)) },
                actions = {
                    IconButton(onClick = onShare) {
                        Icon(Icons.Default.Share, contentDescription = stringResource(R.string.cd_export))
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add))
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            OutlinedTextField(
                value = query, onValueChange = onQuery,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text(stringResource(R.string.search_hint)) }, singleLine = true
            )
            LazyRow(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(selected = category == null, onClick = { onCategory(null) }, label = { Text(stringResource(R.string.filter_all)) })
                }
                items(ExpenseCategory.entries) { c ->
                    FilterChip(selected = category == c, onClick = { onCategory(c) }, label = { Text(stringResource(c.labelRes)) })
                }
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, top = 16.dp, end = 16.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(ledger.summaries, key = { "summary:${it.code}" }, contentType = { "summary" }) { summary ->
                    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                            DonutChart(summary, Modifier.size(96.dp))
                            Spacer(Modifier.size(16.dp))
                            Column {
                                Text(stringResource(R.string.total), style = MaterialTheme.typography.labelMedium)
                                val totalLabel = stringResource(R.string.cd_total, summary.amount)
                                Text(summary.amount, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                                    modifier = Modifier.semantics { contentDescription = totalLabel })
                                Text(stringResource(R.string.expense_count, summary.count), style = MaterialTheme.typography.bodyMedium)
                            }
                        }
                    }
                }
                if (ledger.rows.isEmpty()) {
                    item { Text(stringResource(R.string.empty), color = MaterialTheme.colorScheme.onSurfaceVariant) }
                }
                items(ledger.rows, key = { it.expense.id }, contentType = { "expense" }) { row ->
                    ExpenseRow(row, onDelete)
                }
            }
        }
    }
}

@Composable
private fun DonutChart(summary: CurrencySummary, modifier: Modifier) {
    val total = summary.minor.coerceAtLeast(1)
    val entries = ExpenseCategory.entries
    val totals = summary.categories.map { (name, value) ->
        val category = ExpenseCategory.entries.firstOrNull { it.name == name }
        val label = category?.let { stringResource(it.labelRes) } ?: name
        "$label ${value.amount}"
    }
    val chartLabel = (listOf(stringResource(R.string.cd_chart)) + totals).joinToString(", ")
    Canvas(modifier.semantics { contentDescription = chartLabel }) {
        var start = -90f
        entries.forEachIndexed { idx, cat ->
            val value = summary.categories[cat.name]?.minor ?: 0L
            if (value == 0L) return@forEachIndexed
            val sweep = 360f * value / total
            drawArc(
                color = categoryColors[idx % categoryColors.size],
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                style = Stroke(width = 22.dp.toPx(), cap = StrokeCap.Butt)
            )
            start += sweep
        }
    }
}

@Composable
private fun ExpenseRow(row: ExpenseDisplay, onDelete: (Expense) -> Unit) {
    val expense = row.expense
    val categoryLabel = stringResource(expense.categoryRes())
    // Only the background needs rounded corners. Avoid clipping every child as the list moves.
    val colors = CardDefaults.cardColors()
    CompositionLocalProvider(LocalContentColor provides colors.contentColor) {
        Row(
            Modifier.fillMaxWidth()
                .background(colors.containerColor, CardDefaults.shape)
                .semantics { isTraversalGroup = true }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Text(expense.title, fontWeight = FontWeight.Medium)
                Text(stringResource(R.string.row_meta, categoryLabel, row.date), style = MaterialTheme.typography.bodyMedium)
            }
            Text(row.amount, fontWeight = FontWeight.SemiBold)
            IconButton(onClick = { onDelete(expense) }) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.cd_delete, expense.title))
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddExpenseScreen(vm: LedgerViewModel, onBack: () -> Unit, onSaved: () -> Unit) {
    val form by vm.form.collectAsState()
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        TopAppBar(title = { Text(stringResource(R.string.add_title)) }, navigationIcon = {
            TextButton(onClick = onBack) { Text(stringResource(R.string.cancel)) }
        }, actions = {
            TextButton(onClick = { vm.save(onSaved) }) { Text(stringResource(R.string.save)) }
        })
        OutlinedTextField(form.title, vm::updateTitle, label = { Text(stringResource(R.string.field_title)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            for (code in listOf("USD", "JPY")) {
                FilterChip(selected = code == form.currency, onClick = { vm.updateCurrency(code) },
                    label = { Text(code) })
            }
        }
        OutlinedTextField(form.amount, vm::updateAmount, label = { Text(stringResource(R.string.field_amount)) }, modifier = Modifier.fillMaxWidth(), singleLine = true)
        Text(stringResource(R.string.field_category), modifier = Modifier.semantics { heading() })
        LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(ExpenseCategory.entries) { c ->
                FilterChip(selected = form.category == c, onClick = { vm.updateCategory(c) }, label = { Text(stringResource(c.labelRes)) })
            }
        }
        OutlinedTextField(form.note, vm::updateNote, label = { Text(stringResource(R.string.field_note)) }, modifier = Modifier.fillMaxWidth())
        form.error?.let { Text(it, color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite }) }
    }
}

private fun Expense.categoryRes(): Int =
    ExpenseCategory.entries.firstOrNull { it.name == category }?.labelRes ?: R.string.cat_other
