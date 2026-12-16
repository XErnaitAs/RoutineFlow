package com.routineflow.app

import android.media.AudioManager
import android.media.ToneGenerator
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import kotlin.math.sin

/** Réglages d'effets : sons, vibrations, animations réduites, fond, confettis. */
object Fx {
    var haptics by mutableStateOf(true)
    var sound by mutableStateOf(true)
    var reduce by mutableStateOf(false)
    var bg by mutableIntStateOf(0)
    var confetti by mutableIntStateOf(0)
    val names = listOf("Aurore", "Océan", "Sunset", "Forêt")
    val palettes = listOf(
        Triple(Color(0xFF8B7CF6), Color(0xFF5CE1E6), Color(0xFFF9A8D4)),
        Triple(Color(0xFF0EA5E9), Color(0xFF22D3EE), Color(0xFF6366F1)),
        Triple(Color(0xFFF97316), Color(0xFFF43F5E), Color(0xFFA855F7)),
        Triple(Color(0xFF10B981), Color(0xFF84CC16), Color(0xFF06B6D4))
    )
    private val tone by lazy { ToneGenerator(AudioManager.STREAM_NOTIFICATION, 60) }

    fun tap(h: HapticFeedback) {
        if (haptics) h.performHapticFeedback(HapticFeedbackType.LongPress)
        if (sound) try { tone.startTone(ToneGenerator.TONE_PROP_ACK, 120) } catch (e: Exception) { }
    }
}

@Composable
fun Confetti(key: Int) {
    if (key == 0 || Fx.reduce) return
    val prog = remember(key) { Animatable(0f) }
    LaunchedEffect(key) { prog.snapTo(0f); prog.animateTo(1f, tween(2200, easing = LinearEasing)) }
    val colors = listOf(Violet, Cyan, Pink, Color(0xFFFFD166), Color(0xFF4ADE80))
    Canvas(Modifier.fillMaxSize()) {
        if (prog.value < 1f) {
            for (i in 0 until 60) {
                val x = ((i * 73) % 100) / 100f * size.width
                val speed = 0.6f + ((i * 37) % 50) / 100f
                val y = (prog.value * speed * 1.4f - 0.1f) * size.height
                val sway = sin(prog.value * 8f + i) * 30f
                drawCircle(colors[i % colors.size], 6f + (i % 4) * 2f, Offset(x + sway, y))
            }
        }
    }
}
