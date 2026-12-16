package com.routineflow.app

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.TextStyle
import java.util.Locale

private class Period(val labels: List<String>, val counts: List<Int>, val runs: Int, val activeDays: Int, val totalDays: Int)

/** Calcule la période à partir de l'historique réel. */
private fun period(tab: Int): Period {
    val today = LocalDate.now()
    fun c(d: LocalDate) = Store.history[d.toString()] ?: 0
    fun r(d: LocalDate) = Store.runs[d.toString()] ?: 0
    val days = when (tab) { 0 -> 7; 1 -> 30; else -> 365 }
    val range = (days - 1 downTo 0).map { today.minusDays(it.toLong()) }
    val (counts, labels) = when (tab) {
        0 -> range.map { c(it) } to range.map { it.dayOfWeek.getDisplayName(TextStyle.NARROW, Locale.FRENCH).uppercase() }
        1 -> {
            val w = range.chunked(6).map { g -> g.sumOf { c(it) } }
            w to w.indices.map { "S${it + 1}" }
        }
        else -> {
            val ms = (11 downTo 0).map { YearMonth.now().minusMonths(it.toLong()) }
            ms.map { m -> Store.history.entries.filter { it.key.startsWith(m.toString()) }.sumOf { it.value } } to
                ms.map { it.month.getDisplayName(TextStyle.NARROW, Locale.FRENCH).uppercase() }
        }
    }
    return Period(labels, counts, range.sumOf { r(it) }, range.count { c(it) > 0 }, days)
}

private fun bestStreak(): Int {
    val days = Store.history.filter { it.value > 0 }.keys.map { LocalDate.parse(it) }.sorted()
    var best = 0; var cur = 0; var prev: LocalDate? = null
    for (d in days) {
        cur = if (prev != null && prev.plusDays(1) == d) cur + 1 else 1
        if (cur > best) best = cur
        prev = d
    }
    return best
}

@Composable
fun Stats() {
    var tab by remember { mutableIntStateOf(0) }
    var sel by remember { mutableIntStateOf(-1) }
    val p = period(tab)
    val total = p.counts.sum()
    val best = if (total > 0) p.counts.indexOf(p.counts.max()) else -1
    val cur = if (sel in p.counts.indices) sel else best
    val peak = maxOf(p.counts.max(), 1)
    Screen {
        Appear(0) {
            Column {
                Text("Statistiques", fontSize = 34.sp, fontWeight = FontWeight.Light)
                Text("Tes vrais progrès, jour après jour", modifier = Modifier.alpha(.88f))
            }
        }
        Appear(1) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("Semaine", "Mois", "Année").forEachIndexed { k, n -> Chip(n, tab == k, Modifier.weight(1f)) { tab = k; sel = -1 } }
            }
        }
        if (total == 0) {
            Appear(2) {
                Glass {
                    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🌱", fontSize = 48.sp)
                        Spacer(Modifier.height(8.dp))
                        Text("Rien à afficher pour l'instant", fontWeight = FontWeight.SemiBold)
                        Spacer(Modifier.height(4.dp))
                        Text("Termine une routine et tes progrès apparaîtront ici.", fontSize = 13.sp, textAlign = TextAlign.Center, modifier = Modifier.alpha(.88f))
                    }
                }
            }
        } else {
            Appear(2) {
                Glass {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Jours actifs", modifier = Modifier.alpha(.88f))
                            Text("${p.activeDays} / ${p.totalDays}", fontSize = 34.sp, fontWeight = FontWeight.Light)
                            Text("Meilleur moment : ${p.labels[best]} · ${p.counts[best]} tâches", fontSize = 13.sp, modifier = Modifier.alpha(.88f))
                        }
                        Ring(p.activeDays / p.totalDays.toFloat(), 96.dp, 11.dp)
                    }
                }
            }
            Appear(3) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(Triple("✅", "Tâches", "$total"), Triple("🔁", "Routines", "${p.runs}"), Triple("🏆", "Record", "${bestStreak()} j")).forEach { (i, l, v) ->
                        Glass(Modifier.weight(1f)) {
                            Text(i, fontSize = 20.sp)
                            Text(v, fontSize = 22.sp, fontWeight = FontWeight.SemiBold)
                            Text(l, fontSize = 12.sp, modifier = Modifier.alpha(.88f))
                        }
                    }
                }
            }
            Appear(4) {
                Glass {
                    Text("Activité", fontWeight = FontWeight.SemiBold)
                    Text("${p.labels[cur]} · ${p.counts[cur]} tâches", fontSize = 13.sp, modifier = Modifier.alpha(.88f))
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth().height(170.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        p.counts.forEachIndexed { k, v ->
                            val h by animateFloatAsState(v / peak.toFloat(), spring(0.7f, 120f), label = "bar")
                            val on = k == cur
                            Column(
                                Modifier.weight(1f).fillMaxHeight().press { sel = k },
                                verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(if (on) "$v" else "", fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                                Box(
                                    Modifier.fillMaxWidth(.65f).fillMaxHeight(h * .72f + .01f).clip(RoundedCornerShape(10.dp))
                                        .background(Brush.verticalGradient(if (on) listOf(Cyan, Violet) else listOf(Cyan.copy(.35f), Violet.copy(.35f))))
                                )
                                Text(p.labels[k], fontSize = 11.sp, modifier = Modifier.alpha(.9f))
                            }
                        }
                    }
                }
            }
        }
        Appear(5) {
            Glass {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🔥", fontSize = 34.sp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("${Store.streak()} jours d'affilée", fontWeight = FontWeight.SemiBold)
                        Text("Les 7 derniers jours", fontSize = 12.sp, modifier = Modifier.alpha(.88f))
                        Spacer(Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            (6 downTo 0).map { d -> (Store.history[LocalDate.now().minusDays(d.toLong()).toString()] ?: 0) > 0 }.forEach { on ->
                                Box(Modifier.size(12.dp).clip(CircleShape).background(if (on) Cyan else MaterialTheme.colorScheme.onBackground.copy(.15f)))
                            }
                        }
                    }
                }
            }
        }
        Appear(6) { Badges() }
        Spacer(Modifier.height(8.dp))
    }
}
