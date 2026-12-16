package com.routineflow.app

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

var Violet by mutableStateOf(Color(0xFF8B7CF6))
val Cyan = Color(0xFF5CE1E6)
val Pink = Color(0xFFF9A8D4)

@Composable
fun RoutineFlowTheme(dark: Boolean, content: @Composable () -> Unit) {
    val scheme = if (dark) darkColorScheme(
        primary = Violet, background = Color(0xFF0B1030), surface = Color(0xFF151A45),
        onBackground = Color(0xFFF2F0FA), onSurface = Color(0xFFF2F0FA)
    ) else lightColorScheme(
        primary = Color(0xFF6D5BE0), background = Color(0xFFF3EEFA), surface = Color.White,
        onBackground = Color(0xFF1B1B3A), onSurface = Color(0xFF1B1B3A)
    )
    MaterialTheme(colorScheme = scheme, content = content)
}

@Composable
fun isDark() = MaterialTheme.colorScheme.background.luminance() < 0.5f

/** Effet de pression : léger rebond à l'appui. */
fun Modifier.press(onClick: () -> Unit): Modifier = composed {
    val src = remember { MutableInteractionSource() }
    val pressed by src.collectIsPressedAsState()
    val sc by animateFloatAsState(if (pressed) 0.95f else 1f, spring(dampingRatio = 0.45f, stiffness = 500f), label = "press")
    this.scale(sc).clickable(interactionSource = src, indication = null, onClick = onClick)
}

/** Apparition douce, décalée selon l'index. */
@Composable
fun Appear(index: Int, content: @Composable () -> Unit) {
    var show by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { delay(if (Fx.reduce) 0L else index * 70L); show = true }
    AnimatedVisibility(show, enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { it / 6 }) { content() }
}

/** Fond : dégradé + halos de lumière qui flottent lentement. */
@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val d = isDark()
    val pal = if (Fx.bg == 0) Triple(Violet, Cyan, Pink) else Fx.palettes[Fx.bg]
    val base = if (d) listOf(Color(0xFF070B24), Color(0xFF141A4A)) else listOf(Color(0xFFF7F3FF), Color(0xFFE6E0FA))
    val t = rememberInfiniteTransition(label = "bg")
    val a by t.animateFloat(0f, 1f, infiniteRepeatable(tween(14000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "a")
    val b by t.animateFloat(1f, 0f, infiniteRepeatable(tween(18000, easing = FastOutSlowInEasing), RepeatMode.Reverse), label = "b")
    Box(Modifier.fillMaxSize().background(Brush.verticalGradient(base))) {
        Canvas(Modifier.fillMaxSize()) {
            val w = size.width; val h = size.height
            fun blob(c: Color, x: Float, y: Float, r: Float) =
                drawCircle(Brush.radialGradient(listOf(c, Color.Transparent), Offset(x, y), r), r, Offset(x, y))
            blob(pal.first.copy(if (d) .5f else .45f), w * (.1f + .6f * a), h * (.15f + .1f * b), w * .8f)
            blob(pal.second.copy(if (d) .28f else .35f), w * (.9f - .5f * b), h * (.55f + .1f * a), w * .7f)
            blob(pal.third.copy(if (d) .25f else .5f), w * (.2f + .4f * b), h * (.9f - .15f * a), w * .75f)
        }
        content()
        Confetti(Fx.confetti)
    }
}

/** Carte Liquid Glass : verre translucide, bord lumineux dégradé. */
@Composable
fun Glass(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val d = isDark()
    val shape = RoundedCornerShape(28.dp)
    var m = modifier.fillMaxWidth()
    if (onClick != null) m = m.press(onClick)
    m = m.clip(shape)
        .background(Brush.linearGradient(listOf(Color.White.copy(if (d) .16f else .7f), Color.White.copy(if (d) .05f else .35f))))
        .border(1.dp, Brush.linearGradient(listOf(Color.White.copy(if (d) .5f else 1f), Color.White.copy(.05f), Color.White.copy(if (d) .25f else .6f))), shape)
    Column(m.padding(18.dp), content = content)
}

@Composable
fun Ring(progress: Float, size: Dp, stroke: Dp = 12.dp) {
    val p by animateFloatAsState(progress.coerceIn(0f, 1f), tween(900, easing = FastOutSlowInEasing), label = "ring")
    val track = MaterialTheme.colorScheme.onBackground.copy(.1f)
    Canvas(Modifier.size(size)) {
        val s = stroke.toPx()
        val arc = Size(this.size.width - s, this.size.height - s)
        drawArc(track, 0f, 360f, false, Offset(s / 2, s / 2), arc, style = Stroke(s, cap = StrokeCap.Round))
        drawArc(Brush.sweepGradient(listOf(Violet, Cyan, Violet)), -90f, 360f * p, false, Offset(s / 2, s / 2), arc, style = Stroke(s, cap = StrokeCap.Round))
    }
}

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(horizontal = 22.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp), content = content
    )
}

@Composable
fun GradientButton(text: String, colors: List<Color> = listOf(Violet, Color(0xFF5CA8F6)), onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().press(onClick).clip(RoundedCornerShape(24.dp))
            .background(Brush.horizontalGradient(colors)).padding(18.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, style = MaterialTheme.typography.titleMedium) }
}
