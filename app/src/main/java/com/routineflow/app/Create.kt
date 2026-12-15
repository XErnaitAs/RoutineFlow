package com.routineflow.app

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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController

class Block(val type: String, val icon: String)
class Routine(val name: String, val icon: String, val blocks: List<Block>)

/** Stockage en mémoire (à remplacer par Room). */
object Store { val routines = mutableStateListOf<Routine>() }

val categories = listOf(
    "🧴" to "Skincare", "🏋️" to "Sport", "🏠" to "Ménage", "🪷" to "Bien-être",
    "📘" to "Études", "🍎" to "Alimentation", "💼" to "Travail", "🌙" to "Sommeil", "🗂️" to "Organisation", "✨" to "Autres"
)
val blockTypes = listOf(
    "✅" to "Tâche", "☑️" to "Checklist", "📝" to "Note", "⏱️" to "Minuteur", "😮‍💨" to "Pause",
    "🔁" to "Séries", "🔢" to "Compteur", "📁" to "Groupe", "🔔" to "Rappel"
)

@Composable
fun Create(nav: NavController) {
    Screen {
        Header("Créer une routine", nav)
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
        if (blocks.isEmpty()) Text("Aucun bloc pour l'instant.", Modifier.alpha(.6f))
        blocks.forEachIndexed { i, b ->
            Glass {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(b.icon, fontSize = 22.sp); Spacer(Modifier.width(12.dp))
                    Text("${i + 1}. ${b.type}", Modifier.weight(1f))
                    IconButton(onClick = { blocks.add(i + 1, Block(b.type, b.icon)) }) { Text("⧉") }
                    IconButton(onClick = { blocks.removeAt(i) }) { Icon(Icons.Rounded.Delete, "Supprimer") }
                }
            }
        }
        GradientButton("Enregistrer la routine") {
            Store.routines.add(Routine(name.ifBlank { "Routine" }, categories.first { it.second == cat }.first, blocks.toList()))
            nav.navigate("home") { popUpTo("home") }
        }
    }
}
