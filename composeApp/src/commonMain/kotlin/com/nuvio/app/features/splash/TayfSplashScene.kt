package com.nuvio.app.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathMeasure
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.luxo.luxoLiteMode
import kotlin.math.PI
import kotlin.math.sin

internal val TayfPurple = Color(0xFFA78BFA)
internal val TayfCyan = Color(0xFF67E8F9)
internal val TayfMidnight = Color(0xFF0B0D18)

/** Vector light ribbon: resolution independent and never a full-screen looping video. */
@Composable
internal fun TayfBrandMark(modifier: Modifier = Modifier, phase: Float = 0f, glow: Boolean = true, accent: Color = TayfPurple, reveal: Float = 1f) {
    Canvas(modifier) {
        val w = size.width
        val h = size.height
        val breath = sin(phase * 2f * PI).toFloat()
        val ribbon = Path().apply {
            moveTo(w * .10f, h * .78f)
            cubicTo(w * .38f, h * .58f, w * .72f, h * .98f, w * .88f, h * .61f)
            cubicTo(w * 1.02f, h * .22f, w * .47f, h * .31f, w * .36f, h * .72f)
            cubicTo(w * .58f, h * .57f, w * .48f, h * .24f, w * .65f, h * .08f)
        }
        val visibleRibbon = Path().also { visible ->
            val measure = PathMeasure()
            measure.setPath(ribbon, false)
            measure.getSegment(0f, measure.length * reveal.coerceIn(0f, 1f), visible, true)
        }
        val brush = Brush.linearGradient(
            listOf(TayfCyan, accent, Color(0xFFE2CAFF), TayfCyan),
            start = Offset(w * (.1f + breath * .1f), h),
            end = Offset(w * .9f, h * .05f),
        )
        if (glow) {
            drawPath(visibleRibbon, brush, alpha = .06f, style = Stroke(w * .14f, cap = StrokeCap.Round))
            drawPath(visibleRibbon, brush, alpha = .12f, style = Stroke(w * .08f, cap = StrokeCap.Round))
        }
        drawPath(visibleRibbon, brush, style = Stroke(w * .035f, cap = StrokeCap.Round))
        drawPath(visibleRibbon, Color.White.copy(alpha = .32f), style = Stroke(w * .006f, cap = StrokeCap.Round))
    }
}

@Composable
internal fun TayfSplashScene(settings: SplashSettings, replayKey: Int) {
    val transition = rememberInfiniteTransition(label = "Tayf spectrum")
    val phase by transition.animateFloat(
        initialValue = 0f, targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween((6500 / settings.speed.coerceIn(.25f, 3f)).toInt(), easing = LinearEasing),
            RepeatMode.Restart,
        ), label = "Light flow",
    )
    val entrance = remember(replayKey) { Animatable(0f) }
    LaunchedEffect(replayKey) { entrance.animateTo(1f, tween(800)) }
    val lite = remember { luxoLiteMode() }
    BoxWithConstraints(Modifier.fillMaxSize().background(rgbColor(settings.backgroundColor)).safeDrawingPadding()) {
        val compactHeight = maxHeight < 420.dp
        val markSize = minOf(maxWidth * .48f, maxHeight * (if (compactHeight) .20f else .28f), 240.dp) * settings.logoScale.coerceIn(.7f, 1.3f)
        Canvas(Modifier.fillMaxSize()) {
            val t = phase * (2 * PI).toFloat()
            val center = Offset(size.width * (.5f + .12f * sin(t)), size.height * .46f)
            if (settings.glow) drawCircle(
                Brush.radialGradient(listOf(TayfPurple.copy(alpha = .13f), Color.Transparent), center, size.width * .8f),
                radius = size.width * .8f, center = center,
            )
            repeat(if (lite) 3 else 7) { i ->
                val y = size.height * (.80f + i * .014f)
                val path = Path().apply {
                    moveTo(-size.width * .1f, y)
                    cubicTo(size.width * .25f, y + sin(t + i * .25f) * size.height * .055f,
                        size.width * .65f, y - size.height * .13f, size.width * 1.1f, y - size.height * .04f)
                }
                drawPath(path, Brush.horizontalGradient(listOf(TayfPurple, TayfCyan)),
                    alpha = .05f + i * .008f, style = Stroke((1.5f + i) * density))
            }
        }
        Column(
            modifier = Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            TayfBrandMark(Modifier.size(markSize), phase, settings.glow, rgbColor(settings.accentColor), entrance.value)
            Spacer(Modifier.height(12.dp))
            Text(lx("طيف", "Tayf"), color = Color.White.copy(alpha = entrance.value),
                fontSize = ((if (compactHeight) 32 else 54) * settings.logoScale.coerceIn(.7f, 1.3f)).sp,
                fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Spacer(Modifier.height(12.dp))
            Text(lx("كل حكاية لها طيف", "Every story has a spectrum"),
                color = Color(0xFFB9BDD1).copy(alpha = entrance.value),
                style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
        }
        // Ambient motion only: these dots deliberately do not claim loading progress.
        Row(Modifier.align(Alignment.BottomCenter).padding(bottom = if (compactHeight) 20.dp else 48.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            repeat(3) { i ->
                val alpha = .35f + .5f * ((sin(phase * 2f * PI + i * .8f) + 1) / 2).toFloat()
                Canvas(Modifier.size(5.dp)) { drawCircle(TayfPurple.copy(alpha = alpha)) }
            }
        }
    }
}
