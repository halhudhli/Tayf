package com.nuvio.app.features.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nuvio.app.features.luxo.lx
import com.nuvio.app.features.luxo.luxoLiteMode
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random

private fun revealAt(time: Float, start: Float, end: Float) = ((time - start) / (end - start)).coerceIn(0f, 1f)

/** A single finite clock; progress is read in draw/layer lambdas, not the scene composition. */
@Composable
internal fun TayfAlternateSplashScene(settings: SplashSettings, replayKey: Int, variant: TayfIntroVariant) {
    val progress = remember(replayKey, variant) { Animatable(0f) }
    LaunchedEffect(replayKey, variant) {
        progress.animateTo(1f, tween(TAYF_INTRO_DURATION_MS, easing = LinearEasing))
    }
    val word = rememberTayfWordmark()
    val lite = remember { luxoLiteMode() }
    val description = lx("شعار طيف", "Tayf logo")
    val tagline = when (variant) {
        TayfIntroVariant.ORBIT -> lx("حكايات تدور حولك", "Stories orbit around you")
        TayfIntroVariant.HORIZON -> lx("أفق جديد لكل حكاية", "A new horizon for every story")
        else -> lx("كل حكاية تضيء عالمك", "Every story lights up your world")
    }
    val points = remember { val random = Random(731); List(24) { Offset(random.nextFloat(), random.nextFloat()) } }
    BoxWithConstraints(Modifier.fillMaxSize().background(rgbColor(settings.backgroundColor)).safeDrawingPadding()) {
        val compact = maxHeight < 420.dp
        val width = minOf(maxWidth * .78f * settings.logoScale.coerceIn(.7f, 1.3f), maxWidth * .90f, 430.dp)
        val height = minOf(width * .80f, maxHeight * .54f)
        Column(Modifier.align(Alignment.Center).fillMaxWidth().padding(horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.width(width).height(height).semantics { contentDescription = description }) {
                val t = progress.value
                val accent = rgbColor(settings.accentColor)
                if (settings.glow) {
                    val alpha = revealAt(t, 0f, .22f) * (1f - .45f * revealAt(t, .74f, 1f))
                    drawCircle(Brush.radialGradient(listOf(accent.copy(alpha = .12f * alpha), Color.Transparent), center, size.maxDimension * .60f),
                        radius = size.maxDimension * .60f, center = center)
                }
                when (variant) {
                    TayfIntroVariant.ORBIT -> drawTayfOrbit(t, accent, lite)
                    TayfIntroVariant.HORIZON -> drawTayfHorizon(t, accent, lite)
                    TayfIntroVariant.CONSTELLATION -> drawTayfConstellation(t, accent, lite, settings.density, points)
                    else -> Unit
                }
                drawCompleteTayf(word, t, accent, settings.flowingLetters, variant)
            }
            Text("T A Y F", modifier = Modifier.graphicsLayer { alpha = revealAt(progress.value, .66f, .86f) },
                color = Color(0xFFD6D9E8), fontSize = if (compact) 12.sp else 15.sp,
                letterSpacing = 3.sp, textAlign = TextAlign.Center)
            if (settings.showTagline) {
                Spacer(Modifier.height(if (compact) 10.dp else 18.dp))
                Text(tagline, modifier = Modifier.graphicsLayer { alpha = revealAt(progress.value, .74f, .92f) },
                    color = Color(0xFFA9B0C7), style = MaterialTheme.typography.bodyMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

private fun DrawScope.drawCompleteTayf(word: Path, time: Float, accent: Color, flowing: Boolean, variant: TayfIntroVariant) {
    val reveal = revealAt(time, .32f, .76f)
    if (reveal <= 0f) return
    val factor = minOf(size.width / TAYF_WORDMARK_WIDTH, size.height * .64f / TAYF_WORDMARK_HEIGHT)
    val lift = if (variant == TayfIntroVariant.HORIZON) (1f - reveal) * size.height * .14f else 0f
    withTransform({
        translate((size.width - TAYF_WORDMARK_WIDTH * factor) / 2f, (size.height - TAYF_WORDMARK_HEIGHT * factor) / 2f + lift)
        scale(factor, factor, pivot = Offset.Zero)
    }) {
        clipRect(left = -10f, top = -10f,
            right = TAYF_WORDMARK_WIDTH + 10f, bottom = TAYF_WORDMARK_HEIGHT + 10f) {
            val bright = revealAt(time, .66f, .90f)
            drawPath(word, Brush.linearGradient(listOf(accent, Color.White, TayfCyan),
                start = Offset(if (flowing) bright * 150f else 0f, 0f),
                end = Offset(TAYF_WORDMARK_WIDTH, TAYF_WORDMARK_HEIGHT)), alpha = reveal)
        }
    }
}

private fun DrawScope.drawTayfOrbit(time: Float, accent: Color, lite: Boolean) {
    val entry = revealAt(time, 0f, .20f)
    val fade = 1f - revealAt(time, .48f, .82f)
    val radius = size.width * (.48f - .10f * revealAt(time, .20f, .70f))
    repeat(if (lite) 1 else 3) { index ->
        rotate(-35f + index * 38f + time * 110f, pivot = center) {
            drawArc(Brush.horizontalGradient(listOf(Color.Transparent, accent, TayfCyan, Color.Transparent)),
                startAngle = -40f, sweepAngle = 300f * entry, useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius * .35f),
                size = Size(radius * 2f, radius * .70f), alpha = fade * .65f,
                style = Stroke(width = (1.2f + index * .3f).dp.toPx()))
        }
    }
    repeat(if (lite) 4 else 10) { index ->
        val angle = time * PI * 2 + index * PI / 5
        val r = radius * (1f - revealAt(time, .40f, .74f))
        drawCircle(if (index % 2 == 0) accent else TayfCyan, radius = 1.8.dp.toPx(),
            center = Offset(center.x + cos(angle).toFloat() * r, center.y + sin(angle).toFloat() * r * .5f),
            alpha = entry * fade)
    }
}

private fun DrawScope.drawTayfHorizon(time: Float, accent: Color, lite: Boolean) {
    val entry = revealAt(time, 0f, .28f)
    val fade = 1f - revealAt(time, .56f, .88f)
    val y = size.height * .62f
    val width = size.width * entry
    drawLine(Brush.horizontalGradient(listOf(Color.Transparent, accent, Color.White, TayfCyan, Color.Transparent)),
        Offset(center.x - width / 2f, y), Offset(center.x + width / 2f, y),
        strokeWidth = 2.dp.toPx(), alpha = fade)
    repeat(if (lite) 3 else 7) { index ->
        val x = size.width * (index + 1) / (if (lite) 4f else 8f)
        val travel = revealAt(time, index * .025f, .40f + index * .025f)
        val end = y - travel * size.height * (.12f + index % 3 * .05f)
        if (travel > 0f) drawLine(Brush.verticalGradient(listOf(Color.Transparent, accent.copy(alpha = .5f), Color.Transparent), end, y),
            Offset(x, y), Offset(x, end), strokeWidth = (if (lite) 4f else 7f).dp.toPx(), alpha = fade * entry)
    }
}

private fun DrawScope.drawTayfConstellation(time: Float, accent: Color, lite: Boolean, density: Float, points: List<Offset>) {
    val entry = revealAt(time, 0f, .24f)
    val collapse = revealAt(time, .28f, .68f)
    val fade = 1f - revealAt(time, .50f, .84f)
    val count = if (lite) 8 else (16 * density).toInt().coerceIn(8, points.size)
    var previous: Offset? = null
    repeat(count) { index ->
        val point = points[index]
        val source = Offset(point.x * size.width, point.y * size.height)
        val target = Offset(size.width * (.12f + index.toFloat() / count * .76f),
            center.y + sin(index * .9f) * size.height * .12f)
        val location = Offset(source.x + (target.x - source.x) * collapse, source.y + (target.y - source.y) * collapse)
        previous?.let { from ->
            drawLine(accent, from, location, strokeWidth = .6.dp.toPx(), alpha = entry * fade * .22f)
        }
        drawCircle(if (index % 2 == 0) accent else TayfCyan, radius = (if (index % 4 == 0) 2.4f else 1.3f).dp.toPx(),
            center = location, alpha = entry * fade)
        previous = location
    }
}
