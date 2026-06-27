package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sonarrtv.androidtv.data.api.model.Series
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*

private enum class LibraryFilter(val label: String) {
    ALL("All"),
    CONTINUING("Continuing"),
    ENDED("Ended"),
    MONITORED("Monitored"),
    UNMONITORED("Unmonitored"),
    MISSING("Missing Episodes")
}

private enum class LibrarySort(val label: String) {
    TITLE("Title"),
    YEAR("Year"),
    ADDED("Added"),
    NETWORK("Network"),
    EPISODES("Episodes")
}

@Composable
fun SeriesScreen(
    repo: SonarrRepository,
    onSeriesClick: (Int) -> Unit
) {
    var uiState by remember { mutableStateOf<UiState<List<Series>>>(UiState.Loading) }
    var filter by remember { mutableStateOf(LibraryFilter.ALL) }
    var sort by remember { mutableStateOf(LibrarySort.TITLE) }
    var filterMenuOpen by remember { mutableStateOf(false) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        uiState = UiState.Loading
        uiState = try {
            UiState.Success(repo.getAllSeries())
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load series")
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        // Toolbar
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(
                "Series",
                style = MaterialTheme.typography.headlineMedium,
                color = SonarrWhite
            )
            Spacer(Modifier.weight(1f))

            // Filter dropdown
            Box {
                TvFocusButton(onClick = { filterMenuOpen = !filterMenuOpen }) {
                    Text("Filter: ${filter.label}")
                }
                DropdownMenu(
                    expanded = filterMenuOpen,
                    onDismissRequest = { filterMenuOpen = false },
                    modifier = Modifier.background(SonarrSurface)
                ) {
                    LibraryFilter.values().forEach { f ->
                        DropdownMenuItem(
                            text = { Text(f.label, color = if (f == filter) SonarrTeal else SonarrWhite) },
                            onClick = { filter = f; filterMenuOpen = false }
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            // Sort dropdown
            Box {
                TvFocusButton(onClick = { sortMenuOpen = !sortMenuOpen }) {
                    Icon(Icons.Default.Sort, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Sort: ${sort.label}")
                }
                DropdownMenu(
                    expanded = sortMenuOpen,
                    onDismissRequest = { sortMenuOpen = false },
                    modifier = Modifier.background(SonarrSurface)
                ) {
                    LibrarySort.values().forEach { s ->
                        DropdownMenuItem(
                            text = { Text(s.label, color = if (s == sort) SonarrTeal else SonarrWhite) },
                            onClick = { sort = s; sortMenuOpen = false }
                        )
                    }
                }
            }

            Spacer(Modifier.width(12.dp))

            TvFocusButton(onClick = {
                uiState = UiState.Loading
            }) {
                Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
            }
        }

        Spacer(Modifier.height(16.dp))

        when (val s = uiState) {
            is UiState.Loading -> {
                LaunchedEffect(uiState) {
                    if (uiState is UiState.Loading) {
                        uiState = try {
                            UiState.Success(repo.getAllSeries())
                        } catch (e: kotlinx.coroutines.CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            UiState.Error(e.message ?: "Failed")
                        }
                    }
                }
                LoadingScreen()
            }
            is UiState.Error -> ErrorScreen(s.message) {
                uiState = UiState.Loading
            }
            is UiState.Success -> {
                val seriesList = filterAndSort(s.data, filter, sort)
                Text(
                    "${seriesList.size} series",
                    style = MaterialTheme.typography.bodyMedium,
                    color = SonarrMuted,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
                if (seriesList.isEmpty()) {
                    EmptyScreen("No series match the current filter")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(minSize = 160.dp),
                        contentPadding = PaddingValues(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(seriesList, key = { it.id }) { series ->
                            SeriesCard(
                                series = series,
                                posterUrl = repo.posterUrl(series.id),
                                onClick = { onSeriesClick(series.id) },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun filterAndSort(
    series: List<Series>,
    filter: LibraryFilter,
    sort: LibrarySort
): List<Series> {
    val filtered = when (filter) {
        LibraryFilter.ALL -> series
        LibraryFilter.CONTINUING -> series.filter { !it.ended }
        LibraryFilter.ENDED -> series.filter { it.ended }
        LibraryFilter.MONITORED -> series.filter { it.monitored }
        LibraryFilter.UNMONITORED -> series.filter { !it.monitored }
        LibraryFilter.MISSING -> series.filter {
            val stats = it.statistics
            stats != null && stats.episodeCount > stats.episodeFileCount
        }
    }
    return when (sort) {
        LibrarySort.TITLE -> filtered.sortedBy { it.sortTitle.ifBlank { it.title } }
        LibrarySort.YEAR -> filtered.sortedByDescending { it.year }
        LibrarySort.ADDED -> filtered.sortedByDescending { it.added }
        LibrarySort.NETWORK -> filtered.sortedBy { it.network ?: "" }
        LibrarySort.EPISODES -> filtered.sortedByDescending {
            it.statistics?.episodeFileCount ?: 0
        }
    }
}
