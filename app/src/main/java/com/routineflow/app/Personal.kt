package com.routineflow.app

import android.content.Context
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val accents = listOf(Color(0xFF8B7CF6), Color(0xFFF472B6), Color(0xFF38BDF8), Color(0xFF34D399), Color(0xFFFB923C))

val phrases = listOf(
    "Un petit pas aujourd'hui, un grand pas demain.", "Ta routine, ton rythme.", "Doucement, mais sûrement.",
    "Prends soin de toi 🌿", "Chaque jour compte.", "Tu fais déjà du bon travail.", "Respire, puis avance."
)

/** Préférences personnelles, enregistrées sur le téléphone. */
class Prefs(ctx: Context) {
    private val sp = ctx.getSharedPreferences("routineflow", Context.MODE_PRIVATE)
    var name by mutableStateOf(sp.getString("name", "") ?: "")
    var accent by mutableIntStateOf(sp.getInt("accent", 0))
    var goal by mutableIntStateOf(sp.getInt("goal", 3))
    var sound by mutableStateOf(sp.getBoolean("sound", true))
    var haptics by mutableStateOf(sp.getBoolean("haptics", true))
    var reduce by mutableStateOf(sp.getBoolean("reduce", false))
    var bg by mutableIntStateOf(sp.getInt("bg", 0))
    var mode by mutableIntStateOf(sp.getInt("mode", 0)) // 0 auto, 1 clair, 2 sombre
    fun save() { sp.edit().putString("name", name).putInt("accent", accent).putInt("mode", mode).putInt("goal", goal).putBoolean("sound", sound).putBoolean("haptics", haptics).putBoolean("reduce", reduce).putInt("bg", bg).apply() }
}

@Composable
fun AccentPicker(selected: Int, onPick: (Int) -> Unit) {
    Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        accents.forEachIndexed { i, c ->
            val ring by animateColorAsState(if (i == selected) Color.White else Color.Transparent, label = "ring")
            Box(Modifier.size(36.dp).press { onPick(i) }.clip(CircleShape).background(c).border(3.dp, ring, CircleShape))
        }
    }
}

@Composable
fun Welcome(prefs: Prefs, onDone: () -> Unit) {
    var name by remember { mutableStateOf("") }
    Screen {
        Spacer(Modifier.height(36.dp))
        Appear(0) { Text("✨", fontSize = 56.sp) }
        Appear(1) {
            Column {
                Text("Bienvenue", fontSize = 42.sp, fontWeight = FontWeight.Light)
                Text("Faisons connaissance.", modifier = Modifier.alpha(.7f))
            }
        }
        Appear(2) {
            Glass {
                Text("Comment t'appelles-tu ?", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(name, { name = it }, Modifier.fillMaxWidth(), singleLine = true, placeholder = { Text("Ton prénom") })
            }
        }
        Appear(3) {
            Glass {
                Text("Ta couleur", fontWeight = FontWeight.Medium)
                Spacer(Modifier.height(14.dp))
                AccentPicker(prefs.accent) { prefs.accent = it; Violet = accents[it] }
            }
        }
        Appear(4) { GradientButton("Commencer") { prefs.name = name.trim().ifBlank { "toi" }; prefs.save(); onDone() } }
    }
}
