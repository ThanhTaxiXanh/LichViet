package com.lichviet.calendar.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Today
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.lichviet.calendar.AppContainer
import com.lichviet.calendar.data.preferences.UserSettings
import com.lichviet.calendar.feature.calendar.CalendarScreen
import com.lichviet.calendar.feature.events.EventsScreen
import com.lichviet.calendar.feature.prayers.PrayerDetailScreen
import com.lichviet.calendar.feature.prayers.PrayersScreen
import com.lichviet.calendar.feature.settings.AstrologyScreen
import com.lichviet.calendar.feature.settings.SettingsScreen
import com.lichviet.calendar.feature.today.TodayScreen
import com.lichviet.calendar.feature.weather.WeatherScreen

object Routes {
    const val TODAY = "today"
    const val CALENDAR = "calendar"
    const val WEATHER = "weather"
    const val EVENTS = "events"
    const val SETTINGS = "settings"
    const val PRAYERS = "prayers"
    const val ASTROLOGY = "astrology"
    const val PRAYER_DETAIL = "prayer/{prayerId}"
    fun prayerDetail(id: String) = "prayer/$id"
}

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.TODAY, "Hôm nay", Icons.Filled.Today),
    TabItem(Routes.CALENDAR, "Lịch", Icons.Filled.CalendarMonth),
    TabItem(Routes.WEATHER, "Thời tiết", Icons.Filled.Cloud),
    TabItem(Routes.EVENTS, "Sự kiện", Icons.Filled.Event),
    TabItem(Routes.SETTINGS, "Cài đặt", Icons.Filled.Settings),
)

@Composable
fun LichVietAppRoot(container: AppContainer, settings: UserSettings) {
    val navController = rememberNavController()
    val startDestination = remember { tabRoute(settings.startTab.index) }
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = { navController.navigateToTab(tab.route) },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) },
                            colors = NavigationBarItemDefaults.colors(),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.TODAY) {
                TodayScreen(
                    container = container,
                    onOpenCalendar = { navController.navigateToTab(Routes.CALENDAR) },
                    onOpenEvents = { navController.navigateToTab(Routes.EVENTS) },
                )
            }
            composable(Routes.CALENDAR) {
                CalendarScreen(
                    container = container,
                    onOpenEvents = { navController.navigateToTab(Routes.EVENTS) },
                )
            }
            composable(Routes.WEATHER) {
                WeatherScreen(container = container)
            }
            composable(Routes.EVENTS) {
                EventsScreen(container = container)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(
                    container = container,
                    onOpenPrayers = { navController.navigate(Routes.PRAYERS) },
                    onOpenAstrology = { navController.navigate(Routes.ASTROLOGY) },
                )
            }
            composable(Routes.PRAYERS) {
                PrayersScreen(
                    container = container,
                    onOpenPrayer = { id -> navController.navigate(Routes.prayerDetail(id)) },
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.PRAYER_DETAIL) { entry ->
                val id = entry.arguments?.getString("prayerId").orEmpty()
                PrayerDetailScreen(
                    container = container,
                    prayerId = id,
                    onBack = { navController.popBackStack() },
                )
            }
            composable(Routes.ASTROLOGY) {
                AstrologyScreen(container = container, onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun tabRoute(index: Int): String = tabs.getOrNull(index)?.route ?: Routes.TODAY

private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
