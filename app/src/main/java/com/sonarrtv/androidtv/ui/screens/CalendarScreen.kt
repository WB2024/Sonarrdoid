package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonarrtv.androidtv.data.api.model.Episode
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun CalendarScreen(repo: SonarrRepository) {
    // Show next 14 days by default, allow paging
    var weekOffset by remember { mutableStateOf(0) }
    var state by remember { mutableStateOf<UiState<List<Episode>>>(UiState.Loading) }

    val startDate = remember(weekOffset) {
        LocalDate.now().plusWeeks(weekOffset.toLong())
    }
    val endDate = remember(weekOffset) {
        startDate.plusDays(13)
    }

    LaunchedEffect(weekOffset) {
        state = UiState.Loading
        state = try {
            UiState.Success(repo.getCalendar(startDate.toString(), endDate.toString()))
        } catch (e: kotlinx.coroutines.CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load calendar")
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Calendar", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
            Spacer(Modifier.weight(1f))
            TvFocusButton(onClick = { weekOffset-- }) {
                Icon(Icons.Default.ChevronLeft, null, Modifier.size(22.dp))
            }
            Text(
                "${startDate.format(DateTimeFormatter.ofPattern("MMM d"))} – ${endDate.format(DateTimeFormatter.ofPattern("MMM d, yyyy"))}",
                style = MaterialTheme.typography.titleMedium,
                color = SonarrWhite,
                modifier = Modifier.padding(horizontal = 16.dp).widthIn(min = 220.dp),
                textAlign = TextAlign.Center
            )
            TvFocusButton(onClick = { weekOffset++ }) {
                Icon(Icons.Default.ChevronRight, null, Modifier.size(22.dp))
            }
        }
        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) {
                state = UiState.Loading
            }
            is UiState.Success -> {
                val episodes = s.data
                if (episodes.isEmpty()) {
                    EmptyScreen("No episodes airing in this period")
                } else {
                    // Group by air date
                    val grouped = episodes
                        .filter { !it.airDate.isNullOrBlank() }
                        .groupBy { it.airDate!!.take(10) }
                        .toSortedMap()

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        grouped.forEach { (dateStr, dayEpisodes) ->
                            item {
                                val label = try {
                                    val d = LocalDate.parse(dateStr)
                                    d.format(DateTimeFormatter.ofPattern("EEEE, MMMM d"))
                                } catch (_: Exception) { dateStr }
                                Text(
                                    label,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = SonarrTeal
                                )
                            }
                            items(dayEpisodes, key = { it.id }) { episode ->
                                CalendarEpisodeRow(episode = episode, repo = repo)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CalendarEpisodeRow(episode: Episode, repo: SonarrRepository) {
    val series = episode.series

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .padding(12.dp)
    ) {
        // Series poster thumbnail
        Box(
            modifier = Modifier
                .size(50.dp, 75.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(SonarrSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            if (series != null) {
                AsyncImage(
                    model = repo.posterUrl(series.id),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(Icons.Default.Tv, null, tint = SonarrMuted, modifier = Modifier.size(24.dp))
            }
        }
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                series?.title ?: "Unknown Series",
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
            if (!series?.network.isNullOrBlank()) {
                Text(series?.network ?: "", style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
            }
        }
        val statusColor = when {
            episode.hasFile -> SonarrGreen
            episode.monitored -> SonarrOrange
            else -> SonarrMuted
        }
        val statusText = when {
            episode.hasFile -> "Downloaded"
            episode.monitored -> "Monitored"
            else -> "Not Monitored"
        }
        StatusBadge(statusText, statusColor)
    }
}
