package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.sonarrtv.androidtv.data.api.model.AddSeriesOptions
import com.sonarrtv.androidtv.data.api.model.AddSeriesRequest
import com.sonarrtv.androidtv.data.api.model.QualityProfile
import com.sonarrtv.androidtv.data.api.model.RootFolder
import com.sonarrtv.androidtv.data.api.model.Series
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.EmptyScreen
import com.sonarrtv.androidtv.ui.components.ErrorScreen
import com.sonarrtv.androidtv.ui.components.LoadingScreen
import com.sonarrtv.androidtv.ui.components.StatusBadge
import com.sonarrtv.androidtv.ui.components.TvFocusButton
import com.sonarrtv.androidtv.ui.components.UiState
import com.sonarrtv.androidtv.ui.theme.SonarrBg
import com.sonarrtv.androidtv.ui.theme.SonarrBorder
import com.sonarrtv.androidtv.ui.theme.SonarrCard
import com.sonarrtv.androidtv.ui.theme.SonarrGreen
import com.sonarrtv.androidtv.ui.theme.SonarrMuted
import com.sonarrtv.androidtv.ui.theme.SonarrOrange
import com.sonarrtv.androidtv.ui.theme.SonarrSurface
import com.sonarrtv.androidtv.ui.theme.SonarrSurfaceVariant
import com.sonarrtv.androidtv.ui.theme.SonarrTeal
import com.sonarrtv.androidtv.ui.theme.SonarrTealDark
import com.sonarrtv.androidtv.ui.theme.SonarrWhite
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun TvdbShowDetailDialog(
    tvdbId: Int,
    tvdbImageUrl: String?,
    tvdbName: String,
    repo: SonarrRepository,
    libraryMap: Map<Int, Int>,
    onLibraryUpdated: () -> Unit,
    onDismiss: () -> Unit
) {
    var lookupState by remember(tvdbId) { mutableStateOf<UiState<Series?>>(UiState.Loading) }
    var showAddDialog by remember { mutableStateOf(false) }
    var addError by remember { mutableStateOf<String?>(null) }

    val inLibrary = libraryMap.containsKey(tvdbId)

    LaunchedEffect(tvdbId) {
        lookupState = UiState.Loading
        lookupState = try {
            val results = repo.lookupSeries("tvdbId:$tvdbId")
            UiState.Success(results.firstOrNull())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load show details")
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(0.95f)
                .clip(RoundedCornerShape(12.dp))
                .background(SonarrSurface)
        ) {
            when (val s = lookupState) {
                is UiState.Loading -> {
                    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TvFocusButton(onClick = onDismiss) {
                                Icon(Icons.Default.Close, null, Modifier.size(18.dp))
                            }
                            Spacer(Modifier.width(12.dp))
                            Text(tvdbName, style = MaterialTheme.typography.headlineSmall, color = SonarrWhite)
                        }
                        LoadingScreen("Loading show details…")
                    }
                }

                is UiState.Error -> {
                    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                        TvFocusButton(onClick = onDismiss) { Text("Close") }
                        Spacer(Modifier.height(12.dp))
                        ErrorScreen(s.message)
                    }
                }

                is UiState.Success -> {
                    val series = s.data

                    if (series == null) {
                        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
                            TvFocusButton(onClick = onDismiss) { Text("Close") }
                            Spacer(Modifier.height(12.dp))
                            EmptyScreen("Show not found in TVDB")
                        }
                    } else {
                        Row(modifier = Modifier.fillMaxSize()) {
                            AsyncImage(
                                model = series.remotePoster ?: tvdbImageUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(260.dp)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(topStart = 12.dp, bottomStart = 12.dp))
                            )

                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(24.dp)
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Row(verticalAlignment = Alignment.Top) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            series.title,
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = SonarrWhite
                                        )
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                            modifier = Modifier.padding(top = 8.dp)
                                        ) {
                                            if (series.year > 0) StatusBadge("${series.year}", SonarrMuted)
                                            series.network?.let { StatusBadge(it, SonarrTeal) }
                                            val statusColor = when (series.status.lowercase()) {
                                                "continuing" -> SonarrGreen
                                                "ended" -> SonarrMuted
                                                else -> SonarrOrange
                                            }
                                            val statusLabel = series.status.replaceFirstChar { it.uppercaseChar() }
                                            StatusBadge(statusLabel, statusColor)
                                        }
                                    }
                                    TvFocusButton(onClick = onDismiss) {
                                        Icon(Icons.Default.Close, null, Modifier.size(18.dp))
                                    }
                                }

                                Spacer(Modifier.height(16.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    val seasonCount = series.seasons.size
                                    if (seasonCount > 0) ShowInfoChip(Icons.Default.Layers, "$seasonCount Season${if (seasonCount != 1) "s" else ""}")
                                    series.statistics?.episodeCount?.takeIf { it > 0 }?.let {
                                        ShowInfoChip(Icons.Default.PlayArrow, "$it Episodes")
                                    }
                                    series.runtime.takeIf { it > 0 }?.let {
                                        ShowInfoChip(Icons.Default.Schedule, "${it}min")
                                    }
                                    series.ratings?.value?.takeIf { it > 0.0 }?.let {
                                        ShowInfoChip(Icons.Default.Star, "%.1f".format(it))
                                    }
                                }

                                if (series.genres.isNotEmpty()) {
                                    Spacer(Modifier.height(12.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        series.genres.take(5).forEach { genre ->
                                            StatusBadge(genre, SonarrSurfaceVariant)
                                        }
                                    }
                                }

                                series.certification?.let { cert ->
                                    Spacer(Modifier.height(8.dp))
                                    StatusBadge(cert, SonarrBorder)
                                }

                                series.overview?.let { overview ->
                                    Spacer(Modifier.height(16.dp))
                                    Text(
                                        overview,
                                        color = SonarrMuted,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }

                                series.airTime?.let { time ->
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        "Airs at $time",
                                        color = SonarrMuted,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(Modifier.height(24.dp))

                                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                    if (inLibrary) {
                                        StatusBadge("In Library", SonarrGreen)
                                    } else {
                                        TvFocusButton(
                                            onClick = { showAddDialog = true },
                                            isPrimary = true
                                        ) {
                                            Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("Add to Sonarr")
                                        }
                                    }
                                }
                            }
                        }

                        if (showAddDialog) {
                            AddSeriesDialog(
                                series = series,
                                repo = repo,
                                onAdded = {
                                    showAddDialog = false
                                    onLibraryUpdated()
                                },
                                onDismiss = { showAddDialog = false },
                                onError = { msg -> showAddDialog = false; addError = msg }
                            )
                        }

                        addError?.let { msg ->
                            AlertDialog(
                                onDismissRequest = { addError = null },
                                title = { Text("Add Failed", color = SonarrWhite) },
                                text = { Text(msg, color = SonarrMuted) },
                                confirmButton = {
                                    TvFocusButton(onClick = { addError = null }, isPrimary = true) {
                                        Text("OK")
                                    }
                                },
                                containerColor = SonarrSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ShowInfoChip(icon: ImageVector, label: String) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(SonarrCard)
            .padding(horizontal = 10.dp, vertical = 6.dp)
    ) {
        Icon(icon, null, tint = SonarrTeal, modifier = Modifier.size(14.dp))
        Spacer(Modifier.width(4.dp))
        Text(label, color = SonarrWhite, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun AddSeriesDialog(
    series: Series,
    repo: SonarrRepository,
    onAdded: () -> Unit,
    onDismiss: () -> Unit,
    onError: (String) -> Unit
) {
    var profiles by remember { mutableStateOf<List<QualityProfile>>(emptyList()) }
    var folders by remember { mutableStateOf<List<RootFolder>>(emptyList()) }
    var selectedProfile by remember { mutableStateOf<QualityProfile?>(null) }
    var selectedFolder by remember { mutableStateOf<RootFolder?>(null) }
    var monitor by remember { mutableStateOf("all") }
    var seasonFolder by remember { mutableStateOf(true) }
    var searchOnAdd by remember { mutableStateOf(true) }
    var adding by remember { mutableStateOf(false) }
    var showProfileDropdown by remember { mutableStateOf(false) }
    var showFolderDropdown by remember { mutableStateOf(false) }
    var showMonitorDropdown by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        try {
            profiles = repo.getQualityProfiles()
            folders = repo.getRootFolders()
            if (profiles.isNotEmpty()) selectedProfile = profiles.first()
            if (folders.isNotEmpty()) selectedFolder = folders.first()
        } catch (_: Exception) {}
    }

    val monitorOptions = listOf(
        "all" to "All Episodes",
        "future" to "Future Episodes",
        "missing" to "Missing Episodes",
        "existing" to "Existing Episodes",
        "first" to "First Season",
        "latest" to "Latest Season",
        "none" to "None"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth(0.6f)
                .clip(RoundedCornerShape(12.dp))
                .background(SonarrSurface)
                .padding(24.dp)
        ) {
            Text(
                "Add ${series.title}",
                style = MaterialTheme.typography.titleLarge,
                color = SonarrWhite,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(20.dp))

            Text("Quality Profile", color = SonarrMuted, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Box {
                TvFocusButton(onClick = { showProfileDropdown = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(selectedProfile?.name ?: "Select…", color = SonarrWhite, modifier = Modifier.weight(1f))
                    Icon(Icons.Default.ArrowDropDown, null, Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = showProfileDropdown,
                    onDismissRequest = { showProfileDropdown = false },
                    modifier = Modifier.background(SonarrCard)
                ) {
                    profiles.forEach { p ->
                        DropdownMenuItem(
                            text = { Text(p.name, color = SonarrWhite) },
                            onClick = { selectedProfile = p; showProfileDropdown = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Root Folder", color = SonarrMuted, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Box {
                TvFocusButton(onClick = { showFolderDropdown = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        selectedFolder?.path ?: "Select…",
                        color = SonarrWhite,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Icon(Icons.Default.ArrowDropDown, null, Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = showFolderDropdown,
                    onDismissRequest = { showFolderDropdown = false },
                    modifier = Modifier.background(SonarrCard)
                ) {
                    folders.forEach { f ->
                        DropdownMenuItem(
                            text = { Text(f.path, color = SonarrWhite) },
                            onClick = { selectedFolder = f; showFolderDropdown = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(12.dp))

            Text("Monitor", color = SonarrMuted, style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(4.dp))
            Box {
                TvFocusButton(onClick = { showMonitorDropdown = true }, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        monitorOptions.find { it.first == monitor }?.second ?: monitor,
                        color = SonarrWhite,
                        modifier = Modifier.weight(1f)
                    )
                    Icon(Icons.Default.ArrowDropDown, null, Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = showMonitorDropdown,
                    onDismissRequest = { showMonitorDropdown = false },
                    modifier = Modifier.background(SonarrCard)
                ) {
                    monitorOptions.forEach { (v, label) ->
                        DropdownMenuItem(
                            text = { Text(label, color = SonarrWhite) },
                            onClick = { monitor = v; showMonitorDropdown = false }
                        )
                    }
                }
            }
            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Season Folder", color = SonarrWhite, modifier = Modifier.weight(1f))
                Switch(
                    checked = seasonFolder,
                    onCheckedChange = { seasonFolder = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SonarrBg,
                        checkedTrackColor = SonarrTeal
                    )
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Search on Add", color = SonarrWhite, modifier = Modifier.weight(1f))
                Switch(
                    checked = searchOnAdd,
                    onCheckedChange = { searchOnAdd = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = SonarrBg,
                        checkedTrackColor = SonarrTeal
                    )
                )
            }
            Spacer(Modifier.height(24.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                TvFocusButton(onClick = onDismiss, modifier = Modifier.weight(1f)) { Text("Cancel") }
                TvFocusButton(
                    onClick = {
                        val profile = selectedProfile ?: return@TvFocusButton
                        val folder = selectedFolder ?: return@TvFocusButton
                        scope.launch {
                            adding = true
                            try {
                                repo.addSeries(
                                    AddSeriesRequest(
                                        title = series.title,
                                        tvdbId = series.tvdbId,
                                        qualityProfileId = profile.id,
                                        rootFolderPath = folder.path,
                                        monitored = true,
                                        seasons = series.seasons,
                                        addOptions = AddSeriesOptions(
                                            monitor = monitor,
                                            searchForMissingEpisodes = searchOnAdd
                                        ),
                                        images = series.images
                                    )
                                )
                                onAdded()
                            } catch (e: CancellationException) {
                                throw e
                            } catch (e: Exception) {
                                onError(e.message?.takeIf { it.isNotBlank() } ?: "Failed to add show")
                            } finally {
                                adding = false
                            }
                        }
                    },
                    isPrimary = true,
                    enabled = !adding && selectedProfile != null && selectedFolder != null,
                    modifier = Modifier.weight(1f)
                ) {
                    if (adding) {
                        CircularProgressIndicator(Modifier.size(18.dp), color = SonarrWhite, strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Adding…")
                    } else {
                        Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Add to Sonarr")
                    }
                }
            }
        }
    }
}
