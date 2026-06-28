package com.sonarrtv.androidtv

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.sonarrtv.androidtv.data.preferences.UserPreferences
import com.sonarrtv.androidtv.ui.navigation.SonarrNavHost
import com.sonarrtv.androidtv.ui.theme.SonarrTVTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val prefs = UserPreferences(applicationContext)
        // ADB config: adb shell am start -n .../.MainActivity --es server_url "http://..." --es api_key "..." --es tvdb_api_key "..."
        intent?.getStringExtra("server_url")?.takeIf { it.isNotBlank() }?.let { prefs.serverUrl = it }
        intent?.getStringExtra("api_key")?.takeIf { it.isNotBlank() }?.let { prefs.apiKey = it }
        intent?.getStringExtra("tvdb_api_key")?.takeIf { it.isNotBlank() }?.let { prefs.tvdbApiKey = it }
        setContent {
            SonarrTVTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SonarrNavHost(prefs = prefs)
                }
            }
        }
    }
}
