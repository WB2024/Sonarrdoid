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
import com.sonarrtv.androidtv.data.api.model.HostConfig
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun HostConfigScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<HostConfig>>(UiState.Loading) }
    var saving by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        state = try { UiState.Success(repo.getHostConfig()) }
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
            Text("General", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) {
                scope.launch {
                    state = try { UiState.Success(repo.getHostConfig()) }
                    catch (e: kotlinx.coroutines.CancellationException) { throw e }
                    catch (e: Exception) { UiState.Error(e.message ?: "Failed") }
                }
            }
            is UiState.Success -> {
                var config by remember { mutableStateOf(s.data) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Display info section
                    Column(
                        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(8.dp))
                            .background(SonarrCard).padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionHeader("Host Settings")
                        InfoRow("Bind Address", config.bindAddress)
                        InfoRow("Port", config.port.toString())
                        InfoRow("URL Base", config.urlBase.ifBlank { "(none)" })
                        InfoRow("Instance Name", config.instanceName)
                        InfoRow("Authentication", config.authenticationMethod)
                        InfoRow("Log Level", config.logLevel)
                        InfoRow("Branch", config.branch)
                        InfoRow("API Key", config.apiKey.take(8) + "…")
                    }

                    TvFocusButton(
                        onClick = {
                            scope.launch {
                                saving = true
                                try {
                                    val updated = repo.updateHostConfig(config)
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
private fun InfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth()) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SonarrMuted, modifier = Modifier.width(160.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = SonarrWhite, modifier = Modifier.weight(1f))
    }
}
