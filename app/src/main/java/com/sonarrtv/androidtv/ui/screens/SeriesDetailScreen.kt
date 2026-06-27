package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonarrtv.androidtv.data.api.model.*
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun SeriesDetailScreen(
    seriesId: Int,
    repo: SonarrRepository,
    onBack: () -> Unit
) {
    var seriesState by remember { mutableStateOf<UiState<Series>>(UiState.Loading) }
    var episodes by remember { mutableStateOf<List<Episode>>(emptyList()) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }
    var expandedSeasons by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var searchEpisodeId by remember { mutableStateOf<Int?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(seriesId) {
        seriesState = UiState.Loading
        try {
            val series = repo.getSeries(seriesId)
            seriesState = UiState.Success(series)
            launch {
                try {
                    episodes = repo.getEpisodes(seriesId)
                } catch (_: Exception) {}
            }
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            seriesState = UiState.Error(e.message ?: "Failed to load series")
        }
    }

    when (val s = seriesState) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Error -> ErrorScreen(s.message) {
            seriesState = UiState.Loading
        }
        is UiState.Success -> {
            val series = s.data
            Row(modifier = Modifier.fillMaxSize().background(SonarrBg)) {
                // Left: Poster
                Box(
                    modifier = Modifier
                        .width(280.dp)
                        .fillMaxHeight()
                        .background(SonarrSurfaceVariant)
                ) {
                    AsyncImage(
                        model = repo.posterUrl(series.id),
                        contentDescription = series.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                androidx.compose.ui.graphics.Brush.verticalGradient(
                                    colors = listOf(
                                        androidx.compose.ui.graphics.Color.Transparent,
                                        SonarrBg.copy(alpha = 0.8f)
                                    ),
                                    startY = 300f
                                )
                            )
                    )
                }

                // Right: Details
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(28.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    // Title + year
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            series.title,
                            style = MaterialTheme.typography.headlineLarge,
                            color = SonarrWhite,
                            modifier = Modifier.weight(1f)
                        )
                        if (series.year > 0) {
                            Text(
                                "(${series.year})",
                                style = MaterialTheme.typography.headlineMedium,
                                color = SonarrMuted,
                                modifier = Modifier.padding(start = 8.dp)
                            )
                        }
                    }

                    // Meta row
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (!series.network.isNullOrBlank()) {
                            StatusBadge(series.network, SonarrTealDark)
                        }
                        if (series.runtime > 0) {
                            Text("${series.runtime}m", style = MaterialTheme.typography.bodyLarge, color = SonarrMuted)
                        }
                        val statusColor = when {
                            series.ended -> SonarrMuted
                            series.monitored -> SonarrGreen
                            else -> SonarrOrange
                        }
                        val statusText = when {
                            series.ended -> "Ended"
                            series.monitored -> "Continuing"
                            else -> "Unmonitored"
                        }
                        StatusBadge(statusText, statusColor)

                        val stats = series.statistics
                        if (stats != null && stats.episodeCount > 0) {
                            val pct = (stats.episodeFileCount.toDouble() / stats.episodeCount * 100).toInt()
                            Text(
                                "${stats.episodeFileCount}/${stats.episodeCount} eps ($pct%)",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SonarrMuted
                            )
                        }
                    }

                    // Genres
                    if (series.genres.isNotEmpty()) {
                        Row(
                            modifier = Modifier.padding(top = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            series.genres.take(5).forEach { genre ->
                                StatusBadge(genre, SonarrTealDark)
                            }
                        }
                    }

                    // Overview
                    if (!series.overview.isNullOrBlank()) {
                        Text(
                            series.overview,
                            style = MaterialTheme.typography.bodyLarge,
                            color = SonarrWhite.copy(alpha = 0.85f),
                            modifier = Modifier.padding(top = 12.dp),
                            maxLines = 5,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Action buttons
                    Spacer(Modifier.height(20.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TvFocusButton(onClick = {
                            scope.launch {
                                try {
                                    repo.postCommand(CommandRequest("RefreshSeries", seriesId = series.id))
                                } catch (_: Exception) {}
                            }
                        }, isPrimary = true) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Refresh")
                        }
                        TvFocusButton(onClick = {
                            scope.launch {
                                try {
                                    repo.postCommand(CommandRequest("SeriesSearch", seriesId = series.id))
                                } catch (_: Exception) {}
                            }
                        }) {
                            Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Search All")
                        }
                        TvFocusButton(onClick = { showEditDialog = true }) {
                            Icon(Icons.Default.Edit, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Edit")
                        }
                        TvFocusButton(onClick = { showDeleteDialog = true }, isDanger = true) {
                            Icon(Icons.Default.Delete, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete")
                        }
                        TvFocusButton(onClick = onBack) {
                            Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Back")
                        }
                    }

                    // Seasons
                    Spacer(Modifier.height(24.dp))
                    SectionHeader("Seasons (${series.seasons.filter { it.seasonNumber > 0 }.size})")

                    val sortedSeasons = series.seasons.sortedByDescending { it.seasonNumber }
                    sortedSeasons.forEach { season ->
                        if (season.seasonNumber == 0) return@forEach // skip specials for now
                        SeasonRow(
                            season = season,
                            episodes = episodes.filter { it.seasonNumber == season.seasonNumber },
                            isExpanded = season.seasonNumber in expandedSeasons,
                            onToggleExpand = {
                                expandedSeasons = if (season.seasonNumber in expandedSeasons) {
                                    expandedSeasons - season.seasonNumber
                                } else {
                                    expandedSeasons + season.seasonNumber
                                }
                            },
                            onToggleMonitor = {
                                scope.launch {
                                    try {
                                        val updatedSeasons = series.seasons.map {
                                            if (it.seasonNumber == season.seasonNumber)
                                                it.copy(monitored = !it.monitored)
                                            else it
                                        }
                                        repo.editSeries(series.copy(seasons = updatedSeasons))
                                        seriesState = UiState.Success(
                                            series.copy(seasons = updatedSeasons)
                                        )
                                    } catch (_: Exception) {}
                                }
                            },
                            onSearch = { episodeId ->
                                searchEpisodeId = episodeId
                            },
                            repo = repo
                        )
                        Spacer(Modifier.height(4.dp))
                    }

                    Spacer(Modifier.height(32.dp))
                }
            }

            if (showDeleteDialog) {
                DeleteSeriesDialog(
                    series = series,
                    onConfirm = { deleteFiles ->
                        scope.launch {
                            try {
                                repo.deleteSeries(series.id, deleteFiles)
                                onBack()
                            } catch (e: kotlinx.coroutines.CancellationException) {
                                throw e
                            } catch (_: Exception) {}
                            showDeleteDialog = false
                        }
                    },
                    onDismiss = { showDeleteDialog = false }
                )
            }

            if (showEditDialog) {
                EditSeriesDialog(
                    series = series,
                    repo = repo,
                    onSaved = { updated ->
                        seriesState = UiState.Success(updated)
                        showEditDialog = false
                    },
                    onDismiss = { showEditDialog = false }
                )
            }

            searchEpisodeId?.let { epId ->
                InteractiveSearchDialog(
                    episodeId = epId,
                    repo = repo,
                    onDismiss = { searchEpisodeId = null }
                )
            }
        }
    }
}

@Composable
private fun SeasonRow(
    season: Season,
    episodes: List<Episode>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleMonitor: () -> Unit,
    onSearch: (Int) -> Unit,
    repo: SonarrRepository
) {
    val stats = season.statistics
    val fileCount = stats?.episodeFileCount ?: 0
    val epCount = stats?.episodeCount ?: episodes.size
    val totalCount = stats?.totalEpisodeCount ?: episodes.size

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onToggleExpand)
                .padding(12.dp)
        ) {
            Icon(
                if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                null,
                tint = SonarrMuted,
                modifier = Modifier.size(20.dp)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                "Season ${season.seasonNumber}",
                style = MaterialTheme.typography.titleSmall,
                color = SonarrWhite,
                modifier = Modifier.weight(1f)
            )
            Text(
                "$fileCount/$epCount episodes",
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrMuted,
                modifier = Modifier.padding(end = 12.dp)
            )
            if (stats != null && epCount > 0) {
                val pct = (fileCount.toDouble() / epCount).toFloat().coerceIn(0f, 1f)
                TvProgressBar(
                    progress = pct,
                    modifier = Modifier.width(80.dp),
                    color = if (pct >= 1f) SonarrGreen else SonarrTeal,
                    height = 4.dp
                )
                Spacer(Modifier.width(12.dp))
            }
            // Monitor toggle
            Switch(
                checked = season.monitored,
                onCheckedChange = { onToggleMonitor() },
                colors = SwitchDefaults.colors(checkedThumbColor = SonarrTeal),
                modifier = Modifier.padding(end = 4.dp)
            )
        }

        if (isExpanded && episodes.isNotEmpty()) {
            HorizontalDivider(color = SonarrBorder)
            val sortedEps = episodes.sortedBy { it.episodeNumber }
            sortedEps.forEach { ep ->
                EpisodeRow(
                    episode = ep,
                    onSearch = { onSearch(ep.id) }
                )
            }
        }
    }
}

