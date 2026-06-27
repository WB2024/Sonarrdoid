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
        setContent {
            SonarrTVTheme {
                Surface(modifier = Modifier.fillMaxSize()) {
                    SonarrNavHost(prefs = prefs)
                }
            }
        }
    }
}
