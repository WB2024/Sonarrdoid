package com.sonarrtv.androidtv.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.sonarrtv.androidtv.data.preferences.UserPreferences
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.components.TvNavItem
import com.sonarrtv.androidtv.ui.navigation.MainNavHost
import com.sonarrtv.androidtv.ui.navigation.Routes
import com.sonarrtv.androidtv.ui.theme.*

data class NavEntry(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector
)

val navEntries = listOf(
    NavEntry(Routes.SERIES, "Series", Icons.Default.Tv),
    NavEntry(Routes.SHOW_FINDER, "Show Finder", Icons.Default.Explore),
    NavEntry(Routes.CALENDAR, "Calendar", Icons.Default.CalendarMonth),
    NavEntry(Routes.ACTIVITY, "Activity", Icons.Default.Download),
    NavEntry(Routes.WANTED, "Wanted", Icons.Default.Warning),
    NavEntry(Routes.SETTINGS, "Settings", Icons.Default.Settings),
    NavEntry(Routes.SYSTEM, "System", Icons.Default.Info)
)

@Composable
fun MainScreen(
    repo: SonarrRepository,
    prefs: UserPreferences,
    onLogout: () -> Unit
) {
    val innerNav = rememberNavController()
    val backStackEntry by innerNav.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Routes.SERIES

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(SonarrBg)
    ) {
        // Sidebar
        Column(
            modifier = Modifier
                .width(220.dp)
                .fillMaxHeight()
                .background(SonarrSurfaceVariant)
                .padding(12.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))
            Text(
                "SONARR",
                style = MaterialTheme.typography.titleLarge,
                color = SonarrTeal,
                modifier = Modifier.padding(horizontal = 8.dp)
            )
            Text(
                prefs.serverUrl.removePrefix("http://").removePrefix("https://").substringBefore("/"),
                style = MaterialTheme.typography.bodyMedium,
                color = SonarrMuted,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
            )
            Spacer(Modifier.height(20.dp))

            navEntries.forEach { entry ->
                val isSelected = currentRoute.startsWith(entry.route)
                TvNavItem(
                    icon = entry.icon,
                    label = entry.label,
                    selected = isSelected,
                    onClick = {
                        if (!isSelected) {
                            innerNav.navigate(entry.route) {
                                popUpTo(Routes.SERIES) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    },
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(Modifier.weight(1f))
            HorizontalDivider(color = SonarrBorder)
            Spacer(Modifier.height(8.dp))
            TvNavItem(
                icon = Icons.Default.Logout,
                label = "Disconnect",
                selected = false,
                onClick = onLogout
            )
            Spacer(Modifier.height(8.dp))
        }

        // Content area
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            MainNavHost(navController = innerNav, repo = repo, prefs = prefs)
        }
    }
}
