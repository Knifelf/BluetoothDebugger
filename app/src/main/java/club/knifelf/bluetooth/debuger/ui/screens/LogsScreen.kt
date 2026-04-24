package club.knifelf.bluetooth.debuger.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import club.knifelf.bluetooth.debuger.ui.mvi.Intent
import club.knifelf.bluetooth.debuger.ui.mvi.LogEntry
import club.knifelf.bluetooth.debuger.ui.mvi.LogLevel
import club.knifelf.bluetooth.debuger.ui.theme.BleColors
import club.knifelf.bluetooth.debuger.ui.theme.BleShapes
import club.knifelf.bluetooth.debuger.ui.theme.BleTypography
import club.knifelf.bluetooth.debuger.ui.theme.BleDimensions
import club.knifelf.bluetooth.debuger.ui.viewmodel.LogsViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch

/**
 * Screen for displaying BLE interaction logs.
 * Shows a scrollable list of log entries with timestamps, levels, and messages.
 * Provides filtering, search, and export functionality.
 */
@Composable
fun LogsScreen(
    viewModel: LogsViewModel = remember { LogsViewModel() },
    onNavigateBack: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val state by viewModel.state.collectAsState()
    var showExportDialog by remember { mutableStateOf(false) }
    val scope = remember { MainScope() }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            LogsScreenHeader(
                logCount = state.filteredLogs.size,
                onExport = { showExportDialog = true }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Search Bar
            SearchBar(
                searchQuery = state.searchQuery,
                onSearchChange = { query ->
                    scope.launch {
                        viewModel.processIntent(Intent.SearchLogs(query))
                    }
                },
                onClear = {
                    scope.launch {
                        viewModel.processIntent(Intent.SearchLogs(""))
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BleDimensions.Spacing.MD)
            )

            // Filter Panel Toggle
            if (state.showFilterPanel) {
                FilterPanel(
                    selectedLevel = state.filterLevel,
                    selectedTag = state.filterTag,
                    onLevelChange = { level ->
                        scope.launch {
                            viewModel.processIntent(Intent.FilterLogsByLevel(level))
                        }
                    },
                    onTagChange = { tag ->
                        scope.launch {
                            viewModel.processIntent(Intent.FilterLogsByTag(tag))
                        }
                    },
                    onClearFilters = {
                        scope.launch {
                            viewModel.processIntent(Intent.ClearLogsFilters)
                        }
                    },
                    allTags = state.allLogs.map { it.tag }.distinct(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(BleDimensions.Spacing.MD)
                )
            }

            // Toggle Filter Panel Button
            TextButton(
                onClick = {
                    scope.launch {
                        viewModel.processIntent(Intent.ToggleFilterPanel(!state.showFilterPanel))
                    }
                },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(end = BleDimensions.Spacing.MD)
            ) {
                Text(if (state.showFilterPanel) "Hide Filters" else "Show Filters")
            }

            // Logs List or Empty State
            if (state.filteredLogs.isEmpty()) {
                EmptyLogsState(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )
            } else {
                LogsList(
                    logs = state.filteredLogs,
                    expandedLogId = state.expandedLogId,
                    onToggleDetails = { logId ->
                        scope.launch {
                            viewModel.processIntent(Intent.ToggleLogDetails(logId))
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
    }

    // Export Dialog
    if (showExportDialog) {
        ExportDialog(
            logs = state.filteredLogs,
            onExportCsv = { logs ->
                scope.launch {
                    viewModel.processIntent(Intent.ExportLogsAsCsv(logs))
                }
                showExportDialog = false
            },
            onExportJson = { logs ->
                scope.launch {
                    viewModel.processIntent(Intent.ExportLogsAsJson(logs))
                }
                showExportDialog = false
            },
            onShare = {
                scope.launch {
                    viewModel.processIntent(Intent.ShareLogs)
                }
                showExportDialog = false
            },
            onDismiss = { showExportDialog = false }
        )
    }
}

@Composable
private fun LogsScreenHeader(
    logCount: Int,
    onExport: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(BleDimensions.Height.ToolBar)
            .background(BleColors.BgSecondary)
            .padding(horizontal = BleDimensions.Spacing.LG),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column {
            Text(
                text = "BLE Interaction Logs",
                style = BleTypography.titleMedium,
                color = BleColors.TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "$logCount entries",
                style = BleTypography.bodySmall,
                color = BleColors.TextSecondary
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.SM)
        ) {
            IconButton(onClick = onExport) {
                Icon(
                    imageVector = Icons.Default.FileDownload,
                    contentDescription = "Export logs",
                    tint = BleColors.Primary,
                    modifier = Modifier.width(BleDimensions.Width.IconMedium)
                )
            }
        }
    }
}

@Composable
private fun SearchBar(
    searchQuery: String,
    onSearchChange: (String) -> Unit,
    onClear: () -> Unit,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp),
        placeholder = { Text("Search logs...", color = BleColors.TextTertiary) },
        singleLine = true,
        shape = BleShapes.Input.Default,
        trailingIcon = {
            if (searchQuery.isNotEmpty()) {
                IconButton(onClick = onClear, modifier = Modifier.width(32.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Clear search",
                        tint = BleColors.TextSecondary
                    )
                }
            }
        }
    )
}

@Composable
private fun FilterPanel(
    selectedLevel: LogLevel?,
    selectedTag: String?,
    onLevelChange: (LogLevel?) -> Unit,
    onTagChange: (String?) -> Unit,
    onClearFilters: () -> Unit,
    allTags: List<String>,
    modifier: Modifier = Modifier
) {
    var showLevelDropdown by remember { mutableStateOf(false) }
    var showTagDropdown by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = BleColors.BgTertiary),
        shape = BleShapes.Card.Default
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BleDimensions.Spacing.MD),
            verticalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.SM)
        ) {
            Text(
                text = "Filters",
                style = BleTypography.labelLarge,
                color = BleColors.TextPrimary
            )

            // Level Filter
            Box(modifier = Modifier.fillMaxWidth()) {
                Button(
                    onClick = { showLevelDropdown = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(selectedLevel?.name ?: "All Levels")
                }
                DropdownMenu(
                    expanded = showLevelDropdown,
                    onDismissRequest = { showLevelDropdown = false }
                ) {
                    DropdownMenuItem(
                        text = { Text("All Levels") },
                        onClick = {
                            onLevelChange(null)
                            showLevelDropdown = false
                        }
                    )
                    LogLevel.values().forEach { level ->
                        DropdownMenuItem(
                            text = { Text(level.name) },
                            onClick = {
                                onLevelChange(level)
                                showLevelDropdown = false
                            }
                        )
                    }
                }
            }

            // Tag Filter
            if (allTags.isNotEmpty()) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Button(
                        onClick = { showTagDropdown = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(selectedTag ?: "All Tags")
                    }
                    DropdownMenu(
                        expanded = showTagDropdown,
                        onDismissRequest = { showTagDropdown = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text("All Tags") },
                            onClick = {
                                onTagChange(null)
                                showTagDropdown = false
                            }
                        )
                        allTags.forEach { tag ->
                            DropdownMenuItem(
                                text = { Text(tag) },
                                onClick = {
                                    onTagChange(tag)
                                    showTagDropdown = false
                                }
                            )
                        }
                    }
                }
            }

            // Clear Filters Button
            Button(
                onClick = onClearFilters,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Clear Filters")
            }
        }
    }
}

