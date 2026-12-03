package de.tho.compose.sudoku

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeContentPadding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import de.tho.compose.sudoku.ui.SudokuScreen
import de.tho.compose.sudoku.ui.rememberSudokuState
import org.jetbrains.compose.resources.painterResource

import sudokudemo.shared.generated.resources.Res
import sudokudemo.shared.generated.resources.compose_multiplatform

import kotlinx.serialization.Serializable

@Serializable object SudokuRoute
@Serializable object StatsRoute
@Serializable object SettingsRoute

enum class TopDestination(val label: String, val icon: ImageVector, val route: Any) {
    Sudoku("Sudoku", Icons.Default.Home, SudokuRoute),
    Stats("Statistik", Icons.Default.Info, StatsRoute),
    Settings("Einstellungen", Icons.Default.Settings, SettingsRoute),
}

@Composable
fun App() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    fun isSelected(dest: TopDestination) =
        currentDestination?.hierarchy?.any { it.hasRoute(dest.route::class) } == true

    fun navigateTo(dest: TopDestination) = navController.navigate(dest.route) {
        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val wide = maxWidth >= 600.dp

        Scaffold(
            bottomBar = {
                if (!wide) NavigationBar {
                    TopDestination.entries.forEach { dest ->
                        NavigationBarItem(
                            selected = isSelected(dest),
                            onClick = { navigateTo(dest) },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) }
                        )
                    }
                }
            }
        ) { innerPadding ->
            Row(Modifier.fillMaxSize().padding(innerPadding)) {
                if (wide) NavigationRail {
                    TopDestination.entries.forEach { dest ->
                        NavigationRailItem(
                            selected = isSelected(dest),
                            onClick = { navigateTo(dest) },
                            icon = { Icon(dest.icon, contentDescription = null) },
                            label = { Text(dest.label) }
                        )
                    }
                }
                NavHost(
                    navController = navController,
                    startDestination = SudokuRoute,
                    modifier = Modifier.weight(1f).fillMaxHeight()
                ) {
                    composable<SudokuRoute> { SudokuScreen() }
                    composable<StatsRoute> { Text("Statistik") }
                    composable<SettingsRoute> { Text("Einstellungen") }
                }
            }
        }
    }
}