@Composable
private fun EpisodeRow(
    episode: Episode,
    onSearch: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isFocused) SonarrSurface else SonarrCard)
            .onFocusChanged { isFocused = it.isFocused }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        // Episode number badge
        Box(
            modifier = Modifier
                .size(40.dp, 24.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SonarrSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "E${episode.episodeNumber.toString().padStart(2, '0')}",
                style = MaterialTheme.typography.labelLarge,
                color = SonarrTeal
            )
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                episode.title ?: "Episode ${episode.episodeNumber}",
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                episode.airDate?.let { date ->
                    Text(date, style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
                }
                if (episode.runtime > 0) {
                    Text("${episode.runtime}m", style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
                }
            }
        }
        // Status
        when {
            episode.hasFile -> StatusBadge("Downloaded", SonarrGreen)
            episode.monitored && !episode.airDate.isNullOrBlank() -> StatusBadge("Missing", SonarrOrange)
            !episode.monitored -> StatusBadge("Unmonitored", SonarrMuted)
            else -> StatusBadge("Unaired", SonarrBorder)
        }
        Spacer(Modifier.width(8.dp))
        TvFocusButton(
            onClick = onSearch,
            isPrimary = true,
            modifier = Modifier.padding(start = 4.dp)
        ) {
            Icon(Icons.Default.Search, null, Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text("Grab", style = MaterialTheme.typography.labelMedium)
        }
    }
}

