package com.routineflow.app

import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Store.init(this)
        val prefs = Prefs(this)
        Violet = accents[prefs.accent]
        Fx.sound = prefs.sound; Fx.haptics = prefs.haptics; Fx.reduce = prefs.reduce; Fx.bg = prefs.bg
        if (Build.VERSION.SDK_INT >= 33 && checkSelfPermission("android.permission.POST_NOTIFICATIONS") != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf("android.permission.POST_NOTIFICATIONS"), 1)
        }
        Reminders.scheduleAll(this)
        setContent {
            val dark = when (prefs.mode) { 1 -> false; 2 -> true; else -> isSystemInDarkTheme() }
            RoutineFlowTheme(dark) { AppRoot(prefs) }
        }
    }
}

private data class NavTab(val route: String, val label: String, val icon: ImageVector)

@Composable
fun AppRoot(prefs: Prefs) {
    val nav = rememberNavController()
    val start = remember { if (prefs.name.isBlank()) "welcome" else "home" }
    val tabs = listOf(
        NavTab("home", "Accueil", Icons.Rounded.Home), NavTab("calendar", "Calendrier", Icons.Rounded.CalendarMonth),
        NavTab("stats", "Stats", Icons.Rounded.BarChart), NavTab("settings", "Réglages", Icons.Rounded.Settings)
    )
    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    AppBackground {
        Scaffold(containerColor = Color.Transparent, contentColor = MaterialTheme.colorScheme.onBackground, bottomBar = {
            AnimatedVisibility(tabs.any { it.route == route }, enter = fadeIn() + slideInVertically { it }, exit = fadeOut() + slideOutVertically { it }) {
                FloatingBar(tabs, route) { nav.navigate(it) { popUpTo("home"); launchSingleTop = true } }
            }
        }) { pad ->
            NavHost(
                nav, start, Modifier.padding(pad),
                enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 10 } },
                exitTransition = { fadeOut(tween(200)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 10 } }
            ) {
                composable("welcome") { Welcome(prefs) { nav.navigate("home") { popUpTo("welcome") { inclusive = true } } } }
                composable("home") { Home(nav, prefs.name, prefs.goal) }
                composable("calendar") { Calendar() }
                composable("stats") { Stats() }
                composable("settings") { Settings(prefs) }
                composable("checklist") { Checklist(nav) }
                composable("guided") { Guided(nav) }
                composable("create") { Create(nav) }
                composable("focus") { Focus(nav) }
                composable("challenges") { Challenges(nav) }
                composable("run/{i}") { e -> RunRoutine(nav, e.arguments?.getString("i")?.toIntOrNull() ?: 0) }
                composable("editor/{cat}") { e -> Editor(nav, e.arguments?.getString("cat") ?: "Autres") }
            }
        }
    }
}

/** Barre de navigation flottante en verre ; l'onglet actif se déploie avec son nom. */
@Composable
private fun FloatingBar(tabs: List<NavTab>, route: String?, onSelect: (String) -> Unit) {
    val d = isDark()
    val shape = RoundedCornerShape(32.dp)
    Row(
        Modifier.navigationBarsPadding().padding(horizontal = 20.dp, vertical = 10.dp).fillMaxWidth()
            .clip(shape).background(Color.White.copy(if (d) .12f else .65f))
            .border(1.dp, Color.White.copy(if (d) .3f else .9f), shape).padding(6.dp),
        horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEach { t ->
            val sel = route == t.route
            val bg by animateColorAsState(if (sel) Violet.copy(.5f) else Color.Transparent, label = "tab")
            Row(
                Modifier.clip(CircleShape).background(bg).press { onSelect(t.route) }.padding(horizontal = 16.dp, vertical = 11.dp).animateContentSize(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(t.icon, t.label, Modifier.alpha(if (sel) 1f else .8f), tint = if (sel) Color.White else MaterialTheme.colorScheme.onBackground)
                if (sel) Text(t.label, Modifier.padding(start = 6.dp), color = Color.White, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
