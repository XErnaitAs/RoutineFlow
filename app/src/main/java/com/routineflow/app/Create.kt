package com.routineflow.app

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth

class Task(val name: String, val min: Int, val icon: String) { var done by mutableStateOf(false) }

val skincare = listOf(
    Task("Nettoyage du visage", 1, "💧"), Task("Appliquer le sérum", 2, "🧴"),
    Task("Hydrater ma peau", 1, "🫙"), Task("Appliquer SPF", 1, "☀️")
)

@Composable
fun Home(nav: NavController, name: String) {
    val done = skincare.count { it.done }
    val left = skincare.size - done
    val p = done / skincare.size.toFloat()
    val pct by animateIntAsState((p * 100).toInt(), tween(900), label = "pct")
    val hello = if (LocalTime.now().hour < 18) "Bonjour" else "Bonsoir"
    val phrase = phrases[LocalDate.now().dayOfWeek.value - 1]
    Screen {
        Appear(0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("$hello,", fontSize = 18.sp, modifier = Modifier.alpha(.6f))
                    Text(name.ifBlank { "toi" }, fontSize = 40.sp, fontWeight = FontWeight.Light)
                }
                Box(
                    Modifier.size(52.dp).press { nav.navigate("settings") }.clip(CircleShape).background(Brush.linearGradient(listOf(Violet, Pink))),
                    contentAlignment = Alignment.Center
                ) { Text(name.take(1).uppercase().ifBlank { "·" }, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.SemiBold) }
            }
        }
        Appear(1) { Text(phrase, fontSize = 15.sp, modifier = Modifier.alpha(.7f)) }
        Appear(2) {
            Glass(onClick = { nav.navigate("checklist") }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Ta progression", modifier = Modifier.alpha(.7f))
                        Text("$pct%", fontSize = 48.sp, fontWeight = FontWeight.Light)
                        Text(if (left == 0) "Tout est fait 🎉" else "$left à faire", modifier = Modifier.alpha(.7f))
                    }
                    Ring(p, 104.dp)
                }
            }
        }
        Appear(3) { Text("Tes routines", style = MaterialTheme.typography.titleMedium) }
        val rows = listOf(
            Triple("☀️", "Routine matinale", "Terminée ✓") to {},
            Triple("🏋️", "Sport", "2 sur 5") to { nav.navigate("guided") },
            Triple("🌙", "Skincare du soir", "$done sur ${skincare.size}") to { nav.navigate("checklist") }
        ) + Store.routines.map { Triple(it.icon, it.name, "${it.blocks.size} blocs") to {} }
        rows.forEachIndexed { i, (t, click) ->
            Appear(4 + i) { RoutineRow(t.first, t.second, t.third, click) }
        }
        Appear(5 + rows.size) { GradientButton("＋  Nouvelle routine") { nav.navigate("create") } }
        Spacer(Modifier.height(8.dp))
    }
}

@Composable
fun RoutineRow(icon: String, name: String, sub: String, onClick: () -> Unit) {
    Glass(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(48.dp).clip(RoundedCornerShape(16.dp)).background(Violet.copy(.25f)), contentAlignment = Alignment.Center) {
                Text(icon, fontSize = 24.sp)
            }
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(name, fontWeight = FontWeight.SemiBold)
                Text(sub, fontSize = 12.sp, modifier = Modifier.alpha(.6f))
            }
            Box(Modifier.size(40.dp).clip(CircleShape).background(Brush.linearGradient(listOf(Violet, Cyan))), contentAlignment = Alignment.Center) {
                Icon(Icons.Rounded.PlayArrow, null, tint = Color.White)
            }
        }
    }
}