@Composable
private fun LogsList(
    logs: List<LogEntry>,
    expandedLogId: String?,
    onToggleDetails: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize()
    ) {
        items(logs, key = { it.id }) { log ->
            LogItem(
                log = log,
                isExpanded = log.id == expandedLogId,
                onToggleExpand = { onToggleDetails(log.id) },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BleDimensions.Spacing.SM)
            )
        }
    }
}

@Composable
private fun LogItem(
    log: LogEntry,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    modifier: Modifier = Modifier
) {
    val dateFormat = remember { SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()) }
    val timestamp = dateFormat.format(Date(log.timestamp))

    Card(
        modifier = modifier.clickable(onClick = onToggleExpand),
        colors = CardDefaults.cardColors(
            containerColor = when (log.level) {
                LogLevel.VERBOSE, LogLevel.DEBUG -> BleColors.BgTertiary
                LogLevel.INFO -> BleColors.BgTertiary
                LogLevel.WARNING -> Color(0xFF4A3D1F)
                LogLevel.ERROR, LogLevel.ASSERT -> Color(0xFF4A1F1F)
            }
        ),
        shape = BleShapes.Card.Default,
        elevation = CardDefaults.cardElevation(defaultElevation = BleDimensions.Elevation.Level1)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(BleDimensions.Spacing.MD)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.SM),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = timestamp,
                        style = BleTypography.bodySmall,
                        color = BleColors.TextSecondary,
                        fontFamily = FontFamily.Monospace
                    )

                    LogLevelBadge(level = log.level)

                    Text(
                        text = log.tag,
                        style = BleTypography.labelSmall,
                        color = BleColors.TextTertiary
                    )
                }

                Icon(
                    imageVector = if (isExpanded)
                        Icons.Default.Close
                    else
                        Icons.Default.FileDownload,
                    contentDescription = if (isExpanded) "Collapse" else "Expand",
                    tint = BleColors.TextSecondary,
                    modifier = Modifier.width(BleDimensions.Width.IconSmall)
                )
            }

            Text(
                text = log.message,
                style = BleTypography.bodySmall,
                color = BleColors.TextPrimary,
                modifier = Modifier.padding(top = BleDimensions.Spacing.SM)
            )

            if (isExpanded && log.throwable != null) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = BleDimensions.Spacing.MD)
                        .background(
                            color = Color(0xFF2A1F1F),
                            shape = RoundedCornerShape(BleDimensions.CornerRadius.Small)
                        )
                        .padding(BleDimensions.Spacing.SM)
                ) {
                    Text(
                        text = "Error Details:",
                        style = BleTypography.labelSmall,
                        color = BleColors.Error,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = log.throwable.toString(),
                        style = BleTypography.bodySmall,
                        color = BleColors.TextSecondary,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.padding(top = BleDimensions.Spacing.XS)
                    )
                }
            }
        }
    }
}

