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
import com.sonarrtv.androidtv.data.api.model.Notification
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.*
import com.sonarrtv.androidtv.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun NotificationsScreen(repo: SonarrRepository, onBack: () -> Unit) {
    var state by remember { mutableStateOf<UiState<List<Notification>>>(UiState.Loading) }
    val scope = rememberCoroutineScope()

    fun load() {
        scope.launch {
            state = UiState.Loading
            state = try { UiState.Success(repo.getNotifications()) }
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
            Text("Notifications", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(20.dp))

        when (val s = state) {
            is UiState.Loading -> LoadingScreen()
            is UiState.Error -> ErrorScreen(s.message) { load() }
            is UiState.Success -> {
                if (s.data.isEmpty()) {
                    EmptyScreen("No notification connections configured")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(s.data, key = { it.id }) { notif ->
                            NotificationRow(notif = notif, onDelete = {
                                scope.launch {
                                    try { repo.deleteNotification(notif.id); load() }
                                    catch (_: Exception) {}
                                }
                            })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificationRow(notif: Notification, onDelete: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(SonarrCard)
            .padding(16.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(notif.name, style = MaterialTheme.typography.titleSmall, color = SonarrWhite)
            Text(notif.implementationName, style = MaterialTheme.typography.bodyMedium, color = SonarrMuted)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                if (notif.onGrab) StatusBadge("Grab", SonarrTealDark)
                if (notif.onDownload) StatusBadge("Import", SonarrTealDark)
                if (notif.onUpgrade) StatusBadge("Upgrade", SonarrTealDark)
                if (notif.onRename) StatusBadge("Rename", SonarrTealDark)
                if (notif.onHealthIssue) StatusBadge("Health", SonarrOrange)
            }
        }
        TvFocusButton(onClick = onDelete, isDanger = true) {
            Icon(Icons.Default.Delete, null, Modifier.size(16.dp))
        }
    }
}
