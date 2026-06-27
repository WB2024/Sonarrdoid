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
fun WantedScreen(repo: SonarrRepository, onSeriesClick: (Int) -> Unit) {
    var selectedTab by remember { mutableStateOf(0) }
    val tabs = listOf("Missing", "Cutoff Unmet")

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Wanted", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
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
            0 -> WantedTab(isMissing = true, repo = repo, onSeriesClick = onSeriesClick)
            1 -> WantedTab(isMissing = false, repo = repo, onSeriesClick = onSeriesClick)
        }
    }
}

@Composable
private fun WantedTab(
    isMissing: Boolean,
    repo: SonarrRepository,
    onSeriesClick: (Int) -> Unit
) {
    var state by remember { mutableStateOf<UiState<WantedResponse>>(UiState.Loading) }
    var page by remember { mutableStateOf(1) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try {
                if (isMissing) UiState.Success(repo.getWantedMissing(page))
                else UiState.Success(repo.getWantedCutoff(page))
            } catch (e: kotlinx.coroutines.CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Failed")
            }
        }
    }

    LaunchedEffect(page, isMissing) { load() }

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
                    Text("${s.data.totalRecords} episodes", style = MaterialTheme.typography.bodyLarge, color = SonarrMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        TvFocusButton(
                            onClick = {
                                scope.launch {
                                    try {
                                        val ids = s.data.records.map { it.id }
                                        if (ids.isNotEmpty()) {
                                            repo.postCommand(CommandRequest("EpisodeSearch", episodeIds = ids))
                                        }
                                    } catch (_: Exception) {}
                                }
                            },
                            isPrimary = true
                        ) {
                            Icon(Icons.Default.Search, null, Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Search All")
                        }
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
                if (s.data.records.isEmpty()) {
                    EmptyScreen(if (isMissing) "No missing monitored episodes" else "All episodes meet their cutoff")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(s.data.records, key = { it.id }) { episode ->
                            WantedEpisodeRow(
                                episode = episode,
                                repo = repo,
                                onSeriesClick = {
                                    episode.series?.id?.let { onSeriesClick(it) }
                                        ?: episode.seriesId.let { onSeriesClick(it) }
                                },
                                onSearch = {
                                    scope.launch {
                                        try { repo.postCommand(CommandRequest("EpisodeSearch", episodeIds = listOf(episode.id))) }
                                        catch (_: Exception) {}
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WantedEpisodeRow(
    episode: Episode,
    repo: SonarrRepository,
    onSeriesClick: () -> Unit,
    onSearch: () -> Unit
) {
    val series = episode.series
    val seriesId = series?.id ?: episode.seriesId

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .padding(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(40.dp, 60.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SonarrSurfaceVariant)
        ) {
            if (seriesId > 0) {
                AsyncImage(
                    model = repo.posterUrl(seriesId),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                series?.title ?: "Series #${episode.seriesId}",
                style = MaterialTheme.typography.titleSmall,
                color = SonarrWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            val epLabel = "S${episode.seasonNumber.toString().padStart(2,'0')}E${episode.episodeNumber.toString().padStart(2,'0')}"
            Text(
                "$epLabel · ${episode.title ?: "Episode ${episode.episodeNumber}"}",
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!episode.airDate.isNullOrBlank()) {
                Text(
                    "Aired: ${episode.airDate}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SonarrMuted
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TvFocusButton(onClick = onSearch, isPrimary = true) {
                Icon(Icons.Default.Search, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Search")
            }
            TvFocusButton(onClick = onSeriesClick) {
                Icon(Icons.Default.Info, null, Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Series")
            }
        }
    }
}
