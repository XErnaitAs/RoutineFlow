package com.routineflow.app

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.YearMonth

class Task(val name: String, val min: Int, val icon: String) { var done by mutableStateOf(false) }

/** Données de démo en mémoire (Room à brancher en phase 2). */
val skincare = listOf(
    Task("Nettoyage du visage", 1, "💧"), Task("Appliquer le sérum", 2, "🧴"),
    Task("Hydrater ma peau", 1, "🫙"), Task("Appliquer SPF", 1, "☀️")
)

@Composable
fun Home(nav: NavController) {
    val done = skincare.count { it.done }
    val p = done / skincare.size.toFloat()
    Screen {
        Text("RoutineFlow", fontWeight = FontWeight.SemiBold)
        Text("Bonjour ! 👋", fontSize = 34.sp, fontWeight = FontWeight.Bold)
        Text("Voici tes routines du jour.", modifier = Modifier.alpha(.7f))
        Glass {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("Progression du jour", modifier = Modifier.alpha(.8f))
                    Text("${(p * 100).toInt()}%", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    Text("$done / ${skincare.size} tâches", modifier = Modifier.alpha(.7f))
                }
                Ring(p, 96.dp)
            }
        }
        Text("Mes routines", style = MaterialTheme.typography.titleMedium)
        RoutineRow("☀️", "Routine matinale", "Terminée ✓") {}
        RoutineRow("🏋️", "Sport", "2/5") { nav.navigate("guided") }
        RoutineRow("🌙", "Skincare du soir", "$done/${skincare.size}") { nav.navigate("checklist") }
        Store.routines.forEach { RoutineRow(it.icon, it.name, "${it.blocks.size} blocs") {} }
        GradientButton("＋  Créer une routine") { nav.navigate("create") }
    }
}

@Composable
fun RoutineRow(icon: String, name: String, status: String, onClick: () -> Unit) {
    Glass(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 24.sp); Spacer(Modifier.width(12.dp))
            Text(name, Modifier.weight(1f), fontWeight = FontWeight.Medium)
            Text(status, modifier = Modifier.alpha(.8f))
        }
    }
}

@Composable
fun Checklist(nav: NavController) {
    val done = skincare.count { it.done }
    Screen {
        Header("Checklist", nav)
        Glass {
            Text("Routine skincare", fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Text("${skincare.size} tâches · ~${skincare.sumOf { it.min }} min", modifier = Modifier.alpha(.7f))
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(progress = { done / skincare.size.toFloat() }, Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = Cyan, trackColor = Color.White.copy(.15f))
        }
        skincare.forEach { t ->
            Glass(onClick = { t.done = !t.done }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape)
                            .background(if (t.done) Color(0xFF4ADE80) else Color.Transparent)
                            .border(2.dp, Color.White.copy(.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) { if (t.done) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(18.dp)) }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(t.name, fontWeight = FontWeight.Medium)
                        Text("${t.min} min", fontSize = 12.sp, modifier = Modifier.alpha(.6f))
                    }
                }
            }
        }
        GradientButton("✓  Terminer la routine", listOf(Color(0xFFC9B8F5), Pink)) { nav.popBackStack() }
    }
}

@Composable
fun Guided(nav: NavController) {
    var i by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var left by remember { mutableIntStateOf(skincare[0].min * 60) }
    val total = skincare[i].min * 60
    LaunchedEffect(i, running) {
        while (running && left > 0) { delay(1000); left-- }
        if (running && left == 0) { skincare[i].done = true; if (i < skincare.lastIndex) { i++; left = skincare[i].min * 60 } else running = false }
    }
    fun go(n: Int) { i = n.coerceIn(0, skincare.lastIndex); left = skincare[i].min * 60 }
    Screen {
        Header("Routine en cours", nav)
        Text("Routine skincare", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
        Text("Étape ${i + 1} / ${skincare.size}", Modifier.fillMaxWidth().alpha(.7f), textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Ring(left / total.toFloat(), 260.dp, 12.dp)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(skincare[i].icon, fontSize = 28.sp)
                Text("%02d:%02d".format(left / 60, left % 60), fontSize = 48.sp, fontWeight = FontWeight.Bold)
                Text(skincare[i].name)
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { go(i - 1) }) { Icon(Icons.Rounded.SkipPrevious, "Passer", Modifier.size(36.dp)) }
            Box(Modifier.size(84.dp).clip(CircleShape).background(Violet.copy(.5f)).clickable { running = !running }, contentAlignment = Alignment.Center) {
                Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Pause", Modifier.size(40.dp), tint = Color.White)
            }
            IconButton(onClick = { go(i + 1) }) { Icon(Icons.Rounded.SkipNext, "Suivant", Modifier.size(36.dp)) }
        }
        if (i < skincare.lastIndex) Glass {
            Text("Prochaine étape", fontSize = 12.sp, modifier = Modifier.alpha(.6f))
            Text("${skincare[i + 1].icon} ${skincare[i + 1].name}")
        }
    }
}

