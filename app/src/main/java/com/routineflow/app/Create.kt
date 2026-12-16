package com.routineflow.app

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class Block(val type: String, val icon: String, t: String = type) { var title by mutableStateOf(t) }
class Routine(
    val name: String, val icon: String, val blocks: List<Block>,
    val days: Set<Int> = (1..7).toSet(), val hour: Int = -1, val minute: Int = 0
)

/** Données de l'app, enregistrées sur le téléphone (SharedPreferences + JSON). */
object Store {
    val routines = mutableStateListOf<Routine>()
    val history = mutableStateMapOf<String, Int>() // date -> tâches terminées
    val runs = mutableStateMapOf<String, Int>() // date -> routines terminées
    var water by mutableIntStateOf(0)
    var mood by mutableIntStateOf(-1)
    var note by mutableStateOf("")
    private var app: Context? = null
    private var sp: SharedPreferences? = null

    fun today(): String = LocalDate.now().toString()

    fun init(ctx: Context) {
        if (sp != null) return
        val p = ctx.getSharedPreferences("routineflow_data", Context.MODE_PRIVATE)
        sp = p
        app = ctx.applicationContext
        try {
            val arr = JSONArray(p.getString("routines", "[]"))
            for (k in 0 until arr.length()) {
                val o = arr.getJSONObject(k)
                val b = o.getJSONArray("b")
                val dArr = o.optJSONArray("d")
                val days = if (dArr == null) (1..7).toSet() else (0 until dArr.length()).map { dArr.getInt(it) }.toSet()
                routines.add(Routine(o.getString("n"), o.getString("i"), List(b.length()) { j ->
                    val x = b.getJSONArray(j); Block(x.getString(0), x.getString(1), x.getString(2))
                }, days, o.optInt("h", -1), o.optInt("m", 0)))
            }
            val h = JSONObject(p.getString("history", "{}"))
            h.keys().forEach { history[it] = h.getInt(it) }
            val rr = JSONObject(p.getString("runs", "{}"))
            rr.keys().forEach { runs[it] = rr.getInt(it) }
        } catch (e: Exception) { }
        if (p.getString("day", "") == today()) { water = p.getInt("water", 0); mood = p.getInt("mood", -1); note = p.getString("note", "") ?: "" }
    }

    fun save() {
        val p = sp ?: return
        val arr = JSONArray()
        routines.forEach { r ->
            val b = JSONArray()
            r.blocks.forEach { b.put(JSONArray().put(it.type).put(it.icon).put(it.title)) }
            arr.put(JSONObject().put("n", r.name).put("i", r.icon).put("b", b).put("d", JSONArray(r.days.toList())).put("h", r.hour).put("m", r.minute))
        }
        p.edit().putString("routines", arr.toString()).putString("history", JSONObject(history.toMap()).toString()).putString("runs", JSONObject(runs.toMap()).toString())
            .putString("day", today()).putInt("water", water).putInt("mood", mood).putString("note", note).apply()
        app?.let { Widget.refresh(it) }
    }

    fun record(count: Int) {
        val d = today()
        history[d] = (history[d] ?: 0) + count
        runs[d] = (runs[d] ?: 0) + 1
        save()
    }

    fun streak(): Int {
        var d = LocalDate.now()
        if ((history[d.toString()] ?: 0) == 0) d = d.minusDays(1)
        var n = 0
        while ((history[d.toString()] ?: 0) > 0) { n++; d = d.minusDays(1) }
        return n
    }

    fun reset() { routines.clear(); history.clear(); runs.clear(); water = 0; mood = -1; note = ""; save() }
}

val categories = listOf(
    "🧴" to "Skincare", "🏋️" to "Sport", "🏠" to "Ménage", "🪷" to "Bien-être",
    "📘" to "Études", "🍎" to "Alimentation", "💼" to "Travail", "🌙" to "Sommeil", "🗂️" to "Organisation", "✨" to "Autres"
)
val blockTypes = listOf(
    "✅" to "Tâche", "☑️" to "Checklist", "📝" to "Note", "⏱️" to "Minuteur", "😮‍💨" to "Pause",
    "🔁" to "Séries", "🔢" to "Compteur", "📁" to "Groupe", "🔔" to "Rappel"
)

private fun blk(type: String, title: String) = Block(type, blockTypes.first { it.second == type }.first, title)

