package com.sonarrtv.androidtv.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sonarrtv.androidtv.data.preferences.UserPreferences
import com.sonarrtv.androidtv.data.repository.SonarrRepository
import com.sonarrtv.androidtv.ui.screens.MainScreen
import com.sonarrtv.androidtv.ui.screens.SeriesScreen
import com.sonarrtv.androidtv.ui.screens.SeriesDetailScreen
import com.sonarrtv.androidtv.ui.screens.CalendarScreen
import com.sonarrtv.androidtv.ui.screens.ActivityScreen
import com.sonarrtv.androidtv.ui.screens.WantedScreen
import com.sonarrtv.androidtv.ui.screens.SetupScreen
import com.sonarrtv.androidtv.ui.screens.SystemScreen
import com.sonarrtv.androidtv.ui.screens.ShowFinderScreen
import com.sonarrtv.androidtv.ui.screens.settings.SettingsScreen
import com.sonarrtv.androidtv.ui.screens.settings.QualityProfilesScreen
import com.sonarrtv.androidtv.ui.screens.settings.IndexersScreen
import com.sonarrtv.androidtv.ui.screens.settings.DownloadClientsScreen
import com.sonarrtv.androidtv.ui.screens.settings.NotificationsScreen
import com.sonarrtv.androidtv.ui.screens.settings.CustomFormatsScreen
import com.sonarrtv.androidtv.ui.screens.settings.MediaManagementScreen
import com.sonarrtv.androidtv.ui.screens.settings.NamingScreen
import com.sonarrtv.androidtv.ui.screens.settings.TagsScreen
import com.sonarrtv.androidtv.ui.screens.settings.RootFoldersScreen
import com.sonarrtv.androidtv.ui.screens.settings.HostConfigScreen
import com.sonarrtv.androidtv.ui.screens.settings.TvdbSettingsScreen

object Routes {
    const val SETUP = "setup"
    const val MAIN = "main"
    const val SERIES = "series"
    const val SERIES_DETAIL = "series_detail/{seriesId}"
    const val CALENDAR = "calendar"
    const val ACTIVITY = "activity"
    const val WANTED = "wanted"
    const val SETTINGS = "settings"
    const val SETTINGS_QUALITY = "settings/quality_profiles"
    const val SETTINGS_INDEXERS = "settings/indexers"
    const val SETTINGS_DOWNLOAD_CLIENTS = "settings/download_clients"
    const val SETTINGS_NOTIFICATIONS = "settings/notifications"
    const val SETTINGS_CUSTOM_FORMATS = "settings/custom_formats"
    const val SETTINGS_MEDIA_MANAGEMENT = "settings/media_management"
    const val SETTINGS_NAMING = "settings/naming"
    const val SETTINGS_TAGS = "settings/tags"
    const val SETTINGS_ROOT_FOLDERS = "settings/root_folders"
    const val SETTINGS_HOST = "settings/host"
    const val SETTINGS_TVDB = "settings/tvdb"
    const val SYSTEM = "system"
    const val SHOW_FINDER = "show_finder"

    fun seriesDetail(seriesId: Int) = "series_detail/$seriesId"
}

@Composable
fun SonarrNavHost(prefs: UserPreferences) {
    val rootNav = rememberNavController()
    val startDest = if (prefs.isConfigured()) Routes.MAIN else Routes.SETUP

    NavHost(navController = rootNav, startDestination = startDest) {
        composable(Routes.SETUP) {
            SetupScreen(prefs = prefs, onComplete = {
                rootNav.navigate(Routes.MAIN) {
                    popUpTo(Routes.SETUP) { inclusive = true }
                }
            })
        }
        composable(Routes.MAIN) {
            val repo = remember { SonarrRepository(prefs) }
            MainScreen(
                repo = repo,
                prefs = prefs,
                onLogout = {
                    prefs.clear()
                    rootNav.navigate(Routes.SETUP) {
                        popUpTo(Routes.MAIN) { inclusive = true }
                    }
                }
            )
        }
    }
}

@Composable
fun MainNavHost(
    navController: NavHostController,
    repo: SonarrRepository,
    prefs: UserPreferences
) {
    NavHost(navController = navController, startDestination = Routes.SERIES) {
        composable(Routes.SERIES) {
            SeriesScreen(repo = repo, onSeriesClick = { id ->
                navController.navigate(Routes.seriesDetail(id))
            })
        }
        composable(Routes.SHOW_FINDER) {
            ShowFinderScreen(repo = repo, prefs = prefs)
        }
        composable(
            route = Routes.SERIES_DETAIL,
            arguments = listOf(navArgument("seriesId") { type = NavType.IntType })
        ) { back ->
            val seriesId = back.arguments?.getInt("seriesId") ?: 0
            SeriesDetailScreen(
                seriesId = seriesId,
                repo = repo,
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.CALENDAR) {
            CalendarScreen(repo = repo)
        }
        composable(Routes.ACTIVITY) {
            ActivityScreen(repo = repo)
        }
        composable(Routes.WANTED) {
            WantedScreen(repo = repo, onSeriesClick = { id ->
                navController.navigate(Routes.seriesDetail(id))
            })
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onNavigate = { navController.navigate(it) })
        }
        composable(Routes.SETTINGS_QUALITY) {
            QualityProfilesScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_INDEXERS) {
            IndexersScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_DOWNLOAD_CLIENTS) {
            DownloadClientsScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_NOTIFICATIONS) {
            NotificationsScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_CUSTOM_FORMATS) {
            CustomFormatsScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_MEDIA_MANAGEMENT) {
            MediaManagementScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_NAMING) {
            NamingScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_TAGS) {
            TagsScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_ROOT_FOLDERS) {
            RootFoldersScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_HOST) {
            HostConfigScreen(repo = repo, onBack = { navController.popBackStack() })
        }
        composable(Routes.SETTINGS_TVDB) {
            TvdbSettingsScreen(prefs = prefs, onBack = { navController.popBackStack() })
        }
        composable(Routes.SYSTEM) {
            SystemScreen(repo = repo)
        }
    }
}