@Composable
fun Header(title: String, nav: NavController) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { nav.popBackStack() }) { Icon(Icons.Rounded.ArrowBack, "Retour") }
        Text(title, Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold, fontSize = 18.sp)
        Spacer(Modifier.width(48.dp))
    }
}

@Composable
fun Calendar() {
    val ym = YearMonth.now(); val today = LocalDate.now().dayOfMonth
    val offset = ym.atDay(1).dayOfWeek.value - 1
    var sel by remember { mutableIntStateOf(today) }
    Screen {
        Text("Calendrier", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Glass {
            Text("${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row { "LMMJVSD".forEach { Text("$it", modifier = Modifier.weight(1f).alpha(.6f), textAlign = TextAlign.Center) } }
            val cells = List(offset) { 0 } + (1..ym.lengthOfMonth()).toList()
            cells.chunked(7).forEach { week ->
                Row(Modifier.padding(vertical = 3.dp)) {
                    for (c in 0 until 7) {
                        val d = week.getOrElse(c) { 0 }
                        Box(Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(CircleShape)
                            .background(if (d == sel && d != 0) Violet else Color.Transparent)
                            .clickable(enabled = d != 0) { sel = d }, contentAlignment = Alignment.Center) {
                            if (d != 0) Text("$d", color = if (d == sel) Color.White else MaterialTheme.colorScheme.onBackground)
                        }
                    }
                }
            }
        }
        Glass {
            Text("Routines du $sel", fontWeight = FontWeight.SemiBold)
            Text("🏋️ Sport ✓", Modifier.padding(top = 8.dp)); Text("🌙 Skincare du soir", Modifier.padding(top = 6.dp)); Text("🏠 Ménage", Modifier.padding(top = 6.dp))
        }
    }
}

@Composable
fun Stats() {
    val bars = listOf(.4f, .5f, .9f, .6f, .95f, .45f, .85f)
    Screen {
        Text("Statistiques", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        Glass {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Ring(.87f, 170.dp, 14.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("87%", fontSize = 38.sp, fontWeight = FontWeight.Bold); Text("Taux de réussite", fontSize = 12.sp)
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Routines" to "5", "Tâches faites" to "32", "Temps total" to "4h 20").forEach { (l, v) ->
                Glass(Modifier.weight(1f)) { Text(l, fontSize = 12.sp, modifier = Modifier.alpha(.7f)); Text(v, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Glass {
            Row(Modifier.fillMaxWidth().height(130.dp), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.Bottom) {
                bars.forEachIndexed { k, v ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.fillMaxHeight()) {
                        Box(Modifier.width(18.dp).fillMaxHeight(v * .8f).clip(RoundedCornerShape(9.dp)).background(Brush.verticalGradient(listOf(Cyan, Violet))))
                        Text("LMMJVSD"[k].toString(), fontSize = 11.sp, modifier = Modifier.alpha(.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun Settings(mode: Int, onMode: (Int) -> Unit) {
    val names = listOf("Automatique", "Clair", "Sombre")
    Screen {
        Text("Paramètres", fontSize = 26.sp, fontWeight = FontWeight.Bold)
        SettingRow("🌗", "Apparence", "Thème : ${names[mode]} (toucher pour changer)") { onMode((mode + 1) % 3) }
        SettingRow("🔔", "Notifications", "Rappels et sons") {}
        SettingRow("☁️", "Sauvegarde", "Exporter / Importer") {}
        SettingRow("🎨", "Personnalisation", "Widgets et thèmes") {}
        SettingRow("ℹ️", "À propos", "Version 1.0.0") {}
        GradientButton("♡  Merci d'utiliser RoutineFlow !", listOf(Color(0xFF7C8CF6), Pink)) {}
    }
}

@Composable
fun SettingRow(icon: String, title: String, sub: String, onClick: () -> Unit) {
    Glass(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(icon, fontSize = 24.sp); Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) { Text(title, fontWeight = FontWeight.Medium); Text(sub, fontSize = 12.sp, modifier = Modifier.alpha(.6f)) }
            Icon(Icons.Rounded.ChevronRight, null)
        }
    }
}
