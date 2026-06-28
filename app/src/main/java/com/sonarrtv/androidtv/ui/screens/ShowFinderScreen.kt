package com.sonarrtv.androidtv.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.FiberNew
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LiveTv
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Tv
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.sonarrtv.androidtv.data.api.model.TvdbGenre
import com.sonarrtv.androidtv.data.api.model.TvdbNetwork
import com.sonarrtv.androidtv.data.api.model.TvdbSearchResult
import com.sonarrtv.androidtv.data.api.model.TvdbSeriesListResponse
import com.sonarrtv.androidtv.data.api.model.TvdbSeriesSummary
import com.sonarrtv.androidtv.data.preferences.UserPreferences
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.data.repository.TvdbRepository
import com.sonarrtv.androidtv.ui.components.EmptyScreen
import com.sonarrtv.androidtv.ui.components.ErrorScreen
import com.sonarrtv.androidtv.ui.components.LoadingScreen
import com.sonarrtv.androidtv.ui.components.StatusBadge
import com.sonarrtv.androidtv.ui.components.TvFocusButton
import com.sonarrtv.androidtv.ui.components.TvTextField
import com.sonarrtv.androidtv.ui.components.UiState
import com.sonarrtv.androidtv.ui.theme.SonarrBg
import com.sonarrtv.androidtv.ui.theme.SonarrBorder
import com.sonarrtv.androidtv.ui.theme.SonarrCard
import com.sonarrtv.androidtv.ui.theme.SonarrGreen
import com.sonarrtv.androidtv.ui.theme.SonarrMuted
import com.sonarrtv.androidtv.ui.theme.SonarrOrange
import com.sonarrtv.androidtv.ui.theme.SonarrSurface
import com.sonarrtv.androidtv.ui.theme.SonarrTeal
import com.sonarrtv.androidtv.ui.theme.SonarrTealDark
import com.sonarrtv.androidtv.ui.theme.SonarrWhite
import com.sonarrtv.androidtv.ui.theme.SonarrYellow
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class FinderMode(val label: String, val icon: ImageVector) {
    SEARCH("Search", Icons.Default.Search),
    POPULAR("Popular", Icons.Default.Star),
    AIRING_NOW("Airing Now", Icons.Default.Tv),
    NEW_SHOWS("New Shows", Icons.Default.FiberNew),
    ENDING("Ending", Icons.Default.EventBusy),
    DISCOVER("Discover", Icons.Default.Tune),
    BY_GENRE("By Genre", Icons.Default.Category),
    BY_NETWORK("By Network", Icons.Default.LiveTv),
    SHOW_NIGHT("Show Night", Icons.Default.Shuffle)
}

private val GENRE_ACCENTS = listOf(
    Color(0xFF6200EE), Color(0xFF03DAC5), Color(0xFFFF6D00), Color(0xFF4CAF50),
    Color(0xFFE91E63), Color(0xFF2196F3), Color(0xFFFF9800), Color(0xFF9C27B0),
    Color(0xFF00BCD4), Color(0xFF8BC34A), Color(0xFFF44336), Color(0xFF3F51B5),
    Color(0xFF009688), Color(0xFFCDDC39), Color(0xFF607D8B), Color(0xFF795548),
    Color(0xFFFF5722), Color(0xFF673AB7), Color(0xFF1976D2), Color(0xFFAFB42B)
)

