package com.routineflow.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var mode by rememberSaveable { mutableIntStateOf(0) } // 0 auto, 1 clair, 2 sombre
            val dark = when (mode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
            RoutineFlowTheme(dark) { AppRoot(mode) { mode = it } }
        }
    }
}

private data class Tab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot(mode: Int, onMode: (Int) -> Unit) {
    val nav = rememberNavController()
    val tabs = listOf(
        Tab("home", "Accueil", Icons.Rounded.Home), Tab("calendar", "Calendrier", Icons.Rounded.CalendarMonth),
        Tab("stats", "Stats", Icons.Rounded.BarChart), Tab("settings", "Paramètres", Icons.Rounded.Settings)
    )
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    AppBackground {
        Scaffold(containerColor = Color.Transparent, bottomBar = {
            if (tabs.any { it.route == route }) NavigationBar(containerColor = Color.White.copy(.08f)) {
                tabs.forEach { t ->
                    NavigationBarItem(
                        selected = route == t.route,
                        onClick = { nav.navigate(t.route) { popUpTo("home"); launchSingleTop = true } },
                        icon = { Icon(t.icon, t.label) }, label = { Text(t.label) },
                        colors = NavigationBarItemDefaults.colors(indicatorColor = Violet.copy(.35f))
                    )
                }
            }
        }) { pad ->
            NavHost(nav, "home", Modifier.padding(pad)) {
                composable("home") { Home(nav) }
                composable("calendar") { Calendar() }
                composable("stats") { Stats() }
                composable("settings") { Settings(mode, onMode) }
                composable("checklist") { Checklist(nav) }
                composable("guided") { Guided(nav) }
                composable("create") { Create(nav) }
                composable("editor/{cat}") { e -> Editor(nav, e.arguments?.getString("cat") ?: "Autres") }
            }
        }
    }
}
