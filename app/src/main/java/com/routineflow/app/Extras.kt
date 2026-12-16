package com.routineflow.app

import android.content.Context
import android.content.Intent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import kotlinx.coroutines.delay
import java.time.LocalDate

@Composable
fun Pill(text: String) {
    Box(Modifier.clip(CircleShape).background(MaterialTheme.colorScheme.onBackground.copy(.1f)).padding(horizontal = 14.dp, vertical = 8.dp)) {
        Text(text, fontSize = 13.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
fun WaterCard() {
    Glass {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("💧 Eau", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
            Text("${Store.water} / 8 verres", fontSize = 13.sp, modifier = Modifier.alpha(.85f))
        }
        Spacer(Modifier.height(12.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            repeat(8) { i ->
                Box(
                    Modifier.weight(1f).height(28.dp)
                        .press { Store.water = if (Store.water == i + 1) i else i + 1; Store.save() }
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (i < Store.water) Cyan.copy(.85f) else MaterialTheme.colorScheme.onBackground.copy(.12f))
                )
            }
        }
    }
}

@Composable
fun MoodCard() {
    Glass {
        Text("Comment te sens-tu ?", fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(10.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            listOf("😞", "😐", "🙂", "😄", "🤩").forEachIndexed { i, e ->
                Text(
                    e, fontSize = if (Store.mood == i) 38.sp else 30.sp,
                    modifier = Modifier.press { Store.mood = i; Store.save() }.alpha(if (Store.mood == -1 || Store.mood == i) 1f else .4f)
                )
            }
        }
        Spacer(Modifier.height(10.dp))
        OutlinedTextField(Store.note, { Store.note = it; Store.save() }, Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Une pensée du jour…") })
    }
}

@Composable
fun Badges() {
    val total = Store.history.values.sum()
    val st = Store.streak()
    val list = listOf(
        Triple("🌱", "1re routine", Store.routines.size >= 1), Triple("📚", "3 routines", Store.routines.size >= 3),
        Triple("✅", "10 tâches", total >= 10), Triple("💯", "50 tâches", total >= 50),
        Triple("🔥", "3 jours", st >= 3), Triple("🏆", "7 jours", st >= 7)
    )
    Glass {
        Text("Succès", fontWeight = FontWeight.SemiBold)
        list.chunked(3).forEach { row ->
            Row(Modifier.fillMaxWidth().padding(top = 12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { (e, n, ok) ->
                    Column(Modifier.weight(1f).alpha(if (ok) 1f else .35f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(e, fontSize = 32.sp)
                        Text(n, fontSize = 12.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

/** Exécution d'une routine créée par l'utilisateur. */
@Composable
fun RunRoutine(nav: NavController, idx: Int) {
    val r = Store.routines.getOrNull(idx) ?: return
    val haptic = LocalHapticFeedback.current
    val ctx = LocalContext.current
    val done = remember { mutableStateListOf<Boolean>().apply { repeat(r.blocks.size) { add(false) } } }
    var confirm by remember { mutableStateOf(false) }
    val count = done.count { it }
    val total = r.blocks.size
    Screen {
        Header(r.name, nav)
        Glass {
            Text("${r.icon}  $count / $total terminées", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(12.dp))
            LinearProgressIndicator(
                progress = { if (total == 0) 0f else count / total.toFloat() },
                modifier = Modifier.fillMaxWidth().height(10.dp).clip(CircleShape),
                color = Cyan, trackColor = MaterialTheme.colorScheme.onBackground.copy(.12f)
            )
        }
        if (total == 0) Text("Cette routine est vide. Supprime-la puis recrée-la avec des blocs.", modifier = Modifier.alpha(.78f))
        r.blocks.forEachIndexed { i, b ->
            val bg by animateColorAsState(if (done[i]) Color(0xFF4ADE80) else Color.Transparent, label = "c")
            Glass(onClick = { done[i] = !done[i]; Fx.tap(haptic) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(30.dp).clip(CircleShape).background(MaterialTheme.colorScheme.onBackground.copy(.12f)).background(bg),
                        contentAlignment = Alignment.Center
                    ) { if (done[i]) Icon(Icons.Rounded.Check, null, tint = Color.White, modifier = Modifier.size(20.dp)) }
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f)) {
                        Text(b.title, fontWeight = FontWeight.Medium, textDecoration = if (done[i]) TextDecoration.LineThrough else null)
                        Text("${b.icon} ${b.type}", fontSize = 12.sp, modifier = Modifier.alpha(.78f))
                    }
                }
            }
        }
        if (total > 0 && count == total) Text("🎉 Bravo, routine terminée !", Modifier.fillMaxWidth(), textAlign = TextAlign.Center, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        GradientButton("Terminer la routine", listOf(Color(0xFFB9A8F5), Pink)) {
            if (count > 0) Store.record(count)
            if (total > 0 && count == total) Fx.confetti++
            nav.popBackStack()
        }
        Chip(if (confirm) "Confirmer la suppression ?" else "Supprimer cette routine", confirm, Modifier.fillMaxWidth()) {
            if (confirm) { Store.routines.removeAt(idx); Store.save(); Reminders.scheduleAll(ctx); nav.popBackStack() } else confirm = true
        }
    }
}

/** Minuteur de concentration. */
@Composable
fun Focus(nav: NavController) {
    var minutes by remember { mutableIntStateOf(25) }
    var left by remember { mutableIntStateOf(25 * 60) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running && left > 0) { delay(1000); left-- }
        if (left == 0) running = false
    }
    Screen {
        Header("Mode focus", nav)
        Text("Un seul objectif, zéro distraction.", Modifier.fillMaxWidth().alpha(.78f), textAlign = TextAlign.Center)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 15, 25, 45).forEach { m -> Chip("$m min", minutes == m, Modifier.weight(1f)) { minutes = m; left = m * 60; running = false } }
        }
        Box(Modifier.fillMaxWidth().padding(vertical = 12.dp), contentAlignment = Alignment.Center) {
            Ring(left / (minutes * 60f), 280.dp, 14.dp)
            Text("%02d:%02d".format(left / 60, left % 60), fontSize = 54.sp, fontWeight = FontWeight.Light)
        }
        GradientButton(if (running) "Pause" else if (left == 0) "Terminé 🎉 · Recommencer" else "Démarrer") {
            if (left == 0) left = minutes * 60
            running = !running
        }
    }
}

fun exportRoutines(ctx: Context) {
    val sb = StringBuilder("RoutineFlow — mes routines\n\n")
    Store.routines.forEach { r ->
        sb.append("${r.icon} ${r.name}\n")
        r.blocks.forEach { sb.append("  • ${it.title}\n") }
        sb.append("\n")
    }
    val i = Intent(Intent.ACTION_SEND).apply { type = "text/plain"; putExtra(Intent.EXTRA_TEXT, sb.toString()) }
    ctx.startActivity(Intent.createChooser(i, "Exporter mes routines"))
}

@Composable
fun ChallengeCard(emoji: String, title: String, value: Int, target: Int) {
    val ok = value >= target
    val f by animateFloatAsState(value.coerceAtMost(target) / target.toFloat(), tween(800), label = "ch")
    Glass {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(emoji, fontSize = 28.sp); Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.SemiBold)
                Text(if (ok) "Relevé ✓" else "$value / $target", fontSize = 12.sp, modifier = Modifier.alpha(.88f))
            }
        }
        Spacer(Modifier.height(10.dp))
        LinearProgressIndicator(progress = { f }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = if (ok) Color(0xFF4ADE80) else Cyan, trackColor = MaterialTheme.colorScheme.onBackground.copy(.12f))
    }
}

@Composable
fun Challenges(nav: NavController) {
    val today = LocalDate.now()
    fun c(d: Int) = Store.history[today.minusDays(d.toLong()).toString()] ?: 0
    val week = (0..6).sumOf { c(it) }
    val active = (0..6).count { c(it) > 0 }
    val month = (0..29).count { c(it) > 0 }
    val list = listOf(
        Triple("🌱", "Créer 3 routines", Store.routines.size to 3),
        Triple("🎯", "20 tâches en 7 jours", week to 20),
        Triple("📅", "5 jours actifs cette semaine", active to 5),
        Triple("🔥", "Série de 7 jours", Store.streak() to 7),
        Triple("🏅", "20 jours actifs ce mois-ci", month to 20)
    )
    Screen {
        Header("Défis", nav)
        Text("Relève-les pour avancer pas à pas ✨", Modifier.fillMaxWidth().alpha(.88f), textAlign = TextAlign.Center)
        list.forEachIndexed { i, (e, t, v) -> Appear(i) { ChallengeCard(e, t, v.first, v.second) } }
    }
}