@Composable
fun Checklist(nav: NavController) {
    val haptic = LocalHapticFeedback.current
    val done = skincare.count { it.done }
    val prog by animateFloatAsState(done / skincare.size.toFloat(), tween(600), label = "p")
    Screen {
        Header("Routine skincare", nav)
        Glass {
            Text("$done / ${skincare.size} tâches · ~${skincare.sumOf { it.min }} min", modifier = Modifier.alpha(.7f))
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(progress = { prog }, modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape), color = Cyan, trackColor = Color.White.copy(.15f))
        }
        skincare.forEachIndexed { i, t ->
            val bg by animateColorAsState(if (t.done) Color(0xFF4ADE80) else Color.Transparent, label = "c")
            val a by animateFloatAsState(if (t.done) .5f else 1f, label = "a")
            Appear(i) {
                Glass(onClick = { t.done = !t.done; haptic.performHapticFeedback(HapticFeedbackType.LongPress) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(30.dp).clip(CircleShape).background(bg).background(Color.White.copy(.12f)), contentAlignment = Alignment.Center) {
                            androidx.compose.animation.AnimatedVisibility(t.done, enter = scaleIn(spring(0.4f)) + fadeIn()) {
                                Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            }
                        }
                        Spacer(Modifier.width(14.dp))
                        Column(Modifier.alpha(a)) {
                            Text(t.name, fontWeight = FontWeight.Medium, textDecoration = if (t.done) TextDecoration.LineThrough else null)
                            Text("${t.icon} ${t.min} min", fontSize = 12.sp, modifier = Modifier.alpha(.7f))
                        }
                    }
                }
            }
        }
        GradientButton("Terminer la routine", listOf(Color(0xFFB9A8F5), Pink)) { nav.popBackStack() }
    }
}

@Composable
fun Guided(nav: NavController) {
    val haptic = LocalHapticFeedback.current
    var i by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var left by remember { mutableIntStateOf(skincare[0].min * 60) }
    val total = skincare[i].min * 60
    LaunchedEffect(i, running) {
        while (running && left > 0) { delay(1000); left-- }
        if (running && left == 0) {
            skincare[i].done = true
            haptic.performHapticFeedback(HapticFeedbackType.LongPress)
            if (i < skincare.lastIndex) { i++; left = skincare[i].min * 60 } else running = false
        }
    }
    fun go(n: Int) { i = n.coerceIn(0, skincare.lastIndex); left = skincare[i].min * 60 }
    Screen {
        Header("En cours", nav)
        Text("Étape ${i + 1} sur ${skincare.size}", Modifier.fillMaxWidth().alpha(.7f), textAlign = TextAlign.Center)
        Box(Modifier.fillMaxWidth().padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
            Ring(left / total.toFloat(), 280.dp, 14.dp)
            AnimatedContent(i, label = "step") { k ->
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(skincare[k].icon, fontSize = 34.sp)
                    Text(skincare[k].name, fontWeight = FontWeight.Medium)
                }
            }
        }
        Text("%02d:%02d".format(left / 60, left % 60), Modifier.fillMaxWidth(), fontSize = 54.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly, verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = { go(i - 1) }) { Icon(Icons.Rounded.SkipPrevious, "Précédent", Modifier.size(38.dp)) }
            Box(
                Modifier.size(88.dp).press { running = !running }.clip(CircleShape).background(Brush.linearGradient(listOf(Violet, Cyan))),
                contentAlignment = Alignment.Center
            ) { Icon(if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow, "Pause", Modifier.size(42.dp), tint = Color.White) }
            IconButton(onClick = { go(i + 1) }) { Icon(Icons.Rounded.SkipNext, "Suivant", Modifier.size(38.dp)) }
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
fun Chip(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val bg by animateColorAsState(if (selected) Violet.copy(.55f) else Color.White.copy(.1f), label = "chip")
    Box(modifier.press(onClick).clip(CircleShape).background(bg).padding(horizontal = 16.dp, vertical = 10.dp), contentAlignment = Alignment.Center) {
        Text(text, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Normal)
    }
}

@Composable
fun Calendar() {
    val ym = YearMonth.now(); val today = LocalDate.now().dayOfMonth
    val offset = ym.atDay(1).dayOfWeek.value - 1
    var sel by remember { mutableIntStateOf(today) }
    Screen {
        Text("Calendrier", fontSize = 34.sp, fontWeight = FontWeight.Light)
        Glass {
            Text("${ym.month.name.lowercase().replaceFirstChar { it.uppercase() }} ${ym.year}", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            Row { "LMMJVSD".forEach { Text("$it", modifier = Modifier.weight(1f).alpha(.6f), textAlign = TextAlign.Center) } }
            val cells = List(offset) { 0 } + (1..ym.lengthOfMonth()).toList()
            cells.chunked(7).forEach { week ->
                Row(Modifier.padding(vertical = 2.dp)) {
                    for (c in 0 until 7) {
                        val d = week.getOrElse(c) { 0 }
                        val bg by animateColorAsState(if (d == sel && d != 0) Violet else Color.Transparent, label = "day")
                        Box(
                            Modifier.weight(1f).aspectRatio(1f).padding(2.dp).clip(CircleShape).background(bg)
                                .press { if (d != 0) sel = d },
                            contentAlignment = Alignment.Center
                        ) {
                            if (d != 0) Text("$d", color = if (d == sel) Color.White else MaterialTheme.colorScheme.onBackground, fontWeight = if (d == today) FontWeight.Bold else FontWeight.Normal)
                        }
                    }
                }
            }
        }
        Crossfade(sel, label = "list") { d ->
            Glass {
                Text("Routines du $d", fontWeight = FontWeight.SemiBold)
                Text("🏋️ Sport", Modifier.padding(top = 10.dp)); Text("🌙 Skincare du soir", Modifier.padding(top = 8.dp)); Text("🏠 Ménage", Modifier.padding(top = 8.dp))
            }
        }
    }
}

@Composable
fun Stats() {
    var tab by remember { mutableIntStateOf(0) }
    val sets = listOf(
        listOf(.4f, .5f, .9f, .6f, .95f, .45f, .85f), listOf(.6f, .7f, .5f, .9f, .8f, .65f, .75f), listOf(.5f, .6f, .7f, .65f, .8f, .9f, .95f)
    )
    val labels = listOf(listOf("L", "M", "M", "J", "V", "S", "D"), listOf("S1", "S2", "S3", "S4", "S5", "S6", "S7"), listOf("J", "F", "M", "A", "M", "J", "J"))
    val rates = listOf(87, 79, 84)
    val pct by animateIntAsState(rates[tab], tween(800), label = "pct")
    Screen {
        Text("Statistiques", fontSize = 34.sp, fontWeight = FontWeight.Light)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Semaine", "Mois", "Année").forEachIndexed { k, n -> Chip(n, tab == k, Modifier.weight(1f)) { tab = k } }
        }
        Glass {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Ring(rates[tab] / 100f, 180.dp, 16.dp)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$pct%", fontSize = 40.sp, fontWeight = FontWeight.Bold)
                    Text("Réussite", fontSize = 12.sp, modifier = Modifier.alpha(.7f))
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            listOf("Routines" to "5", "Tâches" to "32", "Temps" to "4h20").forEach { (l, v) ->
                Glass(Modifier.weight(1f)) { Text(l, fontSize = 12.sp, modifier = Modifier.alpha(.7f)); Text(v, fontSize = 22.sp, fontWeight = FontWeight.Bold) }
            }
        }
        Glass {
            Row(Modifier.fillMaxWidth().height(140.dp), horizontalArrangement = Arrangement.SpaceEvenly) {
                sets[tab].forEachIndexed { k, v ->
                    val h by animateFloatAsState(v, spring(0.7f, 120f), label = "bar")
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Bottom, modifier = Modifier.fillMaxHeight()) {
                        Box(Modifier.width(20.dp).fillMaxHeight(h * .8f).clip(RoundedCornerShape(10.dp)).background(Brush.verticalGradient(listOf(Cyan, Violet))))
                        Text(labels[tab][k], fontSize = 11.sp, modifier = Modifier.alpha(.6f))
                    }
                }
            }
        }
    }
}

