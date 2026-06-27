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
import com.sonarrtv.androidtv.data.api.model.Tag
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun TagsScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<List<Tag>>>(UiState.Loading) }
    var newTagText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getTags()) }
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
            Text("Tags", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TvTextField(
                value = newTagText,
                onValueChange = { newTagText = it },
                label = "New Tag",
                placeholder = "tag-name",
                modifier = Modifier.weight(1f)
            )
            TvFocusButton(onClick = {
                if (newTagText.isNotBlank()) {
                    scope.launch {
                        try { repo.createTag(newTagText); newTagText = ""; load() }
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
                    EmptyScreen("No tags defined")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(s.data, key = { it.id }) { tag ->
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(SonarrCard)
                                    .padding(12.dp)
                            ) {
                                Icon(Icons.Default.Label, null, tint = SonarrTeal, modifier = Modifier.size(20.dp))
                                Spacer(Modifier.width(12.dp))
                                Text(tag.label, style = MaterialTheme.typography.bodyLarge, color = SonarrWhite, modifier = Modifier.weight(1f))
                                TvFocusButton(onClick = {
                                    scope.launch {
                                        try { repo.deleteTag(tag.id); load() }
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