@Composable
fun ShowFinderScreen(repo: SonarrRepository, prefs: UserPreferences) {
    if (prefs.tvdbApiKey.isBlank()) {
        Box(modifier = Modifier.fillMaxSize().background(SonarrBg), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                Text("TVDB API Key Required", style = MaterialTheme.typography.titleLarge, color = SonarrWhite)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Go to Settings → TVDB to add your API key from thetvdb.com.",
                    color = SonarrMuted,
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center
                )
            }
        }
        return
    }

    val tvdbRepo = remember(prefs.tvdbApiKey) { TvdbRepository(prefs.tvdbApiKey) }
    var activeMode by remember { mutableStateOf(FinderMode.SEARCH) }
    var selectedTvdbId by remember { mutableStateOf<Int?>(null) }
    var selectedTvdbImageUrl by remember { mutableStateOf<String?>(null) }
    var selectedTvdbName by remember { mutableStateOf("") }
    var libraryMap by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
    val scope = rememberCoroutineScope()

    fun refreshLibrary() {
        scope.launch {
            try { libraryMap = repo.getAllSeries().associate { it.tvdbId to it.id } }
            catch (_: Exception) {}
        }
    }
    LaunchedEffect(Unit) { refreshLibrary() }

    val onShowSelected: (Int, String?, String) -> Unit = { id, img, name ->
        selectedTvdbId = id
        selectedTvdbImageUrl = img
        selectedTvdbName = name
    }

    selectedTvdbId?.let { tvdbId ->
        TvdbShowDetailDialog(
            tvdbId = tvdbId,
            tvdbImageUrl = selectedTvdbImageUrl,
            tvdbName = selectedTvdbName,
            repo = repo,
            libraryMap = libraryMap,
            onLibraryUpdated = { refreshLibrary() },
            onDismiss = { selectedTvdbId = null }
        )
    }

    Column(modifier = Modifier.fillMaxSize().background(SonarrBg)) {
        Text(
            "Show Finder",
            style = MaterialTheme.typography.headlineMedium,
            color = SonarrWhite,
            modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 8.dp)
        )

        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(FinderMode.values().toList()) { mode ->
                ModeTab(mode = mode, selected = activeMode == mode, onClick = { activeMode = mode })
            }
        }

        Spacer(Modifier.height(8.dp))
        HorizontalDivider(color = SonarrBorder)

        Box(modifier = Modifier.fillMaxSize()) {
            key(activeMode) {
                when (activeMode) {
                    FinderMode.SEARCH -> SearchMode(tvdbRepo, libraryMap, onShowSelected)
                    FinderMode.POPULAR -> FilteredSeriesMode(tvdbRepo, libraryMap, onShowSelected = onShowSelected)
                    FinderMode.AIRING_NOW -> FilteredSeriesMode(tvdbRepo, libraryMap, status = "Continuing", onShowSelected = onShowSelected)
                    FinderMode.NEW_SHOWS -> FilteredSeriesMode(tvdbRepo, libraryMap, orderBy = "firstAired", sort = "desc", onShowSelected = onShowSelected)
                    FinderMode.ENDING -> FilteredSeriesMode(tvdbRepo, libraryMap, status = "Ended", orderBy = "lastAired", sort = "desc", onShowSelected = onShowSelected)
                    FinderMode.DISCOVER -> DiscoverMode(tvdbRepo, libraryMap, onShowSelected)
                    FinderMode.BY_GENRE -> ByGenreMode(tvdbRepo, libraryMap, onShowSelected)
                    FinderMode.BY_NETWORK -> ByNetworkMode(tvdbRepo, libraryMap, onShowSelected)
                    FinderMode.SHOW_NIGHT -> ShowNightMode(tvdbRepo, libraryMap, onShowSelected)
                }
            }
        }
    }
}

// ── Mode Tab ──────────────────────────────────────────────────────────────────