@Composable
private fun DeleteSeriesDialog(
    series: Series,
    onConfirm: (Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var deleteFiles by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Delete Series?", color = SonarrWhite) },
        text = {
            Column {
                Text(
                    "Remove \"${series.title}\" from Sonarr?",
                    color = SonarrWhite
                )
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = deleteFiles,
                        onCheckedChange = { deleteFiles = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = SonarrRed,
                            uncheckedColor = SonarrMuted
                        )
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Also delete files from disk", color = SonarrWhite)
                }
            }
        },
        confirmButton = {
            TvFocusButton(onClick = { onConfirm(deleteFiles) }, isDanger = true) {
                Text("Delete")
            }
        },
        dismissButton = {
            TvFocusButton(onClick = onDismiss) {
                Text("Cancel")
            }
        },
        containerColor = SonarrSurface
    )
}

@Composable
private fun EditSeriesDialog(
    series: Series,
    repo: SonarrRepository,
    onSaved: (Series) -> Unit,
    onDismiss: () -> Unit
) {
    var monitored by remember { mutableStateOf(series.monitored) }
    var profilesState by remember { mutableStateOf<List<QualityProfile>>(emptyList()) }
    var selectedProfile by remember { mutableStateOf(series.qualityProfileId) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try { profilesState = repo.getQualityProfiles() } catch (_: Exception) {}
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Series", color = SonarrWhite) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Monitored", color = SonarrWhite, modifier = Modifier.weight(1f))
                    Switch(
                        checked = monitored,
                        onCheckedChange = { monitored = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = SonarrTeal)
                    )
                }
                if (profilesState.isNotEmpty()) {
                    Text("Quality Profile", color = SonarrMuted)
                    var profileMenuOpen by remember { mutableStateOf(false) }
                    Box {
                        TvFocusButton(onClick = { profileMenuOpen = true }) {
                            Text(profilesState.find { it.id == selectedProfile }?.name ?: "Select…")
                        }
                        DropdownMenu(
                            expanded = profileMenuOpen,
                            onDismissRequest = { profileMenuOpen = false },
                            modifier = Modifier.background(SonarrSurface)
                        ) {
                            profilesState.forEach { p ->
                                DropdownMenuItem(
                                    text = { Text(p.name, color = SonarrWhite) },
                                    onClick = { selectedProfile = p.id; profileMenuOpen = false }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TvFocusButton(
                onClick = {
                    scope.launch {
                        saving = true
                        try {
                            val updated = repo.editSeries(
                                series.copy(
                                    monitored = monitored,
                                    qualityProfileId = selectedProfile
                                )
                            )
                            onSaved(updated)
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (_: Exception) {
                            saving = false
                        }
                    }
                },
                isPrimary = true,
                enabled = !saving
            ) {
                if (saving) CircularProgressIndicator(Modifier.size(16.dp), strokeWidth = 2.dp)
                else Text("Save")
            }
        },
        dismissButton = {
            TvFocusButton(onClick = onDismiss) { Text("Cancel") }
        },
        containerColor = SonarrSurface
    )
}

@Composable
private fun InteractiveSearchDialog(
    episodeId: Int,
    repo: SonarrRepository,
    onDismiss: () -> Unit
) {
    var releasesState by remember { mutableStateOf<UiState<List<Release>>>(UiState.Loading) }
    val scope = rememberCoroutineScope()
    var grabbingId by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        releasesState = try {
            UiState.Success(
                repo.searchReleases(episodeId)
                    .sortedWith(compareBy({ it.rejected }, { -(it.qualityWeight) }))
            )
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Search failed")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.fillMaxWidth(0.9f),
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Interactive Search", color = SonarrWhite, modifier = Modifier.weight(1f))
                TvFocusButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, null, Modifier.size(18.dp))
                }
            }
        },
        text = {
            Box(modifier = Modifier.fillMaxWidth().heightIn(max = 500.dp)) {
                when (val rs = releasesState) {
                    is UiState.Loading -> LoadingScreen("Searching indexers…")
                    is UiState.Error -> ErrorScreen(rs.message)
                    is UiState.Success -> {
                        if (rs.data.isEmpty()) {
                            EmptyScreen("No releases found")
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                items(rs.data.take(100)) { release ->
                                    ReleaseRow(
                                        release = release,
                                        isGrabbing = grabbingId == release.guid,
                                        onGrab = {
                                            scope.launch {
                                                grabbingId = release.guid
                                                try {
                                                    repo.grabRelease(
                                                        GrabReleaseRequest(
                                                            guid = release.guid,
                                                            indexerId = release.indexerId,
                                                            episodeId = episodeId
                                                        )
                                                    )
                                                } catch (_: Exception) {}
                                                grabbingId = null
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {},
        containerColor = SonarrSurface
    )
}

@Composable
private fun ReleaseRow(
    release: Release,
    isGrabbing: Boolean,
    onGrab: () -> Unit
) {
    val protoColor = if (release.protocol == "torrent") SonarrGreen else SonarrTeal
    val bgColor = if (release.rejected) SonarrCard.copy(alpha = 0.5f) else SonarrCard

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(3.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(3.dp))
                    .background(protoColor.copy(alpha = 0.2f))
                    .border(1.dp, protoColor.copy(alpha = 0.6f), RoundedCornerShape(3.dp))
                    .padding(horizontal = 5.dp, vertical = 2.dp)
            ) {
                Text(
                    if (release.protocol == "torrent") "TRK" else "NZB",
                    style = MaterialTheme.typography.labelSmall,
                    color = protoColor
                )
            }
            Spacer(Modifier.width(8.dp))
            Text(
                release.title,
                style = MaterialTheme.typography.bodySmall,
                color = if (release.rejected) SonarrMuted else SonarrWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            TvFocusButton(onClick = onGrab, enabled = !isGrabbing, isPrimary = !release.rejected) {
                if (isGrabbing) CircularProgressIndicator(Modifier.size(12.dp), strokeWidth = 2.dp)
                else {
                    Icon(Icons.Default.Download, null, Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Grab", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
        val info = buildList {
            add(release.qualityName)
            if (release.indexer.isNotBlank()) add(release.indexer)
            if (release.size > 0) add(formatBytes(release.size))
            add(release.formattedAge)
            if (release.protocol == "torrent" && release.seeders != null)
                add("${release.seeders}S/${release.leechers ?: 0}L")
        }.joinToString(" · ")
        Text(
            info,
            style = MaterialTheme.typography.bodySmall,
            color = SonarrMuted,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (release.rejected && release.rejections.isNotEmpty()) {
            Text(
                release.rejections.joinToString(" · "),
                style = MaterialTheme.typography.bodySmall,
                color = SonarrRed,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
