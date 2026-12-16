package com.skywatch.app.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.skywatch.app.ui.CalendarViewModel
import com.skywatch.app.ui.HomeViewModel
import com.skywatch.app.ui.ObservationsViewModel
import com.skywatch.app.ui.SettingsViewModel
import com.skywatch.app.ui.ExploreViewModel
import com.skywatch.app.domain.explore.ExploreCategory
import com.skywatch.app.data.AstronomyEventRepository
import com.skywatch.app.data.ObservationDao
import com.skywatch.app.ui.screens.*
import com.skywatch.app.ui.theme.*
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle

private data class Destination(val route: String, val label: String, val icon: ImageVector)
private val destinations = listOf(
    Destination("home", "Ana Sayfa", Icons.Default.Home),
    Destination("calendar", "Takvim", Icons.Default.CalendarMonth),
    Destination("discover", "Keşfet", Icons.Default.Explore),
    Destination("observations", "Gözlemlerim", Icons.Default.Star),
    Destination("settings", "Ayarlar", Icons.Default.Settings),
)

@Composable
fun SkyWatchApp(repository: AstronomyEventRepository, observations: ObservationDao, settings: SettingsViewModel) {
    val navController = rememberNavController()
    val savedLocation by settings.savedLocation.collectAsStateWithLifecycle()
    val entry by navController.currentBackStackEntryAsState()
    val currentRoute = entry?.destination?.route
    val topLevel = destinations.any { it.route == currentRoute }
    Scaffold(
        containerColor = Night,
        bottomBar = {
            if (topLevel) NavigationBar(containerColor = SurfaceNight, contentColor = Muted) {
                destinations.forEach { item ->
                    val selected = currentRoute == item.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navController.navigate(item.route) { popUpTo("home") { saveState = true }; launchSingleTop = true; restoreState = true } },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label, maxLines = 1, style = MaterialTheme.typography.labelSmall) },
                        colors = NavigationBarItemDefaults.colors(selectedIconColor = Teal, selectedTextColor = Teal, indicatorColor = Teal.copy(alpha = .12f), unselectedIconColor = Muted, unselectedTextColor = Muted),
                    )
                }
            }
        },
    ) { padding ->
        NavHost(navController, startDestination = "home", modifier = androidx.compose.ui.Modifier.padding(padding)) {
            composable("home") { HomeScreen(viewModel(factory = simpleFactory { HomeViewModel(repository) }), onEvent = { navController.navigate("event/${it.id}") }, onCalendar = { navController.navigate("calendar") }) }
            composable("calendar") { CalendarScreen(viewModel(factory = simpleFactory { CalendarViewModel(repository) }), onEvent = { navController.navigate("event/${it.id}") }) }
            composable("discover") {
                val exploreViewModel: ExploreViewModel = viewModel()
                DiscoverScreen(exploreViewModel,
                    onCategory = { navController.navigate("explore/category/${it.name}") },
                    onObject = { navController.navigate("explore/object/$it") })
            }
            composable("explore/category/{categoryId}", arguments = listOf(navArgument("categoryId") { type = NavType.StringType })) { backStack ->
                val parentEntry = remember(navController) { navController.getBackStackEntry("discover") }
                val exploreViewModel: ExploreViewModel = viewModel(parentEntry)
                val category = ExploreCategory.valueOf(backStack.arguments?.getString("categoryId").orEmpty())
                ExploreCategoryScreen(category, exploreViewModel, onBack = { navController.popBackStack() },
                    onObject = { navController.navigate("explore/object/$it") })
            }
            composable("explore/object/{objectId}", arguments = listOf(navArgument("objectId") { type = NavType.StringType })) { backStack ->
                val parentEntry = remember(navController) { navController.getBackStackEntry("discover") }
                val exploreViewModel: ExploreViewModel = viewModel(parentEntry)
                ExploreDetailScreen(backStack.arguments?.getString("objectId").orEmpty(), exploreViewModel,
                    onBack = { navController.popBackStack() }, onRelated = { navController.navigate("explore/object/$it") })
            }
            composable("observations") { ObservationsScreen(viewModel(factory = simpleFactory { ObservationsViewModel(observations) }), savedLocation) }
            composable("settings") { SettingsScreen(settings) }
            composable("event/{eventId}", arguments = listOf(navArgument("eventId") { type = NavType.StringType })) { backStack ->
                EventDetailScreen(backStack.arguments?.getString("eventId").orEmpty(), repository, onBack = { navController.popBackStack() })
            }
        }
    }
}

private fun <T : ViewModel> simpleFactory(create: () -> T) = object : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = create() as T
}