@Composable
fun Settings(prefs: Prefs) {
    var sound by remember { mutableStateOf(true) }
    var haptics by remember { mutableStateOf(true) }
    var reduce by remember { mutableStateOf(false) }
    Screen {
        Text("Réglages", fontSize = 34.sp, fontWeight = FontWeight.Light)
        Glass {
            Text("Ton prénom", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(prefs.name, { prefs.name = it; prefs.save() }, Modifier.fillMaxWidth(), singleLine = true)
        }
        Glass {
            Text("Ta couleur", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(14.dp))
            AccentPicker(prefs.accent) { prefs.accent = it; Violet = accents[it]; prefs.save() }
        }
        Glass {
            Text("Thème", fontWeight = FontWeight.Medium)
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Auto", "Clair", "Sombre").forEachIndexed { k, n -> Chip(n, prefs.mode == k, Modifier.weight(1f)) { prefs.mode = k; prefs.save() } }
            }
        }
        Glass {
            SwitchRow("Sons", sound) { sound = it }
            SwitchRow("Vibrations", haptics) { haptics = it }
            SwitchRow("Réduire les animations", reduce) { reduce = it }
        }
        Text("RoutineFlow 1.0 · gratuit, open source, hors ligne", fontSize = 12.sp, modifier = Modifier.alpha(.5f).fillMaxWidth(), textAlign = TextAlign.Center)
    }
}

@Composable
fun SwitchRow(label: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, Modifier.weight(1f))
        Switch(checked, onChange)
    }
}
