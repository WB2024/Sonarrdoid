package com.sonarrtv.androidtv.ui.screens.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import com.sonarrtv.androidtv.data.api.model.NamingConfig
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun NamingScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<NamingConfig>>(UiState.Loading) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        state = try { UiState.Success(repo.getNamingConfig()) }
        catch (e: kotlinx.coroutines.CancellationException) { throw e }
        catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
    }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TvFocusButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back")
            }
            Spacer(Modifier.width(16.dp))
            Text("Naming", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) {
                scope.launch {
                    state = try { UiState.Success(repo.getNamingConfig()) }
                    catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
                }
            }
            is UiState.Success -> {
                var config by remember { mutableStateOf(s.data) }

                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(SonarrCard).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader("Episode Naming")
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Rename Episodes", color = SonarrWhite, modifier = Modifier.weight(1f))
                            Switch(
                                checked = config.renameEpisodes,
                                onCheckedChange = { config = config.copy(renameEpisodes = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = SonarrTeal)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Replace Illegal Characters", color = SonarrWhite, modifier = Modifier.weight(1f))
                            Switch(
                                checked = config.replaceIllegalCharacters,
                                onCheckedChange = { config = config.copy(replaceIllegalCharacters = it) },
                                colors = SwitchDefaults.colors(checkedThumbColor = SonarrTeal)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(SonarrCard).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        SectionHeader("Format Templates")
                        FormatInfo("Standard Episode", config.standardEpisodeFormat)
                        FormatInfo("Daily Episode", config.dailyEpisodeFormat)
                        FormatInfo("Anime Episode", config.animeEpisodeFormat)
                        FormatInfo("Series Folder", config.seriesFolderFormat)
                        FormatInfo("Season Folder", config.seasonFolderFormat)
                        FormatInfo("Specials Folder", config.specialsFolderFormat)
                        FormatInfo("Multi-Episode Style", config.multiepisodeStyle.toString())
                    }

                    TvFocusButton(
                        onClick = {
                            scope.launch {
                                saving = true
                                try {
                                    val updated = repo.updateNamingConfig(config)
                                    state = UiState.Success(updated)
                                } catch (_: Exception) {}
                                saving = false
                            }
                        },
                        isPrimary = true,
                        enabled = !saving,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (saving) CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                        else Text("Save Changes")
                    }
                }
            }
        }
    }
}

@Composable
private fun FormatInfo(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.bodySmall, color = SonarrMuted)
        Text(
            value,
            style = MaterialTheme.typography.bodyMedium,
            color = SonarrWhite,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(4.dp))
                .background(SonarrSurfaceVariant)
                .padding(8.dp)
        )
    }
}
