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
import com.sonarrtv.androidtv.data.api.model.MediaManagementConfig
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MediaManagementScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<MediaManagementConfig>>(UiState.Loading) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        state = try { UiState.Success(repo.getMediaManagement()) }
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
            Text("Media Management", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) {
                scope.launch {
                    state = try { UiState.Success(repo.getMediaManagement()) }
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
                        SectionHeader("Episode File Management")
                        ToggleRow(
                            label = "Unmonitor Deleted Episodes",
                            checked = config.autoUnmonitorPreviouslyDownloadedEpisodes,
                            onToggle = { config = config.copy(autoUnmonitorPreviouslyDownloadedEpisodes = it) }
                        )
                        ToggleRow(
                            label = "Delete Empty Folders",
                            checked = config.deleteEmptyFolders,
                            onToggle = { config = config.copy(deleteEmptyFolders = it) }
                        )
                        ToggleRow(
                            label = "Use Hardlinks",
                            checked = config.copyUsingHardlinks,
                            onToggle = { config = config.copy(copyUsingHardlinks = it) }
                        )
                        ToggleRow(
                            label = "Import Extra Files",
                            checked = config.importExtraFiles,
                            onToggle = { config = config.copy(importExtraFiles = it) }
                        )
                        ToggleRow(
                            label = "Enable Media Info",
                            checked = config.enableMediaInfo,
                            onToggle = { config = config.copy(enableMediaInfo = it) }
                        )
                        ToggleRow(
                            label = "Set Permissions (Linux)",
                            checked = config.setPermissionsLinux,
                            onToggle = { config = config.copy(setPermissionsLinux = it) }
                        )
                        InfoRow2("Recycle Bin", config.recycleBin.ifBlank { "(none)" })
                        InfoRow2("Recycle Bin Days", config.recycleBinCleanupDays.toString())
                        InfoRow2("Download Repacks", config.downloadPropersAndRepacks)
                        InfoRow2("Rescan After Refresh", config.rescanAfterRefresh)
                        InfoRow2("Extra Extensions", config.extraFileExtensions)
                    }

                    TvFocusButton(
                        onClick = {
                            scope.launch {
                                saving = true
                                try {
                                    val updated = repo.updateMediaManagement(config)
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
private fun ToggleRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SonarrWhite, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = SonarrTeal)
        )
    }
}

@Composable
private fun InfoRow2(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SonarrMuted, modifier = Modifier.width(200.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = SonarrWhite, modifier = Modifier.weight(1f))
    }
}
