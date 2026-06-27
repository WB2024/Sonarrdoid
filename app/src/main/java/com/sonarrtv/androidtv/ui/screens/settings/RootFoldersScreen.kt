package com.sonarrtv.androidtv.ui.screens.settings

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
import androidx.compose.ui.unit.dp
import com.sonarrtv.androidtv.data.api.model.RootFolder
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun RootFoldersScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<List<RootFolder>>>(UiState.Loading) }
    var newPath by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getRootFolders()) }
            catch (e: kotlinx.coroutines.CancellationException) { throw e }
            catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
        }
    }

    LaunchedEffect(Unit) { load() }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TvFocusButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back")
            }
            Spacer(Modifier.width(16.dp))
            Text("Root Folders", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TvTextField(
                value = newPath,
                onValueChange = { newPath = it },
                label = "Add Root Folder",
                placeholder = "/tv",
                modifier = Modifier.weight(1f)
            )
            TvFocusButton(onClick = {
                if (newPath.isNotBlank()) {
                    scope.launch {
                        try { repo.addRootFolder(newPath); newPath = ""; load() }
                        catch (_: Exception) {}
                    }
                }
            }, isPrimary = true) {
                Icon(Icons.Default.Add, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Add")
            }
        }
        Spacer(Modifier.height(16.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) { load() }
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyScreen("No root folders configured")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(s.data, key = { it.id }) { folder ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SonarrCard)
                                    .padding(16.dp)
                            ) {
                                Icon(Icons.Default.Folder, null, tint = SonarrTeal, modifier = Modifier.size(24.dp))
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(folder.path, style = MaterialTheme.typography.bodyLarge, color = SonarrWhite)
                                    folder.freeSpace?.let { free ->
                                        Text(
                                            "${formatBytes(free)} free",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = SonarrMuted
                                        )
                                    }
                                }
                                val accessible = folder.accessible
                                StatusBadge(
                                    if (accessible) "OK" else "Error",
                                    if (accessible) SonarrGreen else SonarrRed
                                )
                                Spacer(Modifier.width(12.dp))
                                TvFocusButton(onClick = {
                                    scope.launch {
                                        try { repo.deleteRootFolder(folder.id); load() }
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
}
