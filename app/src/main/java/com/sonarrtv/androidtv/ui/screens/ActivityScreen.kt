package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.sonarrtv.androidtv.data.api.model.*
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.time.Instant

@Composable
fun ActivityScreen(repo: SonarrRepository) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Queue", "History", "Blocklist")

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Text("Activity", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        Spacer(Modifier.height(16.dp))

        TabRow(
            selectedTabIndex = selectedTab,
            containerColor = SonarrSurfaceVariant,
            contentColor = SonarrTeal
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, color = if (selectedTab == idx) SonarrTeal else SonarrMuted) }
                )
            }
        }

        Spacer(Modifier.height(16.dp))

        when (selectedTab) {
            0 -> QueueTab(repo)
            1 -> HistoryTab(repo)
            2 -> BlocklistTab(repo)
        }
    }
}

@Composable
private fun QueueTab(repo: SonarrRepository) {
    var state by remember { mutableStateOf<UiState<QueueResponse>>(UiState.Loading) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getQueue()) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
        }
    }

    LaunchedEffect(Unit) {
        load()
        while (true) {
            delay(10_000)
            try {
                val q = repo.getQueue()
                state = UiState.Success(q)
            } catch (_: Exception) {}
        }
    }

    when (val s = state) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Error -> ErrorScreen(s.message) { load() }
        is UiState.Success -> {
            val records = s.data.records
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(
                    "${s.data.totalRecords} items",
                    style = MaterialTheme.typography.bodyLarge,
                    color = SonarrMuted
                )
                TvFocusButton(onClick = { load() }) {
                    Icon(Icons.Default.Refresh, null, Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Refresh")
                }
            }
            Spacer(Modifier.height(12.dp))
            if (records.isEmpty()) {
                EmptyScreen("Queue is empty — no active downloads")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(records, key = { it.id }) { item ->
                        QueueItemRow(
                            item = item,
                            onRemove = {
                                scope.launch {
                                    try {
                                        repo.removeFromQueue(item.id)
                                        load()
                                    } catch (_: Exception) {}
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun QueueItemRow(item: QueueItem, onRemove: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .padding(16.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    item.displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    color = SonarrWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                // Episode title
                item.episode?.title?.let { epTitle ->
                    Text(
                        epTitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = SonarrMuted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    item.quality?.quality?.name?.let { StatusBadge(it, SonarrTealDark) }
                    Text(item.status, style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
                    if (item.size > 0) Text(formatBytes(item.size), style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
                    item.estimatedCompletionTime?.let {
                        Text("ETA: ${fmtEta(it)}", style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
                    }
                }
            }
            TvFocusButton(onClick = onRemove, isDanger = true) {
                Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
            }
        }
        if (item.size > 0) {
            Spacer(Modifier.height(8.dp))
            TvProgressBar(
                progress = (item.progressPct / 100.0).toFloat(),
                color = when {
                    item.status == "completed" -> SonarrGreen
                    item.status.contains("fail", ignoreCase = true) -> SonarrRed
                    else -> SonarrTeal
                }
            )
            Text(
                "${item.progressPct.toInt()}% · ${formatBytes(item.size - item.sizeleft)} of ${formatBytes(item.size)}",
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrMuted,
                modifier = Modifier.padding(top = 4.dp)
            )
        }
    }
}

private fun fmtEta(iso: String): String {
    return try {
        val t = Instant.parse(iso).toEpochMilli() - System.currentTimeMillis()
        if (t <= 0) return "soon"
        val m = (t / 60000).toInt()
        if (m < 60) "$m min" else "${m / 60}h ${m % 60}m"
    } catch (_: Exception) { "—" }
}

@Composable
private fun HistoryTab(repo: SonarrRepository) {
    var state by remember { mutableStateOf<UiState<HistoryResponse>>(UiState.Loading) }
    var page by remember { mutableStateOf(1) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getHistory(page)) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
        }
    }

    LaunchedEffect(page) { load() }

    when (val s = state) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Error -> ErrorScreen(s.message) { load() }
        is UiState.Success -> {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("${s.data.totalRecords} total", style = MaterialTheme.typography.bodyLarge, color = SonarrMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TvFocusButton(onClick = { if (page > 1) page-- }, enabled = page > 1) {
                            Icon(Icons.Default.ChevronLeft, null, Modifier.size(18.dp))
                        }
                        Text("Page $page", style = MaterialTheme.typography.bodyLarge, color = SonarrWhite)
                        TvFocusButton(
                            onClick = { if (page * 50 < s.data.totalRecords) page++ },
                            enabled = page * 50 < s.data.totalRecords
                        ) {
                            Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp))
                        }
                    }
                }
                Spacer(Modifier.height(8.dp))
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(s.data.records, key = { it.id }) { item ->
                        HistoryItemRow(item)
                    }
                }
            }
        }
    }
}

@Composable
private fun HistoryItemRow(item: HistoryItem) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(SonarrCard)
            .padding(12.dp)
    ) {
        val color = when (item.eventType) {
            "grabbed" -> SonarrTeal
            "downloadFolderImported" -> SonarrGreen
            "downloadFailed" -> SonarrRed
            "episodeFileDeleted" -> SonarrOrange
            else -> SonarrMuted
        }
        StatusBadge(item.eventTypeDisplay, color, modifier = Modifier.width(80.dp))
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                item.series?.title ?: "Series #${item.seriesId}",
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                item.sourceTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Column(horizontalAlignment = Alignment.End) {
            item.quality?.quality?.name?.let { StatusBadge(it, SonarrTealDark) }
            Text(item.date.take(10), style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
        }
    }
}

@Composable
private fun BlocklistTab(repo: SonarrRepository) {
    var state by remember { mutableStateOf<UiState<BlocklistResponse>>(UiState.Loading) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getBlocklist()) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
        }
    }

    LaunchedEffect(Unit) { load() }

    when (val s = state) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Error -> ErrorScreen(s.message) { load() }
        is UiState.Success -> {
            if (s.data.records.isEmpty()) {
                EmptyScreen("Blocklist is empty")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    items(s.data.records, key = { it.id }) { item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(SonarrCard)
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    item.series?.title ?: "Series #${item.seriesId}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SonarrWhite
                                )
                                Text(
                                    item.sourceTitle,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SonarrMuted,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            TvFocusButton(onClick = {
                                scope.launch {
                                    try { repo.deleteBlocklistItem(item.id); load() }
                                    catch (_: Exception) {}
                                }
                            }, isDanger = true) {
                                Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
