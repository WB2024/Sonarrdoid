package com.sonarrtv.androidtv.ui.screens.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.sonarrtv.androidtv.data.preferences.UserPreferences
import com.sonarrtv.androidtv.ui.components.TvFocusButton
import com.sonarrtv.androidtv.ui.components.TvTextField
import com.sonarrtv.androidtv.ui.theme.SonarrMuted
import com.sonarrtv.androidtv.ui.theme.SonarrWhite

@Composable
fun TvdbSettingsScreen(prefs: UserPreferences, onBack: () -> Unit) {
    var key by remember { mutableStateOf(prefs.tvdbApiKey) }

    Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            TvFocusButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Back")
            }
            Spacer(Modifier.width(16.dp))
            Text("TVDB Settings", style = MaterialTheme.typography.headlineMedium, color = SonarrWhite)
        }
        Spacer(Modifier.height(32.dp))

        Text("TVDB API Key", style = MaterialTheme.typography.titleMedium, color = SonarrWhite)
        Spacer(Modifier.height(6.dp))
        Text(
            "Required for Show Finder. Get your key from thetvdb.com → Account → API Access.",
            style = MaterialTheme.typography.bodyMedium,
            color = SonarrMuted
        )
        Spacer(Modifier.height(16.dp))

        TvTextField(
            value = key,
            onValueChange = { key = it },
            label = "API Key",
            placeholder = "xxxxxxxx-xxxx-xxxx-xxxx-xxxxxxxxxxxx"
        )
        Spacer(Modifier.height(24.dp))

        TvFocusButton(
            onClick = { prefs.tvdbApiKey = key.trim(); onBack() },
            isPrimary = true,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(Icons.Default.Save, null, Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Save")
        }
    }
}