@Composable
private fun ModeTab(mode: FinderMode, selected: Boolean, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        when {
            selected -> SonarrTeal
            isFocused -> SonarrSurface
            else -> SonarrCard
        },
        label = "tabBg"
    )
    val textColor = if (selected) SonarrBg else if (isFocused) SonarrWhite else SonarrMuted
    val borderColor by animateColorAsState(
        if (isFocused && !selected) SonarrTeal else Color.Transparent,
        label = "tabBorder"
    )

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .padding(horizontal = 16.dp, vertical = 10.dp)
    ) {
        Icon(mode.icon, null, tint = textColor, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(6.dp))
        Text(mode.label, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}

// ── Search Mode ───────────────────────────────────────────────────────────────

@Composable
private fun SearchMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    onShowSelected: (Int, String?, String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var state by remember { mutableStateOf<UiState<List<TvdbSearchResult>>>(UiState.Success(emptyList())) }

    LaunchedEffect(query) {
        if (query.length < 2) {
            state = UiState.Success(emptyList())
            return@LaunchedEffect
        }
        delay(400)
        state = UiState.Loading
        state = try {
            UiState.Success(tvdbRepo.search(query))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Search failed")
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TvTextField(
            value = query,
            onValueChange = { query = it },
            label = "Show title",
            placeholder = "Breaking Bad, The Wire, Succession…"
        )
        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen("Searching…")
            is UiState.Error -> ErrorScreen(s.message)
            is UiState.Success -> {
                if (s.data.isEmpty() && query.length >= 2) {
                    EmptyScreen("No shows found for \"$query\"")
                } else if (s.data.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Text("Type to search TVDB", color = SonarrMuted, style = MaterialTheme.typography.bodyLarge)
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(160.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(s.data, key = { it.objectID }) { result ->
                            TvdbSearchCard(
                                show = result,
                                inLibrary = libraryMap.containsKey(result.tvdbIdInt),
                                onClick = { onShowSelected(result.tvdbIdInt, result.imageUrl, result.name) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Filtered Series Mode (Popular / Airing Now / New Shows / Ending) ──────────

@Composable
private fun FilteredSeriesMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    status: String? = null,
    orderBy: String = "score",
    sort: String = "desc",
    onShowSelected: (Int, String?, String) -> Unit
) {
    var page by remember { mutableStateOf(0) }
    var state by remember { mutableStateOf<UiState<TvdbSeriesListResponse>>(UiState.Loading) }

    LaunchedEffect(page) {
        state = UiState.Loading
        state = try {
            UiState.Success(tvdbRepo.filterSeries(status = status, orderBy = orderBy, sort = sort, page = page))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load shows")
        }
    }

    when (val s = state) {
        is UiState.Loading -> LoadingScreen()
        is UiState.Error -> ErrorScreen(s.message) { page = page }
        is UiState.Success -> PagedShowContent(
            shows = s.data.data,
            hasNext = s.data.links?.next != null,
            page = page,
            libraryMap = libraryMap,
            onPrev = { if (page > 0) page-- },
            onNext = { page++ },
            onShowSelected = onShowSelected
        )
    }
}

// ── Discover Mode ─────────────────────────────────────────────────────────────

@Composable
private fun DiscoverMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    onShowSelected: (Int, String?, String) -> Unit
) {
    var selectedStatus by remember { mutableStateOf<String?>(null) }
    var selectedOrderBy by remember { mutableStateOf("score") }
    var page by remember { mutableStateOf(0) }
    var state by remember { mutableStateOf<UiState<TvdbSeriesListResponse>?>(null) }
    val scope = rememberCoroutineScope()

    fun search(p: Int) {
        scope.launch {
            state = UiState.Loading
            state = try {
                UiState.Success(tvdbRepo.filterSeries(status = selectedStatus, orderBy = selectedOrderBy, page = p))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                UiState.Error(e.message ?: "Search failed")
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(32.dp),
            verticalAlignment = Alignment.Top,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Status", color = SonarrMuted, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(null to "Any", "Continuing" to "Continuing", "Ended" to "Ended", "Upcoming" to "Upcoming").forEach { (v, label) ->
                        SelectableChip(label = label, selected = selectedStatus == v, onClick = { selectedStatus = v })
                    }
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text("Order By", color = SonarrMuted, style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("score" to "Score", "firstAired" to "First Aired", "lastAired" to "Last Aired", "name" to "Name").forEach { (v, label) ->
                        SelectableChip(label = label, selected = selectedOrderBy == v, onClick = { selectedOrderBy = v })
                    }
                }
            }
            TvFocusButton(
                onClick = { page = 0; search(0) },
                isPrimary = true,
                modifier = Modifier.padding(top = 20.dp)
            ) {
                Icon(Icons.Default.Search, null, Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text("Search")
            }
        }

        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            null -> Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Configure filters above and tap Search", color = SonarrMuted, style = MaterialTheme.typography.bodyLarge)
            }
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) { search(page) }
            is UiState.Success -> PagedShowContent(
                shows = s.data.data,
                hasNext = s.data.links?.next != null,
                page = page,
                libraryMap = libraryMap,
                onPrev = { val p = page - 1; page = p; search(p) },
                onNext = { val p = page + 1; page = p; search(p) },
                onShowSelected = onShowSelected
            )
        }
    }
}

// ── By Genre Mode ─────────────────────────────────────────────────────────────

@Composable
private fun ByGenreMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    onShowSelected: (Int, String?, String) -> Unit
) {
    var genresState by remember { mutableStateOf<UiState<List<TvdbGenre>>>(UiState.Loading) }
    var selectedGenre by remember { mutableStateOf<TvdbGenre?>(null) }
    var showsState by remember { mutableStateOf<UiState<TvdbSeriesListResponse>?>(null) }
    var showsPage by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        genresState = UiState.Loading
        genresState = try {
            UiState.Success(tvdbRepo.getGenres())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load genres")
        }
    }

    LaunchedEffect(selectedGenre, showsPage) {
        val genre = selectedGenre ?: return@LaunchedEffect
        showsState = UiState.Loading
        showsState = try {
            UiState.Success(tvdbRepo.filterSeries(genre = genre.id, page = showsPage))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load shows")
        }
    }

    if (selectedGenre != null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TvFocusButton(onClick = { selectedGenre = null; showsState = null; showsPage = 0 }) {
                    Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Genres")
                }
                Spacer(Modifier.width(12.dp))
                Text(selectedGenre!!.name, style = MaterialTheme.typography.titleLarge, color = SonarrWhite)
            }
            Spacer(Modifier.height(12.dp))
            when (val s = showsState) {
                null, is UiState.Loading -> LoadingScreen()
                is UiState.Error -> ErrorScreen(s.message) {
                    selectedGenre?.let { g ->
                        showsPage = showsPage
                    }
                }
                is UiState.Success -> PagedShowContent(
                    shows = s.data.data,
                    hasNext = s.data.links?.next != null,
                    page = showsPage,
                    libraryMap = libraryMap,
                    onPrev = { if (showsPage > 0) showsPage-- },
                    onNext = { showsPage++ },
                    onShowSelected = onShowSelected
                )
            }
        }
    } else {
        when (val s = genresState) {
            is UiState.Loading -> LoadingScreen("Loading genres…")
            is UiState.Error -> ErrorScreen(s.message)
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyScreen("No genres found")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(180.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        itemsIndexed(s.data) { idx, genre ->
                            GenreCard(
                                name = genre.name,
                                color = GENRE_ACCENTS[idx % GENRE_ACCENTS.size],
                                onClick = { selectedGenre = genre; showsPage = 0 }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── By Network Mode ───────────────────────────────────────────────────────────

@Composable
private fun ByNetworkMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    onShowSelected: (Int, String?, String) -> Unit
) {
    var networksState by remember { mutableStateOf<UiState<List<TvdbNetwork>>>(UiState.Loading) }
    var selectedNetwork by remember { mutableStateOf<TvdbNetwork?>(null) }
    var showsState by remember { mutableStateOf<UiState<TvdbSeriesListResponse>?>(null) }
    var showsPage by remember { mutableStateOf(0) }

    LaunchedEffect(Unit) {
        networksState = UiState.Loading
        networksState = try {
            val networks = tvdbRepo.getNetworks().sortedBy { it.name }
            UiState.Success(networks)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load networks")
        }
    }

    LaunchedEffect(selectedNetwork, showsPage) {
        val network = selectedNetwork ?: return@LaunchedEffect
        showsState = UiState.Loading
        showsState = try {
            UiState.Success(tvdbRepo.filterSeries(network = network.id, page = showsPage))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            UiState.Error(e.message ?: "Failed to load shows")
        }
    }

    if (selectedNetwork != null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TvFocusButton(onClick = { selectedNetwork = null; showsState = null; showsPage = 0 }) {
                    Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Networks")
                }
                Spacer(Modifier.width(12.dp))
                Text(selectedNetwork!!.name, style = MaterialTheme.typography.titleLarge, color = SonarrWhite)
            }
            Spacer(Modifier.height(12.dp))
            when (val s = showsState) {
                null, is UiState.Loading -> LoadingScreen()
                is UiState.Error -> ErrorScreen(s.message)
                is UiState.Success -> PagedShowContent(
                    shows = s.data.data,
                    hasNext = s.data.links?.next != null,
                    page = showsPage,
                    libraryMap = libraryMap,
                    onPrev = { if (showsPage > 0) showsPage-- },
                    onNext = { showsPage++ },
                    onShowSelected = onShowSelected
                )
            }
        }
    } else {
        when (val s = networksState) {
            is UiState.Loading -> LoadingScreen("Loading networks…")
            is UiState.Error -> ErrorScreen(s.message)
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyScreen("No networks found")
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Adaptive(200.dp),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(s.data, key = { it.id }) { network ->
                            NetworkCard(
                                network = network,
                                onClick = { selectedNetwork = network; showsPage = 0 }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Show Night Mode ───────────────────────────────────────────────────────────

@Composable
private fun ShowNightMode(
    tvdbRepo: TvdbRepository,
    libraryMap: Map<Int, Int>,
    onShowSelected: (Int, String?, String) -> Unit
) {
    var genres by remember { mutableStateOf<List<TvdbGenre>>(emptyList()) }
    var selectedGenre by remember { mutableStateOf<TvdbGenre?>(null) }
    var showGenreDropdown by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<TvdbSeriesSummary?>(null) }
    var loading by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        genres = try { tvdbRepo.getGenres() } catch (_: Exception) { emptyList() }
    }

    fun pickShow() {
        scope.launch {
            loading = true; error = null; result = null
            try {
                val page = (0..100).random()
                val resp = tvdbRepo.filterSeries(
                    genre = selectedGenre?.id,
                    orderBy = "score",
                    page = page
                )
                result = if (resp.data.isNotEmpty()) {
                    resp.data.randomOrNull()
                } else {
                    tvdbRepo.filterSeries(genre = selectedGenre?.id, orderBy = "score", page = 0)
                        .data.randomOrNull()
                }
                if (result == null) error = "No shows found"
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                error = e.message ?: "Failed to pick a show"
            } finally {
                loading = false
            }
        }
    }

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box {
                TvFocusButton(onClick = { showGenreDropdown = true }) {
                    Icon(Icons.Default.Category, null, Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(selectedGenre?.name ?: "Any Genre")
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Default.ArrowDropDown, null, Modifier.size(18.dp))
                }
                DropdownMenu(
                    expanded = showGenreDropdown,
                    onDismissRequest = { showGenreDropdown = false },
                    modifier = Modifier.background(SonarrSurface)
                ) {
                    DropdownMenuItem(
                        text = { Text("Any Genre", color = SonarrWhite) },
                        onClick = { selectedGenre = null; showGenreDropdown = false }
                    )
                    genres.forEach { g ->
                        DropdownMenuItem(
                            text = { Text(g.name, color = SonarrWhite) },
                            onClick = { selectedGenre = g; showGenreDropdown = false }
                        )
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            TvFocusButton(onClick = { pickShow() }, isPrimary = true, enabled = !loading) {
                if (loading) {
                    CircularProgressIndicator(Modifier.size(18.dp), color = SonarrWhite, strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Default.Shuffle, null, Modifier.size(18.dp))
                }
                Spacer(Modifier.width(8.dp))
                Text(if (loading) "Picking…" else "Pick a Show")
            }
        }

        Spacer(Modifier.height(24.dp))

        error?.let { Text(it, color = SonarrBg.copy(red = 0.9f), style = MaterialTheme.typography.bodyMedium) }

        val show = result
        if (show != null) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                AsyncImage(
                    model = show.image,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .width(200.dp)
                        .aspectRatio(2f / 3f)
                        .clip(RoundedCornerShape(8.dp))
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(show.name, style = MaterialTheme.typography.headlineSmall, color = SonarrWhite)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (show.year.isNotEmpty()) StatusBadge(show.year, SonarrMuted)
                        show.status?.name?.let { st ->
                            val c = if (st.equals("Continuing", ignoreCase = true)) SonarrGreen else SonarrOrange
                            StatusBadge(st, c)
                        }
                        if (show.score > 0) StatusBadge("★ ${show.score}", SonarrYellow)
                    }
                    Spacer(Modifier.height(12.dp))
                    show.overview?.let {
                        Text(
                            it,
                            color = SonarrMuted,
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 8,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(Modifier.height(16.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TvFocusButton(
                            onClick = { onShowSelected(show.id, show.image, show.name) },
                            isPrimary = true
                        ) {
                            Icon(Icons.Default.Info, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("View Details")
                        }
                        TvFocusButton(onClick = { pickShow() }) {
                            Icon(Icons.Default.Refresh, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Pick Another")
                        }
                    }
                }
            }
        } else if (!loading && error == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        Icons.Default.Shuffle,
                        null,
                        tint = SonarrMuted,
                        modifier = Modifier.size(64.dp)
                    )
                    Spacer(Modifier.height(16.dp))
                    Text(
                        "Press \"Pick a Show\" to discover something to watch",
                        color = SonarrMuted,
                        style = MaterialTheme.typography.titleMedium,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ── Shared Helpers ────────────────────────────────────────────────────────────

@Composable
private fun PagedShowContent(
    shows: List<TvdbSeriesSummary>,
    hasNext: Boolean,
    page: Int,
    libraryMap: Map<Int, Int>,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onShowSelected: (Int, String?, String) -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "${shows.size} results · page ${page + 1}",
                color = SonarrMuted,
                style = MaterialTheme.typography.bodyMedium
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                TvFocusButton(onClick = onPrev, enabled = page > 0) {
                    Icon(Icons.Default.ChevronLeft, null, Modifier.size(18.dp))
                    Text("Prev")
                }
                TvFocusButton(onClick = onNext, enabled = hasNext) {
                    Text("Next")
                    Icon(Icons.Default.ChevronRight, null, Modifier.size(18.dp))
                }
            }
        }

        if (shows.isEmpty()) {
            EmptyScreen("No shows found")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Adaptive(160.dp),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(shows, key = { it.id }) { show ->
                    TvdbShowCard(
                        show = show,
                        inLibrary = libraryMap.containsKey(show.id),
                        onClick = { onShowSelected(show.id, show.image, show.name) }
                    )
                }
            }
        }
    }
}

@Composable
private fun TvdbShowCard(
    show: TvdbSeriesSummary,
    inLibrary: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .border(2.dp, if (isFocused) SonarrTeal else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
    ) {
        AsyncImage(
            model = show.image,
            contentDescription = show.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(
                show.name,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (show.year.isNotEmpty()) {
                Text(show.year, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
        }

        if (inLibrary) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(SonarrGreen.copy(alpha = 0.9f))
                    .padding(4.dp)
            ) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun TvdbSearchCard(
    show: TvdbSearchResult,
    inLibrary: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f / 3f)
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .border(2.dp, if (isFocused) SonarrTeal else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
    ) {
        AsyncImage(
            model = show.imageUrl,
            contentDescription = show.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.45f)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f))
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(8.dp)
        ) {
            Text(
                show.name,
                color = Color.White,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            show.year?.let {
                Text(it, color = Color.White.copy(alpha = 0.7f), style = MaterialTheme.typography.labelSmall)
            }
            show.network?.let {
                Text(it, color = SonarrTeal.copy(alpha = 0.9f), style = MaterialTheme.typography.labelSmall, maxLines = 1)
            }
        }

        if (inLibrary) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(4.dp)
                    .clip(CircleShape)
                    .background(SonarrGreen.copy(alpha = 0.9f))
                    .padding(4.dp)
            ) {
                Icon(Icons.Default.Check, null, tint = Color.White, modifier = Modifier.size(14.dp))
            }
        }
    }
}

@Composable
private fun GenreCard(name: String, color: Color, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(color.copy(alpha = if (isFocused) 0.9f else 0.65f))
            .border(2.dp, if (isFocused) Color.White else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 8.dp)
        )
    }
}

@Composable
private fun NetworkCard(network: TvdbNetwork, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(72.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) SonarrTealDark else SonarrCard)
            .border(2.dp, if (isFocused) SonarrTeal else SonarrBorder, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable(),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(8.dp)) {
            Text(
                network.name,
                color = SonarrWhite,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center
            )
            network.country?.let {
                Text(it.uppercase(), color = SonarrMuted, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}

@Composable
private fun SelectableChip(label: String, selected: Boolean, onClick: () -> Unit) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor by animateColorAsState(
        when {
            selected -> SonarrTeal
            isFocused -> SonarrSurface
            else -> SonarrCard
        },
        label = "chipBg"
    )
    val textColor = if (selected) SonarrBg else SonarrWhite
    val borderColor by animateColorAsState(
        if (isFocused && !selected) SonarrTeal else Color.Transparent,
        label = "chipBorder"
    )

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .border(2.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .onFocusChanged { isFocused = it.isFocused }
            .focusable()
            .padding(horizontal = 14.dp, vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = textColor, style = MaterialTheme.typography.labelLarge)
    }
}