val templates = listOf(
    Routine("Matin énergique", "☀️", listOf(blk("Tâche", "Boire un verre d'eau"), blk("Tâche", "Étirements"), blk("Minuteur", "Méditation 5 min"), blk("Tâche", "Petit-déjeuner"))),
    Routine("Soirée zen", "🌙", listOf(blk("Tâche", "Ranger l'espace"), blk("Tâche", "Skincare"), blk("Note", "Écrire 3 gratitudes"), blk("Tâche", "Lecture 10 min"))),
    Routine("Séance sport", "🏋️", listOf(blk("Tâche", "Échauffement"), blk("Séries", "3×12 pompes"), blk("Séries", "3×15 squats"), blk("Pause", "Étirements")))
)

@Composable
fun Create(nav: NavController) {
    Screen {
        Header("Nouvelle routine", nav)
        Text("Modèles prêts à l'emploi", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            templates.forEach { t ->
                Glass(Modifier.width(160.dp), onClick = {
                    Store.routines.add(Routine(t.name, t.icon, t.blocks.map { Block(it.type, it.icon, it.title) }))
                    Store.save()
                    nav.navigate("home") { popUpTo("home") }
                }) {
                    Text(t.icon, fontSize = 30.sp)
                    Text(t.name, fontWeight = FontWeight.Medium)
                    Text("${t.blocks.size} tâches", fontSize = 12.sp, modifier = Modifier.alpha(.78f))
                }
            }
        }
        Text("Ou crée la tienne", fontWeight = FontWeight.SemiBold)
        categories.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                row.forEach { (icon, name) ->
                    Glass(Modifier.weight(1f), onClick = { nav.navigate("editor/$name") }) {
                        Text(icon, fontSize = 34.sp)
                        Text(name, fontWeight = FontWeight.Medium)
                    }
                }
            }
        }
    }
}

@Composable
fun Editor(nav: NavController, cat: String) {
    var name by remember { mutableStateOf("Routine ${cat.lowercase()}") }
    val blocks = remember { mutableStateListOf<Block>() }
    val ctx = LocalContext.current
    var days by remember { mutableStateOf((1..7).toSet()) }
    var remind by remember { mutableStateOf(false) }
    var hour by remember { mutableIntStateOf(8) }
    var minute by remember { mutableIntStateOf(0) }
    Screen {
        Header("Éditeur de routine", nav)
        OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), label = { Text("Nom") }, singleLine = true)
        Text("Ajouter un bloc", fontWeight = FontWeight.SemiBold)
        Row(Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            blockTypes.forEach { (icon, type) ->
                Glass(Modifier.width(110.dp), onClick = { blocks.add(Block(type, icon)) }) {
                    Text(icon, fontSize = 22.sp); Text(type, fontSize = 13.sp)
                }
            }
        }
        if (blocks.isEmpty()) Text("Aucun bloc pour l'instant.", Modifier.alpha(.78f))
        blocks.forEachIndexed { i, b ->
            Glass {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(b.icon, fontSize = 22.sp); Spacer(Modifier.width(8.dp))
                    OutlinedTextField(b.title, { b.title = it }, Modifier.weight(1f), singleLine = true)
                    IconButton(onClick = { blocks.add(i + 1, Block(b.type, b.icon, b.title)) }) { Text("⧉") }
                    IconButton(onClick = { blocks.removeAt(i) }) { Icon(Icons.Rounded.Delete, "Supprimer") }
                }
            }
        }
        Glass {
            Text("Jours prévus", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEachIndexed { k, n ->
                    Chip(n, (k + 1) in days, Modifier.weight(1f)) { days = if ((k + 1) in days) days - (k + 1) else days + (k + 1) }
                }
            }
        }
        Glass {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🔔 Rappel", Modifier.weight(1f), fontWeight = FontWeight.SemiBold)
                Switch(remind, { remind = it })
            }
            if (remind) {
                Spacer(Modifier.height(10.dp))
                Text("%02d:%02d".format(hour, minute), fontSize = 34.sp, fontWeight = FontWeight.Light)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Chip("h −", false, Modifier.weight(1f)) { hour = (hour + 23) % 24 }
                    Chip("h +", false, Modifier.weight(1f)) { hour = (hour + 1) % 24 }
                    Chip("min −", false, Modifier.weight(1f)) { minute = (minute + 55) % 60 }
                    Chip("min +", false, Modifier.weight(1f)) { minute = (minute + 5) % 60 }
                }
            }
        }
        GradientButton("Enregistrer la routine") {
            Store.routines.add(Routine(name.ifBlank { "Routine" }, categories.first { it.second == cat }.first, blocks.toList(), days.ifEmpty { (1..7).toSet() }, if (remind) hour else -1, minute))
            Store.save()
            Reminders.scheduleAll(ctx)
            nav.navigate("home") { popUpTo("home") }
        }
    }
}