@Composable
private fun LogLevelBadge(
    level: LogLevel,
    modifier: Modifier = Modifier
) {
    val (bgColor, textColor) = when (level) {
        LogLevel.VERBOSE -> BleColors.BgTertiary to BleColors.TextSecondary
        LogLevel.DEBUG -> BleColors.BgTertiary to BleColors.TextSecondary
        LogLevel.INFO -> Color(0xFF1F4A3D) to BleColors.Success
        LogLevel.WARNING -> Color(0xFF4A3D1F) to BleColors.Warning
        LogLevel.ERROR, LogLevel.ASSERT -> Color(0xFF4A1F1F) to BleColors.Error
    }

    Box(
        modifier = modifier
            .background(bgColor, shape = RoundedCornerShape(BleDimensions.CornerRadius.Small))
            .padding(
                horizontal = BleDimensions.Spacing.XS,
                vertical = 2.dp
            ),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = level.name,
            style = BleTypography.labelSmall,
            color = textColor,
            fontSize = 10.sp
        )
    }
}

@Composable
private fun EmptyLogsState(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(BleDimensions.Spacing.XXL),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "No logs recorded",
            style = BleTypography.titleMedium,
            color = BleColors.TextPrimary,
            modifier = Modifier.padding(bottom = BleDimensions.Spacing.MD)
        )
        Text(
            text = "Start scanning or connecting to a device to see BLE interactions",
            style = BleTypography.bodySmall,
            color = BleColors.TextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = BleDimensions.Spacing.LG)
        )
    }
}

@Composable
private fun ExportDialog(
    logs: List<LogEntry>,
    onExportCsv: (List<LogEntry>) -> Unit,
    onExportJson: (List<LogEntry>) -> Unit,
    onShare: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.5f))
            .clickable(onClick = onDismiss),
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .clickable(enabled = false) { },
            colors = CardDefaults.cardColors(containerColor = BleColors.BgSecondary),
            shape = BleShapes.Dialog.Default
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(BleDimensions.Spacing.LG),
                verticalArrangement = Arrangement.spacedBy(BleDimensions.Spacing.MD)
            ) {
                Text(
                    text = "Export Logs",
                    style = BleTypography.titleMedium,
                    color = BleColors.TextPrimary,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Choose export format",
                    style = BleTypography.bodySmall,
                    color = BleColors.TextSecondary
                )

                Button(
                    onClick = { onExportCsv(logs) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = "CSV",
                        tint = Color.White,
                        modifier = Modifier
                            .width(BleDimensions.Width.IconSmall)
                            .padding(end = BleDimensions.Spacing.SM)
                    )
                    Text("Export as CSV")
                }

                Button(
                    onClick = { onExportJson(logs) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.FileDownload,
                        contentDescription = "JSON",
                        tint = Color.White,
                        modifier = Modifier
                            .width(BleDimensions.Width.IconSmall)
                            .padding(end = BleDimensions.Spacing.SM)
                    )
                    Text("Export as JSON")
                }

                Button(
                    onClick = onShare,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share",
                        tint = Color.White,
                        modifier = Modifier
                            .width(BleDimensions.Width.IconSmall)
                            .padding(end = BleDimensions.Spacing.SM)
                    )
                    Text("Share Logs")
                }

                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = BleDimensions.Spacing.MD)
                ) {
                    Text("Cancel")
                }
            }
        }
    }
}
