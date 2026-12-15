package com.routineflow.app

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

val Violet = Color(0xFF8B7CF6)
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

@Composable
fun AppBackground(content: @Composable BoxScope.() -> Unit) {
    val colors = if (isDark()) listOf(Color(0xFF0B1030), Color(0xFF2A2468), Color(0xFF3B2A6B))
    else listOf(Color(0xFFF6F0FF), Color(0xFFDCD6F7), Color(0xFFF9D9EA))
    Box(Modifier.fillMaxSize().background(Brush.linearGradient(colors, Offset.Zero, Offset(900f, 2400f))), content = content)
}

/** Carte "Liquid Glass" : verre dépoli translucide, bord lumineux, coins arrondis. */
@Composable
fun Glass(modifier: Modifier = Modifier, onClick: (() -> Unit)? = null, content: @Composable ColumnScope.() -> Unit) {
    val d = isDark()
    val shape = RoundedCornerShape(24.dp)
    var m = modifier.fillMaxWidth().clip(shape)
        .background(Brush.verticalGradient(listOf(Color.White.copy(if (d) .14f else .65f), Color.White.copy(if (d) .05f else .30f))))
        .border(1.dp, Color.White.copy(if (d) .2f else .8f), shape)
    if (onClick != null) m = m.clickable(onClick = onClick)
    Column(m.padding(16.dp), content = content)
}

@Composable
fun Ring(progress: Float, size: Dp, stroke: Dp = 10.dp) {
    Canvas(Modifier.size(size)) {
        val s = stroke.toPx()
        val arc = Size(this.size.width - s, this.size.height - s)
        drawArc(Color.White.copy(.15f), 0f, 360f, false, Offset(s / 2, s / 2), arc, style = Stroke(s, cap = StrokeCap.Round))
        drawArc(Brush.sweepGradient(listOf(Violet, Cyan, Violet)), -90f, 360f * progress, false, Offset(s / 2, s / 2), arc, style = Stroke(s, cap = StrokeCap.Round))
    }
}

@Composable
fun Screen(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp), content = content
    )
}

@Composable
fun GradientButton(text: String, colors: List<Color> = listOf(Violet, Color(0xFF6D8DF6)), onClick: () -> Unit) {
    Box(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).background(Brush.horizontalGradient(colors))
            .clickable(onClick = onClick).padding(16.dp),
        contentAlignment = Alignment.Center
    ) { Text(text, color = Color.White, style = MaterialTheme.typography.titleMedium) }
}
